package Function;

import DB.Db_driver;
import Frame.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainFunctions {

    private final Main main;
    private final DefaultTableModel model;
    private int memberId, memberRole = -1, requestedMemberId;
    private int selectedRow = -1;
    private boolean started, busy, restoringSelection;

    // 테이블과 이벤트를 연결하고 처음 공고를 불러옴
    public MainFunctions(Main main) {
        this.main = main;
        model = new DefaultTableModel(new String[] {"공고 번호", "공고 제목", "근무 지역", "상세"}, 0) {
            private static final long serialVersionUID = 1L;
            // 공고 목록을 직접 수정하지 못하게 함
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = main.getJobTable();
        table.setModel(model);
        table.removeColumn(table.getColumnModel().getColumn(3));
        table.removeColumn(table.getColumnModel().getColumn(0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setPreferredWidth(180);
        table.getColumnModel().getColumn(1).setPreferredWidth(110);
        bindEvents();
        displayMember(0, "", -1);
        // Main(int memberId)의 회원 번호를 받은 뒤 최초 조회함
        SwingUtilities.invokeLater(() -> { started = true; searchJobs(); });
    }

    // 버튼, 라벨, 공고 선택에 기능을 연결함
    private void bindEvents() {
        main.getSearchButton().addActionListener(e -> searchJobs());
        main.getSearchField().addActionListener(e -> searchJobs());
        main.getPostingButton().addActionListener(e -> {
            if (busy || !confirmDraft()) return;
            main.getRegionCombo().setSelectedItem("전체");
            main.getSearchField().setText("");
            searchJobs();
        });
        main.getApplyButton().addActionListener(e -> applyJob());
        main.getApplicationButton().addActionListener(e -> {
            if (busy) return;
            if (memberId > 0 && memberRole != 0) { setResult("구직자만 이용할 수 있습니다."); return; }
            if (confirmDraft()) {
                if (memberId == 0) loginRequired();
                else openFrame(new MyApplications());
            }
        });
        main.getJobTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !busy && !restoringSelection) showJobDetail();
        });
        onClick(main.getJoinLabel(), () -> {
            if (!busy && memberId == 0 && confirmDraft()) openFrame(new SignUp());
        });
        onClick(main.getLoginLabel(), () -> {
            if (busy || !confirmDraft()) return;
            if (memberId == 0) openFrame(new Login(this::setLoginMember));
            else { requestedMemberId = 0; displayMember(0, "", -1); searchJobs(); }
        });
        main.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        main.addWindowListener(new WindowAdapter() {
            // 처리 중인지 확인하고 창을 닫음
            public void windowClosing(WindowEvent e) {
                if (busy) setResult("처리 중입니다. 잠시 기다려 주세요.");
                else if (confirmDraft()) main.dispose();
            }
        });
    }

    // 로그인한 회원 번호를 받아 메인 화면을 갱신함
    public void setLoginMember(int id) {
        requestedMemberId = Math.max(0, id);
        if (busy) return;
        main.getIntroduction().setText("");
        if (started) searchJobs();
    }

    // 로그인 상태에 맞게 회원명과 자기소개 영역을 바꿈
    private void displayMember(int id, String name, int role) {
        memberId = id;
        memberRole = role;
        main.getJoinLabel().setText(id == 0 ? "회원가입" : name);
        main.getJoinLabel().setToolTipText(id == 0 ? null : name);
        main.getLoginLabel().setText(id == 0 ? "로그인" : "로그아웃");
        main.getIntroductionLabel().setVisible(true);
        main.getIntroductionScroll().setVisible(true);
        boolean applicant = id > 0 && role == 0;
        main.getIntroduction().setEditable(applicant && !busy);
        main.getIntroduction().setText(applicant ? ""
            : id == 0 ? "로그인 후 이용할 수 있습니다." : "구직자만 지원할 수 있습니다.");
    }

    // 검색 조건을 확인하고 조회 결과를 목록에 표시함
    public void searchJobs() {
        if (busy) return;
        String region = String.valueOf(main.getRegionCombo().getSelectedItem());
        String keyword = main.getSearchField().getText().trim();
        if (keyword.codePointCount(0, keyword.length()) > 100) {
            setResult("검색어는 100자까지 입력해 주세요."); return;
        }
        if (!confirmDraft()) return;
        selectedRow = -1;
        model.setRowCount(0);
        main.getDetail().setText("");
        int id = requestedMemberId;
        runTask("공고를 조회하고 있습니다.", "공고 조회에 실패했습니다. 다시 검색해 주세요.",
            () -> readPage(region, keyword, id), page -> {
                displayMember(page.memberId, page.name, page.role);
                if (requestedMemberId == id) requestedMemberId = page.memberId;
                for (Object[] row : page.rows) model.addRow(row);
                setResult(page.memberMissing ? "회원 정보를 확인할 수 없어 로그아웃했습니다."
                    : page.rows.isEmpty() ? "검색 결과가 없습니다."
                    : "공고 " + page.rows.size() + "건을 조회했습니다.");
            });
    }

    // 회원 정보와 조건에 맞는 모집 공고를 DB에서 가져옴
    private Page readPage(String region, String keyword, int id) throws SQLException {
        Page page = new Page();
        if (id > 0) {
            try (PreparedStatement ps = prepare("SELECT name, role FROM member WHERE member_id = ?", id);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt("role") >= 0 && rs.getInt("role") <= 2) {
                    page.memberId = id; page.name = rs.getString("name"); page.role = rs.getInt("role");
                } else page.memberMissing = true;
            }
        }
        String sql = "SELECT j.* FROM job_posting j WHERE j.status = 0 "
            + "AND (? = '전체' OR j.location LIKE ? ESCAPE '!' OR j.location LIKE ? ESCAPE '!') "
            + "AND j.title LIKE ? ESCAPE '!' "
            + "AND (SELECT COUNT(*) FROM hiring h JOIN application a ON h.application_id = a.application_id "
            + "WHERE a.job_id = j.job_id AND h.status = 1) < j.recruitment_count "
            + "ORDER BY j.created_at DESC, j.job_id DESC";
        try (PreparedStatement ps = prepare(sql, region, pattern(region), pattern(fullRegion(region)), pattern(keyword));
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String detail = "업체명: " + rs.getString("company_name") + "\n"
                    + "공고 제목: " + rs.getString("title") + "\n"
                    + "근무 지역: " + rs.getString("location") + "\n"
                    + "시급: " + rs.getInt("hourly_wage") + "원\n"
                    + "근무 요일·시간: " + rs.getString("work_schedule") + "\n"
                    + "모집 인원: " + rs.getInt("recruitment_count") + "명\n\n"
                    + "업무 설명\n" + rs.getString("description");
                page.rows.add(new Object[] {rs.getInt("job_id"), rs.getString("title"), rs.getString("location"), detail});
            }
        }
        return page;
    }

    // 선택한 공고의 상세 내용을 보여줌
    public void showJobDetail() {
        if (busy) return;
        int row = main.getJobTable().getSelectedRow();
        if (row == selectedRow) return;
        if (!confirmDraft()) {
            restoringSelection = true;
            if (selectedRow >= 0) main.getJobTable().setRowSelectionInterval(selectedRow, selectedRow);
            else main.getJobTable().clearSelection();
            restoringSelection = false;
            return;
        }
        selectedRow = row;
        main.getDetail().setText(row < 0 ? "" : String.valueOf(model.getValueAt(modelRow(), 3)));
        main.getDetail().setCaretPosition(0);
    }

    // 로그인과 입력 내용을 확인한 뒤 지원을 요청함
    public void applyJob() {
        if (busy) return;
        if (memberId == 0) { loginRequired(); return; }
        if (memberRole != 0) { setResult("구직자만 지원할 수 있습니다."); return; }
        if (modelRow() < 0) { setResult("지원할 공고를 선택해 주세요."); return; }
        String introduction = main.getIntroduction().getText().trim();
        if (!validIntroduction(introduction)) {
            setResult("자기소개를 1~500자로 입력해 주세요."); main.getIntroduction().requestFocusInWindow(); return;
        }
        int jobId = ((Number) model.getValueAt(modelRow(), 0)).intValue();
        String title = String.valueOf(model.getValueAt(modelRow(), 1));
        if (!confirm(title + " 공고에 지원하시겠습니까?")) return;
        runTask("지원을 처리하고 있습니다.", "지원 결과를 확인하지 못했습니다. 내 지원 내역을 확인해 주세요.",
            () -> { saveApplication(jobId, introduction); return true; }, saved -> {
                main.getIntroduction().setText(""); setResult("지원이 완료되었습니다.");
            });
    }

    // 공고 상태와 중복 지원을 확인하고 저장함 실패하면 롤백함
    private void saveApplication(int jobId, String introduction) throws SQLException {
        require(validIntroduction(introduction), "자기소개를 1~500자로 입력해 주세요.");
        Connection con = connection();
        boolean originalAutoCommit = con.getAutoCommit();
        con.setAutoCommit(false);
        try {
            int limit;
            try (PreparedStatement ps = prepare("SELECT status, recruitment_count FROM job_posting WHERE job_id = ? FOR UPDATE", jobId);
                 ResultSet rs = ps.executeQuery()) {
                require(rs.next(), "공고가 존재하지 않습니다.");
                require(rs.getInt("status") == 0, "마감되었거나 숨김 처리된 공고입니다.");
                limit = rs.getInt("recruitment_count");
            }
            require(number("SELECT role FROM member WHERE member_id = ?", memberId) == 0, "구직자만 지원할 수 있습니다.");
            require(number("SELECT COUNT(*) FROM application WHERE job_id = ? AND applicant_id = ?", jobId, memberId) == 0,
                "이미 지원한 공고입니다. 취소·불합격 후에도 재지원할 수 없습니다.");
            require(number("SELECT COUNT(*) FROM hiring h JOIN application a ON h.application_id = a.application_id "
                + "WHERE a.job_id = ? AND h.status = 1", jobId) < limit, "채용 정원이 찬 공고입니다.");
            try (PreparedStatement ps = prepare("INSERT INTO application "
                    + "(job_id, applicant_id, introduction, status, applied_at, updated_at) "
                    + "VALUES (?, ?, ?, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)", jobId, memberId, introduction)) {
                ps.executeUpdate();
            }
            con.commit();
        } catch (SQLException e) {
            try { con.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
            throw e;
        } finally {
            try { con.setAutoCommit(originalAutoCommit); }
            catch (SQLException e) { try { con.close(); } catch (SQLException close) { e.addSuppressed(close); } }
        }
    }

    // DB 작업은 별도 스레드에서 실행하고 결과는 화면에 반영함
    private <T> void runTask(String waiting, String failure, Callable<T> task, Consumer<T> display) {
        int loginRequest = requestedMemberId;
        setBusy(true);
        setResult(waiting);
        new SwingWorker<T, Void>() {
            // 화면이 멈추지 않도록 DB 작업을 따로 실행함
            protected T doInBackground() throws Exception { return task.call(); }
            // 작업 결과를 확인하고 화면에 성공 여부를 표시함
            protected void done() {
                try {
                    T result = get();
                    setBusy(false);
                    display.accept(result);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); setBusy(false); setResult(failure);
                } catch (ExecutionException e) {
                    setBusy(false);
                    Throwable cause = e.getCause();
                    if (cause instanceof SQLException && "45000".equals(((SQLException) cause).getSQLState())) setResult(cause.getMessage());
                    else if (cause instanceof SQLException && ((SQLException) cause).getErrorCode() == 1062) setResult("이미 지원한 공고입니다.");
                    else setResult(failure);
                } finally {
                    if (requestedMemberId != loginRequest && requestedMemberId != memberId) setLoginMember(requestedMemberId);
                }
            }
        }.execute();
    }

    // 처리 중에는 중복 입력과 버튼 클릭을 막음
    private void setBusy(boolean value) {
        busy = value;
        JComponent[] controls = {main.getSearchButton(), main.getPostingButton(), main.getApplyButton(),
            main.getApplicationButton(), main.getSearchField(), main.getRegionCombo(), main.getJobTable()};
        for (JComponent control : controls) control.setEnabled(!value);
        main.getIntroduction().setEditable(!value && memberId > 0 && memberRole == 0);
    }

    // 사용할 DB 연결을 확인하고 연결이 없으면 다시 연결함
    private Connection connection() throws SQLException {
        if (Db_driver.con == null || Db_driver.con.isClosed()) new Db_driver();
        require(Db_driver.con != null && !Db_driver.con.isClosed(), "DB 연결에 실패했습니다. 다시 검색해 주세요.");
        return Db_driver.con;
    }

    // SQL에 전달할 값을 넣고 실행 제한 시간을 설정함
    private PreparedStatement prepare(String sql, Object... values) throws SQLException {
        PreparedStatement ps = connection().prepareStatement(sql);
        try {
            ps.setQueryTimeout(10);
            for (int i = 0; i < values.length; i++) ps.setObject(i + 1, values[i]);
            return ps;
        } catch (SQLException e) {
            try { ps.close(); } catch (SQLException close) { e.addSuppressed(close); }
            throw e;
        }
    }

    // 조회 결과의 첫 번째 숫자 값을 가져옴
    private int number(String sql, Object... values) throws SQLException {
        try (PreparedStatement ps = prepare(sql, values); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : -1;
        }
    }

    // 조건을 만족하지 않으면 안내 문구와 함께 처리를 중단함
    private void require(boolean condition, String message) throws SQLException {
        if (!condition) throw new SQLException(message, "45000");
    }

    // 자기소개가 비어 있지 않고 500자 이내인지 확인함
    private boolean validIntroduction(String text) {
        return text != null && !text.isBlank() && text.codePointCount(0, text.length()) <= 500;
    }

    // 검색어의 %, _, !를 일반 문자로 검색할 수 있게 바꿈
    private String pattern(String text) {
        return "%" + text.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }

    // 줄여 쓴 지역명도 정식 지역명으로 검색되게 함
    private String fullRegion(String region) {
        return Map.of("충북", "충청북", "충남", "충청남", "전북", "전라북",
            "전남", "전라남", "경북", "경상북", "경남", "경상남").getOrDefault(region, region);
    }

    // 화면에서 선택한 행을 테이블 데이터의 행 번호로 바꿈
    private int modelRow() {
        int row = main.getJobTable().getSelectedRow();
        return row < 0 ? -1 : main.getJobTable().convertRowIndexToModel(row);
    }

    // 확인 창을 띄우고 사용자가 예를 눌렀는지 반환함
    protected boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(main, message, "확인", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    // 작성 중인 자기소개를 지워도 되는지 확인함
    private boolean confirmDraft() {
        if (memberId == 0 || memberRole != 0 || main.getIntroduction().getText().isEmpty()) return true;
        if (!confirm("작성 중인 자기소개를 지울까요?")) return false;
        main.getIntroduction().setText("");
        return true;
    }

    // 라벨을 클릭하면 지정한 기능이 실행되게 함
    private void onClick(JLabel label, Runnable action) {
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        label.addMouseListener(new MouseAdapter() { public void mouseClicked(MouseEvent e) { action.run(); } });
    }

    // 로그인이 필요하다는 안내를 띄운 뒤 로그인 화면을 엶
    protected void loginRequired() {
        JOptionPane.showMessageDialog(main, "로그인 후 이용할 수 있습니다.", "로그인 안내", JOptionPane.INFORMATION_MESSAGE);
        openFrame(new Login(this::setLoginMember));
    }

    // 다른 화면을 열고 메인은 잠시 숨김
    private void openFrame(JFrame next) {
        if (!(next instanceof Login)) next.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        wireReturn(next.getContentPane(), next);
        next.addWindowListener(new WindowAdapter() {
            // 다른 화면이 닫히면 메인 화면으로 돌아옴
            public void windowClosed(WindowEvent e) {
                for (Window window : Window.getWindows()) {
                    if (window instanceof Main && window != main && window.isVisible()) { main.dispose(); return; }
                }
                main.setVisible(true);
            }
        });
        next.setLocationRelativeTo(main);
        next.setVisible(true);
        main.setVisible(false);
    }

    // 열린 화면의 취소 버튼과 닫기 라벨에 닫기 동작을 연결함
    private void wireReturn(Container parent, JFrame child) {
        for (Component component : parent.getComponents()) {
            if (component instanceof JButton) {
                JButton button = (JButton) component;
                if ("취소".equals(button.getText()) && button.getActionListeners().length == 0)
                    button.addActionListener(e -> child.dispose());
            } else if (component instanceof JLabel && "닫기".equals(((JLabel) component).getText())) {
                JLabel label = (JLabel) component;
                if (label.getMouseListeners().length == 0) onClick(label, child::dispose);
            }
            if (component instanceof Container) wireReturn((Container) component, child);
        }
    }

    // 처리 결과를 하단 안내 문구와 툴팁에 표시함
    private void setResult(String text) {
        String message = text + (memberId == 0 ? "  지원은 로그인 후 이용해 주세요." : "");
        main.getResultLabel().setText(message);
        main.getResultLabel().setToolTipText(message);
    }

    private static class Page {
        int memberId, role = -1;
        String name = "";
        boolean memberMissing;
        final List<Object[]> rows = new ArrayList<Object[]>();
    }
}
