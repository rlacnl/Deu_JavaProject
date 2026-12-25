package Function;
import java.awt.event.*;
import java.sql.*;
import DB.Db_driver;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import Frame.MyApplications;

public class MyApplicationsFunctions extends MouseAdapter implements ActionListener, ListSelectionListener {
	private MyApplications ui;
	private MainFunctions home;
	private DefaultTableModel model;

	protected MyApplicationsFunctions(MyApplications ui, MainFunctions home) {
		this.ui = ui;
		this.home = home;
		model = (DefaultTableModel) ui.application_tb.getModel();
		JButton[] buttons = {ui.posting_btn, ui.application_btn, ui.refresh_btn, ui.withdraw_btn,
				ui.interviewAccept_btn, ui.interviewReject_btn,
				ui.hiringAccept_btn, ui.hiringReject_btn};
		for (int i = 0; i < buttons.length; i++) buttons[i].addActionListener(this);
		ui.logout_lbl.addMouseListener(this);
		ui.application_tb.getSelectionModel().addListSelectionListener(this);
		load(null);
	}

	public void mouseClicked(MouseEvent e) {
		model.setRowCount(0);
		ui.user_lbl.setText("");
		home.setLoginMember(0);
		ui.posting_btn.doClick();
	}

	public void valueChanged(ListSelectionEvent e) {
		int row = ui.application_tb.getSelectedRow();
		String state = EmployerJobsFunctions.value(model, row, 1);
		ui.detail_txa.setText(EmployerJobsFunctions.value(model, row, 3));
		ui.detail_txa.setCaretPosition(0);
		ui.result_lbl.setText("");
		ui.withdraw_btn.setEnabled(state.equals("검토 중") || state.startsWith("면접"));
		ui.interviewAccept_btn.setEnabled(state.equals("면접 제안"));
		ui.interviewReject_btn.setEnabled(state.startsWith("면접 제안"));
		ui.hiringAccept_btn.setEnabled(state.equals(ApplicantsFunctions.hiring[0]));
		ui.hiringReject_btn.setEnabled(ui.hiringAccept_btn.isEnabled());
	}

	public void actionPerformed(ActionEvent e) {
		JButton btn = (JButton) e.getSource();
		if (btn == ui.posting_btn) {
			ui.dispose();
			if (home.memberId > 0 && !LoginFunctions.sameUser(home.memberId)) home.setLoginMember(0);
			home.main.setVisible(true);
		} else if (btn == ui.refresh_btn || btn == ui.application_btn) load(null);
		else if (MainFunctions.ask(ui, btn.getText() + "하시겠습니까?")) load(btn);
	}

	private void load(JButton btn) {
		int row = ui.application_tb.getSelectedRow();
		String before = EmployerJobsFunctions.value(model, row, 1);
		int id = 0;
		String msg = "공고를 선택해 주세요.";
		if (btn != null && row >= 0) {
			id = (int) model.getValueAt(row, 2);
			msg = "지원 상태가 변경되었습니다.";
		}
		model.setRowCount(0);
		valueChanged(null);
		ui.user_lbl.setText("");
		try (Statement stmt = Db_driver.con.createStatement()) {
			ui.result_lbl.setText("구직자 로그인 정보를 확인해 주세요.");
			if (!LoginFunctions.allowed(home.memberId, 0)) return;
			ui.user_lbl.setText(home.main.getJoinLabel().getText());
			String sql = "SELECT j.*, ";
			if (btn == ui.hiringAccept_btn) sql += "(" + MainFunctions.HIRED + "j.job_id) AS hired, ";
			sql += ApplicantsFunctions.stages + ApplicantsFunctions.history
					+ "JOIN job_posting j ON a.job_id=j.job_id WHERE a.applicant_id=" + home.memberId
					+ " ORDER BY a.applied_at DESC, a.application_id DESC";
			ResultSet rs = stmt.executeQuery(sql);
			while (rs.next()) {
				int key = rs.getInt("application_id");
				String[] info = ApplicantsFunctions.progress(rs, false);
				if (key == id && info[0].equals(before)) msg = reply(rs, info, btn);
				String text = "진행 상태: " + info[0] + info[1] + "\n" + MainFunctions.detail(rs);
				model.addRow(new Object[] {rs.getString("title"), info[0], key, text});
			}
			if (btn == ui.hiringAccept_btn) home.search(false);
			if (model.getRowCount() == 0) msg = "지원 내역이 없습니다.";
			ui.result_lbl.setText(msg);
		} catch (Exception ex) {
			model.setRowCount(0);
			ui.result_lbl.setText("지원 내역을 조회하지 못했습니다. 새로고침해 주세요.");
		}
	}

	private String reply(ResultSet rs, String[] info, JButton btn) throws SQLException {
		String table = "interview";
		if (info[0].equals(ApplicantsFunctions.hiring[0])) table = "hiring";
		int answer = 2;
		if (btn == ui.withdraw_btn) answer = 0;
		else if (btn == ui.hiringAccept_btn || btn == ui.interviewAccept_btn) answer = 1;
		int job = rs.getInt("job_id");
		boolean closed = false;
		try {
			if (btn == ui.hiringAccept_btn) {
				int left = rs.getInt("recruitment_count") - rs.getInt("hired");
				if (left <= 0) return "모집 인원이 찼습니다.";
				if (left == 1) closed = MainFunctions.change(job, 0, 1, "");
			}
			EmployerJobsFunctions.respond(table, rs.getInt("application_id"), answer, home.memberId);
			if (table.equals("hiring")) info[0] = ApplicantsFunctions.hiring[answer];
			else if (answer == 1) info[0] = "면접 예정";
			else info[0] = "지원 취소";
			return "처리가 완료되었습니다.";
		} catch (SQLException ex) {
			if (closed) MainFunctions.change(job, 1, 0, "");
			return "저장에 실패했습니다. 새로고침해 주세요.";
		}
	}
}
