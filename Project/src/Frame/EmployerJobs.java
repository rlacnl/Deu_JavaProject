package Frame;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class EmployerJobs extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    public JTable job_tb;
    public JTextArea detail_txa;

    public JLabel user_lbl, logout_lbl, status_lbl, count_lbl, pending_lbl, result_lbl;
    public JButton jobs_btn, applicants_btn, refresh_btn, register_btn, edit_btn, status_btn, manage_btn, confirm_btn, cancel_btn;

    public static void main(String[] args) {
        Function.LoginFunctions.main(args);
    }

    public EmployerJobs() {
    	setIconImage(Toolkit.getDefaultToolkit().getImage("icon.ico"));
        setTitle("알바한걸음 - 내 공고 관리");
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

        JLabel listTitle_lbl = new JLabel("내가 등록한 공고 목록");
        listTitle_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        listTitle_lbl.setSize(645, 24);
        listTitle_lbl.setLocation(20, 134);
        contentPane.add(listTitle_lbl);

        refresh_btn = new JButton("새로고침");
        refresh_btn.setBackground(new Color(237, 231, 249));
        refresh_btn.setSize(134, 30);
        refresh_btn.setLocation(794, 130);
        contentPane.add(refresh_btn);

        JScrollPane job_scroll = new JScrollPane();
        job_scroll.setSize(414, 282);
        job_scroll.setLocation(32, 195);
        contentPane.add(job_scroll);

        job_tb = new JTable();
        job_tb.setModel(new DefaultTableModel(
            new String[] {"공고 제목", "모집 상태", "번호", "상세", "모집", "확정", "대기", "지원 여부"}, 0
        ) {
            private static final long serialVersionUID = 1L;
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        job_tb.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        while (job_tb.getColumnCount() > 2) {
            job_tb.removeColumn(job_tb.getColumnModel().getColumn(2));
        }
        job_tb.setRowHeight(30);
        job_tb.setFillsViewportHeight(true);
        job_tb.setGridColor(new Color(221, 214, 254));
        job_scroll.setViewportView(job_tb);

        JPanel detail_pan = new JPanel();
        detail_pan.setBackground(Color.WHITE);
        detail_pan.setSize(461, 306);
        detail_pan.setLocation(483, 183);
        detail_pan.setLayout(null);
        contentPane.add(detail_pan);

        JLabel detail_lbl = new JLabel("선택한 공고 상세");
        detail_lbl.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        detail_lbl.setSize(410, 28);
        detail_lbl.setLocation(22, 15);
        detail_pan.add(detail_lbl);

        JScrollPane detail_scroll = new JScrollPane();
        detail_scroll.setSize(417, 118);
        detail_scroll.setLocation(22, 55);
        detail_pan.add(detail_scroll);

        detail_txa = new JTextArea();
        detail_txa.setEditable(false);
        detail_txa.setLineWrap(true);
        detail_txa.setWrapStyleWord(true);
        detail_scroll.setViewportView(detail_txa);

        status_lbl = new JLabel("모집 상태: —");
        status_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        status_lbl.setSize(410, 24);
        status_lbl.setLocation(22, 183);
        detail_pan.add(status_lbl);

        count_lbl =
            new JLabel("모집 인원: — / 채용 확정 인원: —");
        count_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        count_lbl.setSize(410, 24);
        count_lbl.setLocation(22, 219);
        detail_pan.add(count_lbl);

        pending_lbl = new JLabel("입사 응답 대기 인원: —");
        pending_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        pending_lbl.setSize(410, 24);
        pending_lbl.setLocation(22, 255);
        detail_pan.add(pending_lbl);

        register_btn = new JButton("공고 등록");
        register_btn.setBackground(new Color(124, 58, 237));
        register_btn.setForeground(Color.WHITE);
        register_btn.setSize(212, 36);
        register_btn.setLocation(20, 503);
        contentPane.add(register_btn);

        edit_btn = new JButton("수정");
        edit_btn.setBackground(new Color(237, 231, 249));
        edit_btn.setSize(212, 36);
        edit_btn.setLocation(252, 503);
        contentPane.add(edit_btn);

        status_btn = new JButton("마감·재개");
        status_btn.setBackground(new Color(237, 231, 249));
        status_btn.setSize(212, 36);
        status_btn.setLocation(484, 503);
        contentPane.add(status_btn);

        manage_btn = new JButton("지원자 관리");
        manage_btn.setBackground(new Color(237, 231, 249));
        manage_btn.setSize(212, 36);
        manage_btn.setLocation(716, 503);
        contentPane.add(manage_btn);

        result_lbl = new JLabel(
            "처리 안내: 완료 / 입력 오류 / 상태 변경 / 저장 실패"
        );
        result_lbl.setForeground(new Color(124, 58, 237));
        result_lbl.setSize(684, 24);
        result_lbl.setLocation(32, 570);
        contentPane.add(result_lbl);

        confirm_btn = new JButton("확인");
        confirm_btn.setBackground(new Color(124, 58, 237));
        confirm_btn.setForeground(Color.WHITE);
        confirm_btn.setSize(96, 28);
        confirm_btn.setLocation(724, 568);
        contentPane.add(confirm_btn);

        cancel_btn = new JButton("취소");
        cancel_btn.setBackground(new Color(237, 231, 249));
        cancel_btn.setSize(96, 28);
        cancel_btn.setLocation(832, 568);
        contentPane.add(cancel_btn);
    }
}
