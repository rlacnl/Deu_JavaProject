package Function;

import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import Frame.Applicants;

public class ApplicantsFunctions extends MouseAdapter implements ActionListener, ListSelectionListener {
	private Applicants ui = new Frame.Applicants();
	private DefaultTableModel model = (DefaultTableModel) ui.applicant_tb.getModel();
	private EmployerJobsFunctions jobs;
	private String[] input = new String[3];
	private JTextField[] fields = {ui.interviewAt_txf, ui.interviewPlace_txf, ui.startDate_txf};
	private static String[] interview = {"면접 제안", "면접 수락", "면접 거절", "면접 완료"};
	static String[] hiring = {"입사 응답 대기", "채용 확정", "입사 거절", "제안 만료"};
	static final String stages = "a.application_id, a.status progress, i.status meeting, h.status offer, interview_at,interview_place,start_date,interview_at<=NOW() past,start_date<CURRENT_DATE expired ";
	static final String history = " FROM application a LEFT JOIN interview i ON a.application_id=i.application_id LEFT JOIN hiring h ON a.application_id=h.application_id ";
	protected ApplicantsFunctions(EmployerJobsFunctions jobs, int row) {
		this.jobs = jobs;
		ui.user_lbl.setText(jobs.ui.user_lbl.getText());
		for (int i = 0; i < jobs.model.getRowCount(); i++)
			ui.job_cb.addItem(jobs.model.getValueAt(i, 2) + ". " + jobs.model.getValueAt(i, 0));
		ui.job_cb.setSelectedIndex(row + 1);
		JButton[] buttons = {ui.jobs_btn, ui.applicants_btn, ui.search_btn, ui.propose_btn,
				ui.complete_btn, ui.offer_btn, ui.reject_btn};
		for (int i = 0; i < buttons.length; i++) buttons[i].addActionListener(this);
		ui.job_cb.addActionListener(this);
		ui.logout_lbl.addMouseListener(this);
		ui.applicant_tb.getSelectionModel().addListSelectionListener(this);
		valueChanged(null);
		ui.search_btn.doClick();
		MainFunctions.open(jobs.ui, ui, ui.jobs_btn);
	}
	protected static String[] progress(ResultSet rs, boolean owner) throws SQLException {
		int status = rs.getInt("progress"), meet = rs.getInt("meeting"), offer = rs.getInt("offer");
		String state = "검토 중", date = "";
		if (rs.getString("meeting") != null) {
			state = interview[meet];
			if (!owner && meet == 1) state = "면접 예정";
			if (rs.getBoolean("past") && (owner && meet == 1 || !owner && meet == 0)) state += " (시간 지남)";
			date = "\n면접 일시: " + rs.getString("interview_at") + " 장소: " + rs.getString("interview_place");
		}
		if (rs.getString("offer") != null) {
			date += "\n출근 예정일: " + rs.getDate("start_date");
			if (status == 0 && offer == 0 && rs.getBoolean("expired"))
				offer = EmployerJobsFunctions.respond("hiring", rs.getInt("application_id"), 3, 0);
			state = hiring[offer];
		}
		String[] states = {state, "불합격", "지원 취소"};
		return new String[] {states[status], date};
	}
	public void valueChanged(ListSelectionEvent e) {
		int row = ui.applicant_tb.getSelectedRow();
		String state = EmployerJobsFunctions.value(model, row, 1);
		ui.detail_txa.setText(EmployerJobsFunctions.value(model, row, 3));
		ui.detail_txa.setCaretPosition(0);
		ui.result_lbl.setText("");
		ui.status_lbl.setText("지원 상태: " + state);
		boolean review = state.equals("검토 중");
		ui.propose_btn.setEnabled(review);
		ui.complete_btn.setEnabled(state.equals("면접 수락 (시간 지남)"));
		ui.offer_btn.setEnabled(review || state.equals("면접 완료"));
		ui.reject_btn.setEnabled(review || state.startsWith("면접") && !state.equals("면접 거절"));
		for (int i = 0; i < 2; i++) fields[i].setEnabled(review);
		ui.startDate_txf.setEnabled(ui.offer_btn.isEnabled());
	}
	public void actionPerformed(ActionEvent e) {
		boolean search = e.getSource() == ui.search_btn || e.getSource() == ui.applicants_btn;
		int index = ui.job_cb.getSelectedIndex() - 1;
		for (int i = 0; i < fields.length; i++) input[i] = fields[i].getText().trim();
		if (e.getSource() == ui.jobs_btn) {
			if (!(input[0] + input[1] + input[2]).isEmpty() && !MainFunctions.ask(ui, "입력을 지울까요?")) return;
			ui.dispose();
			jobs.showJobs("");
		} else if (e.getSource() == ui.job_cb) {
			model.setRowCount(0);
			ui.result_lbl.setText("공고를 선택하고 조회를 눌러 주세요.");
		} else if (index < 0) ui.result_lbl.setText("공고를 선택해 주세요.");
		else try (Statement stmt = DB.Db_driver.con.createStatement()) {
			int job = (int) jobs.model.getValueAt(index, 2);
			String msg = "지원자를 선택해 주세요.";
			if (!search) msg = save(stmt, (JButton) e.getSource(), job);
			if (msg == null) return;
			model.setRowCount(0);
			ResultSet rs = jobs.check(stmt, job, 0, false);
			ui.result_lbl.setText("조회할 수 없는 공고입니다.");
			if (rs == null) return;
			while (rs.next()) {
				String text = rs.getString(1) + "    " + rs.getString(2) + "\n" + rs.getString(3);
				model.addRow(new Object[] {rs.getString(1), progress(rs, true)[0], rs.getInt(4), text});
			}
			if (model.getRowCount() == 0) msg = "지원자가 없습니다.";
			ui.result_lbl.setText(msg);
		} catch (Exception ex) {
			if (search || ui.applicant_tb.getSelectedRow() < 0) model.setRowCount(0);
			ui.result_lbl.setText("처리에 실패했습니다. 다시 조회해 주세요.");
		}
	}
	private String save(Statement stmt, JButton btn, int job) throws SQLException {
		String msg = "", today = new Date(System.currentTimeMillis()).toString();
		try {
			if (btn == ui.propose_btn) {
				Timestamp date = Timestamp.valueOf(input[0] + ":00");
				if (!date.toString().equals(input[0] + ":00.0") || date.getTime() <= System.currentTimeMillis())
					msg = "면접 일시를 확인해 주세요.";
				else if (!MainFunctions.valid(input[1], 150)) msg = "면접 장소는 1~150자입니다.";
			} else if (btn == ui.offer_btn && (!Date.valueOf(input[2]).toString().equals(input[2])
					|| input[2].compareTo(today) < 0)) msg = "출근일은 오늘부터 가능합니다.";
		} catch (Exception ex) { msg = "면접 일시 또는 출근일 형식을 확인해 주세요."; }
		ui.result_lbl.setText(msg);
		if (!msg.isEmpty() || !MainFunctions.ask(ui, btn.getText() + " 처리할까요?")) return null;
		int row = ui.applicant_tb.getSelectedRow(), id = (int) model.getValueAt(row, 2), state = 0;
		String where = " WHERE application_id=" + id, undo = "", changed = "지원 상태가 변경되었습니다.";
		ResultSet rs = jobs.check(stmt, job, id, btn == ui.offer_btn);
		if (rs == null || !rs.next() || !progress(rs, true)[0].equals(model.getValueAt(row, 1))) return changed;
		if (btn == ui.reject_btn) {
			state = 1;
			where += " AND NOT EXISTS (SELECT 1 FROM hiring" + where + ")";
		} else if (btn == ui.complete_btn) {
			String sql = "UPDATE interview SET status=3, completed_at=NOW()" + where;
			if (stmt.executeUpdate(sql + " AND status=1") == 0) return changed;
			undo = "UPDATE interview SET status=1, completed_at=NULL" + where + " AND status=3";
		} else if (btn == ui.propose_btn) {
			String sql = "INSERT INTO interview(application_id,interview_at,interview_place) VALUES(?,?,?)";
			MainFunctions.save(sql, new String[] {"" + id, input[0] + ":00", input[1]});
			undo = "DELETE FROM interview" + where + " AND status=0";
		} else {
			if (rs.getInt("seats") <= 0) return "모집 인원이 찼습니다.";
			String sql = "INSERT INTO hiring(application_id,start_date) VALUES(?,?)";
			MainFunctions.save(sql, new String[] {"" + id, input[2]});
			undo = "DELETE FROM hiring" + where + " AND status=0";
		}
		EmployerJobsFunctions.update(stmt, where, state, undo);
		for (int i = 0; i < fields.length; i++) fields[i].setText("");
		return btn.getText() + " 처리했습니다.";
	}
	public void mouseClicked(MouseEvent e) {
		model.setRowCount(0);
		for (int i = 0; i < fields.length; i++) fields[i].setText("");
		ui.user_lbl.setText("");
		ui.dispose();
		jobs.mouseClicked(e);
	}
}
