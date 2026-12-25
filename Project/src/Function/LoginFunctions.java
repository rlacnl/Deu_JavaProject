package Function;
import java.awt.event.*;
import java.sql.*;
import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.swing.*;
import DB.*;
import Frame.*;

public class LoginFunctions extends MouseAdapter implements ActionListener {
	private Login login = new Login();
	private Main main;

	protected LoginFunctions(Main main, String message) {
		this.main = main;
		Db_util.user.clear();
		login.getResultLabel().setText(message);
		login.getLoginButton().addActionListener(this);
		login.getCancelButton().addActionListener(this);
		login.getCloseLabel().addMouseListener(this);
		MainFunctions.open(main, login, login.getCancelButton());
	}

	public void mouseClicked(MouseEvent e) { login.getCancelButton().doClick(); }

	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == login.getCancelButton()) {
			login.dispose();
			if (main == null) main = new Main();
			main.setVisible(true);
			return;
		}
		Db_util.user.clear();
		JLabel result = login.getResultLabel();
		String id = login.getIdField().getText().trim();
		String pw = new String(login.getPasswordField().getPassword());
		login.getPasswordField().setText("");
		result.setText("아이디와 비밀번호를 입력해 주세요.");
		if (id.isEmpty() || pw.isEmpty()) return;
		String sql = "SELECT member_id, login_id, '', name, phone, role, password "
				+ "FROM member WHERE login_id=? AND role IN (0,1,2)";
		try (PreparedStatement pstmt = Db_driver.con.prepareStatement(sql)) {
			pstmt.setString(1, id);
			ResultSet rs = pstmt.executeQuery();
			result.setText("아이디 또는 비밀번호를 확인해 주세요.");
			if (!rs.next() || !matches(pw, rs.getString("password"))) return;
			int memberId = rs.getInt("member_id"), role = rs.getInt("role");
			for (int i = 1; i <= 6; i++) Db_util.user.add(rs.getString(i));
			if (role == 0) new Main(memberId).setVisible(true);
			else if (role == 1) new EmployerJobsFunctions(memberId);
			else new AdminJobsFunctions(memberId);
			if (main != null) main.dispose();
			login.dispose();
		} catch (Exception ex) {
			Db_util.user.clear();
			result.setText("DB 연결 또는 조회에 실패했습니다.");
		}
	}

	protected static String hash(String pw) throws Exception {
		byte[] salt = new byte[16];
		new SecureRandom().nextBytes(salt);
		Base64.Encoder encoder = Base64.getEncoder();
		String key = encoder.encodeToString(makeKey(pw, salt));
		return "pbkdf2$" + encoder.encodeToString(salt) + "$" + key;
	}

	private static boolean matches(String pw, String saved) {
		if (!saved.startsWith("pbkdf2$")) return pw.equals(saved);
		try {
			String[] data = saved.split("[$]", -1);
			if (data.length != 3) return false;
			byte[] salt = Base64.getDecoder().decode(data[1]);
			byte[] key = Base64.getDecoder().decode(data[2]);
			return salt.length == 16 && MessageDigest.isEqual(makeKey(pw, salt), key);
		} catch (Exception ex) { return false; }
	}

	private static byte[] makeKey(String pw, byte[] salt) throws Exception {
		PBEKeySpec spec = new PBEKeySpec(pw.toCharArray(), salt, 600000, 256);
		SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
		return factory.generateSecret(spec).getEncoded();
	}

	public static void main(String[] args) {
		MainFunctions.start(new Runnable() {
			public void run() { new LoginFunctions(null, ""); }
		});
	}

	protected static boolean sameUser(int id) {
		return Db_util.user.size() >= 6 && Db_util.user.get(0).equals(String.valueOf(id));
	}

	protected static boolean allowed(int memberId, int role) throws SQLException {
		if (!sameUser(memberId) || !String.valueOf(role).equals(Db_util.user.get(5))) return false;
		try (Statement stmt = Db_driver.con.createStatement()) {
			String sql = "SELECT 1 FROM member WHERE member_id=" + memberId + " AND role=" + role;
			return stmt.executeQuery(sql).next();
		}
	}
}
