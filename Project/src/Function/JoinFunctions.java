package Function;

import java.awt.event.*;
import java.sql.*;
import javax.swing.event.*;

import DB.Db_driver;
import Frame.*;

public class JoinFunctions extends MouseAdapter implements ActionListener, UndoableEditListener {
	private SignUp join;
	private Login login;
	private boolean checked;

	// 회원가입 화면에 이벤트를 연결함
	public JoinFunctions(SignUp join) {
		this.join = join;

		join.duplicate_btn.addActionListener(this);
		join.join_btn.addActionListener(this);
		join.cancel_btn.addActionListener(this);
		join.close_lbl.addMouseListener(this);
		join.id_txf.getDocument().addUndoableEditListener(this);
		join.result_lbl.setText("");
	}

	// 아이디를 수정하면 중복 확인을 다시 하도록 함
	public void undoableEditHappened(UndoableEditEvent e) {
		checked = false;
		join.result_lbl.setText("");
	}

	// 중복 확인, 가입, 취소를 처리함
	public void actionPerformed(ActionEvent e) {
		if (login != null) return;
		Object btn = e.getSource();
		if (btn == join.cancel_btn) {
			join.dispose();
			return;
		}

		String id = join.id_txf.getText().trim();
		if (!id.matches("[a-zA-Z0-9]{4,20}")) {
			join.result_lbl.setText("아이디는 영문 또는 숫자 4~20자로 입력해 주세요.");
			return;
		}

		try {
			if (Db_driver.con == null || Db_driver.con.isClosed()) new Db_driver();
			if (Db_driver.con == null) throw new SQLException();

			if (btn == join.duplicate_btn) checkId(id);
			else if (btn == join.join_btn) joinMember(id);
		} catch (SQLException ex) {
			join.result_lbl.setText("DB 처리에 실패했습니다. 다시 시도해 주세요.");
		}
	}

	// 아이디 중복 여부를 확인함
	private void checkId(String id) throws SQLException {
		checked = false;
		String sql = "SELECT 1 FROM member WHERE login_id = ?";
		try (PreparedStatement pstmt = Db_driver.con.prepareStatement(sql)) {
			pstmt.setString(1, id);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				join.result_lbl.setText("이미 사용 중인 아이디입니다.");
				return;
			}
			checked = true;
			join.result_lbl.setText("사용 가능한 아이디입니다.");
		}
	}

	// 입력값을 확인하고 회원 정보를 저장함
	private void joinMember(String id) throws SQLException {
		int role = join.role_cb.getSelectedIndex() - 1;
		String pw = new String(join.password_txf.getPassword());
		String name = join.name_txf.getText().strip();
		String phone = join.phone_txf.getText().trim().replace("-", "");

		if (role != 0 && role != 1) join.result_lbl.setText("회원 유형을 선택해 주세요.");
		else if (!checked) join.result_lbl.setText("아이디 중복 확인을 해 주세요.");
		else if (!pw.matches("(?=.*[a-zA-Z])(?=.*[0-9]).{8,20}"))
			join.result_lbl.setText("비밀번호는 영문과 숫자를 포함한 8~20자로 입력해 주세요.");
		else if (name.isEmpty() || name.codePointCount(0, name.length()) > 30)
			join.result_lbl.setText("이름은 1~30자로 입력해 주세요.");
		else if (!phone.matches("010[0-9]{8}"))
			join.result_lbl.setText("연락처는 010으로 시작하는 11자리 번호를 입력해 주세요.");
		else {
			String hash = LoginFunctions.hashPassword(pw);
			if (hash == null) {
				join.result_lbl.setText("비밀번호를 저장할 수 없습니다.");
				return;
			}

			// 저장 직전에 아이디 중복을 다시 확인함
			checkId(id);
			if (!checked) return;

			String sql = "INSERT INTO member (login_id, password, name, phone, role) VALUES (?, ?, ?, ?, ?)";
			try (PreparedStatement pstmt = Db_driver.con.prepareStatement(sql)) {
				pstmt.setString(1, id);
				pstmt.setString(2, hash);
				pstmt.setString(3, name);
				pstmt.setString(4, phone);
				pstmt.setInt(5, role);
				pstmt.executeUpdate();
			}
			join.password_txf.setText("");
			login = LoginFunctions.createLogin();
			login.getResultLabel().setText("회원가입이 완료되었습니다. 로그인해 주세요.");
			join.dispose();
		}
	}

	// 가입에 성공했을 때만 로그인 화면을 넘겨줌
	public Login getLogin() { 
		return login; 
	}

	// 닫기 라벨을 누르면 가입하지 않고 창을 닫음
	public void mouseClicked(MouseEvent e) { 
		join.dispose(); 
	}
}
