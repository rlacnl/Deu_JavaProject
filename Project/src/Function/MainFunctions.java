package Function;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import DB.*;
import Frame.*;

public class MainFunctions extends MouseAdapter implements ActionListener, ListSelectionListener {
	private Main main;
	private JTable tb;
	private DefaultTableModel model;
	private int memberId, role = -1, row = -1;
	// 모집 중이고 채용 인원이 남은 공고만 가져옴
	private static final String OPEN = " FROM job_posting j LEFT JOIN "
			+ "(SELECT a.job_id, COUNT(*) cnt FROM application a JOIN hiring h "
			+ "ON a.application_id = h.application_id WHERE h.status = 1 GROUP BY a.job_id) hired "
			+ "ON j.job_id = hired.job_id WHERE j.status = 0 AND COALESCE(cnt, 0) < j.recruitment_count ";
	// 공고 목록과 버튼을 연결함
	public MainFunctions(Main main) {
		this.main = main;
		tb = main.getJobTable();
		model = (DefaultTableModel) tb.getModel();
		tb.setAutoCreateColumnsFromModel(false);
		model.addColumn("공고 번호");
		model.addColumn("상세");
		tb.setDefaultEditor(Object.class, null);
		tb.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tb.getSelectionModel().addListSelectionListener(this);
		JButton[] buttons = {main.getPostingButton(), main.getSearchButton(), main.getApplicationButton(), main.getApplyButton()};
		for (JButton btn : buttons) btn.addActionListener(this);
		main.getSearchField().addActionListener(this);
		main.getJoinLabel().addMouseListener(this);
		main.getLoginLabel().addMouseListener(this);
		main.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		main.addWindowListener(new WindowAdapter() {
			public void windowClosing(WindowEvent e) { if (confirmDraft()) main.dispose(); }
		});
		setLoginMember(0);
	}
	// 버튼과 검색창 Enter를 처리함
	public void actionPerformed(ActionEvent e) {
		Object btn = e.getSource();
		if (btn == main.getPostingButton()) {
			if (!confirmDraft()) return;
			main.getRegionCombo().setSelectedIndex(0);
			main.getSearchField().setText("");
			searchJobs();
		} else if (btn == main.getSearchButton() || btn == main.getSearchField()) searchJobs();
		else if ("취소".equals(e.getActionCommand())) SwingUtilities.getWindowAncestor((Component) btn).dispose();
		else if (role == -1) {
			JOptionPane.showMessageDialog(main, "로그인 후 이용할 수 있습니다.");
			openFrame(LoginFunctions.createLogin());
		} else if (role != 0) setResult("구직자만 이용할 수 있습니다.");
		else if (btn == main.getApplyButton()) applyJob();
		else if (confirmDraft()) openFrame(new MyApplications());
	}
	// 로그인, 로그아웃, 회원가입을 처리함
	public void mouseClicked(MouseEvent e) {
		if (e.getSource() == main.getLoginLabel()) {
			if (role == -1) openFrame(LoginFunctions.createLogin());
			else if (confirmDraft()) setLoginMember(0);
		} else if (e.getSource() == main.getJoinLabel()) {
			if (role == -1) openFrame(new SignUp());
		} else SwingUtilities.getWindowAncestor(e.getComponent()).dispose();
	}
	// 로그인한 회원 이름을 표시하고 로그아웃하면 정보를 지움
	public void setLoginMember(int id) {
		String name = "회원가입";
		role = -1;
		if (id > 0 && Db_util.user.size() == 6 && Db_util.user.get(0).equals(String.valueOf(id))) {
			name = Db_util.user.get(3);
			role = Integer.parseInt(Db_util.user.get(5));
		} else if (id > 0) {
			try (PreparedStatement ps = prepare("SELECT name, role FROM member WHERE member_id = ?", id)) {
				ResultSet rs = ps.executeQuery();
				if (rs.next()) {
					name = rs.getString("name");
					role = rs.getInt("role");
				}
			} catch (SQLException e) { setResult("회원 조회에 실패했습니다."); }
		}
		if (role == -1 && (memberId > 0 || id > 0)) Db_util.user.clear();
		memberId = role == -1 ? 0 : id;
		main.getJoinLabel().setText(name);
		main.getLoginLabel().setText(role == -1 ? "로그인" : "로그아웃");
		main.getIntroduction().setEditable(role == 0);
		main.getIntroduction().setText(role == -1 ? "로그인 후 이용할 수 있습니다." : "");
		if (id == 0) searchJobs();
	}
	// DB 연결을 확인하고 SQL을 준비함
	private PreparedStatement prepare(String sql, Object... values) throws SQLException {
		if (Db_driver.con == null || Db_driver.con.isClosed()) new Db_driver();
		if (Db_driver.con == null) throw new SQLException();
		PreparedStatement ps = Db_driver.con.prepareStatement(sql);
		ps.setQueryTimeout(10);
		for (int i = 0; i < values.length; i++) ps.setObject(i + 1, values[i]);
		return ps;
	}
	// 지역과 공고 제목으로 검색함
	public void searchJobs() {
		String title = main.getSearchField().getText().trim();
		if (title.codePointCount(0, title.length()) > 100) { setResult("검색어는 100자까지 입력해 주세요."); return; }
		if (!confirmDraft()) return;
		row = -1;
		model.setRowCount(0);
		main.getDetail().setText("");
		String area = Objects.toString(main.getRegionCombo().getSelectedItem(), "전체");
		Map<String, String> regions = Map.of("경남", "경상남", "경북", "경상북", "전남", "전라남",
				"전북", "전라북", "충남", "충청남", "충북", "충청북");
		String sql = "SELECT j.*" + OPEN + "AND LOCATE(?, title) > 0 "
				+ "AND (? = '전체' OR LOCATE(?, location) > 0 OR LOCATE(?, location) > 0) "
				+ "ORDER BY created_at DESC, j.job_id DESC";
		try (PreparedStatement ps = prepare(sql, title, area, area, regions.getOrDefault(area, area))) {
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				String detail = "업체명: " + rs.getString("company_name") + "\n공고 제목: " + rs.getString("title")
						+ "\n근무 지역: " + rs.getString("location") + "\n시급: " + rs.getInt("hourly_wage") + "원"
						+ "\n근무 요일·시간: " + rs.getString("work_schedule") + "\n모집 인원: " + rs.getInt("recruitment_count")
						+ "명\n\n업무 설명\n" + rs.getString("description");
				model.addRow(new Object[] {rs.getString("title"), rs.getString("location"), rs.getInt("job_id"), detail});
			}
			int count = model.getRowCount();
			setResult(count == 0 ? "검색 결과가 없습니다." : "공고 " + count + "건을 조회했습니다.");
		} catch (SQLException e) { setResult("공고 조회에 실패했습니다."); }
	}
	// 선택한 공고 상세를 표시함
	public void valueChanged(ListSelectionEvent e) {
		int selected = tb.getSelectedRow();
		if (e.getValueIsAdjusting() || selected == row) return;
		if (!confirmDraft()) {
			if (row < 0) tb.clearSelection();
			else tb.setRowSelectionInterval(row, row);
			return;
		}
		row = selected;
		main.getDetail().setText(row < 0 ? "" : (String) model.getValueAt(row, 3));
		main.getDetail().setCaretPosition(0);
	}
	// 모집 중인 공고에 구직자만 지원함
	public void applyJob() {
		String intro = main.getIntroduction().getText().trim();
		if (row < 0) { setResult("지원할 공고를 선택해 주세요."); return; }
		if (intro.isBlank() || intro.codePointCount(0, intro.length()) > 500) {
			setResult("자기소개를 1~500자로 입력해 주세요.");
			return;
		}
		if (!confirm(model.getValueAt(row, 0) + " 공고에 지원하시겠습니까?")) return;
		String sql = "INSERT INTO application (job_id, applicant_id, introduction, status, applied_at, updated_at) "
				+ "SELECT j.job_id, ?, ?, 0, NOW(), NOW()" + OPEN
				+ "AND j.job_id = ? AND EXISTS (SELECT 1 FROM member WHERE member_id = ? AND role = 0)";
		try (PreparedStatement ps = prepare(sql, memberId, intro, model.getValueAt(row, 2), memberId)) {
			if (ps.executeUpdate() == 0) setResult("공고 상태와 모집 인원, 회원 유형을 확인해 주세요.");
			else {
				main.getIntroduction().setText("");
				setResult("지원이 완료되었습니다.");
			}
		} catch (SQLException e) {
			if (e.getErrorCode() == 1062 || "23505".equals(e.getSQLState())) setResult("이미 지원한 공고입니다.");
			else setResult("지원에 실패했습니다. 내 지원 내역을 확인해 주세요.");
		}
	}
	// 작성 중인 자기소개를 지울지 확인함
	private boolean confirmDraft() {
		if (role != 0 || main.getIntroduction().getText().isEmpty()) return true;
		if (!confirm("작성 중인 자기소개를 지울까요?")) return false;
		main.getIntroduction().setText("");
		return true;
	}
	// 하단에 결과를 표시함
	private void setResult(String text) { main.getResultLabel().setText(text); }
	// 확인 창에서 예를 눌렀는지 확인함
	protected boolean confirm(String text) {
		return JOptionPane.showConfirmDialog(main, text, "확인", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
	}
	// 다른 창을 닫으면 메인 화면으로 돌아옴
	private void openFrame(JFrame frame) {
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		if (frame instanceof SignUp) bindClose(frame.getContentPane());
		frame.addWindowListener(new WindowAdapter() {
			public void windowClosed(WindowEvent e) {
				if (frame instanceof Login && !Db_util.user.isEmpty()) main.dispose();
				else main.setVisible(true);
			}
		});
		main.setVisible(false);
		frame.setVisible(true);
	}
	// 회원가입 화면의 취소 버튼과 닫기 라벨을 연결함
	private void bindClose(Container panel) {
		for (Component c : panel.getComponents()) {
			if (c instanceof JPanel child) bindClose(child);
			if (c instanceof JButton btn && "취소".equals(btn.getText())) btn.addActionListener(this);
			if (c instanceof JLabel lbl && "닫기".equals(lbl.getText())) lbl.addMouseListener(this);
		}
	}
}
