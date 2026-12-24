package Function;

import java.awt.event.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;
import Frame.Members;

public class MembersFunctions extends MouseAdapter implements ActionListener {
	private Members ui = new Members();
	private DefaultTableModel model = (DefaultTableModel) ui.member_tb.getModel();
	private AdminJobsFunctions admin;
	private String[] role = {"구직자", "고용주", "관리자"};
	// 회원 조회 화면을 열고 전체 회원을 불러옴
	MembersFunctions(AdminJobsFunctions admin) {
		this.admin = admin;
		ui.jobs_btn.addActionListener(this);
		ui.members_btn.addActionListener(this);
		ui.search_btn.addActionListener(this);
		ui.logout_lbl.addMouseListener(this);
		searchMembers("login_id", "");
		ui.setVisible(true);
	}
	// 공고 관리로 돌아가거나 회원을 검색함
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == ui.jobs_btn) {
			close();
			admin.showJobs();
			return;
		}
		int type = ui.search_cb.getSelectedIndex();
		String keyword = ui.search_txf.getText().trim();
		model.setRowCount(0);
		if (type < 0) ui.result_lbl.setText("검색 기준을 선택해 주세요.");
		else if (type == 0 && keyword.length() > 20) ui.result_lbl.setText("아이디는 20자까지 입력해 주세요.");
		else if (type == 1 && keyword.length() > 30) ui.result_lbl.setText("이름은 30자까지 입력해 주세요.");
		else if (type == 0) searchMembers("login_id", keyword);
		else searchMembers("name", keyword);
	}

	// 검색어가 포함된 회원을 목록에 표시함
	private void searchMembers(String column, String keyword) {
		ui.result_lbl.setText("");
		String sql = "SELECT login_id, name, phone, role FROM member WHERE " + column + " LIKE ? ORDER BY member_id";
		try (PreparedStatement pstmt = admin.prepare(sql)) {
			if (pstmt == null) {
				ui.result_lbl.setText("관리자만 이용할 수 있습니다.");
				return;
			}
			// %와 _도 입력한 문자 그대로 검색함
			keyword = keyword.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
			pstmt.setString(1, "%" + keyword + "%");
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				model.addRow(new Object[] {rs.getString("login_id"), rs.getString("name"),
						rs.getString("phone"), role[rs.getInt("role")]});
			}
			if (model.getRowCount() == 0) ui.result_lbl.setText("해당 회원이 없습니다.");
		} catch (Exception ex) {
			model.setRowCount(0);
			ui.result_lbl.setText("회원 조회에 실패했습니다. 다시 검색해 주세요.");
		}
	}
	// 회원 정보와 검색어를 지우고 창을 닫음
	private void close() {
		model.setRowCount(0);
		ui.search_txf.setText("");
		ui.dispose();
	}
	// 회원 조회 화면에서 로그아웃함
	public void mouseClicked(MouseEvent e) {
		close();
		admin.logout();
	}
}
