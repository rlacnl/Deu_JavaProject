package Frame;

import java.awt.*;
import Function.MainFunctions;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Main extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    private MainFunctions mainFunctions;
    private JLabel join_lbl;
    private JLabel login_lbl;
    private JLabel result_lbl;
    private JButton posting_btn;
    private JButton application_btn;
    private JButton search_btn;
    private JButton apply_btn;
    private JComboBox<String> region_cb;
    private JTextField search_txf;
    private JTable list_tb;
    private JTextArea detail_txa;
    private JTextArea introduction_txa;
    private JLabel introduction_lbl;
    private JScrollPane introduction_scroll;

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                Main frame = new Main();
                frame.setVisible(true);
            }
        });
    }

    public Main() {
    	setIconImage(Toolkit.getDefaultToolkit().getImage("icon.ico"));
        setTitle("알바한걸음");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 475);
        setLocationRelativeTo(null);
        setResizable(false);

        contentPane = new JPanel();
        contentPane.setBackground(Color.WHITE);
        setContentPane(contentPane);
        contentPane.setLayout(null);

        // 상단
        JPanel header_pan = new JPanel();
        header_pan.setBackground(new Color(237, 231, 249));
        header_pan.setSize(784, 44);
        header_pan.setLocation(0, 0);
        header_pan.setLayout(null);
        contentPane.add(header_pan);

        JLabel title_lbl = new JLabel("알바한걸음");
        title_lbl.setFont(new Font("맑은 고딕", Font.BOLD, 20));
        title_lbl.setForeground(new Color(124, 58, 237));
        title_lbl.setSize(280, 30);
        title_lbl.setLocation(16, 6);
        header_pan.add(title_lbl);

        join_lbl = new JLabel("회원가입");
        join_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        join_lbl.setSize(56, 22);
        join_lbl.setLocation(648, 13);
        header_pan.add(join_lbl);

        login_lbl = new JLabel("로그인");
        login_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        login_lbl.setSize(65, 22);
        login_lbl.setLocation(703, 13);
        header_pan.add(login_lbl);

        // 메뉴
        posting_btn = new JButton("공고 조회");
        posting_btn.setBackground(new Color(237, 231, 249));
        posting_btn.setFont(new Font("맑은 고딕", Font.BOLD, 12));
        posting_btn.setSize(140, 28);
        posting_btn.setLocation(16, 56);
        contentPane.add(posting_btn);

        application_btn = new JButton("내 지원 내역");
        application_btn.setBackground(new Color(237, 231, 249));
        application_btn.setFont(new Font("맑은 고딕", Font.BOLD, 12));
        application_btn.setSize(140, 28);
        application_btn.setLocation(156, 56);
        contentPane.add(application_btn);

        // 검색
        JPanel search_pan = new JPanel();
        search_pan.setBackground(Color.WHITE);
        search_pan.setSize(752, 40);
        search_pan.setLocation(16, 92);
        search_pan.setLayout(null);
        contentPane.add(search_pan);

        JLabel region_lbl = new JLabel("지역");
        region_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        region_lbl.setSize(28, 22);
        region_lbl.setLocation(8, 10);
        search_pan.add(region_lbl);

        region_cb = new JComboBox<String>(
            new String[] {
                "전체", "서울", "부산", "대구", "인천",
                "광주", "대전", "울산", "세종", "경기", "강원", "충북", "충남", "전북", "전남", "경북", "경남", "제주"
            }
        );
        region_cb.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        region_cb.setSize(110, 26);
        region_cb.setLocation(40, 7);
        search_pan.add(region_cb);

        JLabel search_lbl = new JLabel("검색어");
        search_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        search_lbl.setSize(50, 22);
        search_lbl.setLocation(162, 10);
        search_pan.add(search_lbl);

        search_txf = new JTextField();
        search_txf.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        search_txf.setSize(410, 26);
        search_txf.setLocation(214, 7);
        search_pan.add(search_txf);

        search_btn = new JButton("검색");
        search_btn.setBackground(new Color(124, 58, 237));
        search_btn.setForeground(Color.WHITE);
        search_btn.setFont(new Font("맑은 고딕", Font.BOLD, 12));
        search_btn.setSize(104, 26);
        search_btn.setLocation(636, 7);
        search_pan.add(search_btn);

        // 왼쪽 공고 목록
        JPanel list_pan = new JPanel();
        list_pan.setBackground(Color.WHITE);
        list_pan.setSize(312, 240);
        list_pan.setLocation(16, 146);
        list_pan.setLayout(null);
        contentPane.add(list_pan);

        JLabel list_lbl = new JLabel("공고 목록");
        list_lbl.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        list_lbl.setSize(292, 24);
        list_lbl.setLocation(10, 5);
        list_pan.add(list_lbl);

        JScrollPane list_scroll = new JScrollPane();
        list_scroll.setSize(292, 194);
        list_scroll.setLocation(10, 36);
        list_pan.add(list_scroll);

        list_tb = new JTable();
        list_tb.setModel(new DefaultTableModel(
            new String[] {"공고 제목", "근무 지역"}, 7
        ));
        list_tb.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        list_tb.setRowHeight(24);
        list_tb.setFillsViewportHeight(true);
        list_tb.setGridColor(new Color(221, 214, 254));
        list_tb.getColumnModel().getColumn(0).setPreferredWidth(180);
        list_tb.getColumnModel().getColumn(1).setPreferredWidth(110);
        list_scroll.setViewportView(list_tb);

        // 오른쪽 공고 상세
        JPanel detail_pan = new JPanel();
        detail_pan.setBackground(Color.WHITE);
        detail_pan.setSize(438, 114);
        detail_pan.setLocation(330, 146);
        detail_pan.setLayout(null);
        contentPane.add(detail_pan);

        JLabel detail_lbl = new JLabel("선택한 공고 상세");
        detail_lbl.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        detail_lbl.setSize(401, 24);
        detail_lbl.setLocation(12, 5);
        detail_pan.add(detail_lbl);

        JScrollPane detail_scroll = new JScrollPane();
        detail_scroll.setSize(401, 68);
        detail_scroll.setLocation(12, 34);
        detail_pan.add(detail_scroll);

        detail_txa = new JTextArea();
        detail_txa.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        detail_txa.setEditable(false);
        detail_txa.setLineWrap(true);
        detail_txa.setWrapStyleWord(true);
        detail_scroll.setViewportView(detail_txa);

        // 자기소개
        introduction_lbl = new JLabel("자기소개");
        introduction_lbl.setFont(
            new Font("맑은 고딕", Font.BOLD, 14)
        );
        introduction_lbl.setSize(416, 22);
        introduction_lbl.setLocation(343, 270);
        contentPane.add(introduction_lbl);

        introduction_scroll = new JScrollPane();
        introduction_scroll.setSize(425, 50);
        introduction_scroll.setLocation(343, 299);
        contentPane.add(introduction_scroll);

        introduction_txa = new JTextArea();
        introduction_txa.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        introduction_txa.setLineWrap(true);
        introduction_txa.setWrapStyleWord(true);
        introduction_scroll.setViewportView(introduction_txa);

        apply_btn = new JButton("지원하기");
        apply_btn.setBackground(new Color(124, 58, 237));
        apply_btn.setForeground(Color.WHITE);
        apply_btn.setFont(new Font("맑은 고딕", Font.BOLD, 12));
        apply_btn.setSize(106, 28);
        apply_btn.setLocation(662, 357);
        contentPane.add(apply_btn);

        // 하단 안내
        result_lbl = new JLabel("조회·지원 결과 안내");
        result_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        result_lbl.setForeground(new Color(124, 58, 237));
        result_lbl.setSize(752, 24);
        result_lbl.setLocation(16, 396);
        contentPane.add(result_lbl);

        if (!java.beans.Beans.isDesignTime()) {
            mainFunctions = new MainFunctions(this);
        }
    }

    public Main(int memberId) {
        this();
        if (mainFunctions != null) mainFunctions.setLoginMember(memberId);
    }

    public JComboBox<String> getRegionCombo() { return region_cb; }
    public JTextField getSearchField() { return search_txf; }
    public JTable getJobTable() { return list_tb; }
    public JTextArea getDetail() { return detail_txa; }
    public JLabel getIntroductionLabel() { return introduction_lbl; }
    public JScrollPane getIntroductionScroll() { return introduction_scroll; }
    public JTextArea getIntroduction() { return introduction_txa; }
    public JLabel getResultLabel() { return result_lbl; }
    public JLabel getJoinLabel() { return join_lbl; }
    public JLabel getLoginLabel() { return login_lbl; }
    public JButton getPostingButton() { return posting_btn; }
    public JButton getApplicationButton() { return application_btn; }
    public JButton getSearchButton() { return search_btn; }
    public JButton getApplyButton() { return apply_btn; }
}
