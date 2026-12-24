package Frame;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Members extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    public JTextField search_txf;
    public JTable member_tb;

    public JLabel logout_lbl, result_lbl;
    public JButton jobs_btn, members_btn, search_btn;
    public JComboBox<String> search_cb;

    public static void main(String[] args) {
        Function.LoginFunctions.main(args);
    }

    public Members() {
    	setIconImage(Toolkit.getDefaultToolkit().getImage("icon.ico"));
        setTitle("알바한걸음 - 관리자 회원 조회");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(760, 480);
        setLocationRelativeTo(null);
        setResizable(false);

        contentPane = new JPanel();
        contentPane.setBackground(Color.WHITE);
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JPanel header_pan = new JPanel();
        header_pan.setBackground(new Color(237, 231, 249));
        header_pan.setSize(744, 44);
        header_pan.setLocation(0, 0);
        header_pan.setLayout(null);
        contentPane.add(header_pan);

        JLabel title_lbl = new JLabel("알바한걸음");
        title_lbl.setFont(new Font("맑은 고딕", Font.BOLD, 18));
        title_lbl.setForeground(new Color(124, 58, 237));
        title_lbl.setSize(280, 30);
        title_lbl.setLocation(14, 6);
        header_pan.add(title_lbl);

        JLabel admin_lbl = new JLabel("관리자");
        admin_lbl.setHorizontalAlignment(SwingConstants.CENTER);
        admin_lbl.setSize(65, 22);
        admin_lbl.setLocation(560, 12);
        header_pan.add(admin_lbl);

        logout_lbl = new JLabel("로그아웃");
        logout_lbl.setSize(55, 22);
        logout_lbl.setLocation(650, 12);
        header_pan.add(logout_lbl);

        jobs_btn = new JButton("공고 관리");
        jobs_btn.setBackground(new Color(237, 231, 249));
        jobs_btn.setSize(140, 28);
        jobs_btn.setLocation(16, 56);
        contentPane.add(jobs_btn);

        members_btn = new JButton("회원 조회");
        members_btn.setBackground(new Color(237, 231, 249));
        members_btn.setSize(140, 28);
        members_btn.setLocation(156, 56);
        contentPane.add(members_btn);

        JLabel searchType_lbl = new JLabel("검색 기준");
        searchType_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        searchType_lbl.setSize(75, 26);
        searchType_lbl.setLocation(16, 100);
        contentPane.add(searchType_lbl);

        search_cb = new JComboBox<String>(
            new String[] {"아이디", "이름"}
        );
        search_cb.setSize(118, 30);
        search_cb.setLocation(94, 97);
        contentPane.add(search_cb);

        search_txf = new JTextField();
        search_txf.setSize(370, 30);
        search_txf.setLocation(224, 97);
        contentPane.add(search_txf);

        search_btn = new JButton("검색");
        search_btn.setBackground(new Color(237, 231, 249));
        search_btn.setSize(116, 30);
        search_btn.setLocation(608, 97);
        contentPane.add(search_btn);

        JLabel list_lbl = new JLabel("전체 회원 목록");
        list_lbl.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        list_lbl.setSize(680, 24);
        list_lbl.setLocation(28, 166);
        contentPane.add(list_lbl);

        JScrollPane member_scroll = new JScrollPane();
        member_scroll.setSize(708, 170);
        member_scroll.setLocation(16, 194);
        contentPane.add(member_scroll);

        member_tb = new JTable();
        member_tb.setModel(new DefaultTableModel(
            new String[] {"아이디", "이름", "연락처", "회원 유형"}, 0
        ) {
            private static final long serialVersionUID = 1L;
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        member_tb.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        member_tb.setRowHeight(24);
        member_tb.setFillsViewportHeight(true);
        member_tb.setGridColor(new Color(221, 214, 254));
        member_scroll.setViewportView(member_tb);

        result_lbl =
            new JLabel("조회 결과 안내 / 비밀번호 정보는 표시하지 않음");
        result_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        result_lbl.setForeground(new Color(124, 58, 237));
        result_lbl.setSize(708, 22);
        result_lbl.setLocation(16, 384);
        contentPane.add(result_lbl);
    }
}