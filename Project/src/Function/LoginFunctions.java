package Function;

import javax.swing.*;

import Frame.Login;

public class LoginFunctions {
	
	private final Login login;
	private JButton LoginBtn, cancelBtn;
	private JTextField id_tfx;
	private JPasswordField pw_tfx;
	private JLabel result_lbl;
	
	public LoginFunctions(Login login, JButton LoginBtn, JButton cancelBtn, JTextField id_tfx, JPasswordField pw_tfx, JLabel result_lbl) {
		this.login = login;
		this.LoginBtn = LoginBtn;
		this.cancelBtn = cancelBtn;
		this.id_tfx = id_tfx;
		this.pw_tfx = pw_tfx;
		this.result_lbl = result_lbl;
		
		if(id_tfx.getText().trim().length() == 0 || pw_tfx.getText().trim().length() == 0) {
			
		}
	}

}
