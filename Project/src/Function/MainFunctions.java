package Function;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import DB.*;
import Frame.*;

public class MainFunctions extends MouseAdapter implements ActionListener, ListSelectionListener {
	private Main main;
	private JoinFunctions join;
	private Login login;
	private JTable tb;
	private DefaultTableModel model;
	private JLabel result_lbl;
	private int memberId, role = -1, row = -1;
	// 모집 중이고 채용 인원이 남은 공고만 가져옴
	private static final String OPEN = " LEFT JOIN "
			+ "(SELECT a.job_id, COUNT(*) cnt FROM application a JOIN hiring h "
			+ "ON a.application_id = h.application_id WHERE h.status = 1 GROUP BY a.job_id) hired "
			+ "ON j.job_id = hired.job_id WHERE j.status = 0 AND COALESCE(cnt, 0) < j.recruitment_count ";
	// 공고 목록과 버튼을 연결함
	public MainFunctions(Main main) {
		this.main = main;
		tb = main.getJobTable();
		model = (DefaultTableModel) tb.getModel();
		result_lbl = main.getResultLabel();

		tb.getSelectionModel().addListSelectionListener(this);
		main.getPostingButton().addActionListener(this);
		main.getSearchButton().addActionListener(this);
		main.getApplicationButton().addActionListener(this);
		main.getApplyButton().addActionListener(this);
		main.getJoinLabel().addMouseListener(this);
		main.getLoginLabel().addMouseListener(this);

		main.addWindowListener(new WindowAdapter() {
			public void windowClosing(WindowEvent e) {
				if (confirmDraft()) main.dispose(); 
			}
		});
		setLoginMember(0);
	}
	// 버튼 클릭을 처리함
	public void actionPerformed(ActionEvent e) {
		Object btn = e.getSource();
		if (btn == main.getPostingButton()) searchJobs(true);
		else if (btn == main.getSearchButton()) searchJobs(false);
		else if (role == -1) {
			JOptionPane.showMessageDialog(main, "로그인 후 이용할 수 있습니다.");
			login = LoginFunctions.createLogin();
			login.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
			login.addWindowListener(back);
			main.setVisible(false);
			login.setVisible(true);
		} else if (role != 0) {
			result_lbl.setText("구직자만 이용할 수 있습니다.");
		} else if (btn == main.getApplyButton()) {
			applyJob();
		} else if (btn == main.getApplicationButton() && confirmDraft()) {
			MyApplications list = new MyApplications();
			list.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
			list.addWindowListener(back);
			list.user_lbl.setText(main.getJoinLabel().getText());
			new MyApplicationsFunctions(list, this, memberId);
			main.setVisible(false);
			list.setVisible(true);
		}
	}
	// 로그인, 로그아웃, 회원가입을 처리함
	public void mouseClicked(MouseEvent e) {
		if (e.getSource() == main.getLoginLabel()) {
			if (role == -1) {
				login = LoginFunctions.createLogin();
				login.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
				login.addWindowListener(back);
				main.setVisible(false);
				login.setVisible(true);
			} else if (confirmDraft()) { 
				setLoginMember(0);
			}
		} else if (e.getSource() == main.getJoinLabel() && role == -1) {
			SignUp signup = new SignUp();
			join = new JoinFunctions(signup);
			signup.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
			signup.addWindowListener(back);
			main.setVisible(false);
			signup.setVisible(true);
		}
	}
	// 로그인한 회원 이름을 표시하고 로그아웃하면 정보를 지움
	public void setLoginMember(int id) {
		String name = "회원가입";
		role = -1;
		if (id > 0 && Db_util.user.size() == 6 && Db_util.user.get(0).equals(String.valueOf(id))) {
			name = Db_util.user.get(3);
			role = Integer.parseInt(Db_util.user.get(5));
		} else if (id > 0) {
			String sql = "SELECT name, role FROM member WHERE member_id = ?";
			try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
				pstmt.setInt(1, id);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					name = rs.getString("name");
					role = rs.getInt("role");
				}
			} catch (SQLException e) { 
				result_lbl.setText("회원 조회에 실패했습니다."); 
			}
		}
		if (role == -1 && (memberId > 0 || id > 0)) {
			Db_util.user.clear();
		}
		memberId = role == -1 ? 0 : id;
		main.getJoinLabel().setText(name);
		main.getLoginLabel().setText(role == -1 ? "로그인" : "로그아웃");
		main.getIntroduction().setEditable(role == 0);
		main.getIntroduction().setText(role == -1 ? "로그인 후 이용할 수 있습니다." : "");
		if (id == 0) {
			searchJobs(false);
		}
	}
	// DB 연결을 가져옴
	Connection getConnection() throws SQLException {
		if (Db_driver.con == null || Db_driver.con.isClosed()) {
			new Db_driver();
		}
		if (Db_driver.con == null) {
			throw new SQLException();
		}
		return Db_driver.con;
	}
	// 지역과 공고 제목으로 검색함
	void searchJobs(boolean reset) {
		String title = reset ? "" : main.getSearchField().getText().trim();
		if (title.codePointCount(0, title.length()) > 100) {
			result_lbl.setText("검색어는 100자까지 입력해 주세요.");
			return;
		}
		if (!confirmDraft()) {
			return;
		}
		if (reset) {
			main.getRegionCombo().setSelectedIndex(0);
			main.getSearchField().setText("");
		}
		row = -1;
		model.setRowCount(0);
		main.getDetail().setText("");
		String area = (String) main.getRegionCombo().getSelectedItem();
		if (area == null || area.equals("전체")) {
			area = "";
		}
		String full = area.replace("경남", "경상남").replace("경북", "경상북")
				.replace("전남", "전라남").replace("전북", "전라북")
				.replace("충남", "충청남").replace("충북", "충청북");
		String sql = "SELECT j.* FROM job_posting j" + OPEN
				+ "AND LOCATE(?, title) > 0 AND (LOCATE(?, location) > 0 OR LOCATE(?, location) > 0) "
				+ "ORDER BY created_at DESC, j.job_id DESC";
		try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
			pstmt.setString(1, title);
			pstmt.setString(2, area);
			pstmt.setString(3, full);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				String detail = "업체명: " + rs.getString("company_name") + "\n공고 제목: " + rs.getString("title")
						+ "\n근무 지역: " + rs.getString("location") + "\n시급: " + rs.getInt("hourly_wage") + "원"
						+ "\n근무 요일·시간: " + rs.getString("work_schedule") + "\n모집 인원: " + rs.getInt("recruitment_count")
						+ "명\n\n업무 설명\n" + rs.getString("description");
				model.addRow(new Object[] {rs.getString("title"), rs.getString("location"), rs.getInt("job_id"), detail});
			}
			int count = model.getRowCount();
			result_lbl.setText(count == 0 ? "검색 결과가 없습니다." : "공고 " + count + "건을 조회했습니다.");
		} catch (SQLException e) { 
			result_lbl.setText("공고 조회에 실패했습니다."); 
		}
	}
	// 선택한 공고 상세를 표시함
	public void valueChanged(ListSelectionEvent e) {
		int selected = tb.getSelectedRow();
		if (e.getValueIsAdjusting() || selected == row) {
			return;
		}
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
	private void applyJob() {
		String intro = main.getIntroduction().getText().trim();
		if (row < 0) { 
			result_lbl.setText("지원할 공고를 선택해 주세요."); return; 
		}
		if (intro.isBlank() || intro.codePointCount(0, intro.length()) > 500) {
			result_lbl.setText("자기소개를 1~500자로 입력해 주세요.");
			return;
		}
		if (!confirm(model.getValueAt(row, 0) + " 공고에 지원하시겠습니까?")) return;
		String sql = "INSERT INTO application (job_id, applicant_id, introduction, status, applied_at, updated_at) "
				+ "SELECT j.job_id, m.member_id, ?, 0, NOW(), NOW() FROM job_posting j "
				+ "JOIN member m ON m.member_id = ?" + OPEN + "AND j.job_id = ? AND m.role = 0";
		try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
			pstmt.setString(1, intro);
			pstmt.setInt(2, memberId);
			pstmt.setInt(3, (int) model.getValueAt(row, 2));
			if (pstmt.executeUpdate() == 0) {
				result_lbl.setText("공고 상태와 모집 인원, 회원 유형을 확인해 주세요.");
			} else {
				main.getIntroduction().setText("");
				result_lbl.setText("지원이 완료되었습니다.");
			}
		} catch (SQLException e) {
			if (e.getErrorCode() == 1062 || "23505".equals(e.getSQLState())) result_lbl.setText("이미 지원한 공고입니다.");
			else result_lbl.setText("지원에 실패했습니다. 내 지원 내역을 확인해 주세요.");
		}
	}
	// 작성 중인 자기소개를 지울지 확인함
	private boolean confirmDraft() {
		if (role != 0 || main.getIntroduction().getText().isEmpty()) {
			return true;
		}
		if (!confirm("작성 중인 자기소개를 지울까요?")) {
			return false;
		}
		main.getIntroduction().setText("");
		return true;
	}
	// 확인 창에서 예를 눌렀는지 확인함
	protected boolean confirm(String text) {
		return JOptionPane.showConfirmDialog(main, text, "확인", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
	}
	// 가입하면 로그인 창을 열고 취소하면 메인으로 돌아옴
	private WindowAdapter back = new WindowAdapter() {
		public void windowClosed(WindowEvent e) {
			if (join != null && join.getLogin() != null) {
				login = join.getLogin();
				login.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
				login.addWindowListener(this);
				login.setVisible(true);
			} else if (e.getSource() == login && !Db_util.user.isEmpty()) {
				main.dispose();
			} else {
				main.setVisible(true);
			}
			join = null;
		}
	};
}
