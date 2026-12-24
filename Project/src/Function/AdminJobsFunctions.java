package Function;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import DB.*;
import Frame.*;
public class AdminJobsFunctions extends MouseAdapter implements ActionListener, javax.swing.event.ListSelectionListener {
	private AdminJobs ui = new AdminJobs();
	private javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) ui.job_tb.getModel();
	private int memberId;
	private String title;
	private String[] status = {"모집 중", "마감", "숨김"};
	AdminJobsFunctions(int memberId) { // 버튼을 연결하고 공고를 불러옴
		this.memberId = memberId;
		ui.jobs_btn.addActionListener(this);
		ui.members_btn.addActionListener(this);
		ui.search_btn.addActionListener(this);
		ui.hide_btn.addActionListener(this);
		ui.confirm_btn.addActionListener(this);
		ui.cancel_btn.addActionListener(this);
		ui.logout_lbl.addMouseListener(this);
		ui.job_tb.getSelectionModel().addListSelectionListener(this);
		showJobs();
	}
	PreparedStatement prepare(String sql) throws SQLException { // 08, 09 화면에서 관리자 권한을 확인함
		if (!Db_util.user.isEmpty() && Db_util.user.get(0).equals(String.valueOf(memberId))) {
			if (Db_driver.con == null || Db_driver.con.isClosed()) new Db_driver();
			if (Db_driver.con == null) throw new SQLException();
			try (Statement stmt = Db_driver.con.createStatement()) {
				String check = "SELECT 1 FROM member WHERE role=2 AND member_id=" + memberId;
				if (stmt.executeQuery(check).next()) return Db_driver.con.prepareStatement(sql);
			}
		}
		model.setRowCount(0);
		ui.result_lbl.setText("관리자만 이용할 수 있습니다.");
		return null;
	}
	public void actionPerformed(ActionEvent e) { // 공고 관리 버튼을 처리함
		if (e.getSource() == ui.members_btn) {
			model.setRowCount(0);
			new MembersFunctions(this);
			ui.setVisible(false);
		} else if (e.getSource() == ui.cancel_btn) ui.job_tb.clearSelection();
		else if (e.getSource() == ui.search_btn || e.getSource() == ui.jobs_btn) showJobs();
		else if (e.getSource() == ui.hide_btn || e.getSource() == ui.confirm_btn) {
			int row = ui.job_tb.getSelectedRow();
			if (row < 0 || !ui.hide_btn.isEnabled()) return;
			String text = model.getValueAt(row, 0) + "\n공고를 숨기시겠습니까? 숨김은 해제할 수 없습니다.";
			if (JOptionPane.showConfirmDialog(ui, text, "공고 숨김", JOptionPane.YES_NO_OPTION) == 0) load(row);
		}
	}
	void showJobs() { // 공고 관리 화면을 열고 제목으로 검색함
		ui.setVisible(true);
		title = ui.search_txf.getText().trim();
		model.setRowCount(0);
		if (title.codePointCount(0, title.length()) > 100) ui.result_lbl.setText("공고 제목은 100자까지 입력해 주세요.");
		else load(-1);
	}
	private void load(int row) { // -1은 조회, 선택한 행은 숨김 처리 후 다시 조회함
		showRow(-1);
		String message = "공고를 선택해 주세요.";
		String sql = "SELECT j.*, m.name FROM job_posting j JOIN member m ON j.employer_id=m.member_id "
				+ "WHERE LOCATE(?, j.title)>0 ORDER BY j.created_at DESC, j.job_id DESC";
		try (PreparedStatement pstmt = prepare(sql)) {
			if (pstmt == null) return;
			if (row >= 0) {
				int id = (int) model.getValueAt(row, 3), state = 0;
				if (status[1].equals(model.getValueAt(row, 2))) state = 1;
				String update = "UPDATE job_posting SET status=2 WHERE job_id=" + id + " AND status=" + state;
				try (Statement stmt = Db_driver.con.createStatement()) {
					if (stmt.executeUpdate(update) == 1) message = "공고를 숨김 처리했습니다.";
					else message = "공고가 없거나 상태가 변경되었습니다.";
				}
				model.setRowCount(0);
			}
			pstmt.setString(1, title);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				String state = status[rs.getInt("status")];
				String detail = "공고 제목: " + rs.getString("title") + "\n고용주: " + rs.getString("name")
						+ "\n업체명: " + rs.getString("company_name") + "\n근무 지역: " + rs.getString("location")
						+ "\n시급: " + rs.getInt("hourly_wage") + "원\n근무 요일·시간: " + rs.getString("work_schedule")
						+ "\n모집 인원: " + rs.getInt("recruitment_count") + "명    모집 상태: " + state
						+ "\n업무 설명: " + rs.getString("description");
				model.addRow(new Object[] {rs.getString("title"), rs.getString("name"), state, rs.getInt("job_id"), detail});
			}
			if (row < 0 && model.getRowCount() == 0) message = "검색 결과가 없습니다.";
			ui.result_lbl.setText(message);
		} catch (Exception ex) {
			if (ui.job_tb.getSelectedRow() < 0) model.setRowCount(0);
			else showRow(row);
			if (row < 0) ui.result_lbl.setText("공고를 조회하지 못했습니다. 다시 검색해 주세요.");
			else ui.result_lbl.setText("숨김 처리 또는 조회에 실패했습니다. 다시 검색해 주세요.");
		}
	}
	public void valueChanged(javax.swing.event.ListSelectionEvent e) { // 선택한 공고를 가져옴
		showRow(ui.job_tb.getSelectedRow());
	}
	private void showRow(int row) { // 상세 내용과 버튼 상태를 바꿈
		boolean canHide = row >= 0 && !status[2].equals(model.getValueAt(row, 2));
		ui.hide_btn.setEnabled(canHide);
		ui.confirm_btn.setEnabled(canHide);
		ui.cancel_btn.setEnabled(row >= 0);
		if (row < 0) ui.detail_txa.setText("");
		else ui.detail_txa.setText((String) model.getValueAt(row, 4));
		ui.detail_txa.setCaretPosition(0);
		if (row < 0) ui.result_lbl.setText("공고를 선택해 주세요.");
		else if (!canHide) ui.result_lbl.setText("이미 숨김 처리된 공고입니다.");
		else ui.result_lbl.setText("‘공고 숨김 처리’ 또는 ‘확인’을 눌러 주세요.");
	}
	public void mouseClicked(MouseEvent e) { // 로그아웃함
		logout();
	}
	void logout() { // 로그인 정보와 목록을 지우고 메인으로 돌아감
		Db_util.user.clear();
		model.setRowCount(0);
		ui.search_txf.setText("");
		ui.dispose();
		new Main().setVisible(true);
	}
}
