package Frame;

import java.awt.*;
import javax.swing.*;

public class SignUp extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    public JTextField id_txf;
    public JPasswordField password_txf;
    public JTextField name_txf;
    public JTextField phone_txf;
    public JComboBox<String> role_cb;
    public JLabel close_lbl;
    public JLabel result_lbl;
    public JButton duplicate_btn;
    public JButton join_btn;
    public JButton cancel_btn;

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                SignUp frame = new SignUp();
                frame.setVisible(true);
            }
        });
    }

    public SignUp() {
    	setIconImage(Toolkit.getDefaultToolkit().getImage("icon.ico"));
        setTitle("알바한걸음 - 회원가입");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(660, 430);
        setLocationRelativeTo(null);
        setResizable(false);

        contentPane = new JPanel();
        contentPane.setBackground(Color.WHITE);
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JPanel header_pan = new JPanel();
        header_pan.setBackground(new Color(237, 231, 249));
        header_pan.setSize(644, 44);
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
        close_lbl.setLocation(570, 12);
        header_pan.add(close_lbl);

        JLabel role_lbl = new JLabel("회원 유형");
        role_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        role_lbl.setSize(85, 24);
        role_lbl.setLocation(65, 69);
        contentPane.add(role_lbl);

        role_cb = new JComboBox<String>(
            new String[] {"선택", "구직자", "고용주"}
        );
        role_cb.setSize(330, 28);
        role_cb.setLocation(158, 66);
        contentPane.add(role_cb);

        JLabel id_lbl = new JLabel("아이디");
        id_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        id_lbl.setSize(85, 24);
        id_lbl.setLocation(65, 113);
        contentPane.add(id_lbl);

        id_txf = new JTextField();
        id_txf.setSize(330, 28);
        id_txf.setLocation(158, 110);
        contentPane.add(id_txf);

        duplicate_btn = new JButton("중복 확인");
        duplicate_btn.setBackground(new Color(237, 231, 249));
        duplicate_btn.setSize(100, 28);
        duplicate_btn.setLocation(498, 112);
        contentPane.add(duplicate_btn);

        JLabel password_lbl = new JLabel("비밀번호");
        password_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        password_lbl.setSize(85, 24);
        password_lbl.setLocation(65, 157);
        contentPane.add(password_lbl);

        password_txf = new JPasswordField();
        password_txf.setSize(330, 28);
        password_txf.setLocation(158, 156);
        contentPane.add(password_txf);

        JLabel name_lbl = new JLabel("이름");
        name_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        name_lbl.setSize(85, 24);
        name_lbl.setLocation(65, 203);
        contentPane.add(name_lbl);

        name_txf = new JTextField();
        name_txf.setSize(330, 28);
        name_txf.setLocation(158, 200);
        contentPane.add(name_txf);

        JLabel phone_lbl = new JLabel("연락처");
        phone_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        phone_lbl.setSize(85, 24);
        phone_lbl.setLocation(65, 247);
        contentPane.add(phone_lbl);

        phone_txf = new JTextField();
        phone_txf.setSize(330, 28);
        phone_txf.setLocation(158, 244);
        contentPane.add(phone_txf);

        result_lbl =
            new JLabel("아이디 중복 / 필수 항목 / 입력 오류 안내");
        result_lbl.setForeground(new Color(124, 58, 237));
        result_lbl.setSize(530, 24);
        result_lbl.setLocation(90, 296);
        contentPane.add(result_lbl);

        join_btn = new JButton("가입");
        join_btn.setBackground(new Color(124, 58, 237));
        join_btn.setForeground(Color.WHITE);
        join_btn.setSize(80, 28);
        join_btn.setLocation(410, 342);
        contentPane.add(join_btn);

        cancel_btn = new JButton("취소");
        cancel_btn.setBackground(new Color(237, 231, 249));
        cancel_btn.setSize(93, 28);
        cancel_btn.setLocation(500, 342);
        contentPane.add(cancel_btn);
    }
}