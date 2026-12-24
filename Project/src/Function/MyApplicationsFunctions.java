package Function;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
public class MyApplicationsFunctions extends MouseAdapter implements ActionListener, javax.swing.event.ListSelectionListener {
	private Frame.MyApplications ui;
	private MainFunctions main;
	private int memberId;
	private javax.swing.table.DefaultTableModel model;
	private String state, selectedState;
	private String[] application = {"검토 중", "불합격", "지원 취소"}, interview = {"면접 제안", "면접 예정", "지원 취소", "면접 완료"};
	private String[] hiring = {"입사 응답 대기", "채용 확정", "입사 거절", "제안 만료"};
	MyApplicationsFunctions(Frame.MyApplications ui, MainFunctions main, int memberId) { // 내 지원 내역을 불러옴
		this.ui = ui;
		this.main = main;
		this.memberId = memberId;
		model = (javax.swing.table.DefaultTableModel) ui.application_tb.getModel();
		JButton[] buttons = {ui.refresh_btn, ui.posting_btn, ui.application_btn, ui.withdraw_btn,
			ui.interviewAccept_btn, ui.interviewReject_btn, ui.hiringAccept_btn, ui.hiringReject_btn};
		for (int i = 0; i < buttons.length; i++) buttons[i].addActionListener(this);
		ui.logout_lbl.addMouseListener(this);
		ui.application_tb.getSelectionModel().addListSelectionListener(this);
		load(null);
	}
	public void mouseClicked(MouseEvent e) { // 로그아웃함
		main.setLoginMember(0);
		ui.dispose();
	}
	public void actionPerformed(ActionEvent e) { // 공고 조회를 누르면 메인으로 돌아감
		if (e.getSource() == ui.posting_btn) ui.dispose();
		else load((JButton) e.getSource());
	}
	public void valueChanged(javax.swing.event.ListSelectionEvent e) { showRow(ui.application_tb.getSelectedRow()); } // 선택한 행을 가져옴
	private void showRow(int row) { // 진행 상태에 맞는 버튼만 켬
		selectedState = "";
		if (row >= 0) {
			selectedState = (String) model.getValueAt(row, 1);
			ui.detail_txa.setText(model.getValueAt(row, 0) + "    진행 상태: " + selectedState + model.getValueAt(row, 3));
		} else ui.detail_txa.setText("");
		ui.result_lbl.setText("");
		ui.withdraw_btn.setEnabled(selectedState.equals("검토 중") || selectedState.startsWith("면접"));
		ui.interviewAccept_btn.setEnabled(selectedState.equals("면접 제안"));
		ui.interviewReject_btn.setEnabled(selectedState.startsWith("면접 제안"));
		ui.hiringAccept_btn.setEnabled(selectedState.equals(hiring[0]));
		ui.hiringReject_btn.setEnabled(selectedState.equals(hiring[0]));
	}
	private void load(JButton button) { // 목록을 다시 읽고 선택한 지원의 상태가 같을 때만 처리함
		int row = ui.application_tb.getSelectedRow(), selected = 0, answer = 2; // 수락 1, 거절 2, 만료 3
		String before = selectedState, message = "공고를 선택해 주세요.";
		if (row >= 0 && button != null && button != ui.application_btn && button != ui.refresh_btn) {
			if (JOptionPane.showConfirmDialog(ui, button.getText() + "하시겠습니까?", "확인", JOptionPane.YES_NO_OPTION) != 0) return;
			selected = (int) model.getValueAt(row, 2);
			message = "지원 상태가 변경되었습니다.";
			if (button == ui.interviewAccept_btn || button == ui.hiringAccept_btn) answer = 1;
		}
		model.setRowCount(0);
		showRow(-1);
		try (Statement stmt = main.getConnection().createStatement(); Statement sub = main.getConnection().createStatement()) {
			ui.result_lbl.setText("구직자만 이용할 수 있습니다.");
			if (!stmt.executeQuery("SELECT 1 FROM member WHERE role=0 AND member_id=" + memberId).next()) return;
			String sql = "SELECT j.*, a.application_id, a.status AS progress FROM application a JOIN job_posting j ON a.job_id=j.job_id";
			ResultSet rs = stmt.executeQuery(sql + " WHERE a.applicant_id=" + memberId + " ORDER BY a.applied_at DESC, a.application_id DESC");
			while (rs.next()) {
				int id = rs.getInt("application_id"), status = rs.getInt("progress");
				String where = " WHERE application_id=" + id, schedule = "", table = "interview";
				state = application[0];
				ResultSet meet = sub.executeQuery("SELECT *, interview_at<=NOW() AS past FROM interview" + where);
				if (meet.next()) {
					state = interview[meet.getInt("status")];
					schedule = "\n면접 일시: " + meet.getString("interview_at") + "    장소: " + meet.getString("interview_place");
					if (state.equals(interview[0]) && meet.getBoolean("past")) state += " (시간 지남)";
				}
				ResultSet offer = sub.executeQuery("SELECT *, start_date<CURRENT_DATE AS expired FROM hiring" + where);
				if (offer.next()) {
					table = "hiring";
					state = hiring[offer.getInt("status")];
					schedule += "\n출근 예정일: " + offer.getDate("start_date");
					if (status == 0 && offer.getInt("status") == 0 && offer.getBoolean("expired")) save(sub, rs, table, 3, false);
				}
				if (status != 0) state = application[status];
				else if (selected == id && before.equals(state)) message = save(sub, rs, table, answer, button == ui.withdraw_btn);
				String text = rs.getString("company_name") + "    " + rs.getString("location") + "    시급: " + rs.getInt("hourly_wage") + "원";
				text += "\n" + rs.getString("work_schedule") + "    모집 인원: " + rs.getInt("recruitment_count") + "명\n" + rs.getString("description");
				model.addRow(new Object[] {rs.getString("title"), state, id, schedule + "\n" + text});
			}
			if (button == ui.hiringAccept_btn) main.searchJobs(false);
			if (model.getRowCount() == 0) message = "지원 내역이 없습니다.";
			ui.result_lbl.setText(message);
		} catch (Exception ex) { ui.result_lbl.setText("지원 내역을 조회하지 못했습니다. 새로고침해 주세요."); }
	}
	private String save(Statement stmt, ResultSet job, String table, int answer, boolean withdraw) throws SQLException { // 응답과 처리 일시를 저장함
		String where = " WHERE application_id=" + job.getInt("application_id"), change = "updated_at=NOW()", time = ", responded_at=NOW()";
		String undoReply = "", reopenJob = "";
		try {
			if (table.equals("hiring") && answer == 1) {
				int left = job.getInt("recruitment_count");
				String posting = " WHERE job_id=" + job.getInt("job_id"), update = "UPDATE job_posting SET status=";
				ResultSet hired = stmt.executeQuery("SELECT 1 FROM application a JOIN hiring h ON a.application_id=h.application_id" + posting + " AND h.status=1");
				while (hired.next()) left--;
				if (left <= 0) return "모집 인원이 찼습니다.";
				if (left == 1 && stmt.executeUpdate(update + 1 + posting + " AND status=0") == 1)
					reopenJob = update + 0 + posting + " AND status=1";
			}
			if (answer == 3) time = "";
			if (!withdraw) { // 지원 취소는 기존 면접 기록을 유지함
				if (stmt.executeUpdate("UPDATE " + table + " SET status=" + answer + time + where + " AND status=0") == 0) throw new SQLException();
				undoReply = "UPDATE " + table + " SET status=0, responded_at=NULL" + where + " AND status=" + answer;
			}
			if (table.equals("interview") && answer != 1) change += ", status=2";
			if (stmt.executeUpdate("UPDATE application SET " + change + where + " AND status=0 AND applicant_id=" + memberId) == 0) throw new SQLException();
			if (table.equals("hiring")) state = hiring[answer];
			else state = interview[answer];
			return "처리가 완료되었습니다.";
		} catch (SQLException ex) {
			if (!undoReply.isEmpty()) stmt.executeUpdate(undoReply);
			if (!reopenJob.isEmpty()) stmt.executeUpdate(reopenJob);
			if (answer == 3) throw ex;
			return "저장에 실패했습니다. 새로고침해 주세요.";
		}
	}
}
