package Function;
import java.awt.event.*;
import java.sql.*;
import DB.Db_driver;
import javax.swing.table.DefaultTableModel;
import Frame.Members;

public class MembersFunctions extends MouseAdapter implements ActionListener {
	private Members ui = new Members();
	private DefaultTableModel model = (DefaultTableModel) ui.member_tb.getModel();
	private AdminJobsFunctions admin;
	private String[] role = {"구직자", "고용주", "관리자"};
	private String[] column = {"login_id", "name"};
	private int[] max = {20, 30};

	protected MembersFunctions(AdminJobsFunctions admin) {
		this.admin = admin;
		ui.jobs_btn.addActionListener(this);
		ui.members_btn.addActionListener(this);
		ui.search_btn.addActionListener(this);
		ui.logout_lbl.addMouseListener(this);
		ui.search_btn.doClick();
		ui.setVisible(true);
	}

	public void actionPerformed(ActionEvent e) {
		model.setRowCount(0);
		if (e.getSource() == ui.jobs_btn) {
			ui.search_txf.setText("");
			ui.dispose();
			admin.showJobs(-1);
			return;
		}
		int type = ui.search_cb.getSelectedIndex();
		String word = ui.search_txf.getText().trim();
		String sql = "SELECT login_id, name, phone, role FROM member WHERE ";
		if (type < 0) ui.result_lbl.setText("검색 기준을 선택해 주세요.");
		else if (word.codePointCount(0, word.length()) > max[type])
			ui.result_lbl.setText("검색어는 " + max[type] + "자까지 입력해 주세요.");
		else try (PreparedStatement pstmt = Db_driver.con.prepareStatement(
				sql + column[type] + " LIKE ? ORDER BY member_id")) {
			ui.result_lbl.setText("관리자만 이용할 수 있습니다.");
			if (!LoginFunctions.allowed(admin.memberId, 2)) return;
			pstmt.setString(1, "%" + word + "%");
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) model.addRow(new Object[] {
					rs.getString(1), rs.getString(2), rs.getString(3), role[rs.getInt(4)]});
			if (model.getRowCount() == 0) ui.result_lbl.setText("해당 회원이 없습니다.");
			else ui.result_lbl.setText("");
		} catch (Exception ex) {
			model.setRowCount(0);
			ui.result_lbl.setText("회원 조회에 실패했습니다. 다시 검색해 주세요.");
		}
	}

	public void mouseClicked(MouseEvent e) {
		model.setRowCount(0);
		ui.search_txf.setText("");
		ui.dispose();
		admin.mouseClicked(e);
	}
}
