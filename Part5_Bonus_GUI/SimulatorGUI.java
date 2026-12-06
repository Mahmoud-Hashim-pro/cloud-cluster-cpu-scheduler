import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Modern Graphical User Interface (GUI) for Cloud-Cluster CPU Scheduling Simulator.
 * Fulfills the Assignment 2 Bonus requirement.
 */
public class SimulatorGUI extends JFrame {

    // Process Table Components
    private DefaultTableModel processTableModel;
    private JTable processTable;

    // Controls
    private JComboBox<String> algorithmCombo;
    private JComboBox<String> presetCombo;
    private JSpinner quantumSpinner;
    private JSpinner contextSwitchSpinner;
    private JSpinner agingIntervalSpinner;

    // Output Components
    private JTabbedPane mainTabs;
    private DefaultTableModel resultsTableModel;
    private JTable resultsTable;
    private DefaultTableModel matrixTableModel;
    private JTable matrixTable;
    private GanttChartPanel ganttPanel;

    // KPI Summary Labels
    private JLabel avgTurnaroundLabel;
    private JLabel avgWaitingLabel;
    private JLabel avgResponseLabel;
    private JLabel cpuUtilLabel;
    private JLabel throughputLabel;

    // Comparison Tab Components
    private DefaultTableModel comparisonTableModel;
    private JTable comparisonTable;
    private JTextArea sensitivityTextArea;

    // Schedulers
    private final AcsScheduler acsScheduler = new AcsScheduler();
    private final SjfScheduler sjfScheduler = new SjfScheduler();
    private SimulationResult lastResult = null;

