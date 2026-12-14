package Frame;

import java.awt.*;
import javax.swing.*;
import java.util.function.IntConsumer;

public class Login extends JFrame {

    private JPanel contentPane;
    private JLabel close_lbl;
    private JLabel result_lbl;
    private JButton login_btn;
    private JButton cancel_btn;
    private JTextField id_txf;
    private JPasswordField password_txf;

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                Login frame = new Login();
                frame.setVisible(true);
            }
        });
    }

    public Login() {
    	setIconImage(Toolkit.getDefaultToolkit().getImage("icon.ico"));
        setTitle("알바한걸음 - 로그인");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 340);
        setLocationRelativeTo(null);
        setResizable(false);

        contentPane = new JPanel();
        contentPane.setBackground(Color.WHITE);
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JPanel header_pan = new JPanel();
        header_pan.setBackground(new Color(237, 231, 249));
        header_pan.setSize(584, 44);
        header_pan.setLocation(0, 0);
        header_pan.setLayout(null);
        contentPane.add(header_pan);

        JLabel title_lbl = new JLabel("알바한걸음");
        title_lbl.setFont(new Font("맑은 고딕", Font.BOLD, 18));
        title_lbl.setForeground(new Color(124, 58, 237));
        title_lbl.setSize(250, 30);
        title_lbl.setLocation(14, 6);
        header_pan.add(title_lbl);

        close_lbl = new JLabel("닫기");
        close_lbl.setSize(50, 22);
        close_lbl.setLocation(510, 12);
        header_pan.add(close_lbl);

        JLabel guide_lbl =
            new JLabel("아이디와 비밀번호를 입력하세요.");
        guide_lbl.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        guide_lbl.setSize(430, 26);
        guide_lbl.setLocation(84, 67);
        contentPane.add(guide_lbl);

        JLabel id_lbl = new JLabel("아이디");
        id_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        id_lbl.setSize(80, 24);
        id_lbl.setLocation(84, 108);
        contentPane.add(id_lbl);

        id_txf = new JTextField();
        id_txf.setSize(300, 28);
        id_txf.setLocation(170, 105);
        contentPane.add(id_txf);

        JLabel password_lbl = new JLabel("비밀번호");
        password_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        password_lbl.setSize(80, 24);
        password_lbl.setLocation(84, 155);
        contentPane.add(password_lbl);

        password_txf = new JPasswordField();
        password_txf.setSize(300, 28);
        password_txf.setLocation(170, 152);
        contentPane.add(password_txf);

        result_lbl = new JLabel("로그인 오류 안내");
        result_lbl.setForeground(new Color(124, 58, 237));
        result_lbl.setSize(376, 24);
        result_lbl.setLocation(92, 202);
        contentPane.add(result_lbl);

        login_btn = new JButton("로그인");
        login_btn.setBackground(new Color(124, 58, 237));
        login_btn.setForeground(Color.WHITE);
        login_btn.setSize(80, 28);
        login_btn.setLocation(304, 244);
        contentPane.add(login_btn);

        cancel_btn = new JButton("취소");
        cancel_btn.setBackground(new Color(237, 231, 249));
        cancel_btn.setSize(80, 28);
        cancel_btn.setLocation(390, 244);
        contentPane.add(cancel_btn);
    }

    public Login(IntConsumer onLogin) {
        this();
    }

    public JTextField getIdField() { return id_txf; }
    public JPasswordField getPasswordField() { return password_txf; }
    public JButton getLoginButton() { return login_btn; }
    public JButton getCancelButton() { return cancel_btn; }
    public JLabel getCloseLabel() { return close_lbl; }
    public JLabel getResultLabel() { return result_lbl; }
}
