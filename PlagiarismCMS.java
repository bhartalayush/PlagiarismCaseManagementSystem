import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

// simple plagiarism cms for dbms project
// cz yeah this is wut we do
public class PlagiarismCMS {

    // db login stuff
    static final String DB_URL  = "jdbc:mysql://localhost:3306/plagiarism_db";
    static final String DB_USER = "root";
    static final String DB_PASS = "root";

    // colors
    static final Color C_BG      = new Color(245, 245, 245);
    static final Color C_PANEL   = new Color(255, 255, 255);
    static final Color C_HEADER  = new Color(33,  90,  168);
    static final Color C_HDR_T   = Color.WHITE;
    static final Color C_BTN     = new Color(33,  90,  168);
    static final Color C_BTN_T   = Color.WHITE;
    static final Color C_ROW_ALT = new Color(235, 242, 255);
    static final Color C_TEXT    = new Color(30,  30,  30);
    static final Color C_MUTED   = new Color(100, 100, 100);
    static final Color C_BORDER  = new Color(200, 200, 200);
    
    // status colors
    static final Color S_REPORTED  = new Color(59,  130, 246);
    static final Color S_SCRUTINY  = new Color(217, 119,   6);
    static final Color S_DETECTED  = new Color(185,  28,  28);
    static final Color S_DISMISSED = new Color(22,  163,  74);
    static final Color S_CLOSED    = new Color(107, 114, 128);

    static Connection conn;
    static int    loggedUserId;
    static String loggedUsername;
    static String loggedRole;

