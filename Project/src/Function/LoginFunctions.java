package Function;

import java.awt.event.*;
import java.sql.*;
import javax.swing.*;

import DB.Db_driver;
import DB.Db_util;
import Frame.*;

public class LoginFunctions implements ActionListener {

	private final Login login;
	private JButton cancelBtn;
	private JTextField id_tfx;
	private JPasswordField pw_tfx;
	private JLabel result_lbl;

	// 버튼과 입력창을 연결함
	public LoginFunctions(Login login, JButton LoginBtn, JButton cancelBtn,
			JTextField id_tfx, JPasswordField pw_tfx, JLabel result_lbl) {
		this.login = login;
		this.cancelBtn = cancelBtn;
		this.id_tfx = id_tfx;
		this.pw_tfx = pw_tfx;
		this.result_lbl = result_lbl;

		result_lbl.setText("");
		LoginBtn.addActionListener(this);
		cancelBtn.addActionListener(this);
		id_tfx.addActionListener(this);
		pw_tfx.addActionListener(this);
		login.getCloseLabel().addMouseListener(new MouseAdapter() {
			public void mouseClicked(MouseEvent e) {
				login.dispose();
			}
		});
	}

	// 로그인 또는 취소 처리함
	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == cancelBtn) {
			login.dispose();
			return;
		}

		try {
			UserVerification();
		} catch (SQLException ex) {
			Db_util.user.clear();
			result_lbl.setText("DB 연결 또는 조회에 실패했습니다.");
		}
	}

	// 회원 정보를 확인하고 로그인한 회원만 저장함
	public void UserVerification() throws SQLException {
		Db_util.user.clear();
		String id = id_tfx.getText().trim();
		String pw = new String(pw_tfx.getPassword());
		pw_tfx.setText("");

		if (id.isEmpty() || pw.isEmpty()) {
			result_lbl.setText("아이디와 비밀번호를 입력해 주세요.");
			return;
		}

		if (Db_driver.con == null || Db_driver.con.isClosed()) new Db_driver();
		Connection con = Db_driver.con;
		if (con == null) throw new SQLException();

		String sql = "SELECT * FROM member WHERE login_id = ? AND role IN (0, 1, 2)";
		int memberId, role;
		try (PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setString(1, id);
			pstmt.setQueryTimeout(10);
			ResultSet rs = pstmt.executeQuery();

			if (!rs.next() || !pw.equals(rs.getString("password"))) {
				result_lbl.setText("아이디 또는 비밀번호를 확인해 주세요.");
				return;
			}

			memberId = rs.getInt("member_id");
			role = rs.getInt("role");
			Db_util.user.add(String.valueOf(memberId));
			Db_util.user.add(rs.getString("login_id"));
			Db_util.user.add(""); // 비밀번호는 저장하지 않음
			Db_util.user.add(rs.getString("name"));
			Db_util.user.add(rs.getString("phone"));
			Db_util.user.add(String.valueOf(role));
		}

		if (role == 0) new Main(memberId).setVisible(true);
		else if (role == 1) new EmployerJobs().setVisible(true);
		else new AdminJobs().setVisible(true);
		login.dispose();
	}

	// 로그인 화면에 기능을 연결함
	public static Login createLogin() {
		Db_util.user.clear();
		Login login = new Login();
		new LoginFunctions(login, login.getLoginButton(), login.getCancelButton(),
				login.getIdField(), login.getPasswordField(), login.getResultLabel());
		return login;
	}

	// 로그인 화면만 실행함
	public static void main(String[] args) {
		SwingUtilities.invokeLater(new Runnable() {
			public void run() {
				createLogin().setVisible(true);
			}
		});
	}
}
