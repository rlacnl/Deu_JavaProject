package Function;
import java.awt.event.*;
import java.sql.*;
import DB.Db_driver;
import javax.swing.JTextField;
import Frame.JobEditor;

public class JobEditorFunctions extends MouseAdapter implements ActionListener {
	private JobEditor ui = new JobEditor();
	private EmployerJobsFunctions jobs;
	private String where = "";
	private String cols = "company_name,title,location,work_schedule,hourly_wage,recruitment_count,description";
	private JTextField[] fields = {ui.company_txf, ui.jobTitle_txf, ui.location_txf,
			ui.schedule_txf, ui.wage_txf, ui.count_txf};

	protected JobEditorFunctions(EmployerJobsFunctions jobs, int jobId) throws SQLException {
		this.jobs = jobs;
		if (jobId != 0) {
			where = " WHERE job_id=" + jobId + " AND employer_id=" + jobs.memberId
					+ " AND status<>2 AND NOT EXISTS (SELECT 1 FROM application WHERE job_id=" + jobId + ")";
			try (Statement stmt = Db_driver.con.createStatement()) {
				ResultSet rs = stmt.executeQuery("SELECT " + cols + " FROM job_posting" + where);
				if (!rs.next()) {
					jobs.showJobs("수정할 수 없는 공고입니다.");
					ui.dispose();
					return;
				}
				for (int i = 0; i < fields.length; i++) fields[i].setText(rs.getString(i + 1));
				ui.description_txa.setText(rs.getString("description"));
			}
		}
		ui.result_lbl.setText("");
		ui.save_btn.addActionListener(this);
		ui.cancel_btn.addActionListener(this);
		ui.close_lbl.addMouseListener(this);
		MainFunctions.open(jobs.ui, ui, ui.cancel_btn);
	}

	public void mouseClicked(MouseEvent e) { ui.cancel_btn.doClick(); }

	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == ui.cancel_btn) {
			if (!MainFunctions.ask(ui, "저장하지 않고 나가시겠습니까?")) return;
			ui.dispose();
			jobs.showJobs("");
			return;
		}
		String[] data = new String[fields.length + 1];
		data[fields.length] = ui.description_txa.getText().trim();
		String[] name = {"업체명", "공고 제목", "근무 지역", "근무 요일과 시간",
				"시급", "모집 인원", "업무 설명"};
		int[] max = {50, 100, 100, 100, 1000000, 999, 2000};
		for (int i = 0; i < data.length; i++) {
			if (i < fields.length) data[i] = fields[i].getText().trim();
			if (i == 4 || i == 5) {
				if (data[i].matches("0*[1-9][0-9]{0,6}") && Integer.parseInt(data[i]) <= max[i]) continue;
				ui.result_lbl.setText(name[i] + " 항목은 1~" + max[i] + " 사이의 정수로 입력해 주세요.");
			} else {
				if (MainFunctions.valid(data[i], max[i])) continue;
				ui.result_lbl.setText(name[i] + " 항목은 1~" + max[i] + "자로 입력해 주세요.");
			}
			return;
		}
		if (!MainFunctions.ask(ui, "공고를 저장하시겠습니까?")) return;
		String sql;
		if (where.isEmpty())
			sql = "INSERT INTO job_posting(" + cols + ",employer_id) "
					+ "VALUES(?,?,?,?,?,?,?," + jobs.memberId + ")";
		else sql = "UPDATE job_posting SET company_name=?, title=?, location=?, "
				+ "work_schedule=?, hourly_wage=?, recruitment_count=?, description=?" + where;
		try {
			ui.result_lbl.setText("고용주만 저장할 수 있습니다.");
			if (!LoginFunctions.allowed(jobs.memberId, 1)) return;
			if (MainFunctions.save(sql, data) == 1) jobs.showJobs("공고를 저장했습니다.");
			else jobs.showJobs("수정할 수 없는 공고입니다. 목록을 확인해 주세요.");
			ui.dispose();
		} catch (Exception ex) { ui.result_lbl.setText("저장 실패. 내 공고 관리에서 확인해 주세요."); }
	}
}
