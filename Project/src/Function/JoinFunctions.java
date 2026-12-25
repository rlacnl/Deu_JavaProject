package Function;
import java.awt.event.*;
import java.sql.*;
import javax.swing.event.*;
import DB.Db_driver;
import Frame.*;

public class JoinFunctions extends MouseAdapter implements ActionListener, UndoableEditListener {
	private SignUp join;
	private Main main;
	private boolean checked;

	public JoinFunctions(SignUp join, Main main) {
		this.join = join;
		this.main = main;
		join.duplicate_btn.addActionListener(this);
		join.join_btn.addActionListener(this);
		join.cancel_btn.addActionListener(this);
		join.close_lbl.addMouseListener(this);
		join.id_txf.getDocument().addUndoableEditListener(this);
		join.result_lbl.setText("");
		MainFunctions.open(main, join, join.cancel_btn);
	}

	public void undoableEditHappened(UndoableEditEvent e) {
		checked = false;
		join.result_lbl.setText("");
	}

	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == join.cancel_btn) {
			join.dispose();
			if (main == null) main = new Main();
			main.setVisible(true);
			return;
		}
		String id = join.id_txf.getText().trim();
		boolean submit = e.getSource() == join.join_btn;
		String check = "SELECT 1 FROM member WHERE login_id=?";
		if (!id.matches("[a-zA-Z0-9]{4,20}")) join.result_lbl.setText("아이디는 영문·숫자 4~20자입니다.");
		else if (submit && !checked) join.result_lbl.setText("아이디 중복 확인을 해 주세요.");
		else try (PreparedStatement pstmt = Db_driver.con.prepareStatement(check)) {
			pstmt.setString(1, id);
			checked = !pstmt.executeQuery().next();
			if (!checked) join.result_lbl.setText("이미 사용 중인 아이디입니다.");
			else if (!submit) join.result_lbl.setText("사용 가능한 아이디입니다.");
			if (!submit || !checked) return;

			int role = join.role_cb.getSelectedIndex() - 1;
			String pw = new String(join.password_txf.getPassword());
			String name = join.name_txf.getText().strip();
			String phone = join.phone_txf.getText().trim().replace("-", "");
			if (role != 0 && role != 1) join.result_lbl.setText("회원 유형을 선택해 주세요.");
			else if (!pw.matches("(?=.*[a-zA-Z])(?=.*[0-9]).{8,20}"))
				join.result_lbl.setText("비밀번호는 영문과 숫자를 포함해 8~20자로 입력해 주세요.");
			else if (!MainFunctions.valid(name, 30)) join.result_lbl.setText("이름은 1~30자입니다.");
			else if (!phone.matches("010[0-9]{8}"))
				join.result_lbl.setText("연락처는 010으로 시작하는 11자리입니다.");
			else {
				String sql = "INSERT INTO member(login_id,password,name,phone,role) VALUES(?,?,?,?,?)";
				String[] data = {id, LoginFunctions.hash(pw), name, phone, String.valueOf(role)};
				MainFunctions.save(sql, data);
				join.password_txf.setText("");
				join.dispose();
				new LoginFunctions(main, "회원가입이 완료되었습니다. 로그인해 주세요.");
			}
		} catch (Exception ex) {
			if (!submit) checked = false;
			join.result_lbl.setText("DB 처리에 실패했습니다. 다시 시도해 주세요.");
		}
	}

	public void mouseClicked(MouseEvent e) { join.cancel_btn.doClick(); }
}
