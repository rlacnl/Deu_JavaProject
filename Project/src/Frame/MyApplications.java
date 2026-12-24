package Frame;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MyApplications extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    public JTable application_tb;
    public JTextArea detail_txa;
    public JLabel user_lbl, logout_lbl, result_lbl;
    public JButton posting_btn, application_btn, refresh_btn;
    public JButton interviewAccept_btn, interviewReject_btn, withdraw_btn;
    public JButton hiringAccept_btn, hiringReject_btn;

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                MyApplications frame = new MyApplications();
                frame.setVisible(true);
            }
        });
    }

    public MyApplications() {
    	setIconImage(Toolkit.getDefaultToolkit().getImage("icon.ico"));
        setTitle("알바한걸음 - 내 지원 내역");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 600);
        setLocation(100, 100);
        setLocationRelativeTo(null);
        setResizable(false);

        contentPane = new JPanel();
        contentPane.setBackground(Color.WHITE);
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JPanel header_pan = new JPanel();
        header_pan.setBackground(new Color(237, 231, 249));
        header_pan.setSize(964, 50);
        header_pan.setLocation(0, 0);
        header_pan.setLayout(null);
        contentPane.add(header_pan);

        JLabel title_lbl = new JLabel("알바한걸음");
        title_lbl.setFont(new Font("맑은 고딕", Font.BOLD, 20));
        title_lbl.setForeground(new Color(124, 58, 237));
        title_lbl.setSize(340, 32);
        title_lbl.setLocation(18, 8);
        header_pan.add(title_lbl);

        user_lbl = new JLabel("회원명");
        user_lbl.setSize(75, 22);
        user_lbl.setLocation(774, 15);
        header_pan.add(user_lbl);

        logout_lbl = new JLabel("로그아웃");
        logout_lbl.setSize(85, 22);
        logout_lbl.setLocation(864, 15);
        header_pan.add(logout_lbl);

        posting_btn = new JButton("공고 조회");
        posting_btn.setBackground(new Color(237, 231, 249));
        posting_btn.setSize(174, 34);
        posting_btn.setLocation(20, 70);
        contentPane.add(posting_btn);

        application_btn = new JButton("내 지원 내역");
        application_btn.setBackground(new Color(237, 231, 249));
        application_btn.setSize(174, 34);
        application_btn.setLocation(194, 70);
        contentPane.add(application_btn);

        refresh_btn = new JButton("새로고침");
        refresh_btn.setBackground(new Color(237, 231, 249));
        refresh_btn.setSize(150, 34);
        refresh_btn.setLocation(794, 70);
        contentPane.add(refresh_btn);

        JLabel list_lbl = new JLabel("내 지원 내역");
        list_lbl.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        list_lbl.setSize(600, 28);
        list_lbl.setLocation(36, 127);
        contentPane.add(list_lbl);

        JScrollPane application_scroll = new JScrollPane();
        application_scroll.setSize(668, 188);
        application_scroll.setLocation(20, 160);
        contentPane.add(application_scroll);

        application_tb = new JTable();
        application_tb.setModel(new DefaultTableModel(
            new String[] {"지원 공고 제목", "지원 상태", "지원 번호", "상세"}, 0
        ));
        application_tb.removeColumn(application_tb.getColumn("지원 번호"));
        application_tb.removeColumn(application_tb.getColumn("상세"));
        application_tb.setDefaultEditor(Object.class, null);
        application_tb.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        application_tb.setRowHeight(27);
        application_tb.setFillsViewportHeight(true);
        application_tb.setGridColor(new Color(221, 214, 254));
        application_tb.getColumnModel()
            .getColumn(0).setPreferredWidth(460);
        application_tb.getColumnModel()
            .getColumn(1).setPreferredWidth(208);
        application_scroll.setViewportView(application_tb);

        JScrollPane detail_scroll = new JScrollPane();
        detail_scroll.setSize(668, 120);
        detail_scroll.setLocation(20, 358);
        contentPane.add(detail_scroll);

        detail_txa = new JTextArea();
        detail_txa.setEditable(false);
        detail_txa.setLineWrap(true);
        detail_txa.setWrapStyleWord(true);
        detail_txa.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        detail_txa.setMargin(new Insets(5, 8, 5, 8));
        detail_scroll.setViewportView(detail_txa);

        JPanel action_pan = new JPanel();
        action_pan.setBackground(Color.WHITE);
        action_pan.setSize(256, 318);
        action_pan.setLocation(688, 160);
        action_pan.setLayout(null);
        contentPane.add(action_pan);

        JLabel action_lbl = new JLabel("선택 항목");
        action_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        action_lbl.setSize(200, 26);
        action_lbl.setLocation(16, 12);
        action_pan.add(action_lbl);

        interviewAccept_btn = new JButton("면접 수락");
        interviewAccept_btn.setBackground(new Color(237, 231, 249));
        interviewAccept_btn.setSize(224, 35);
        interviewAccept_btn.setLocation(16, 54);
        action_pan.add(interviewAccept_btn);

        interviewReject_btn = new JButton("면접 거절");
        interviewReject_btn.setBackground(new Color(237, 231, 249));
        interviewReject_btn.setSize(224, 35);
        interviewReject_btn.setLocation(16, 99);
        action_pan.add(interviewReject_btn);

        withdraw_btn = new JButton("지원 취소");
        withdraw_btn.setBackground(new Color(237, 231, 249));
        withdraw_btn.setSize(224, 35);
        withdraw_btn.setLocation(16, 144);
        action_pan.add(withdraw_btn);

        hiringAccept_btn = new JButton("입사 수락");
        hiringAccept_btn.setBackground(new Color(237, 231, 249));
        hiringAccept_btn.setSize(224, 35);
        hiringAccept_btn.setLocation(16, 189);
        hiringAccept_btn.setEnabled(false);
        action_pan.add(hiringAccept_btn);

        hiringReject_btn = new JButton("입사 거절");
        hiringReject_btn.setBackground(new Color(237, 231, 249));
        hiringReject_btn.setSize(224, 35);
        hiringReject_btn.setLocation(16, 234);
        hiringReject_btn.setEnabled(false);
        action_pan.add(hiringReject_btn);

        result_lbl = new JLabel("처리 결과 안내");
        result_lbl.setForeground(new Color(124, 58, 237));
        result_lbl.setSize(900, 24);
        result_lbl.setLocation(32, 504);
        contentPane.add(result_lbl);
    }
}