import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.ArrayList;

public class Main extends JFrame {
    // الألوان الرئيسية للواجهة
    private static final Color BG_DARK = new Color(15, 23, 42);
    private static final Color CARD_BG = new Color(30, 41, 59);
    private static final Color INPUT_BG = new Color(51, 65, 85);
    private static final Color ACCENT = new Color(99, 102, 241);
    private static final Color CYAN = new Color(6, 182, 212);
    private static final Color EMERALD = new Color(16, 185, 129);
    private static final Color AMBER = new Color(245, 158, 11);
    private static final Color ROSE = new Color(244, 63, 94);
    private static final Color TEXT_MAIN = new Color(248, 250, 252);
    private static final Color TEXT_MUTED = new Color(148, 163, 184);

    private final Club club = new Club();

    private KpiCard kpiMembers, kpiCoaches, kpiRevenue, kpiProfit;

    private JTextField mId, mName, mPhone, mAge, mSearch;
    private JComboBox<Plan> mPlan;
    private JComboBox<Sport> mSport;
    private JComboBox<String> mFilterSport, mSortBox;
    private DefaultTableModel memberModel;
    private JTable memberTable;

    private JTextField cId, cName, cPhone, cAge, cSalary, cExp;
    private JComboBox<Sport> cSport;
    private DefaultTableModel coachModel;
    private JTable coachTable;

    private SportChartPanel chartPanel;
    private DefaultTableModel directoryModel;

    public Main() {
        setTitle("ABH ELITE CLUB — Enterprise Management System");
        setSize(1220, 760);
        setMinimumSize(new Dimension(1050, 680));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(14, 14));

        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(BG_DARK);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setBackground(BG_DARK);
        topSection.add(buildHeader(), BorderLayout.NORTH);
        topSection.add(buildKpiStrip(), BorderLayout.CENTER);

        root.add(topSection, BorderLayout.NORTH);
        root.add(buildTabs(), BorderLayout.CENTER);