    public SimulatorGUI() {
        super("Cloud-Cluster CPU Scheduling Simulator - Assignment 2 (Bonus GUI)");
        initUI();
        loadPreset(0); // Load Test Case 1 by default
        runSimulation(); // Populate initial view on launch
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 850);
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);

        JPanel contentPane = new JPanel(new BorderLayout(10, 10));
        contentPane.setBorder(new EmptyBorder(10, 12, 10, 12));
        contentPane.setBackground(new Color(245, 247, 250));
        setContentPane(contentPane);

        // Header
        JPanel headerPanel = createHeaderPanel();
        contentPane.add(headerPanel, BorderLayout.NORTH);

        // Center split pane: Left is Configuration & Process Input, Right is Tabbed Results
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(420);
        splitPane.setContinuousLayout(true);

        JPanel leftPanel = createLeftControlPanel();
        JPanel rightPanel = createRightResultsPanel();

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);
        contentPane.add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(24, 43, 73));
        header.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel titleLabel = new JLabel("Cloud-Cluster CPU Scheduling Simulator");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subLabel = new JLabel("FCAI Cairo University | CS241: OS-1 | Group 6 | Preemptive SJF & Adaptive Container Scheduler (ACS)");
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subLabel.setForeground(new Color(200, 220, 245));

        header.add(titleLabel, BorderLayout.NORTH);
        header.add(subLabel, BorderLayout.SOUTH);
        return header;
    }

    private JPanel createLeftControlPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setOpaque(false);

        // Settings Box
        JPanel settingsBox = new JPanel(new GridBagLayout());
        settingsBox.setBackground(Color.WHITE);
        settingsBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(200, 210, 225)), "Simulator Configuration",
                        TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14), new Color(30, 50, 80)),
                new EmptyBorder(8, 10, 8, 10)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 4, 4, 4);

        // Algorithm selector
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35;
        settingsBox.add(new JLabel("Scheduler:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        algorithmCombo = new JComboBox<>(new String[]{
                "Adaptive Container Scheduler (ACS)",
                "Preemptive Shortest-Job First (SJF)",
                "Compare Both (Side-by-Side)"
        });
        settingsBox.add(algorithmCombo, gbc);

        // Presets selector
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.35;
        settingsBox.add(new JLabel("Load Preset:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        presetCombo = new JComboBox<>(new String[]{
                "Test Case 1 (Q=3, CS=0)",
                "Test Case 2 (Q=3, CS=1, Aging=4)",
                "Test Case 3: Mixed Cloud (5 Containers)",
                "Test Case 4: Starvation & Aging",
                "Test Case 5: Frequent Preemption"
        });
        presetCombo.addActionListener(e -> {
            int idx = presetCombo.getSelectedIndex();
            if (idx >= 0) loadPreset(idx);
        });
        settingsBox.add(presetCombo, gbc);

        // Quantum
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.35;
        settingsBox.add(new JLabel("Quantum (Q):"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        quantumSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 100, 1));
        settingsBox.add(quantumSpinner, gbc);

        // Context Switch
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.35;
        settingsBox.add(new JLabel("Context Switch (CS):"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        contextSwitchSpinner = new JSpinner(new SpinnerNumberModel(1, 0, 10, 1));
        settingsBox.add(contextSwitchSpinner, gbc);

        // Aging Interval
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.35;
        settingsBox.add(new JLabel("Aging Interval:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        agingIntervalSpinner = new JSpinner(new SpinnerNumberModel(4, 1, 50, 1));
        settingsBox.add(agingIntervalSpinner, gbc);

        panel.add(settingsBox, BorderLayout.NORTH);

        // Process Table
        JPanel tableBox = new JPanel(new BorderLayout(5, 5));
        tableBox.setBackground(Color.WHITE);
        tableBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(200, 210, 225)), "Process Queue",
                        TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14), new Color(30, 50, 80)),
                new EmptyBorder(6, 6, 6, 6)
        ));

        String[] cols = {"Process", "Arrival", "Burst", "Priority"};
        processTableModel = new DefaultTableModel(cols, 0);
        processTable = new JTable(processTableModel);
        processTable.setRowHeight(24);
        processTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        centerTableData(processTable);

        JScrollPane scroll = new JScrollPane(processTable);
        tableBox.add(scroll, BorderLayout.CENTER);

        // Process action buttons
        JPanel tblBtnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 4));
        tblBtnRow.setBackground(Color.WHITE);
        JButton addBtn = new JButton("+ Add Task");
        JButton delBtn = new JButton("- Remove");
        JButton clearBtn = new JButton("Clear All");

        addBtn.addActionListener(this::onAddProcess);
        delBtn.addActionListener(e -> {
            int row = processTable.getSelectedRow();
            if (row >= 0) processTableModel.removeRow(row);
        });
        clearBtn.addActionListener(e -> processTableModel.setRowCount(0));

        tblBtnRow.add(addBtn);
        tblBtnRow.add(delBtn);
        tblBtnRow.add(clearBtn);
        tableBox.add(tblBtnRow, BorderLayout.SOUTH);

        panel.add(tableBox, BorderLayout.CENTER);

        // Action Run Button
        JPanel bottomRunPanel = new JPanel(new GridLayout(1, 2, 8, 8));
        bottomRunPanel.setOpaque(false);

        JButton runBtn = new JButton("Run Simulation");
        runBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        runBtn.setBackground(new Color(24, 134, 75));
        runBtn.setForeground(Color.WHITE);
        runBtn.setFocusPainted(false);
        runBtn.setPreferredSize(new Dimension(0, 42));
        runBtn.addActionListener(e -> runSimulation());

        JButton exportBtn = new JButton("Export Report");
        exportBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        exportBtn.setBackground(new Color(51, 102, 187));
        exportBtn.setForeground(Color.WHITE);
        exportBtn.setFocusPainted(false);
        exportBtn.addActionListener(e -> exportCurrentResults());

        bottomRunPanel.add(runBtn);
        bottomRunPanel.add(exportBtn);
        panel.add(bottomRunPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createRightResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        mainTabs = new JTabbedPane();
        mainTabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Tab 1: Overview & Gantt Chart
        JPanel overviewTab = createOverviewTab();
        mainTabs.addTab("Overview & Gantt Chart", overviewTab);

        // Tab 2: Heuristic Demotion Matrices
        JPanel matrixTab = createMatrixTab();
        mainTabs.addTab("Heuristic Demotion Matrices", matrixTab);

        // Tab 3: Scheduler Comparison
        JPanel comparisonTab = createComparisonTab();
        mainTabs.addTab("Algorithm Comparison (SJF vs ACS)", comparisonTab);

        // Tab 4: Sensitivity Analysis
        JPanel sensitivityTab = createSensitivityTab();
        mainTabs.addTab("Sensitivity Analysis (Q & CS)", sensitivityTab);

        panel.add(mainTabs, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createOverviewTab() {
        JPanel tab = new JPanel(new BorderLayout(8, 8));
        tab.setBorder(new EmptyBorder(8, 8, 8, 8));
        tab.setBackground(Color.WHITE);

        // KPI Cards Row
        JPanel kpiPanel = new JPanel(new GridLayout(1, 5, 8, 8));
        kpiPanel.setOpaque(false);

        avgTurnaroundLabel = createKpiCard(kpiPanel, "Avg Turnaround", "0.00", new Color(41, 128, 185));
        avgWaitingLabel = createKpiCard(kpiPanel, "Avg Waiting", "0.00", new Color(39, 174, 96));
        avgResponseLabel = createKpiCard(kpiPanel, "Avg Response", "0.00", new Color(142, 68, 173));
        cpuUtilLabel = createKpiCard(kpiPanel, "CPU Utilization", "0.0%", new Color(211, 84, 0));
        throughputLabel = createKpiCard(kpiPanel, "Throughput", "0.00", new Color(44, 62, 80));

        tab.add(kpiPanel, BorderLayout.NORTH);

        // Center: Process Results Table & Gantt Chart
        JPanel centerContent = new JPanel(new BorderLayout(8, 8));
        centerContent.setOpaque(false);

        // Results Table
        String[] rCols = {"Process", "Arrival", "Burst", "Priority", "Response Time", "Finish Time", "Turnaround", "Waiting Time"};
        resultsTableModel = new DefaultTableModel(rCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        resultsTable = new JTable(resultsTableModel);
        resultsTable.setRowHeight(24);
        resultsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        centerTableData(resultsTable);

        JScrollPane tableScroll = new JScrollPane(resultsTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(210, 220, 235)), "Process Performance Metrics",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 13), new Color(40, 60, 90)));
        tableScroll.setPreferredSize(new Dimension(0, 180));
        centerContent.add(tableScroll, BorderLayout.NORTH);

        // Gantt Chart Component
        ganttPanel = new GanttChartPanel();
        centerContent.add(ganttPanel, BorderLayout.CENTER);

        tab.add(centerContent, BorderLayout.CENTER);
        return tab;
    }

    private JLabel createKpiCard(JPanel parent, String title, String val, Color barColor) {
        JPanel card = new JPanel(new BorderLayout(2, 2));
        card.setBackground(new Color(248, 250, 252));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, barColor),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(225, 230, 240)),
                        new EmptyBorder(6, 10, 6, 10)
                )
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLbl.setForeground(new Color(100, 115, 130));

        JLabel valLbl = new JLabel(val);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valLbl.setForeground(new Color(25, 35, 45));

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valLbl, BorderLayout.CENTER);
        parent.add(card);
        return valLbl;
    }

    private JPanel createMatrixTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));
        panel.setBackground(Color.WHITE);

        String[] cols = {"Time Step", "Active Task", "Action / Execution Details", "Tier 1 (Round Robin)", "Tier 2 (Batch Priority & Aging)", "Aging & Decision Notes"};
        matrixTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        matrixTable = new JTable(matrixTableModel) {
            @Override
            public String getToolTipText(java.awt.event.MouseEvent e) {
                int row = rowAtPoint(e.getPoint());
                int col = columnAtPoint(e.getPoint());
                if (row >= 0 && col >= 0) {
                    Object val = getValueAt(row, col);
                    return val != null ? val.toString() : null;
                }
                return null;
            }
        };
        matrixTable.setRowHeight(24);
        matrixTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        matrixTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        matrixTable.getColumnModel().getColumn(0).setPreferredWidth(75);
        matrixTable.getColumnModel().getColumn(1).setPreferredWidth(85);
        matrixTable.getColumnModel().getColumn(2).setPreferredWidth(230);
        matrixTable.getColumnModel().getColumn(3).setPreferredWidth(260);
        matrixTable.getColumnModel().getColumn(4).setPreferredWidth(260);
        matrixTable.getColumnModel().getColumn(5).setPreferredWidth(280);
        centerTableData(matrixTable);

        JScrollPane scroll = new JScrollPane(matrixTable);
        scroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(210, 220, 235)),
                "Time-Step Heuristic Demotion Matrices & Queue States (Requirement 2)",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 13), new Color(40, 60, 90)));

        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createComparisonTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));
        panel.setBackground(Color.WHITE);

        String[] cols = {"Scheduler", "Avg Turnaround", "Avg Waiting", "Avg Response", "CPU Util (%)", "Throughput", "Context Switches"};
        comparisonTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        comparisonTable = new JTable(comparisonTableModel);
        comparisonTable.setRowHeight(28);
        comparisonTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comparisonTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        comparisonTable.getColumnModel().getColumn(0).setPreferredWidth(230);
        centerTableData(comparisonTable);

        JScrollPane scroll = new JScrollPane(comparisonTable);
        scroll.setPreferredSize(new Dimension(0, 160));
        panel.add(scroll, BorderLayout.NORTH);

        JTextArea explanation = new JTextArea();
        explanation.setEditable(false);
        explanation.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        explanation.setBackground(new Color(250, 252, 255));
        explanation.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(210, 220, 235)), "Trade-Off Analysis & Behavioral Insights",
                        TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 13), new Color(40, 60, 90)),
                new EmptyBorder(10, 10, 10, 10)
        ));
        explanation.setText(
                "Key Scheduler Trade-Offs:\n\n" +
                "1. Preemptive Shortest-Job First (SJF):\n" +
                "   - Mathematically minimizes average waiting and turnaround time.\n" +
                "   - High context-switch overhead when frequent short tasks preempt long ones.\n" +
                "   - Vulnerable to starvation for long batch jobs unless external aging is added.\n\n" +
                "2. Adaptive Container Scheduler (ACS):\n" +
                "   - Tier 1 provides immediate response time for short interactive container tasks.\n" +
                "   - Tier 2 demotion isolates heavy batch jobs and runs them non-preemptively, eliminating context-switch churn.\n" +
                "   - Tier 3 aging prevents starvation by systematically boosting waiting batch tasks.\n" +
                "   - Balances interactive responsiveness with maximum CPU throughput."
        );
        panel.add(new JScrollPane(explanation), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSensitivityTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));
        panel.setBackground(Color.WHITE);

        sensitivityTextArea = new JTextArea();
        sensitivityTextArea.setEditable(false);
        sensitivityTextArea.setLineWrap(true);
        sensitivityTextArea.setWrapStyleWord(true);
        sensitivityTextArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        sensitivityTextArea.setBackground(new Color(248, 250, 252));
        sensitivityTextArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(210, 220, 235)),
                        "Sensitivity Analysis: Impact of Quantum (Q) and Context Switch (CS) on Scheduling Metrics",
                        TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 13), new Color(40, 60, 90)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JScrollPane scroll = new JScrollPane(sensitivityTextArea);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void centerTableData(JTable table) {
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    private void onAddProcess(ActionEvent e) {
        JTextField nameField = new JTextField("P" + (processTableModel.getRowCount() + 1));
        JTextField arrivalField = new JTextField("0");
        JTextField burstField = new JTextField("4");
        JTextField prioField = new JTextField("1");

        Object[] msg = {
                "Process Name:", nameField,
                "Arrival Time:", arrivalField,
                "Burst Time:", burstField,
                "Initial Priority:", prioField
        };

        int option = JOptionPane.showConfirmDialog(this, msg, "Add New Process / Container Task", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String n = nameField.getText().trim();
                int a = Integer.parseInt(arrivalField.getText().trim());
                int b = Integer.parseInt(burstField.getText().trim());
                int p = Integer.parseInt(prioField.getText().trim());
                if (b <= 0 || a < 0) {
                    JOptionPane.showMessageDialog(this, "Burst must be > 0 and arrival >= 0", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                processTableModel.addRow(new Object[]{n, a, b, p});
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid integers.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadPreset(int idx) {
        processTableModel.setRowCount(0);
        TestCases.TestCaseData tc;
        switch (idx) {
            case 0: tc = TestCases.getTestCase1(); break;
            case 1: tc = TestCases.getTestCase2(); break;
            case 2: tc = TestCases.getTestCase3_CloudMixed(); break;
            case 3: tc = TestCases.getTestCase4_AgingStarvation(); break;
            case 4: tc = TestCases.getTestCase5_PreemptionSensitivity(); break;
            default: tc = TestCases.getTestCase1(); break;
        }

        for (Process p : tc.processes) {
            processTableModel.addRow(new Object[]{p.getName(), p.getArrivalTime(), p.getBurstTime(), p.getInitialPriority()});
        }
        quantumSpinner.setValue(tc.quantum);
        contextSwitchSpinner.setValue(tc.contextSwitch);
        agingIntervalSpinner.setValue(tc.agingInterval);
    }

    private List<Process> extractProcessesFromTable() {
        List<Process> list = new ArrayList<>();
        for (int i = 0; i < processTableModel.getRowCount(); i++) {
            String n = processTableModel.getValueAt(i, 0).toString().trim();
            int a = Integer.parseInt(processTableModel.getValueAt(i, 1).toString().trim());
            int b = Integer.parseInt(processTableModel.getValueAt(i, 2).toString().trim());
            int p = Integer.parseInt(processTableModel.getValueAt(i, 3).toString().trim());
            list.add(new Process(n, a, b, p));
        }
        return list;
    }

    private void runSimulation() {
        List<Process> procs = extractProcessesFromTable();
        if (procs.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add at least one process to simulate.", "Empty Process List", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int q = (int) quantumSpinner.getValue();
        int cs = (int) contextSwitchSpinner.getValue();
        int aging = (int) agingIntervalSpinner.getValue();
        int algoChoice = algorithmCombo.getSelectedIndex();

        SimulationResult result;
        if (algoChoice == 1) {
            result = sjfScheduler.schedule(procs, q, cs, aging);
        } else {
            result = acsScheduler.schedule(procs, q, cs, aging);
        }
        lastResult = result;

        // Update Overview Table
        resultsTableModel.setRowCount(0);
        for (Process p : result.getProcesses()) {
            resultsTableModel.addRow(new Object[]{
                    p.getName(), p.getArrivalTime(), p.getBurstTime(), p.getInitialPriority(),
                    p.getResponseTime(), p.getFinishTime(), p.getTurnaroundTime(), p.getWaitingTime()
            });
        }

        // Update KPIs
        avgTurnaroundLabel.setText(String.format("%.2f", result.getAverageTurnaroundTime()));
        avgWaitingLabel.setText(String.format("%.2f", result.getAverageWaitingTime()));
        avgResponseLabel.setText(String.format("%.2f", result.getAverageResponseTime()));
        cpuUtilLabel.setText(String.format("%.1f%%", result.getCpuUtilization()));
        throughputLabel.setText(String.format("%.3f", result.getThroughput()));

        // Update Gantt Chart
        ganttPanel.setSimulationData(result);

        // Update Matrix Table (adapt headers & columns cleanly for SJF vs ACS)
        boolean isSjf = (algoChoice == 1);
        matrixTable.getColumnModel().getColumn(3).setHeaderValue(
                isSjf ? "Ready Queue (SRTF)" : "Tier 1 (Round Robin)");
        matrixTable.getColumnModel().getColumn(4).setHeaderValue(
                isSjf ? "Scheduling Mode" : "Tier 2 (Batch Priority & Aging)");
        matrixTable.getTableHeader().repaint();

        matrixTableModel.setRowCount(0);
        for (TimeStepSnapshot snap : result.getSnapshots()) {
            String col3 = isSjf ? snap.getReadyQueueState() : snap.getTier1State();
            String col4 = isSjf ? "Preemptive SJF" : snap.getTier2State();
            matrixTableModel.addRow(new Object[]{
                    snap.getTime(), snap.getActiveProcess(), snap.getAction(),
                    col3, col4, snap.getNotes()
            });
        }

        // Update Comparison Table
        SimulationResult sjfRes = sjfScheduler.schedule(procs, q, cs, aging);
        SimulationResult acsRes = acsScheduler.schedule(procs, q, cs, aging);

        comparisonTableModel.setRowCount(0);
        comparisonTableModel.addRow(new Object[]{
                "Adaptive Container Scheduler (ACS)",
                String.format("%.2f", acsRes.getAverageTurnaroundTime()),
                String.format("%.2f", acsRes.getAverageWaitingTime()),
                String.format("%.2f", acsRes.getAverageResponseTime()),
                String.format("%.1f%%", acsRes.getCpuUtilization()),
                String.format("%.4f", acsRes.getThroughput()),
                acsRes.getTotalContextSwitchTime()
        });
        comparisonTableModel.addRow(new Object[]{
                "Preemptive Shortest-Job First (SJF)",
                String.format("%.2f", sjfRes.getAverageTurnaroundTime()),
                String.format("%.2f", sjfRes.getAverageWaitingTime()),
                String.format("%.2f", sjfRes.getAverageResponseTime()),
                String.format("%.1f%%", sjfRes.getCpuUtilization()),
                String.format("%.4f", sjfRes.getThroughput()),
                sjfRes.getTotalContextSwitchTime()
        });

        // Run Sensitivity Analysis Matrix
        runSensitivityAnalysis(procs, aging);

        if (algoChoice == 2) {
            mainTabs.setSelectedIndex(2); // Switch to comparison tab
        }
    }

    private void runSensitivityAnalysis(List<Process> procs, int agingInterval) {
        StringBuilder sb = new StringBuilder();
        sb.append("=========================================================================================\n");
        sb.append(String.format("         ACS SENSITIVITY MATRIX: QUANTUM (Q) vs CONTEXT SWITCH (CS) [Aging = %d]        \n", agingInterval));
        sb.append("=========================================================================================\n\n");
        sb.append(String.format("%-6s | %-6s | %-16s | %-16s | %-16s | %-12s\n",
                "Q", "CS", "Avg Turnaround", "Avg Waiting", "Avg Response", "CPU Util (%)"));
        sb.append("-".repeat(88)).append("\n");

        int[] qVals = {1, 2, 3, 4, 6};
        int[] csVals = {0, 1, 2};

        for (int q : qVals) {
            for (int cs : csVals) {
                SimulationResult res = acsScheduler.schedule(procs, q, cs, agingInterval);
                sb.append(String.format("%-6d | %-6d | %-16.2f | %-16.2f | %-16.2f | %-12.1f\n",
                        q, cs, res.getAverageTurnaroundTime(), res.getAverageWaitingTime(),
                        res.getAverageResponseTime(), res.getCpuUtilization()));
            }
            sb.append("-".repeat(88)).append("\n");
        }

        sb.append("\nOBSERVATIONS:\n");
        sb.append("1. Increasing CS directly increases both average waiting time and turnaround time, penalizing heavy preemption.\n");
        sb.append("2. When Q is too small (e.g. Q=1), processes frequently exhaust their quantum, triggering repeated context switches.\n");
        sb.append("3. Once batch jobs reach Tier 2, they run non-preemptively to completion, maintaining high CPU utilization.\n");

        sensitivityTextArea.setText(sb.toString());
    }

    private void exportCurrentResults() {
        if (lastResult == null) {
            JOptionPane.showMessageDialog(this, "Please run a simulation before exporting.", "No Data", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("scheduling_report_export.txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(chooser.getSelectedFile()))) {
                pw.println("CLOUD-CLUSTER CPU SCHEDULING SIMULATION REPORT");
                pw.println("Algorithm: " + lastResult.getAlgorithmName());
                pw.println("Parameters: Quantum=" + lastResult.getQuantum() +
                        ", ContextSwitch=" + lastResult.getContextSwitch() +
                        ", AgingInterval=" + lastResult.getAgingInterval());
                pw.println();
                pw.println("PERFORMANCE METRICS TABLE:");
                pw.println(lastResult.getProcessMetricsTable());
                pw.println();
                pw.println("GANTT TIMELINE:");
                pw.println(lastResult.getGanttChartString());
                pw.println();
                pw.println("TIME-STEP DEMOTION MATRIX TRACE:");
                for (TimeStepSnapshot s : lastResult.getSnapshots()) {
                    pw.println(s.toString());
                }
                JOptionPane.showMessageDialog(this, "Results successfully exported!", "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error exporting file: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Custom JPanel for rendering an interactive, color-coded Gantt chart.
     */
    static class GanttChartPanel extends JPanel {
        private SimulationResult result;
        private final Map<String, Color> colorMap = new HashMap<>();
        private final Color[] palette = {
                new Color(52, 152, 219),  // Blue
                new Color(46, 204, 113),  // Green
                new Color(155, 89, 182),  // Purple
                new Color(241, 196, 15),  // Yellow
                new Color(230, 126, 34),  // Orange
                new Color(26, 188, 156),  // Turquoise
                new Color(231, 76, 60)    // Red
        };

        public GanttChartPanel() {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(new Color(210, 220, 235)), "Visual Gantt Timeline & Context Switch Overhead",
                    TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 13), new Color(40, 60, 90)));
            setPreferredSize(new Dimension(0, 180));
        }

        public void setSimulationData(SimulationResult result) {
            this.result = result;
            colorMap.clear();
            if (result != null) {
                int cIdx = 0;
                for (Process p : result.getProcesses()) {
                    if (!colorMap.containsKey(p.getName())) {
                        colorMap.put(p.getName(), palette[cIdx % palette.length]);
                        cIdx++;
                    }
                }
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (result == null || result.getGanttSegments().isEmpty()) {
                g.setColor(new Color(140, 150, 165));
                g.setFont(new Font("Segoe UI", Font.ITALIC, 14));
                g.drawString("Run a simulation to generate the visual Gantt chart timeline.", 30, 80);
                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int totalTime = result.getTotalTime();
            if (totalTime == 0) totalTime = 1;

            int padX = 30;
            int barY = 72;
            int barHeight = 44;
            int availWidth = getWidth() - 2 * padX;

            double pxPerUnit = (double) availWidth / totalTime;
            int lastTickX = -100;

            for (GanttSegment seg : result.getGanttSegments()) {
                int x = padX + (int) Math.round(seg.getStartTime() * pxPerUnit);
                int w = (int) Math.round(seg.getDuration() * pxPerUnit);
                if (w < 2) w = 2;

                Color fillColor;
                if (seg.isContextSwitch()) {
                    fillColor = new Color(230, 80, 80); // Red for context switch
                } else if (seg.isIdle()) {
                    fillColor = new Color(210, 215, 220);
                } else {
                    fillColor = colorMap.getOrDefault(seg.getProcessName(), new Color(70, 130, 180));
                }

                // Bar
                g2.setColor(fillColor);
                g2.fillRect(x, barY, w, barHeight);
                g2.setColor(new Color(30, 30, 30, 180));
                g2.drawRect(x, barY, w, barHeight);

                // Label
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                String label = seg.isContextSwitch() ? "CS" : (seg.isIdle() ? "IDLE" : seg.getProcessName());
                FontMetrics fm = g2.getFontMetrics();
                int labelW = fm.stringWidth(label);
                if (w >= labelW + 4) {
                    g2.drawString(label, x + (w - labelW) / 2, barY + (barHeight + fm.getAscent() - fm.getDescent()) / 2);
                }

                // Time ticks (skip if too close to previous tick)
                if (x - lastTickX >= 14) {
                    g2.setColor(new Color(80, 90, 100));
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                    g2.drawString(String.valueOf(seg.getStartTime()), x - 4, barY + barHeight + 16);
                    lastTickX = x;
                }
            }

            // Final tick
            int endX = padX + (int) Math.round(totalTime * pxPerUnit);
            g2.setColor(new Color(80, 90, 100));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.drawString(String.valueOf(totalTime), endX - 4, barY + barHeight + 16);

            // Legend (auto-wraps cleanly when many processes exist)
            int legY = 24;
            int legX = padX;
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            FontMetrics legFm = g2.getFontMetrics();

            // CS legend
            g2.setColor(new Color(230, 80, 80));
            g2.fillRect(legX, legY, 12, 12);
            g2.setColor(Color.BLACK);
            g2.drawRect(legX, legY, 12, 12);
            g2.drawString("Context Switch (CS)", legX + 16, legY + 10);
            legX += 145;

            for (Map.Entry<String, Color> entry : colorMap.entrySet()) {
                int itemWidth = 24 + legFm.stringWidth(entry.getKey()) + 14;
                if (legX + itemWidth > getWidth() - padX) {
                    legX = padX;
                    legY += 18;
                }
                g2.setColor(entry.getValue());
                g2.fillRect(legX, legY, 12, 12);
                g2.setColor(Color.BLACK);
                g2.drawRect(legX, legY, 12, 12);
                g2.drawString(entry.getKey(), legX + 16, legY + 10);
                legX += itemWidth;
            }

            g2.dispose();
        }
    }
}
