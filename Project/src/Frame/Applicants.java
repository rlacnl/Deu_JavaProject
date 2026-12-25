package Frame;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Applicants extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    public JTable applicant_tb;
    public JTextArea detail_txa;
    public JTextField interviewAt_txf;
    public JTextField interviewPlace_txf;
    public JTextField startDate_txf;

    public JLabel user_lbl, logout_lbl, status_lbl, result_lbl;
    public JButton jobs_btn, applicants_btn, search_btn, propose_btn, complete_btn, offer_btn, reject_btn;
    public JComboBox<String> job_cb;

    public static void main(String[] args) {
        Function.LoginFunctions.main(args);
    }

    public Applicants() {
    	setIconImage(Toolkit.getDefaultToolkit().getImage("icon.ico"));
        setTitle("알바한걸음 - 지원자 관리");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 660);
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

        jobs_btn = new JButton("내 공고 관리");
        jobs_btn.setBackground(new Color(237, 231, 249));
        jobs_btn.setSize(174, 34);
        jobs_btn.setLocation(20, 70);
        contentPane.add(jobs_btn);

        applicants_btn = new JButton("지원자 관리");
        applicants_btn.setBackground(new Color(237, 231, 249));
        applicants_btn.setSize(174, 34);
        applicants_btn.setLocation(194, 70);
        contentPane.add(applicants_btn);

        job_cb = new JComboBox<String>(
            new String[] {"내 공고 선택"}
        );
        job_cb.setSize(724, 42);
        job_cb.setLocation(20, 123);
        contentPane.add(job_cb);

        search_btn = new JButton("조회");
        search_btn.setBackground(new Color(237, 231, 249));
        search_btn.setSize(184, 42);
        search_btn.setLocation(760, 123);
        contentPane.add(search_btn);

        JLabel list_lbl = new JLabel("선택한 공고의 지원자 목록");
        list_lbl.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        list_lbl.setSize(410, 26);
        list_lbl.setLocation(36, 198);
        contentPane.add(list_lbl);

        JScrollPane applicant_scroll = new JScrollPane();
        applicant_scroll.setSize(414, 238);
        applicant_scroll.setLocation(32, 237);
        contentPane.add(applicant_scroll);

        applicant_tb = new JTable();
        applicant_tb.setModel(new DefaultTableModel(
            new String[] {"이름", "지원 상태", "지원 번호", "상세"}, 0
        ) {
            private static final long serialVersionUID = 1L;
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        applicant_tb.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        while (applicant_tb.getColumnCount() > 2) {
            applicant_tb.removeColumn(applicant_tb.getColumnModel().getColumn(2));
        }
        applicant_tb.setRowHeight(30);
        applicant_tb.setFillsViewportHeight(true);
        applicant_tb.setGridColor(new Color(221, 214, 254));
        applicant_scroll.setViewportView(applicant_tb);

        JPanel detail_pan = new JPanel();
        detail_pan.setBackground(Color.WHITE);
        detail_pan.setSize(461, 304);
        detail_pan.setLocation(483, 183);
        detail_pan.setLayout(null);
        contentPane.add(detail_pan);

        JLabel detail_lbl = new JLabel("선택한 지원자 상세");
        detail_lbl.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        detail_lbl.setSize(420, 28);
        detail_lbl.setLocation(21, 14);
        detail_pan.add(detail_lbl);

        JScrollPane detail_scroll = new JScrollPane();
        detail_scroll.setSize(420, 44);
        detail_scroll.setLocation(21, 51);
        detail_pan.add(detail_scroll);

        detail_txa = new JTextArea();
        detail_txa.setEditable(false);
        detail_txa.setLineWrap(true);
        detail_txa.setWrapStyleWord(true);
        detail_scroll.setViewportView(detail_txa);

        status_lbl = new JLabel("지원 상태: —");
        status_lbl.setSize(420, 22);
        status_lbl.setLocation(21, 99);
        detail_pan.add(status_lbl);

        JLabel interviewAt_lbl = new JLabel("면접 일시");
        interviewAt_lbl.setSize(112, 24);
        interviewAt_lbl.setLocation(21, 127);
        detail_pan.add(interviewAt_lbl);

        interviewAt_txf = new JTextField();
        interviewAt_txf.setSize(296, 32);
        interviewAt_txf.setLocation(145, 124);
        detail_pan.add(interviewAt_txf);

        JLabel interviewPlace_lbl = new JLabel("면접 장소");
        interviewPlace_lbl.setSize(112, 24);
        interviewPlace_lbl.setLocation(21, 171);
        detail_pan.add(interviewPlace_lbl);

        interviewPlace_txf = new JTextField();
        interviewPlace_txf.setSize(296, 32);
        interviewPlace_txf.setLocation(145, 168);
        detail_pan.add(interviewPlace_txf);

        JLabel startDate_lbl = new JLabel("출근 예정일");
        startDate_lbl.setSize(112, 24);
        startDate_lbl.setLocation(21, 215);
        detail_pan.add(startDate_lbl);

        startDate_txf = new JTextField();
        startDate_txf.setSize(296, 32);
        startDate_txf.setLocation(145, 212);
        detail_pan.add(startDate_txf);

        JLabel dateGuide_lbl =
            new JLabel("면접 예시  2027-03-02 14:00      출근일 예시  2027-03-04");
        dateGuide_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        dateGuide_lbl.setSize(420, 22);
        dateGuide_lbl.setLocation(21, 266);
        detail_pan.add(dateGuide_lbl);

        propose_btn = new JButton("면접 제안");
        propose_btn.setBackground(new Color(237, 231, 249));
        propose_btn.setSize(135, 36);
        propose_btn.setLocation(354, 503);
        contentPane.add(propose_btn);

        complete_btn = new JButton("면접 완료");
        complete_btn.setBackground(new Color(237, 231, 249));
        complete_btn.setSize(135, 36);
        complete_btn.setLocation(499, 503);
        complete_btn.setEnabled(false);
        contentPane.add(complete_btn);

        offer_btn = new JButton("최종 합격");
        offer_btn.setBackground(new Color(124, 58, 237));
        offer_btn.setForeground(Color.WHITE);
        offer_btn.setSize(135, 36);
        offer_btn.setLocation(644, 503);
        contentPane.add(offer_btn);

        reject_btn = new JButton("불합격");
        reject_btn.setBackground(new Color(237, 231, 249));
        reject_btn.setSize(135, 36);
        reject_btn.setLocation(789, 503);
        contentPane.add(reject_btn);

        result_lbl = new JLabel("처리 결과 안내");
        result_lbl.setForeground(new Color(124, 58, 237));
        result_lbl.setSize(900, 24);
        result_lbl.setLocation(32, 570);
        contentPane.add(result_lbl);
    }
}
