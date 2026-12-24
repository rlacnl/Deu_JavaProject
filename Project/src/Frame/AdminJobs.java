package Frame;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AdminJobs extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    public JTextField search_txf;
    public JTable job_tb;
    public JTextArea detail_txa;

    public JLabel logout_lbl, result_lbl;
    public JButton jobs_btn, members_btn, search_btn;
    public JButton hide_btn, confirm_btn, cancel_btn;

    public static void main(String[] args) {
        Function.LoginFunctions.main(args);
    }

    public AdminJobs() {
    	setIconImage(Toolkit.getDefaultToolkit().getImage("icon.ico"));
        setTitle("알바한걸음 - 관리자 공고 관리");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        contentPane = new JPanel();
        contentPane.setBackground(Color.WHITE);
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JPanel header_pan = new JPanel();
        header_pan.setBackground(new Color(237, 231, 249));
        header_pan.setSize(784, 44);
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
        admin_lbl.setLocation(613, 14);
        header_pan.add(admin_lbl);

        logout_lbl = new JLabel("로그아웃");
        logout_lbl.setSize(55, 22);
        logout_lbl.setLocation(690, 14);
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

        search_txf = new JTextField();
        search_txf.setSize(550, 26);
        search_txf.setLocation(26, 100);
        contentPane.add(search_txf);

        search_btn = new JButton("검색");
        search_btn.setBackground(new Color(237, 231, 249));
        search_btn.setSize(165, 26);
        search_btn.setLocation(590, 100);
        contentPane.add(search_btn);

        JScrollPane job_scroll = new JScrollPane();
        job_scroll.setSize(292, 216);
        job_scroll.setLocation(26, 151);
        contentPane.add(job_scroll);

        job_tb = new JTable();
        job_tb.setModel(new DefaultTableModel(
            new String[] {"공고 제목", "고용주", "모집 상태", "공고 번호", "상세"}, 0
        ) {
            private static final long serialVersionUID = 1L;
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        job_tb.removeColumn(job_tb.getColumn("공고 번호"));
        job_tb.removeColumn(job_tb.getColumn("상세"));
        job_tb.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        job_tb.getColumnModel().getColumn(0).setPreferredWidth(145);
        job_tb.getColumnModel().getColumn(1).setPreferredWidth(60);
        job_tb.getColumnModel().getColumn(2).setPreferredWidth(68);
        job_tb.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        job_tb.setRowHeight(24);
        job_tb.setFillsViewportHeight(true);
        job_tb.setGridColor(new Color(221, 214, 254));
        job_scroll.setViewportView(job_tb);

        JPanel detail_pan = new JPanel();
        detail_pan.setBackground(Color.WHITE);
        detail_pan.setSize(425, 234);
        detail_pan.setLocation(343, 142);
        detail_pan.setLayout(null);
        contentPane.add(detail_pan);

        JLabel detail_lbl = new JLabel("선택한 공고 상세");
        detail_lbl.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        detail_lbl.setSize(401, 22);
        detail_lbl.setLocation(12, 6);
        detail_pan.add(detail_lbl);

        JScrollPane detail_scroll = new JScrollPane();
        detail_scroll.setSize(401, 180);
        detail_scroll.setLocation(12, 42);
        detail_pan.add(detail_scroll);

        detail_txa = new JTextArea();
        detail_txa.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        detail_txa.setEditable(false);
        detail_txa.setLineWrap(true);
        detail_txa.setWrapStyleWord(true);
        detail_scroll.setViewportView(detail_txa);

        hide_btn = new JButton("공고 숨김 처리");
        hide_btn.setBackground(new Color(124, 58, 237));
        hide_btn.setForeground(Color.WHITE);
        hide_btn.setSize(138, 28);
        hide_btn.setLocation(630, 380);
        contentPane.add(hide_btn);

        result_lbl = new JLabel("공고 관리 결과 안내");
        result_lbl.setForeground(new Color(124, 58, 237));
        result_lbl.setSize(540, 22);
        result_lbl.setLocation(26, 424);
        contentPane.add(result_lbl);

        confirm_btn = new JButton("확인");
        confirm_btn.setBackground(new Color(124, 58, 237));
        confirm_btn.setForeground(Color.WHITE);
        confirm_btn.setSize(76, 26);
        confirm_btn.setLocation(590, 422);
        contentPane.add(confirm_btn);

        cancel_btn = new JButton("취소");
        cancel_btn.setBackground(new Color(237, 231, 249));
        cancel_btn.setSize(76, 26);
        cancel_btn.setLocation(676, 422);
        contentPane.add(cancel_btn);
    }
}