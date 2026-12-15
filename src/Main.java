import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.ArrayList;

public class Main extends JFrame {
    private static final Color BG_DARK = new Color(11, 18, 32);
    private static final Color CARD_BG = new Color(20, 30, 47);
    private static final Color INPUT_BG = new Color(29, 43, 63);
    private static final Color CARD_BORDER = new Color(50, 67, 91);
    private static final Color TABLE_ALT = new Color(16, 26, 42);
    private static final Color ACCENT = new Color(73, 112, 166);
    private static final Color CYAN = new Color(105, 198, 190);
    private static final Color EMERALD = new Color(113, 196, 146);
    private static final Color AMBER = new Color(222, 181, 104);
    private static final Color ROSE = new Color(220, 133, 149);
    private static final Color ACTIVE_BG = new Color(25, 57, 48);
    private static final Color EXPIRED_BG = new Color(62, 36, 46);
    private static final Color TEXT_MAIN = new Color(235, 241, 248);
    private static final Color TEXT_MUTED = new Color(174, 187, 204);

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
        configureTheme();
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
        exportBtn.setToolTipText("Export the member list to a CSV file");
        resetBtn.setToolTipText("Replace current records with the sample data");

        exportBtn.addActionListener(e -> onExportCsv());
        resetBtn.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(this,
                    "This will replace all current members and coaches with the demo records. Continue?",
                    "Restore demo data", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                club.resetDemoData();
                refreshAll();
                notifyUser("Demo data restored successfully!");
            }
        });

        actions.add(exportBtn);
        actions.add(resetBtn);

        header.add(titles, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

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

    private JTabbedPane buildTabs() {
        UIManager.put("TabbedPane.contentBorderInsets", new Insets(0, 0, 0, 0));
        UIManager.put("TabbedPane.selected", CARD_BG);
        UIManager.put("TabbedPane.background", BG_DARK);
        UIManager.put("TabbedPane.foreground", TEXT_MUTED);
        UIManager.put("TabbedPane.focus", new Color(0, 0, 0, 0));
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.setBackground(CARD_BG);
        tabs.setForeground(TEXT_MAIN);
        tabs.setFocusable(false);
        tabs.setTabPlacement(JTabbedPane.TOP);
        tabs.setBorder(BorderFactory.createEmptyBorder());

        tabs.addTab("  Members Management  ", buildMembersTab());
        tabs.addTab("  Coaches & Payroll  ", buildCoachesTab());
        tabs.addTab("  Analytics & Directory  ", buildAnalyticsTab());
        return tabs;
    }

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
        addBtn.setToolTipText("Register a new member");
        updBtn.setToolTipText("Save changes to the selected member");
        togBtn.setToolTipText("Activate or expire the selected membership");
        delBtn.setToolTipText("Permanently remove the selected member");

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
        tableCard.add(createTableScrollPane(memberTable), BorderLayout.CENTER);

        panel.add(formCard, BorderLayout.WEST);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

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
        addCoachBtn.setToolTipText("Add a coach to the staff list");
        delCoachBtn.setToolTipText("Permanently remove the selected coach");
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
        tableCard.add(createTableScrollPane(coachTable), BorderLayout.CENTER);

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
        leftChartCard.setLayout(new BorderLayout(0, 8));
        JLabel chartTitle = new JLabel("PERFORMANCE BY SPORT");
        chartTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        chartTitle.setForeground(TEXT_MAIN);
        chartPanel = new SportChartPanel(club);
        JPanel chartHeading = new JPanel(new BorderLayout(0, 3));
        chartHeading.setOpaque(false);
        chartHeading.add(chartTitle, BorderLayout.NORTH);
        JLabel chartSubtitle = new JLabel("Monthly subscription revenue and active member count");
        chartSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        chartSubtitle.setForeground(TEXT_MUTED);
        chartHeading.add(chartSubtitle, BorderLayout.CENTER);
        leftChartCard.add(chartHeading, BorderLayout.NORTH);
        leftChartCard.add(chartPanel, BorderLayout.CENTER);

        JPanel rightDirCard = createCardPanel();
        rightDirCard.setLayout(new BorderLayout(0, 8));
        JPanel directoryHeading = new JPanel(new BorderLayout(0, 3));
        directoryHeading.setOpaque(false);
        JLabel dirTitle = new JLabel("CLUB DIRECTORY");
        dirTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        dirTitle.setForeground(TEXT_MAIN);
        directoryHeading.add(dirTitle, BorderLayout.NORTH);
        JLabel directorySubtitle = new JLabel("Members and coaching staff financial summaries");
        directorySubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        directorySubtitle.setForeground(TEXT_MUTED);
        directoryHeading.add(directorySubtitle, BorderLayout.CENTER);

        String[] cols = {"ID", "Name", "Role", "Financial Summary (Payable)"};
        directoryModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable dirTable = createStyledTable(directoryModel);
        dirTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        dirTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        dirTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        dirTable.getColumnModel().getColumn(3).setPreferredWidth(190);
        rightDirCard.add(directoryHeading, BorderLayout.NORTH);
        rightDirCard.add(createTableScrollPane(dirTable), BorderLayout.CENTER);

        panel.add(leftChartCard);
        panel.add(rightDirCard);
        return panel;
    }

    // ===== ربط الأزرار بدوال كلاس Club =====
    private void onAddMember() {
        try {
            int age;
            try {
                age = Integer.parseInt(mAge.getText().trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Please enter a valid numeric age.");
            }
            club.addMember(mId.getText(), mName.getText(), mPhone.getText(),
                    age, (Plan) mPlan.getSelectedItem(), (Sport) mSport.getSelectedItem());
            clearMemberForm();
            refreshAll();
            notifyUser("Member added successfully!");
        } catch (IllegalArgumentException ex) {
            notifyUser(ex.getMessage());
        }
    }

    private void onUpdateMember() {
        try {
            int age;
            try {
                age = Integer.parseInt(mAge.getText().trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Please enter a valid numeric age.");
            }
            club.updateMember(mId.getText(), mName.getText(), mPhone.getText(),
                    age, (Plan) mPlan.getSelectedItem(), (Sport) mSport.getSelectedItem());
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
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete member " + memberModel.getValueAt(r, 1) + "? This cannot be undone.",
                "Delete member", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;
        club.removeMember(memberModel.getValueAt(r, 0).toString());
        clearMemberForm();
        refreshAll();
        notifyUser("Member deleted.");
    }

    private void onAddCoach() {
        try {
            int age;
            try {
                age = Integer.parseInt(cAge.getText().trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Age must be a valid number.");
            }
            club.addCoach(cId.getText(), cName.getText(), cPhone.getText(),
                    age, (Sport) cSport.getSelectedItem(), cSalary.getText(), cExp.getText());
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
        int choice = JOptionPane.showConfirmDialog(this,
                "Remove coach " + coachModel.getValueAt(r, 1) + "? This cannot be undone.",
                "Remove coach", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;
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

    private JPanel createCardPanel() {
        return new CardPanel();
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
                new LineBorder(CARD_BORDER, 1),
                new EmptyBorder(5, 8, 5, 8)));
        f.setToolTipText("Enter a value");
        f.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(CYAN, 1), new EmptyBorder(5, 8, 5, 8)));
            }

            @Override
            public void focusLost(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(CARD_BORDER, 1), new EmptyBorder(5, 8, 5, 8)));
            }
        });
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
        t.setGridColor(CARD_BORDER);
        t.setShowVerticalLines(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowMargin(1);
        t.setSelectionBackground(ACCENT);
        t.setSelectionForeground(Color.WHITE);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                           boolean focused, int row, int column) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(
                        table, value, selected, focused, row, column);
                cell.setBorder(new EmptyBorder(0, 9, 0, 9));
                if (!selected) {
                    cell.setBackground(row % 2 == 0 ? BG_DARK : TABLE_ALT);
                    cell.setForeground(TEXT_MAIN);
                }
                return cell;
            }
        });

        JTableHeader header = t.getTableHeader();
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);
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

    private JScrollPane createTableScrollPane(JTable table) {
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(CARD_BORDER));
        scrollPane.getViewport().setBackground(BG_DARK);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    private void configureTheme() {
        UIManager.put("OptionPane.background", CARD_BG);
        UIManager.put("Panel.background", CARD_BG);
        UIManager.put("OptionPane.messageForeground", TEXT_MAIN);
        UIManager.put("Button.background", CARD_BG);
        UIManager.put("Button.foreground", TEXT_MAIN);
        UIManager.put("TabbedPane.contentAreaColor", CARD_BG);
        UIManager.put("TabbedPane.unselectedBackground", BG_DARK);
        UIManager.put("TabbedPane.selected", CARD_BG);
    }

    static class CardPanel extends JPanel {
        CardPanel() {
            setOpaque(false);
            setBorder(new EmptyBorder(14, 14, 14, 14));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CARD_BG);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g2.setColor(CARD_BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private void notifyUser(String msg) {
        JOptionPane.showMessageDialog(this, msg, "ABH Elite Club", JOptionPane.INFORMATION_MESSAGE);
    }

    static class ModernButton extends JButton {
        private final Color baseColor;
        ModernButton(String text, Color bg) {
            super(text);
            this.baseColor = bg;
            setForeground(contrastText(bg));
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorder(new EmptyBorder(8, 14, 8, 14));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color buttonColor = getModel().isPressed() ? baseColor.darker()
                    : getModel().isRollover() ? baseColor.brighter() : baseColor;
            g2.setColor(buttonColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }

        private static Color contrastText(Color background) {
            double luminance = (0.299 * background.getRed() + 0.587 * background.getGreen()
                    + 0.114 * background.getBlue()) / 255.0;
            return luminance > 0.58 ? BG_DARK : Color.WHITE;
        }
    }

    static class KpiCard extends JPanel {
        private final JLabel valLabel, subLabel;
        private final Color stripe;
        KpiCard(String title, String val, String sub, Color stripe) {
            this.stripe = stripe;
            setOpaque(false);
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
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CARD_BG);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g2.setColor(CARD_BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(stripe);
            g2.fillRoundRect(0, 0, 5, getHeight(), 5, 5);
            g2.dispose();
        }
    }

    static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
            String status = String.valueOf(val);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setFont(new Font("SansSerif", Font.BOLD, 11));
            if (!sel) {
                boolean active = "ACTIVE".equals(status);
                l.setBackground(active ? ACTIVE_BG : EXPIRED_BG);
                l.setForeground(active ? EMERALD : ROSE);
            }
            return l;
        }
    }

    static class SportChartPanel extends JPanel {
        private static final Color BAR_COLOR = CYAN;
        private final Club club;
        SportChartPanel(Club club) {
            this.club = club;
            setOpaque(false);
            setBorder(new EmptyBorder(12, 4, 8, 4));
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Sport[] sports = Sport.values();
            double maxRevenue = 0;
            for (Sport sport : sports) {
                maxRevenue = Math.max(maxRevenue, club.getRevenueBySport(sport));
            }

            int width = getWidth();
            int labelWidth = Math.max(82, Math.min(115, width / 4));
            int detailsWidth = Math.max(100, Math.min(132, width / 3));
            int chartX = labelWidth;
            int chartWidth = Math.max(20, width - labelWidth - detailsWidth - 12);
            int detailsX = chartX + chartWidth + 12;
            int top = 38;
            int rowHeight = Math.max(48, Math.min(58, (getHeight() - top - 4) / Math.max(1, sports.length)));

            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2.setColor(TEXT_MUTED);
            g2.drawString("MONTHLY REVENUE", chartX, 15);
            g2.drawString("MEMBERS", detailsX, 15);

            int tickCount = 4;
            for (int tick = 0; tick <= tickCount; tick++) {
                int x = chartX + chartWidth * tick / tickCount;
                g2.setColor(CARD_BORDER);
                g2.drawLine(x, top - 5, x, top + sports.length * rowHeight - 8);
                String label = (int) (maxRevenue * tick / tickCount) + "";
                FontMetrics metrics = g2.getFontMetrics();
                int labelX = Math.max(chartX, Math.min(x - metrics.stringWidth(label) / 2,
                        chartX + chartWidth - metrics.stringWidth(label)));
                g2.setColor(TEXT_MUTED);
                g2.drawString(label, labelX, top - 10);
            }

            for (int i = 0; i < sports.length; i++) {
                Sport sport = sports[i];
                double revenue = club.getRevenueBySport(sport);
                int members = club.getMemberCountBySport(sport);
                int y = top + i * rowHeight;
                int barY = y + 3;
                int barHeight = 16;
                int barWidth = maxRevenue == 0 ? 0 : (int) Math.round(chartWidth * revenue / maxRevenue);

                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                g2.setColor(TEXT_MAIN);
                g2.drawString(sport.toString(), 0, barY + 13);

                g2.setColor(INPUT_BG);
                g2.fillRoundRect(chartX, barY, chartWidth, barHeight, 9, 9);
                if (barWidth > 0) {
                    g2.setColor(BAR_COLOR);
                    g2.fillRoundRect(chartX, barY, Math.max(8, barWidth), barHeight, 9, 9);
                }

                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                g2.setColor(TEXT_MAIN);
                g2.drawString(members + (members == 1 ? " member" : " members"), detailsX, barY + 13);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
                g2.setColor(TEXT_MUTED);
                g2.drawString(String.format("%,.0f EGP", revenue), chartX, barY + 34);
            }
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}