        add(root);
        refreshAll();
        setVisible(true);
    }

    // ===== الشريط العلوي =====
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CARD_BG);
        header.setBorder(new EmptyBorder(12, 18, 12, 18));

        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setBackground(CARD_BG);
        JLabel title = new JLabel("ABH ELITE CLUB");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT_MAIN);
        JLabel sub = new JLabel("Sports Club Management, Payroll & Live Analytics System");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(CYAN);
        titles.add(title);
        titles.add(sub);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        actions.setBackground(CARD_BG);
        ModernButton exportBtn = new ModernButton("EXPORT CSV", EMERALD);
        ModernButton resetBtn = new ModernButton("RESET DEMO", INPUT_BG);

        exportBtn.addActionListener(e -> onExportCsv());
        resetBtn.addActionListener(e -> {
            club.resetDemoData();
            refreshAll();
            notifyUser("Demo data restored successfully!");
        });

        actions.add(exportBtn);
        actions.add(resetBtn);

        header.add(titles, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    // ===== شريط الإحصائيات =====
    private JPanel buildKpiStrip() {
        JPanel strip = new JPanel(new GridLayout(1, 4, 12, 0));
        strip.setBackground(BG_DARK);

        kpiMembers = new KpiCard("TOTAL MEMBERS", "0", "0 Active", CYAN);
        kpiCoaches = new KpiCard("COACHING STAFF", "0", "Certified Trainers", ACCENT);
        kpiRevenue = new KpiCard("MONTHLY REVENUE", "0 EGP", "Active Subscriptions", EMERALD);
        kpiProfit = new KpiCard("NET PROFIT", "0 EGP", "Revenue - Payroll", AMBER);

        strip.add(kpiMembers);
        strip.add(kpiCoaches);
        strip.add(kpiRevenue);
        strip.add(kpiProfit);
        return strip;
    }

    // ===== التبويبات =====
    private JTabbedPane buildTabs() {
        UIManager.put("TabbedPane.contentBorderInsets", new Insets(0, 0, 0, 0));
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.setBackground(CARD_BG);
        tabs.setForeground(TEXT_MAIN);

        tabs.addTab("  Members Management  ", buildMembersTab());
        tabs.addTab("  Coaches & Payroll  ", buildCoachesTab());
        tabs.addTab("  Analytics & Directory  ", buildAnalyticsTab());
        return tabs;
    }

    // ===== تبويب المشتركين =====
    private JPanel buildMembersTab() {
        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        JPanel formCard = createCardPanel();
        formCard.setPreferredSize(new Dimension(295, 0));
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        g.gridx = 0;
        g.insets = new Insets(4, 0, 4, 0);

        mId = createInput(); mName = createInput(); mPhone = createInput(); mAge = createInput();
        mPlan = new JComboBox<>(Plan.values()); styleCombo(mPlan);
        mSport = new JComboBox<>(Sport.values()); styleCombo(mSport);

        int row = 0;
        JLabel formTitle = new JLabel("MEMBER REGISTRATION");
        formTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        formTitle.setForeground(CYAN);
        g.gridy = row++; formCard.add(formTitle, g);

        row = addFormField(formCard, g, row, "Member ID (e.g. M-107)", mId);
        row = addFormField(formCard, g, row, "Full Name", mName);
        row = addFormField(formCard, g, row, "Phone Number", mPhone);
        row = addFormField(formCard, g, row, "Age", mAge);
        row = addFormField(formCard, g, row, "Membership Plan", mPlan);
        row = addFormField(formCard, g, row, "Sport Branch", mSport);

        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        btnGrid.setBackground(CARD_BG);
        ModernButton addBtn = new ModernButton("ADD", ACCENT);
        ModernButton updBtn = new ModernButton("UPDATE", CYAN);
        ModernButton togBtn = new ModernButton("STATUS", AMBER);
        ModernButton delBtn = new ModernButton("DELETE", ROSE);

        addBtn.addActionListener(e -> onAddMember());
        updBtn.addActionListener(e -> onUpdateMember());
        togBtn.addActionListener(e -> onToggleMemberStatus());
        delBtn.addActionListener(e -> onDeleteMember());

        btnGrid.add(addBtn); btnGrid.add(updBtn);
        btnGrid.add(togBtn); btnGrid.add(delBtn);

        g.gridy = row++;
        g.insets = new Insets(12, 0, 6, 0);
        formCard.add(btnGrid, g);

        ModernButton clearBtn = new ModernButton("CLEAR FORM", INPUT_BG);
        clearBtn.addActionListener(e -> clearMemberForm());
        g.gridy = row++;
        g.insets = new Insets(2, 0, 0, 0);
        formCard.add(clearBtn, g);

        g.gridy = row; g.weighty = 1.0;
        formCard.add(Box.createVerticalGlue(), g);

        JPanel tableCard = createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setBackground(CARD_BG);
        mSearch = createInput();
        mSearch.setPreferredSize(new Dimension(210, 32));
        mSearch.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { refreshMembersTable(); }
        });

        mFilterSport = new JComboBox<>();
        mFilterSport.addItem("All Sports");
        for (Sport s : Sport.values()) mFilterSport.addItem(s.toString());
        styleCombo(mFilterSport);
        mFilterSport.addActionListener(e -> refreshMembersTable());

        mSortBox = new JComboBox<>(new String[]{"Default Order", "Sort: Name (A-Z)", "Sort: Fee (High-Low)", "Sort: Age"});
        styleCombo(mSortBox);
        mSortBox.addActionListener(e -> refreshMembersTable());

        toolbar.add(createLabel("Search:"));
        toolbar.add(mSearch);
        toolbar.add(createLabel("Sport:"));
        toolbar.add(mFilterSport);
        toolbar.add(mSortBox);

        String[] cols = {"ID", "Full Name", "Phone", "Age", "Sport", "Plan", "Fee (EGP)", "Status"};
        memberModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        memberTable = createStyledTable(memberModel);
        memberTable.getColumnModel().getColumn(7).setCellRenderer(new StatusBadgeRenderer());
        memberTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && memberTable.getSelectedRow() != -1) {
                fillMemberFormFromRow(memberTable.getSelectedRow());
            }
        });

        tableCard.add(toolbar, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(memberTable), BorderLayout.CENTER);

        panel.add(formCard, BorderLayout.WEST);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    // ===== تبويب المدربين =====
    private JPanel buildCoachesTab() {
        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        JPanel formCard = createCardPanel();
        formCard.setPreferredSize(new Dimension(295, 0));
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0; g.gridx = 0;
        g.insets = new Insets(4, 0, 4, 0);

        cId = createInput(); cName = createInput(); cPhone = createInput();
        cAge = createInput(); cSalary = createInput(); cExp = createInput();
        cSport = new JComboBox<>(Sport.values()); styleCombo(cSport);

        int row = 0;
        JLabel title = new JLabel("ADD COACHING STAFF");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(ACCENT);
        g.gridy = row++; formCard.add(title, g);

        row = addFormField(formCard, g, row, "Coach ID (e.g. C-204)", cId);
        row = addFormField(formCard, g, row, "Full Name", cName);
        row = addFormField(formCard, g, row, "Phone", cPhone);
        row = addFormField(formCard, g, row, "Age", cAge);
        row = addFormField(formCard, g, row, "Specialty Sport", cSport);
        row = addFormField(formCard, g, row, "Base Salary (EGP)", cSalary);
        row = addFormField(formCard, g, row, "Experience (Years)", cExp);

        ModernButton addCoachBtn = new ModernButton("ADD COACH", ACCENT);
        ModernButton delCoachBtn = new ModernButton("REMOVE SELECTED", ROSE);
        addCoachBtn.addActionListener(e -> onAddCoach());
        delCoachBtn.addActionListener(e -> onDeleteCoach());

        g.gridy = row++; g.insets = new Insets(12, 0, 6, 0); formCard.add(addCoachBtn, g);
        g.gridy = row++; g.insets = new Insets(2, 0, 0, 0); formCard.add(delCoachBtn, g);
        g.gridy = row; g.weighty = 1.0; formCard.add(Box.createVerticalGlue(), g);

        JPanel tableCard = createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));
        JLabel info = new JLabel("Payroll Formula: Total Salary = Base Salary + (Experience Years × 250 EGP)");
        info.setForeground(TEXT_MUTED);
        info.setFont(new Font("SansSerif", Font.ITALIC, 12));

        String[] cols = {"ID", "Coach Name", "Phone", "Age", "Specialty", "Base Salary", "Exp (Yrs)", "Total Salary (EGP)"};
        coachModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        coachTable = createStyledTable(coachModel);

        tableCard.add(info, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(coachTable), BorderLayout.CENTER);

        panel.add(formCard, BorderLayout.WEST);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    // ===== تبويب التحليلات =====
    private JPanel buildAnalyticsTab() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 14, 0));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        JPanel leftChartCard = createCardPanel();
        leftChartCard.setLayout(new BorderLayout(0, 10));
        JLabel chartTitle = new JLabel("REVENUE & ENROLLMENT BY SPORT BRANCH");
        chartTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        chartTitle.setForeground(CYAN);
        chartPanel = new SportChartPanel(club);
        leftChartCard.add(chartTitle, BorderLayout.NORTH);
        leftChartCard.add(chartPanel, BorderLayout.CENTER);

        JPanel rightDirCard = createCardPanel();
        rightDirCard.setLayout(new BorderLayout(0, 10));
        JLabel dirTitle = new JLabel("UNIFIED PERSON & PAYABLE DIRECTORY (POLYMORPHISM)");
        dirTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        dirTitle.setForeground(EMERALD);

        String[] cols = {"ID", "Name", "Role", "Financial Summary (Payable)"};
        directoryModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable dirTable = createStyledTable(directoryModel);
        rightDirCard.add(dirTitle, BorderLayout.NORTH);
        rightDirCard.add(new JScrollPane(dirTable), BorderLayout.CENTER);

        panel.add(leftChartCard);
        panel.add(rightDirCard);
        return panel;
    }

    // ===== ربط الأزرار بدوال كلاس Club =====
    private void onAddMember() {
        try {
            club.addMember(mId.getText(), mName.getText(), mPhone.getText(),
                    mAge.getText(), (Plan) mPlan.getSelectedItem(), (Sport) mSport.getSelectedItem());
            clearMemberForm();
            refreshAll();
            notifyUser("Member added successfully!");
        } catch (IllegalArgumentException ex) {
            notifyUser(ex.getMessage());
        }
    }

    private void onUpdateMember() {
        try {
            club.updateMember(mId.getText(), mName.getText(), mPhone.getText(),
                    mAge.getText(), (Plan) mPlan.getSelectedItem(), (Sport) mSport.getSelectedItem());
            refreshAll();
            notifyUser("Member updated successfully!");
        } catch (IllegalArgumentException ex) {
            notifyUser(ex.getMessage());
        }
    }

    private void onToggleMemberStatus() {
        int r = memberTable.getSelectedRow();
        if (r == -1) { notifyUser("Select a member row first."); return; }
        club.toggleMemberStatus(memberModel.getValueAt(r, 0).toString());
        refreshAll();
    }

    private void onDeleteMember() {
        int r = memberTable.getSelectedRow();
        if (r == -1) { notifyUser("Select a member row to delete."); return; }
        club.removeMember(memberModel.getValueAt(r, 0).toString());
        clearMemberForm();
        refreshAll();
        notifyUser("Member deleted.");
    }

    private void onAddCoach() {
        try {
            club.addCoach(cId.getText(), cName.getText(), cPhone.getText(),
                    cAge.getText(), (Sport) cSport.getSelectedItem(), cSalary.getText(), cExp.getText());
            cId.setText(""); cName.setText(""); cPhone.setText("");
            cAge.setText(""); cSalary.setText(""); cExp.setText("");
            refreshAll();
            notifyUser("Coach added successfully!");
        } catch (IllegalArgumentException ex) {
            notifyUser(ex.getMessage());
        }
    }

    private void onDeleteCoach() {
        int r = coachTable.getSelectedRow();
        if (r == -1) { notifyUser("Select a coach row to remove."); return; }
        club.removeCoach(coachModel.getValueAt(r, 0).toString());
        refreshAll();
        notifyUser("Coach removed.");
    }

    private void onExportCsv() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("ABH_Elite_Club_Members.csv"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                club.exportMembersToCSV(fc.getSelectedFile());
                notifyUser("CSV Exported Successfully!");
            } catch (Exception ex) {
                notifyUser("Export failed: " + ex.getMessage());
            }
        }
    }

    // ===== تحديث عرض الجداول والبطاقات =====
    private void refreshAll() {
        refreshMembersTable();
        refreshCoachesTable();
        refreshAnalytics();
        updateKpis();
    }

    private void updateKpis() {
        kpiMembers.setValues(String.valueOf(club.getMembers().size()), club.getActiveMembersCount() + " Active Members");
        kpiCoaches.setValues(String.valueOf(club.getCoaches().size()), "Active Trainers");
        kpiRevenue.setValues((int) club.getTotalRevenue() + " EGP", "Monthly Subscriptions");
        kpiProfit.setValues((int) club.getNetProfit() + " EGP", "After Coach Payroll");
    }

    private void refreshMembersTable() {
        memberModel.setRowCount(0);
        ArrayList<Member> list = club.getFilteredAndSortedMembers(
                mSearch.getText(),
                (String) mFilterSport.getSelectedItem(),
                mSortBox.getSelectedIndex()
        );
        for (Member m : list) {
            memberModel.addRow(new Object[]{
                    m.getId(), m.getName(), m.getPhone(), m.getAge(),
                    m.getSport(), m.getPlan(), (int) m.getPlan().getFee(),
                    m.isActive() ? "ACTIVE" : "EXPIRED"
            });
        }
    }

    private void refreshCoachesTable() {
        coachModel.setRowCount(0);
        for (Coach c : club.getCoaches()) {
            coachModel.addRow(new Object[]{
                    c.getId(), c.getName(), c.getPhone(), c.getAge(),
                    c.getSpecialty(), (int) c.getBaseSalary(), c.getExperienceYears(),
                    (int) c.calculateAmount()
            });
        }
    }

    private void refreshAnalytics() {
        directoryModel.setRowCount(0);
        for (Person p : club.getAllPeople()) {
            directoryModel.addRow(new Object[]{p.getId(), p.getName(), p.getRole(), p.getFinancialSummary()});
        }
        chartPanel.repaint();
    }

    private void fillMemberFormFromRow(int row) {
        Member m = club.findMemberById(memberModel.getValueAt(row, 0).toString());
        if (m != null) {
            mId.setText(m.getId()); mId.setEditable(false);
            mName.setText(m.getName()); mPhone.setText(m.getPhone());
            mAge.setText(String.valueOf(m.getAge()));
            mPlan.setSelectedItem(m.getPlan()); mSport.setSelectedItem(m.getSport());
        }
    }

    private void clearMemberForm() {
        mId.setText(""); mId.setEditable(true);
        mName.setText(""); mPhone.setText(""); mAge.setText("");
        memberTable.clearSelection();
    }

    // ===== أدوات بناء التصميم =====
    private JPanel createCardPanel() {
        JPanel p = new JPanel();
        p.setBackground(CARD_BG);
        p.setBorder(new EmptyBorder(14, 14, 14, 14));
        return p;
    }

    private int addFormField(JPanel p, GridBagConstraints g, int row, String label, JComponent comp) {
        g.gridy = row++; g.insets = new Insets(6, 0, 2, 0);
        p.add(createLabel(label), g);
        g.gridy = row++; g.insets = new Insets(0, 0, 4, 0);
        p.add(comp, g);
        return row;
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT_MUTED);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        return l;
    }

    private JTextField createInput() {
        JTextField f = new JTextField();
        f.setBackground(INPUT_BG);
        f.setForeground(TEXT_MAIN);
        f.setCaretColor(CYAN);
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(71, 85, 105), 1),
                new EmptyBorder(5, 8, 5, 8)));
        return f;
    }

    private void styleCombo(JComboBox<?> box) {
        box.setBackground(INPUT_BG);
        box.setForeground(TEXT_MAIN);
        box.setFont(new Font("SansSerif", Font.PLAIN, 13));
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setBackground(BG_DARK);
        t.setForeground(TEXT_MAIN);
        t.setRowHeight(34);
        t.setFont(new Font("SansSerif", Font.PLAIN, 13));
        t.setGridColor(CARD_BG);
        t.setSelectionBackground(ACCENT);
        t.setSelectionForeground(Color.WHITE);

        JTableHeader header = t.getTableHeader();
        header.setPreferredSize(new Dimension(0, 36));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, val, sel, foc, r, c);
                l.setBackground(INPUT_BG);
                l.setForeground(CYAN);
                l.setFont(new Font("SansSerif", Font.BOLD, 12));
                l.setBorder(new EmptyBorder(0, 8, 0, 8));
                return l;
            }
        });
        return t;
    }

    private void notifyUser(String msg) {
        JOptionPane.showMessageDialog(this, msg, "ABH Elite Club", JOptionPane.INFORMATION_MESSAGE);
    }

    // ===== مكونات رسومية مخصصة =====
    static class ModernButton extends JButton {
        private final Color baseColor;
        ModernButton(String text, Color bg) {
            super(text);
            this.baseColor = bg;
            setForeground(Color.WHITE);
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorder(new EmptyBorder(8, 14, 8, 14));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isRollover() ? baseColor.brighter() : baseColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class KpiCard extends JPanel {
        private final JLabel valLabel, subLabel;
        private final Color stripe;
        KpiCard(String title, String val, String sub, Color stripe) {
            this.stripe = stripe;
            setBackground(CARD_BG);
            setLayout(new GridLayout(3, 1, 0, 2));
            setBorder(new EmptyBorder(10, 16, 10, 14));

            JLabel t = new JLabel(title);
            t.setForeground(TEXT_MUTED);
            t.setFont(new Font("SansSerif", Font.BOLD, 11));

            valLabel = new JLabel(val);
            valLabel.setForeground(TEXT_MAIN);
            valLabel.setFont(new Font("SansSerif", Font.BOLD, 20));

            subLabel = new JLabel(sub);
            subLabel.setForeground(stripe);
            subLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));

            add(t); add(valLabel); add(subLabel);
        }
        void setValues(String val, String sub) {
            valLabel.setText(val);
            subLabel.setText(sub);
        }
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(stripe);
            g.fillRect(0, 0, 5, getHeight());
        }
    }

    static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
            String status = String.valueOf(val);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setFont(new Font("SansSerif", Font.BOLD, 11));
            if (!sel) {
                l.setBackground(BG_DARK);
                l.setForeground("ACTIVE".equals(status) ? EMERALD : ROSE);
            }
            return l;
        }
    }

    static class SportChartPanel extends JPanel {
        private final Club club;
        SportChartPanel(Club club) {
            this.club = club;
            setBackground(BG_DARK);
            setBorder(new EmptyBorder(16, 16, 16, 16));
        }
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Sport[] sports = Sport.values();
            double maxRev = 1;
            for (Sport s : sports) maxRev = Math.max(maxRev, club.getRevenueBySport(s));

            int y = 25;
            int barMaxW = getWidth() - 180;
            for (Sport s : sports) {
                double rev = club.getRevenueBySport(s);
                int count = club.getMemberCountBySport(s);
                int barW = (int) ((rev / maxRev) * Math.max(barMaxW, 50));

                g2.setColor(TEXT_MAIN);
                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                g2.drawString(s.toString(), 15, y + 16);

                g2.setColor(INPUT_BG);
                g2.fillRoundRect(120, y, Math.max(barMaxW, 50), 22, 8, 8);

                g2.setColor(ACCENT);
                if (rev > 0) g2.fillRoundRect(120, y, Math.max(barW, 12), 22, 8, 8);

                g2.setColor(CYAN);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
                g2.drawString(count + " Members | " + (int) rev + " EGP", 128, y + 15);
                y += 46;
            }
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}