    // main entry point
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            // database connection
            try {
                conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                    "Could not connect to database.\n\n" + e.getMessage() +
                    "\n\nCheck DB_URL / DB_USER / DB_PASS at the top of the source file.",
                    "Database Connection Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            showLogin();
        });
    }

    // login window
    static void showLogin() {
        JFrame f = new JFrame("Plagiarism CMS -- Login");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(380, 320);
        f.setLocationRelativeTo(null);
        f.setResizable(false);
        f.getContentPane().setBackground(C_BG);

        JPanel header = new JPanel();
        header.setBackground(C_HEADER);
        header.setPreferredSize(new Dimension(0, 56));
        JLabel hLbl = new JLabel("Plagiarism Case Management System");
        hLbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        hLbl.setForeground(C_HDR_T);
        header.add(hLbl);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(C_BG);
        form.setBorder(new EmptyBorder(22, 40, 22, 40));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1; g.gridx = 0;

        JTextField   uField = new JTextField();    styleField(uField);
        JPasswordField pField = new JPasswordField(); styleField(pField);
        JButton loginBtn = makeBtn("Login");
        JLabel  errLbl   = new JLabel(" ");
        errLbl.setForeground(Color.RED);
        errLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        errLbl.setHorizontalAlignment(SwingConstants.CENTER);

        g.gridy=0; g.insets=new Insets(0,0,4,0);  form.add(lbl("Username"), g);
        g.gridy=1; g.insets=new Insets(0,0,12,0); form.add(uField, g);
        g.gridy=2; g.insets=new Insets(0,0,4,0);  form.add(lbl("Password"), g);
        g.gridy=3; g.insets=new Insets(0,0,18,0); form.add(pField, g);
        g.gridy=4; g.insets=new Insets(0,0,6,0);  form.add(loginBtn, g);
        g.gridy=5; g.insets=new Insets(0,0,0,0);  form.add(errLbl, g);

        f.add(header, BorderLayout.NORTH);
        f.add(form,   BorderLayout.CENTER);
        f.setVisible(true);

        ActionListener doLogin = e -> {
            String user = uField.getText().trim();
            String pass = new String(pField.getPassword());
            // check username and password in db
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "SELECT u.user_id, u.username, r.role_name " +
                    "FROM   Users u " +
                    "JOIN   Roles r ON u.role_id = r.role_id " +
                    "WHERE  u.username = ? AND u.password = ?");
                ps.setString(1, user); ps.setString(2, pass);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    loggedUserId   = rs.getInt("user_id");
                    loggedUsername = rs.getString("username");
                    loggedRole     = rs.getString("role_name");
                    f.dispose();
                    if ("Admin".equals(loggedRole)) showAdminDashboard();
                    else                            showStudentDashboard();
                } else {
                    errLbl.setText("Incorrect username or password.");
                }
            } catch (SQLException ex) { errLbl.setText("DB error: " + ex.getMessage()); }
        };
        loginBtn.addActionListener(doLogin);
        pField.addActionListener(doLogin);
    }

    // admin dashboard view
    static void showAdminDashboard() {
        JFrame f = new JFrame("Plagiarism CMS -- Admin (" + loggedUsername + ")");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(1000, 640);
        f.setLocationRelativeTo(null);
        f.getContentPane().setBackground(C_BG);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(C_HEADER);
        topBar.setBorder(new EmptyBorder(10, 16, 10, 16));
        JLabel titleLbl = new JLabel("Plagiarism CMS  --  Admin Dashboard");
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        titleLbl.setForeground(C_HDR_T);
        JButton logoutBtn = makeBtn("Logout");
        logoutBtn.setPreferredSize(new Dimension(90, 30));
        logoutBtn.addActionListener(e -> { f.dispose(); showLogin(); });
        topBar.add(titleLbl, BorderLayout.WEST);
        topBar.add(logoutBtn, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabs.setBackground(C_BG);

        tabs.addTab("All Cases",           buildCasesTab(null));
        tabs.addTab("Reported",            buildCasesTab("Reported"));
        tabs.addTab("Under Scrutiny",      buildCasesTab("Under Scrutiny"));
        tabs.addTab("Plagiarism Detected", buildCasesTab("Plagiarism Detected"));
        tabs.addTab("Case Dismissed",      buildCasesTab("Case Dismissed"));
        tabs.addTab("Closed",              buildCasesTab("Closed"));
        tabs.addTab("Statistics",          buildStatsTab());
        tabs.addTab("Users",               buildUsersTab());

        f.add(topBar, BorderLayout.NORTH);
        f.add(tabs,   BorderLayout.CENTER);
        f.setVisible(true);
    }

    // case tab view
    static JPanel buildCasesTab(String statusFilter) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(C_BG);
        p.setBorder(new EmptyBorder(12, 14, 12, 14));

        String[] cols = {"ID", "Student", "Email", "Subject", "Reported", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table);
        table.getColumnModel().getColumn(5).setCellRenderer(statusRenderer());

        // get cases from database
        Runnable load = () -> {
            model.setRowCount(0);
            try {
                String sql =
                    "SELECT c.case_id, u.username, u.email, " +
                    "       c.subject, c.reported_date, c.status " +
                    "FROM   Cases c " +
                    "JOIN   Users u ON c.student_id = u.user_id ";
                if (statusFilter != null) sql += "WHERE  c.status = ? ";
                sql += "ORDER BY c.reported_date DESC";
                PreparedStatement ps = conn.prepareStatement(sql);
                if (statusFilter != null) ps.setString(1, statusFilter);
                ResultSet rs = ps.executeQuery();
                while (rs.next())
                    model.addRow(new Object[]{
                        rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5), rs.getString(6)
                    });
            } catch (SQLException ex) { err(ex.getMessage()); }
        };
        load.run();

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0)
                    showCaseDetail((int) model.getValueAt(table.getSelectedRow(), 0), load);
            }
        });

        JButton refreshBtn = makeBtn("Refresh");
        refreshBtn.addActionListener(e -> load.run());
        JLabel hint = lbl("Double-click a row to manage");
        hint.setForeground(C_MUTED);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(C_BG);
        toolbar.add(hint, BorderLayout.WEST);
        toolbar.add(refreshBtn, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(C_BORDER));

        p.add(toolbar, BorderLayout.NORTH);
        p.add(scroll,  BorderLayout.CENTER);
        return p;
    }

    // details window for a case
    static void showCaseDetail(int caseId, Runnable onSave) {
        JDialog dlg = new JDialog((Frame) null, "Case #" + caseId, true);
        dlg.setSize(580, 500);
        dlg.setLocationRelativeTo(null);
        dlg.getContentPane().setBackground(C_BG);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(C_BG);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));

        try {
            // select single case with student details
            PreparedStatement ps = conn.prepareStatement(
                "SELECT c.case_id, c.subject, c.description, " +
                "       c.reported_date, c.status, u.username, u.email " +
                "FROM   Cases c " +
                "JOIN   Users u ON c.student_id = u.user_id " +
                "WHERE  c.case_id = ?");
            ps.setInt(1, caseId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) { dlg.dispose(); return; }

            // info grid
            JPanel info = new JPanel(new GridLayout(2, 6, 6, 6));
            info.setBackground(C_PANEL);
            info.setBorder(new CompoundBorder(
                new LineBorder(C_BORDER), new EmptyBorder(10, 12, 10, 12)));
            String[][] kv = {
                {"Case ID","#"+rs.getInt(1)},{"Student",rs.getString(6)},
                {"Email",rs.getString(7)},{"Subject",rs.getString(2)},
                {"Reported",rs.getString(4)},{"Status",rs.getString(5)}
            };
            for (String[] pair : kv) {
                JLabel k = lbl(pair[0]); k.setForeground(C_MUTED);
                JLabel v = new JLabel(pair[1]);
                v.setFont(new Font("SansSerif", Font.BOLD, 13));
                v.setForeground("Status".equals(pair[0]) ? statusColor(pair[1]) : C_TEXT);
                info.add(k); info.add(v);
            }

            // description
            JTextArea desc = new JTextArea(rs.getString(3));
            desc.setEditable(false); desc.setLineWrap(true); desc.setWrapStyleWord(true);
            desc.setFont(new Font("SansSerif", Font.PLAIN, 13));
            desc.setBackground(C_PANEL); desc.setBorder(new EmptyBorder(6, 8, 6, 8));
            JScrollPane descScroll = new JScrollPane(desc);
            descScroll.setBorder(new TitledBorder(new LineBorder(C_BORDER), "Description"));
            descScroll.setPreferredSize(new Dimension(0, 80));

            // evidence
            // get evidence files
            DefaultListModel<String> eModel = new DefaultListModel<>();
            PreparedStatement eps = conn.prepareStatement(
                "SELECT file_name, added_date FROM Evidence " +
                "WHERE  case_id = ? ORDER BY added_date DESC");
            eps.setInt(1, caseId);
            ResultSet ers = eps.executeQuery();
            while (ers.next())
                eModel.addElement(ers.getString(1) + "   [" + ers.getTimestamp(2) + "]");

            JList<String> eList = new JList<>(eModel);
            eList.setFont(new Font("SansSerif", Font.PLAIN, 12));
            eList.setBackground(C_PANEL);
            JScrollPane eScroll = new JScrollPane(eList);
            eScroll.setBorder(new TitledBorder(new LineBorder(C_BORDER), "Evidence"));
            eScroll.setPreferredSize(new Dimension(0, 75));

            JTextField eField = new JTextField(); styleField(eField);
            JButton addEBtn = makeBtn("Add Evidence");
            addEBtn.setPreferredSize(new Dimension(130, 34));
            addEBtn.addActionListener(e -> {
                String fn = eField.getText().trim();
                if (fn.isEmpty()) return;
                // insert new evidence record
                try {
                    PreparedStatement ip = conn.prepareStatement(
                        "INSERT INTO Evidence(case_id, file_name) VALUES(?, ?)");
                    ip.setInt(1, caseId); ip.setString(2, fn); ip.executeUpdate();
                    eModel.add(0, fn + "   [just now]");
                    eField.setText("");
                } catch (SQLException ex) { err(ex.getMessage()); }
            });
            JPanel eBar = new JPanel(new BorderLayout(6, 0));
            eBar.setBackground(C_BG);
            eBar.add(eField, BorderLayout.CENTER);
            eBar.add(addEBtn, BorderLayout.EAST);

            JPanel evidencePanel = new JPanel(new BorderLayout(0, 4));
            evidencePanel.setBackground(C_BG);
            evidencePanel.add(eScroll, BorderLayout.CENTER);
            evidencePanel.add(eBar, BorderLayout.SOUTH);

            // status update
            String[] statuses = {
                "Reported","Under Scrutiny",
                "Plagiarism Detected","Case Dismissed","Closed"
            };
            JComboBox<String> combo = new JComboBox<>(statuses);
            combo.setSelectedItem(rs.getString(5));
            combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
            JButton saveBtn = makeBtn("Update Status");
            JLabel  fbLbl   = new JLabel(" ");
            fbLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));

            saveBtn.addActionListener(e -> {
                // update the case status
                try {
                    PreparedStatement up = conn.prepareStatement(
                        "UPDATE Cases SET status = ? WHERE case_id = ?");
                    up.setString(1, (String) combo.getSelectedItem());
                    up.setInt(2, caseId);
                    up.executeUpdate();
                    fbLbl.setForeground(S_DISMISSED);
                    fbLbl.setText("Status updated to: " + combo.getSelectedItem());
                    if (onSave != null) onSave.run();
                } catch (SQLException ex) {
                    fbLbl.setForeground(Color.RED);
                    fbLbl.setText(ex.getMessage());
                }
            });

            JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            statusRow.setBackground(C_BG);
            statusRow.add(new JLabel("Set Status:") {{
                setFont(new Font("SansSerif", Font.BOLD, 13));
            }});
            statusRow.add(combo); statusRow.add(saveBtn); statusRow.add(fbLbl);

            // delete button
            JButton delBtn = makeBtn("Delete Case");
            delBtn.setBackground(S_DETECTED);
            delBtn.addActionListener(e -> {
                int ok = JOptionPane.showConfirmDialog(dlg,
                    "Permanently delete Case #" + caseId + "?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (ok != JOptionPane.YES_OPTION) return;
                // delete evidence first then case
                try {
                    conn.createStatement().executeUpdate(
                        "DELETE FROM Evidence WHERE case_id = " + caseId);
                    conn.createStatement().executeUpdate(
                        "DELETE FROM Cases    WHERE case_id = " + caseId);
                    if (onSave != null) onSave.run();
                    dlg.dispose();
                } catch (SQLException ex) { err(ex.getMessage()); }
            });

            JButton closeBtn = makeBtn("Close");
            closeBtn.addActionListener(ev -> dlg.dispose());
            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            btnRow.setBackground(C_BG);
            btnRow.add(delBtn); btnRow.add(closeBtn);

            JPanel center = new JPanel(new BorderLayout(0, 8));
            center.setBackground(C_BG);
            center.add(descScroll,   BorderLayout.NORTH);
            center.add(evidencePanel, BorderLayout.CENTER);
            center.add(statusRow,    BorderLayout.SOUTH);

            root.add(info,   BorderLayout.NORTH);
            root.add(center, BorderLayout.CENTER);
            root.add(btnRow, BorderLayout.SOUTH);

        } catch (SQLException ex) { err(ex.getMessage()); return; }

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    // stats tab
    static JPanel buildStatsTab() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(C_BG);
        p.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel("Statistics");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(C_TEXT);
        title.setBorder(new EmptyBorder(0, 0, 8, 0));

        // count by status
        String[] sc = {"Status", "Count"};
        DefaultTableModel sm = new DefaultTableModel(sc, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable st = new JTable(sm); styleTable(st);
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT status, COUNT(*) AS cnt " +
                "FROM   Cases " +
                "GROUP  BY status " +
                "ORDER  BY cnt DESC");
            while (rs.next()) sm.addRow(new Object[]{ rs.getString(1), rs.getInt(2) });
        } catch (SQLException ex) { err(ex.getMessage()); }

        // count per student
        String[] rc = {"Student", "Cases Reported"};
        DefaultTableModel rm = new DefaultTableModel(rc, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable rt = new JTable(rm); styleTable(rt);
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT u.username, COUNT(c.case_id) AS total " +
                "FROM   Users u " +
                "LEFT JOIN Cases c ON u.user_id = c.student_id " +
                "WHERE  u.role_id = (SELECT role_id FROM Roles WHERE role_name = 'Student') " +
                "GROUP  BY u.user_id " +
                "ORDER  BY total DESC");
            while (rs.next()) rm.addRow(new Object[]{ rs.getString(1), rs.getInt(2) });
        } catch (SQLException ex) { err(ex.getMessage()); }

        JPanel tables = new JPanel(new GridLayout(1, 2, 12, 0));
        tables.setBackground(C_BG);
        JScrollPane s1 = new JScrollPane(st);
        s1.setBorder(new TitledBorder("Cases by Status"));
        JScrollPane s2 = new JScrollPane(rt);
        s2.setBorder(new TitledBorder("Cases per Student"));
        tables.add(s1); tables.add(s2);

        // average cases calculation
        JLabel avgLbl = new JLabel();
        avgLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        avgLbl.setForeground(C_MUTED);
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT ROUND(AVG(cnt), 2) " +
                "FROM (SELECT COUNT(*) AS cnt FROM Cases GROUP BY student_id) sub");
            if (rs.next())
                avgLbl.setText("Average cases per student: " + rs.getDouble(1));
        } catch (SQLException ex) { avgLbl.setText("Avg: N/A"); }

        // most recent case check
        JLabel recentLbl = new JLabel();
        recentLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        recentLbl.setForeground(C_MUTED);
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT c.case_id, u.username, c.subject, c.reported_date " +
                "FROM   Cases c " +
                "JOIN   Users u ON c.student_id = u.user_id " +
                "ORDER  BY c.reported_date DESC LIMIT 1");
            if (rs.next())
                recentLbl.setText("Most recent: Case #" + rs.getInt(1) +
                    " by " + rs.getString(2) + " -- \"" + rs.getString(3) +
                    "\" (" + rs.getString(4) + ")");
        } catch (SQLException ex) { recentLbl.setText("Most recent: N/A"); }

        JPanel bottom = new JPanel(new GridLayout(2, 1, 0, 4));
        bottom.setBackground(C_BG);
        bottom.setBorder(new EmptyBorder(8, 0, 0, 0));
        bottom.add(avgLbl); bottom.add(recentLbl);

        p.add(title,  BorderLayout.NORTH);
        p.add(tables, BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    // users tab
    static JPanel buildUsersTab() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(C_BG);
        p.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel title = new JLabel("Registered Users");
        title.setFont(new Font("SansSerif", Font.BOLD, 15));
        title.setForeground(C_TEXT);
        title.setBorder(new EmptyBorder(0, 0, 8, 0));

        String[] cols = {"ID", "Username", "Email", "Role", "Cases Reported"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model); styleTable(table);

        // get users and count their cases
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT u.user_id, u.username, u.email, r.role_name, " +
                "       (SELECT COUNT(*) FROM Cases c WHERE c.student_id = u.user_id) AS cases " +
                "FROM   Users u " +
                "JOIN   Roles r ON u.role_id = r.role_id " +
                "ORDER  BY r.role_name, u.username");
            while (rs.next())
                model.addRow(new Object[]{
                    rs.getInt(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getInt(5)
                });
        } catch (SQLException ex) { err(ex.getMessage()); }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(C_BORDER));

        p.add(title,  BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // student dashboard view
    static void showStudentDashboard() {
        JFrame f = new JFrame("Plagiarism CMS -- " + loggedUsername);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(800, 540);
        f.setLocationRelativeTo(null);
        f.getContentPane().setBackground(C_BG);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(C_HEADER);
        topBar.setBorder(new EmptyBorder(10, 16, 10, 16));
        JLabel titleLbl = new JLabel(
            "Plagiarism CMS  --  " + loggedUsername + "  (" + loggedRole + ")");
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        titleLbl.setForeground(C_HDR_T);
        JButton logoutBtn = makeBtn("Logout");
        logoutBtn.setPreferredSize(new Dimension(80, 28));
        logoutBtn.addActionListener(e -> { f.dispose(); showLogin(); });
        topBar.add(titleLbl,  BorderLayout.WEST);
        topBar.add(logoutBtn, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 13));

        tabs.addTab("My Cases",        buildMyCasesTab(tabs));
        tabs.addTab("Report New Case", buildReportTab(tabs));

        f.add(topBar, BorderLayout.NORTH);
        f.add(tabs,   BorderLayout.CENTER);
        f.setVisible(true);
    }

    // cases reported by logged student
    static JPanel buildMyCasesTab(JTabbedPane tabs) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(C_BG);
        p.setBorder(new EmptyBorder(12, 14, 12, 14));

        String[] cols = {"ID", "Subject", "Reported Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model); styleTable(table);
        table.getColumnModel().getColumn(3).setCellRenderer(statusRenderer());

        // select cases for this student
        Runnable load = () -> {
            model.setRowCount(0);
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "SELECT case_id, subject, reported_date, status " +
                    "FROM   Cases " +
                    "WHERE  student_id = ? " +
                    "ORDER  BY reported_date DESC");
                ps.setInt(1, loggedUserId);
                ResultSet rs = ps.executeQuery();
                while (rs.next())
                    model.addRow(new Object[]{
                        "#" + rs.getInt(1), rs.getString(2),
                        rs.getString(3), rs.getString(4)
                    });
            } catch (SQLException ex) { err(ex.getMessage()); }
        };
        load.run();

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    String idStr = ((String) model.getValueAt(
                        table.getSelectedRow(), 0)).replace("#", "");
                    showStudentCaseView(Integer.parseInt(idStr));
                }
            }
        });

        JButton refreshBtn = makeBtn("Refresh");
        refreshBtn.addActionListener(e -> load.run());
        JButton reportBtn = makeBtn("Report New Case");
        reportBtn.addActionListener(e -> tabs.setSelectedIndex(1));

        JLabel hint = lbl("Double-click a row to view details");
        hint.setForeground(C_MUTED);

        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.setBackground(C_BG);
        toolbar.add(hint, BorderLayout.WEST);
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btnBar.setBackground(C_BG);
        btnBar.add(reportBtn); btnBar.add(refreshBtn);
        toolbar.add(btnBar, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(C_BORDER));

        p.add(toolbar, BorderLayout.NORTH);
        p.add(scroll,  BorderLayout.CENTER);
        return p;
    }

    // read-only case view for student
    static void showStudentCaseView(int caseId) {
        JDialog dlg = new JDialog((Frame) null, "Case #" + caseId, true);
        dlg.setSize(480, 400);
        dlg.setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(C_BG);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));

        try {
            // query details for the student case
            PreparedStatement ps = conn.prepareStatement(
                "SELECT case_id, subject, description, reported_date, status " +
                "FROM   Cases " +
                "WHERE  case_id = ? AND student_id = ?");
            ps.setInt(1, caseId); ps.setInt(2, loggedUserId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) { dlg.dispose(); return; }

            JPanel info = new JPanel(new GridLayout(2, 4, 6, 6));
            info.setBackground(C_PANEL);
            info.setBorder(new CompoundBorder(
                new LineBorder(C_BORDER), new EmptyBorder(10, 12, 10, 12)));
            String[][] kv = {
                {"Case ID","#"+rs.getInt(1)}, {"Subject", rs.getString(2)},
                {"Reported", rs.getString(4)}, {"Status", rs.getString(5)}
            };
            for (String[] pair : kv) {
                JLabel k = lbl(pair[0]); k.setForeground(C_MUTED);
                JLabel v = new JLabel(pair[1]);
                v.setFont(new Font("SansSerif", Font.BOLD, 13));
                v.setForeground("Status".equals(pair[0]) ? statusColor(pair[1]) : C_TEXT);
                info.add(k); info.add(v);
            }

            JTextArea desc = new JTextArea(rs.getString(3));
            desc.setEditable(false); desc.setLineWrap(true); desc.setWrapStyleWord(true);
            desc.setFont(new Font("SansSerif", Font.PLAIN, 13));
            desc.setBackground(C_PANEL); desc.setBorder(new EmptyBorder(6, 8, 6, 8));
            JScrollPane dScroll = new JScrollPane(desc);
            dScroll.setBorder(new TitledBorder(new LineBorder(C_BORDER), "Description (read-only)"));

            // query evidence files
            DefaultListModel<String> eModel = new DefaultListModel<>();
            PreparedStatement eps = conn.prepareStatement(
                "SELECT file_name FROM Evidence " +
                "WHERE  case_id = ? AND file_name LIKE '%.%' " +   
                "ORDER  BY added_date DESC");
            eps.setInt(1, caseId);
            ResultSet ers = eps.executeQuery();
            while (ers.next()) eModel.addElement("File: " + ers.getString(1));
            
            // also get any files without an extension
            PreparedStatement eps2 = conn.prepareStatement(
                "SELECT file_name FROM Evidence " +
                "WHERE  case_id = ? AND file_name NOT LIKE '%.%'");
            eps2.setInt(1, caseId);
            ResultSet ers2 = eps2.executeQuery();
            while (ers2.next()) eModel.addElement("Ref: " + ers2.getString(1));

            JList<String> eList = new JList<>(eModel);
            eList.setBackground(C_PANEL);
            eList.setFont(new Font("SansSerif", Font.PLAIN, 12));
            JScrollPane eScroll = new JScrollPane(eList);
            eScroll.setBorder(new TitledBorder(new LineBorder(C_BORDER), "Evidence"));
            eScroll.setPreferredSize(new Dimension(0, 80));

            JButton closeBtn = makeBtn("Close");
            closeBtn.addActionListener(e -> dlg.dispose());
            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            btnRow.setBackground(C_BG); btnRow.add(closeBtn);

            root.add(info,   BorderLayout.NORTH);
            root.add(dScroll, BorderLayout.CENTER);
            root.add(eScroll, BorderLayout.SOUTH);

            JPanel outer = new JPanel(new BorderLayout(0, 6));
            outer.setBackground(C_BG);
            outer.add(root,   BorderLayout.CENTER);
            outer.add(btnRow, BorderLayout.SOUTH);
            dlg.setContentPane(outer);

        } catch (SQLException ex) { err(ex.getMessage()); return; }

        dlg.setVisible(true);
    }

    // report new case tab
    static JPanel buildReportTab(JTabbedPane tabs) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(C_BG);
        p.setBorder(new EmptyBorder(20, 60, 20, 60));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1; g.gridx = 0;

        JLabel title = new JLabel("Report a Plagiarism Case");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(C_TEXT);

        JTextField subjectField = new JTextField(); styleField(subjectField);

        JTextArea descArea = new JTextArea(5, 20);
        descArea.setLineWrap(true); descArea.setWrapStyleWord(true);
        descArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        descArea.setBorder(new EmptyBorder(6, 8, 6, 8));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(new LineBorder(C_BORDER));
        descScroll.setPreferredSize(new Dimension(0, 110));

        JButton submitBtn = makeBtn("Submit Case");
        JLabel  fbLbl     = new JLabel(" ");
        fbLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        fbLbl.setHorizontalAlignment(SwingConstants.CENTER);

        submitBtn.addActionListener(e -> {
            String subject = subjectField.getText().trim();
            String desc    = descArea.getText().trim();
            if (subject.isEmpty() || desc.isEmpty()) {
                fbLbl.setForeground(Color.RED);
                fbLbl.setText("Please fill in both fields.");
                return;
            }
            // call stored procedure to add new case
            try {
                CallableStatement cs = conn.prepareCall("CALL AddCase(?, ?, ?)");
                cs.setInt(1, loggedUserId);
                cs.setString(2, subject);
                cs.setString(3, desc);
                cs.executeUpdate();
                subjectField.setText(""); descArea.setText("");
                fbLbl.setForeground(S_DISMISSED);
                fbLbl.setText("Case submitted! An admin will review it shortly.");
                tabs.setSelectedIndex(0);
            } catch (SQLException ex) {
                fbLbl.setForeground(Color.RED);
                fbLbl.setText("Error: " + ex.getMessage());
            }
        });

        g.gridy=0; g.insets=new Insets(0,0,16,0); p.add(title, g);
        g.gridy=1; g.insets=new Insets(0,0,4,0);  p.add(lbl("Subject / Assignment Name"), g);
        g.gridy=2; g.insets=new Insets(0,0,14,0); p.add(subjectField, g);
        g.gridy=3; g.insets=new Insets(0,0,4,0);  p.add(lbl("Description / Evidence Summary"), g);
        g.gridy=4; g.insets=new Insets(0,0,16,0); p.add(descScroll, g);
        g.gridy=5; g.insets=new Insets(0,0,8,0);  p.add(submitBtn, g);
        g.gridy=6; g.insets=new Insets(0,0,0,0);  p.add(fbLbl, g);
        g.gridy=7; g.weighty=1;                    p.add(new JLabel(""), g);
        return p;
    }

    // ui styling helpers
    static JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.PLAIN, 13));
        l.setForeground(C_TEXT);
        return l;
    }

    static void styleField(JTextField f) {
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setBorder(new CompoundBorder(
            new LineBorder(C_BORDER),
            new EmptyBorder(5, 8, 5, 8)));
        f.setPreferredSize(new Dimension(0, 34));
    }

    static JButton makeBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBackground(C_BTN);
        b.setForeground(C_BTN_T);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(120, 34));
        return b;
    }

    static void styleTable(JTable t) {
        t.setFont(new Font("SansSerif", Font.PLAIN, 13));
        t.setRowHeight(28);
        t.setShowGrid(true);
        t.setGridColor(C_BORDER);
        t.setBackground(C_PANEL);
        t.setForeground(C_TEXT);
        t.setSelectionBackground(new Color(33, 90, 168, 60));
        t.setSelectionForeground(C_TEXT);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        t.getTableHeader().setBackground(new Color(220, 230, 248));
        t.getTableHeader().setForeground(C_TEXT);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                JLabel lb = (JLabel) super.getTableCellRendererComponent(
                    tbl, val, sel, foc, row, col);
                lb.setBorder(new EmptyBorder(0, 6, 0, 6));
                if (sel) {
                    lb.setBackground(new Color(33, 90, 168, 80));
                    lb.setForeground(C_TEXT);
                } else {
                    lb.setBackground(row % 2 == 0 ? C_PANEL : C_ROW_ALT);
                    lb.setForeground(C_TEXT);
                }
                lb.setOpaque(true);
                return lb;
            }
        });
    }

    static TableCellRenderer statusRenderer() {
        return new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lb = (JLabel) super.getTableCellRendererComponent(
                    t, v, sel, foc, r, c);
                lb.setHorizontalAlignment(SwingConstants.CENTER);
                lb.setForeground(Color.WHITE);
                lb.setBackground(statusColor(v == null ? "" : v.toString()));
                lb.setOpaque(true);
                return lb;
            }
        };
    }

    static Color statusColor(String s) {
        return switch (s == null ? "" : s) {
            case "Plagiarism Detected" -> S_DETECTED;
            case "Under Scrutiny"      -> S_SCRUTINY;
            case "Case Dismissed"      -> S_DISMISSED;
            case "Closed"              -> S_CLOSED;
            default                    -> S_REPORTED;
        };
    }

    static void err(String msg) {
        JOptionPane.showMessageDialog(null, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
