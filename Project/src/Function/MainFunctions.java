package Function;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import DB.*;
import Frame.*;
public class MainFunctions extends MouseAdapter implements ActionListener, ListSelectionListener {
	Main main;
	private DefaultTableModel model;
	int memberId;
	static final String COUNT = "SELECT COUNT(*) FROM hiring h JOIN application a "
			+ "ON h.application_id=a.application_id WHERE ";
	static final String HIRED = COUNT + "h.status=1 AND a.job_id=",
			OPEN = "SELECT * FROM job_posting j WHERE status=0 AND recruitment_count>(" + HIRED + "j.job_id)";
	public static void start(Runnable screen) {
		new Db_driver();
		SwingUtilities.invokeLater(screen);
	}
	public MainFunctions(Main ui) {
		main = ui;
		model = (DefaultTableModel) main.getJobTable().getModel();
		main.getJobTable().getSelectionModel().addListSelectionListener(this);
		JButton[] b = {ui.getPostingButton(), ui.getSearchButton(), ui.getApplicationButton(), ui.getApplyButton()};
		for (int i = 0; i < b.length; i++) b[i].addActionListener(this);
		main.getJoinLabel().addMouseListener(this);
		main.getLoginLabel().addMouseListener(this);
		main.addWindowListener(new WindowAdapter() {
			public void windowClosing(WindowEvent e) {
				boolean writing = memberId > 0 && !main.getIntroduction().getText().isEmpty();
				if (!writing || ask(main, "작성 중인 자기소개를 지울까요?")) main.dispose();
			}
		});
		setLoginMember(0);
	}
	public void actionPerformed(ActionEvent e) {
		JLabel result = main.getResultLabel();
		int row = main.getJobTable().getSelectedRow();
		String intro = main.getIntroduction().getText().trim();
		if (e.getSource() == main.getPostingButton()) search(true);
		else if (e.getSource() == main.getSearchButton()) search(false);
		else if (memberId == 0) {
			JOptionPane.showMessageDialog(main, "로그인 후 이용할 수 있습니다.");
			new LoginFunctions(main, "");
		} else if (e.getSource() == main.getApplicationButton()) {
			MyApplications list = new MyApplications();
			new MyApplicationsFunctions(list, this);
			open(main, list, list.posting_btn);
			list.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		} else if (row < 0) result.setText("지원할 공고를 선택해 주세요.");
		else if (!valid(intro, 500)) result.setText("자기소개를 1~500자로 입력해 주세요.");
		else try (Statement st = Db_driver.con.createStatement()) {
			if (!ask(main, model.getValueAt(row, 0) + " 공고에 지원하시겠습니까?")) return;
			main.getApplyButton().setEnabled(false);
			String id = model.getValueAt(row, 2).toString();
			String sql = "INSERT INTO application(job_id,applicant_id,introduction) VALUES(?,?,?)";
			if (LoginFunctions.allowed(memberId, 0) && st.executeQuery(OPEN + " AND job_id=" + id).next()) {
				save(sql, new String[] {id, String.valueOf(memberId), intro});
				main.getIntroduction().setText("");
				result.setText("지원이 완료되었습니다.");
			} else {
				search(false);
				result.setText("구직자 로그인과 모집 상태를 확인해 주세요.");
			}
		} catch (SQLIntegrityConstraintViolationException ex) {
			result.setText("이미 지원했거나 공고 정보가 바뀌었습니다.");
		} catch (Exception ex) { result.setText("지원 실패. 내 지원 내역을 확인해 주세요."); }
		finally { main.getApplyButton().setEnabled(true); }
	}
	public void mouseClicked(MouseEvent e) {
		if (memberId == 0 && e.getSource() == main.getJoinLabel()) new JoinFunctions(new SignUp(), main);
		else if (memberId == 0) new LoginFunctions(main, "");
		else if (e.getSource() == main.getLoginLabel()) setLoginMember(0);
	}
	public void setLoginMember(int id) {
		if (id > 0 && LoginFunctions.sameUser(id) && "0".equals(Db_util.user.get(5))) {
			memberId = id;
			main.getJoinLabel().setText(Db_util.user.get(3));
			main.getLoginLabel().setText("로그아웃");
			main.getIntroduction().setText("");
		} else {
			if (LoginFunctions.sameUser(memberId)) Db_util.user.clear();
			memberId = 0;
			main.getJoinLabel().setText("회원가입");
			main.getLoginLabel().setText("로그인");
			main.getIntroduction().setText("로그인 후 이용할 수 있습니다.");
			search(false);
		}
		main.getIntroduction().setEditable(memberId > 0);
	}
	protected void search(boolean reset) {
		String sql = OPEN + " AND title LIKE ? AND (location LIKE ? OR location LIKE ?)"
				+ " ORDER BY created_at DESC, job_id DESC";
		if (reset) {
			main.getRegionCombo().setSelectedIndex(0);
			main.getSearchField().setText("");
		}
		String q = main.getSearchField().getText().trim();
		if (q.codePointCount(0, q.length()) > 100) main.getResultLabel().setText("최대 100자입니다.");
		else try (PreparedStatement stmt = Db_driver.con.prepareStatement(sql)) {
			String area = main.getRegionCombo().getSelectedItem().toString().replace("전체", "");
			model.setRowCount(0);
			String full = area.replace("경남","경상남").replace("경북","경상북").replace("전남","전라남")
					.replace("전북","전라북").replace("충남","충청남").replace("충북","충청북");
			stmt.setString(1, "%" + q + "%");
			stmt.setString(2, "%" + area + "%");
			stmt.setString(3, "%" + full + "%");
			ResultSet r = stmt.executeQuery();
			while (r.next()) model.addRow(new Object[] {
					r.getString("title"), r.getString("location"), r.getInt("job_id"), detail(r)});
			if (model.getRowCount() == 0) main.getResultLabel().setText("검색 결과가 없습니다.");
			else main.getResultLabel().setText("공고 " + model.getRowCount() + "건을 조회했습니다.");
		} catch (Exception ex) {
			model.setRowCount(0);
			main.getResultLabel().setText("공고 조회에 실패했습니다.");
		}
	}
	public void valueChanged(ListSelectionEvent e) {
		int row = main.getJobTable().getSelectedRow();
		main.getDetail().setText(EmployerJobsFunctions.value(model, row, 3));
		main.getDetail().setCaretPosition(0);
	}
	protected static String detail(ResultSet rs) throws SQLException {
		return rs.getString("title") + "\n" + rs.getString("company_name") + " / " + rs.getString("location")
			+ "\n시급: " + rs.getInt("hourly_wage") + "원\n근무 시간: " + rs.getString("work_schedule")
			+ "\n모집 인원: " + rs.getInt("recruitment_count") + "명\n업무 설명: " + rs.getString("description");
	}
	protected static boolean change(int job, int from, int to, String filter) throws SQLException {
		String sql = "UPDATE job_posting SET status=" + to + " WHERE job_id=? AND status=" + from;
		return save(sql + filter, new String[] {String.valueOf(job)}) == 1;
	}
	protected static int save(String sql, String[] values) throws SQLException {
		try (PreparedStatement pstmt = Db_driver.con.prepareStatement(sql)) {
			for (int i = 0; i < values.length; i++) pstmt.setString(i + 1, values[i]);
			return pstmt.executeUpdate();
		}
	}
	protected static boolean ask(JFrame ui, String msg) { return JOptionPane.showConfirmDialog(ui, msg, "확인", 0) == 0; }
	protected static boolean valid(String s, int n) { return !s.isBlank() && s.codePointCount(0, s.length()) <= n; }
	protected static void open(JFrame prev, JFrame next, JButton cancel) {
		next.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		next.addWindowListener(new WindowAdapter() {
			public void windowClosing(WindowEvent e) { cancel.doClick(); }
		});
		if (prev != null) prev.setVisible(false);
		next.setVisible(true);
	}
}
