package Frame;

import java.awt.*;
import javax.swing.*;

public class JobEditor extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    private JTextField company_txf;
    private JTextField jobTitle_txf;
    private JTextField location_txf;
    private JTextField wage_txf;
    private JTextField count_txf;
    private JTextField schedule_txf;
    private JTextArea description_txa;

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                JobEditor frame = new JobEditor();
                frame.setVisible(true);
            }
        });
    }

    public JobEditor() {
    	setIconImage(Toolkit.getDefaultToolkit().getImage("icon.ico"));
        setTitle("알바한걸음 - 공고 등록·수정");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(660, 570);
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

        JLabel close_lbl = new JLabel("닫기");
        close_lbl.setHorizontalAlignment(SwingConstants.CENTER);
        close_lbl.setHorizontalTextPosition(SwingConstants.CENTER);
        close_lbl.setSize(64, 26);
        close_lbl.setLocation(573, 10);
        header_pan.add(close_lbl);

        JLabel company_lbl = new JLabel("업체명");
        company_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        company_lbl.setSize(145, 24);
        company_lbl.setLocation(48, 67);
        contentPane.add(company_lbl);

        company_txf = new JTextField();
        company_txf.setSize(416, 29);
        company_txf.setLocation(167, 67);
        contentPane.add(company_txf);

        JLabel jobTitle_lbl = new JLabel("공고 제목");
        jobTitle_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        jobTitle_lbl.setSize(145, 24);
        jobTitle_lbl.setLocation(48, 107);
        contentPane.add(jobTitle_lbl);

        jobTitle_txf = new JTextField();
        jobTitle_txf.setSize(416, 29);
        jobTitle_txf.setLocation(167, 107);
        contentPane.add(jobTitle_txf);

        JLabel location_lbl = new JLabel("근무 지역");
        location_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        location_lbl.setSize(145, 24);
        location_lbl.setLocation(48, 147);
        contentPane.add(location_lbl);

        location_txf = new JTextField();
        location_txf.setSize(416, 29);
        location_txf.setLocation(167, 147);
        contentPane.add(location_txf);

        JLabel wage_lbl = new JLabel("시급");
        wage_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        wage_lbl.setSize(145, 24);
        wage_lbl.setLocation(48, 187);
        contentPane.add(wage_lbl);

        wage_txf = new JTextField();
        wage_txf.setSize(379, 29);
        wage_txf.setLocation(167, 187);
        contentPane.add(wage_txf);

        JLabel won_lbl = new JLabel("원");
        won_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        won_lbl.setSize(22, 24);
        won_lbl.setLocation(558, 187);
        contentPane.add(won_lbl);

        JLabel count_lbl = new JLabel("모집 인원");
        count_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        count_lbl.setSize(145, 24);
        count_lbl.setLocation(48, 227);
        contentPane.add(count_lbl);

        count_txf = new JTextField();
        count_txf.setSize(379, 29);
        count_txf.setLocation(167, 227);
        contentPane.add(count_txf);

        JLabel person_lbl = new JLabel("명");
        person_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        person_lbl.setSize(22, 24);
        person_lbl.setLocation(558, 227);
        contentPane.add(person_lbl);

        JLabel schedule_lbl = new JLabel("근무 요일·시간");
        schedule_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        schedule_lbl.setSize(145, 24);
        schedule_lbl.setLocation(48, 267);
        contentPane.add(schedule_lbl);

        schedule_txf = new JTextField();
        schedule_txf.setSize(416, 29);
        schedule_txf.setLocation(167, 267);
        contentPane.add(schedule_txf);

        JLabel description_lbl = new JLabel("업무 설명");
        description_lbl.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        description_lbl.setSize(145, 24);
        description_lbl.setLocation(48, 311);
        contentPane.add(description_lbl);

        JScrollPane description_scroll = new JScrollPane();
        description_scroll.setSize(416, 125);
        description_scroll.setLocation(167, 309);
        contentPane.add(description_scroll);

        JLabel result_lbl = new JLabel("입력 오류 및 저장 결과 안내");
        result_lbl.setForeground(new Color(124, 58, 237));
        result_lbl.setSize(416, 22);
        result_lbl.setLocation(167, 444);
        contentPane.add(result_lbl);

        JButton save_btn = new JButton("저장");
        save_btn.setBackground(new Color(124, 58, 237));
        save_btn.setForeground(Color.WHITE);
        save_btn.setSize(85, 32);
        save_btn.setLocation(399, 476);
        contentPane.add(save_btn);

        JButton cancel_btn = new JButton("취소");
        cancel_btn.setBackground(new Color(237, 231, 249));
        cancel_btn.setSize(85, 32);
        cancel_btn.setLocation(498, 476);
        contentPane.add(cancel_btn);
        
                description_txa = new JTextArea();
                description_txa.setBounds(169, 313, 414, 123);
                contentPane.add(description_txa);
                description_txa.setLineWrap(true);
                description_txa.setWrapStyleWord(true);
    }
}