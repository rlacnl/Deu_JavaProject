package Function;
import java.awt.event.*;
import java.sql.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import DB.*;
import Frame.AdminJobs;
import Frame.Main;

public class AdminJobsFunctions extends MouseAdapter implements ActionListener, ListSelectionListener {
	private AdminJobs ui = new AdminJobs();
	private DefaultTableModel model = (DefaultTableModel) ui.job_tb.getModel();
	int memberId;

	protected AdminJobsFunctions(int memberId) {
		this.memberId = memberId;
		ui.job_tb.getSelectionModel().addListSelectionListener(this);
		ui.jobs_btn.addActionListener(this);
		ui.members_btn.addActionListener(this);
		ui.search_btn.addActionListener(this);
		ui.hide_btn.addActionListener(this);
		ui.confirm_btn.addActionListener(this);
		ui.cancel_btn.addActionListener(this);
		ui.logout_lbl.addMouseListener(this);
		showJobs(-1);
	}

	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == ui.members_btn) {
			model.setRowCount(0);
			ui.setVisible(false);
			new MembersFunctions(this);
		} else if (e.getSource() == ui.cancel_btn) ui.job_tb.clearSelection();
		else if (e.getSource() == ui.search_btn || e.getSource() == ui.jobs_btn) showJobs(-1);
		else if (e.getSource() == ui.hide_btn) {
			ui.hide_btn.setEnabled(false);
			ui.confirm_btn.setEnabled(true);
			ui.result_lbl.setText("선택한 공고를 숨길까요? 확인을 누르면 되돌릴 수 없습니다.");
		} else if (e.getSource() == ui.confirm_btn && ui.confirm_btn.isEnabled()) {
			ui.confirm_btn.setEnabled(false);
			showJobs(ui.job_tb.getSelectedRow());
		}
	}

	protected void showJobs(int row) {
		ui.setVisible(true);
		String word = ui.search_txf.getText().trim();
		String message = "";
		String sql = "SELECT j.*, m.name FROM job_posting j JOIN member m ON j.employer_id=m.member_id "
				+ "WHERE title LIKE ? ORDER BY created_at DESC, job_id DESC";
		try (PreparedStatement pstmt = Db_driver.con.prepareStatement(sql)) {
			boolean admin = LoginFunctions.allowed(memberId, 2);
			if (admin && row >= 0) {
				int id = (int) model.getValueAt(row, 3), before = 0;
				if ("마감".equals(model.getValueAt(row, 2))) before = 1;
				if (MainFunctions.change(id, before, 2, "")) message = "공고를 숨김 처리했습니다.";
				else message = "공고가 없거나 상태가 변경되었습니다.";
			}
			model.setRowCount(0);
			valueChanged(null);
			if (!admin) ui.result_lbl.setText("관리자만 이용할 수 있습니다.");
			else if (word.codePointCount(0, word.length()) > 100) ui.result_lbl.setText("제목은 100자까지입니다.");
			else {
				pstmt.setString(1, "%" + word + "%");
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {
					String state = EmployerJobsFunctions.status[rs.getInt("status")];
					String name = rs.getString("name");
					String text = "고용주: " + name + "    모집 상태: " + state + "\n";
					model.addRow(new Object[] {rs.getString("title"), name, state,
							rs.getInt("job_id"), text + MainFunctions.detail(rs)});
				}
				if (!message.isEmpty()) ui.result_lbl.setText(message);
				else if (model.getRowCount() == 0) ui.result_lbl.setText("검색 결과가 없습니다.");
			}
		} catch (Exception ex) {
			if (row < 0 || !message.isEmpty()) model.setRowCount(0);
			valueChanged(null);
			ui.result_lbl.setText("처리에 실패해 공고를 조회하지 못했습니다. 다시 검색해 주세요.");
		}
	}

	public void valueChanged(ListSelectionEvent e) {
		int row = ui.job_tb.getSelectedRow();
		boolean hide = row >= 0 && !"숨김".equals(model.getValueAt(row, 2));
		ui.hide_btn.setEnabled(hide);
		ui.confirm_btn.setEnabled(false);
		ui.cancel_btn.setEnabled(row >= 0);
		ui.detail_txa.setText(EmployerJobsFunctions.value(model, row, 4));
		ui.detail_txa.setCaretPosition(0);
		if (row < 0) ui.result_lbl.setText("공고를 선택해 주세요.");
		else if (!hide) ui.result_lbl.setText("이미 숨김 처리된 공고입니다.");
		else ui.result_lbl.setText("공고 숨김 처리 버튼을 눌러 주세요.");
	}

	public void mouseClicked(MouseEvent e) {
		ui.search_txf.setText("");
		Db_util.user.clear();
		model.setRowCount(0);
		ui.dispose();
		new Main().setVisible(true);
	}
}
