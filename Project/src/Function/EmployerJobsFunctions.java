package Function;
import java.awt.event.*;
import java.sql.*;
import javax.swing.event.*;
import javax.swing.JButton;
import javax.swing.table.DefaultTableModel;
import DB.*;
import Frame.*;
public class EmployerJobsFunctions extends MouseAdapter implements ActionListener, ListSelectionListener {
	EmployerJobs ui = new EmployerJobs();
	DefaultTableModel model = (DefaultTableModel) ui.job_tb.getModel();
	static String[] status = {"모집 중", "마감", "숨김"};
	int memberId;
	private String count = MainFunctions.COUNT + "a.job_id=j.job_id AND a.status=0 AND h.status=";
	private String hired = "(" + count + "1)", pending = "(" + count + "0 AND h.start_date>=CURRENT_DATE)";
	protected EmployerJobsFunctions(int memberId) {
		this.memberId = memberId;
		JButton[] buttons = {ui.jobs_btn, ui.refresh_btn, ui.register_btn, ui.edit_btn, ui.status_btn,
				ui.confirm_btn, ui.cancel_btn, ui.applicants_btn, ui.manage_btn};
		for (int i = 0; i < buttons.length; i++) buttons[i].addActionListener(this);
		ui.logout_lbl.addMouseListener(this);
		ui.job_tb.getSelectionModel().addListSelectionListener(this);
		showJobs("");
	}
	protected void showJobs(String msg) {
		ui.setVisible(true);
		model.setRowCount(0);
		valueChanged(null);
		ui.user_lbl.setText("");
		String mine = " FROM job_posting j WHERE j.employer_id=" + memberId;
		try (Statement stmt = Db_driver.con.createStatement()) {
			boolean owner = LoginFunctions.allowed(memberId, 1);
			JButton[] menu = {ui.register_btn, ui.applicants_btn, ui.manage_btn};
			for (int i = 0; i < menu.length; i++) menu[i].setEnabled(owner);
			if (owner) ui.user_lbl.setText(Db_util.user.get(3));
			else ui.result_lbl.setText("고용주만 이용할 수 있습니다.");
			if (!owner) return;
			String expired = "SELECT h.application_id FROM hiring h JOIN application a ON h.application_id=a.application_id WHERE a.status=0 AND h.status=0 AND h.start_date<CURRENT_DATE AND a.job_id IN (SELECT j.job_id" + mine + ")";
			ResultSet rs = stmt.executeQuery(expired);
			while (rs.next()) respond("hiring", rs.getInt(1), 3, 0);
			String sql = "SELECT j.*, " + hired + " hired, " + pending + " pending, "
					+ "(SELECT COUNT(*) FROM application WHERE job_id=j.job_id) applied" + mine;
			rs = stmt.executeQuery(sql + " ORDER BY created_at DESC, job_id DESC");
			while (rs.next()) model.addRow(new Object[] {rs.getString("title"), status[rs.getInt("status")],
					rs.getInt("job_id"), MainFunctions.detail(rs), rs.getInt("recruitment_count"),
					rs.getInt("hired"), rs.getInt("pending"), rs.getInt("applied")});
			if (!msg.isEmpty()) ui.result_lbl.setText(msg);
			else if (model.getRowCount() == 0) ui.result_lbl.setText("등록한 공고가 없습니다.");
		} catch (Exception ex) {
			model.setRowCount(0);
			ui.result_lbl.setText("공고를 조회하지 못했습니다. 새로고침해 주세요.");
		}
	}
	protected ResultSet check(Statement stmt, int job, int id, boolean offer) throws SQLException {
		if (!LoginFunctions.allowed(memberId, 1)) return null;
		String mine = " WHERE j.job_id=" + job + " AND j.employer_id=" + memberId;
		if (id == 0 && !stmt.executeQuery("SELECT 1 FROM job_posting j" + mine).next()) return null;
		String sql = "SELECT m.name, m.phone, a.introduction, " + ApplicantsFunctions.stages;
		if (offer) sql += ", j.recruitment_count - " + hired + " - " + pending + " AS seats ";
		sql += ApplicantsFunctions.history + "JOIN job_posting j ON j.job_id=a.job_id JOIN member m ON a.applicant_id=m.member_id" + mine;
		if (id > 0) sql += " AND a.application_id=" + id;
		return stmt.executeQuery(sql + " ORDER BY a.applied_at DESC");
	}
	protected static int respond(String table, int id, int answer, int member) throws SQLException {
		String where = " WHERE application_id=" + id, undo = "", time = ", responded_at=NOW()";
		if (answer == 3) time = "";
		try (Statement stmt = Db_driver.con.createStatement()) {
			if (answer != 0) {
				String sql = "UPDATE " + table + " SET status=" + answer + time + where;
				if (stmt.executeUpdate(sql + " AND status=0") == 0) throw new SQLException();
				undo = "UPDATE " + table + " SET status=0, responded_at=NULL" + where + " AND status=" + answer;
			}
			if (member > 0) where += " AND applicant_id=" + member;
			if (table.equals("interview") && answer != 1) update(stmt, where, 2, undo);
			else update(stmt, where, 0, undo);
			return answer;
		}
	}
	protected static void update(Statement stmt, String where, int state, String undo) throws SQLException {
		try {
			String sql = "UPDATE application SET status=" + state + ", updated_at=NOW()" + where;
			if (stmt.executeUpdate(sql + " AND status=0") == 0) throw new SQLException();
		} catch (SQLException ex) {
			if (!undo.isEmpty()) stmt.executeUpdate(undo);
			throw ex;
		}
	}
	protected static String value(DefaultTableModel model, int row, int col) {
		if (row < 0) return "";
		return model.getValueAt(row, col).toString();
	}
	public void valueChanged(ListSelectionEvent e) {
		int row = ui.job_tb.getSelectedRow();
		String state = value(model, row, 1);
		ui.detail_txa.setText(value(model, row, 3));
		ui.detail_txa.setCaretPosition(0);
		ui.status_lbl.setText("모집 상태: " + state);
		ui.count_lbl.setText("모집 인원: " + value(model, row, 4) + " / 채용 확정: " + value(model, row, 5));
		ui.pending_lbl.setText("입사 응답 대기 인원: " + value(model, row, 6));
		boolean visible = row >= 0 && !state.equals("숨김");
		boolean full = visible && (int) model.getValueAt(row, 5) >= (int) model.getValueAt(row, 4);
		ui.edit_btn.setEnabled(visible && (int) model.getValueAt(row, 7) == 0);
		ui.status_btn.setEnabled(visible && (!full || state.equals("모집 중")));
		ui.confirm_btn.setEnabled(ui.status_btn.isEnabled());
		ui.cancel_btn.setEnabled(row >= 0);
		if (row < 0) ui.result_lbl.setText("공고를 선택해 주세요.");
		else if (!visible) ui.result_lbl.setText("숨김 공고는 변경할 수 없습니다.");
		else if (!ui.status_btn.isEnabled()) ui.result_lbl.setText("정원이 차서 재개할 수 없습니다.");
		else if (!ui.edit_btn.isEnabled()) ui.result_lbl.setText("지원 기록이 있어 수정할 수 없습니다.");
		else ui.result_lbl.setText("");
	}
	public void actionPerformed(ActionEvent e) {
		int row = ui.job_tb.getSelectedRow();
		JButton btn = (JButton) e.getSource();
		if (btn == ui.cancel_btn) ui.job_tb.clearSelection();
		else if (btn == ui.jobs_btn || btn == ui.refresh_btn) showJobs("");
		else try {
			if (!LoginFunctions.allowed(memberId, 1)) showJobs("");
			else if (btn == ui.register_btn) new JobEditorFunctions(this, 0);
			else if (btn == ui.edit_btn) new JobEditorFunctions(this, (int) model.getValueAt(row, 2));
			else if (btn == ui.applicants_btn || btn == ui.manage_btn) new ApplicantsFunctions(this, row);
			else if (row >= 0) {
				int id = (int) model.getValueAt(row, 2), before = 0;
				if (status[1].equals(model.getValueAt(row, 1))) before = 1;
				if (!MainFunctions.ask(ui, "공고를 " + status[1 - before] + " 상태로 바꿀까요?")) return;
				String owner = " AND employer_id=" + memberId;
				if (before == 1) owner += " AND recruitment_count > (" + MainFunctions.HIRED + id + ")";
				if (MainFunctions.change(id, before, 1 - before, owner)) showJobs("모집 상태를 바꿨습니다.");
				else showJobs("공고나 채용 인원이 변경되었습니다. 목록을 확인해 주세요.");
			}
		} catch (Exception ex) { ui.result_lbl.setText("처리에 실패했습니다. 새로고침해 주세요."); }
	}
	public void mouseClicked(MouseEvent e) {
		Db_util.user.clear();
		model.setRowCount(0);
		ui.user_lbl.setText("");
		ui.dispose();
		new Main().setVisible(true);
	}
}
