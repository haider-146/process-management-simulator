import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class GUI extends JFrame {

    // ================= DARK THEME COLORS =================

    private static final Color BG          = new Color(18, 22, 30);
    private static final Color HEADER_BG   = new Color(12, 16, 24);
    private static final Color PANEL       = new Color(28, 34, 46);
    private static final Color PANEL_ALT   = new Color(34, 41, 56);
    private static final Color BORDER_COL  = new Color(52, 62, 82);
    private static final Color TEXT        = new Color(226, 232, 242);
    private static final Color MUTED       = new Color(140, 150, 170);
    private static final Color ACCENT      = new Color(88, 140, 255);
    private static final Color SELECTION   = new Color(45, 75, 140);

    private static final Color GREEN       = new Color(46, 160, 100);
    private static final Color RED         = new Color(200, 70, 80);
    private static final Color BLUE        = new Color(60, 115, 225);
    private static final Color SLATE       = new Color(85, 98, 125);

    private ProcessManager manager = new ProcessManager();

    private JTextField nameField;
    private JTextField arrivalField;
    private JTextField burstField;
    private JTextField priorityField;
    private JTextField quantumField;

    private JComboBox<String> algorithmBox;

    private DefaultTableModel tableModel;
    private JTable processTable;

    private JTextArea outputArea;
    private GanttChartPanel ganttChart;

    public GUI() {

        setTitle("Process Management Simulator");
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 650));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(8, 8));

        createHeader();
        createMainPanel();
        createBottomSection();

        redirectConsoleOutput();
        refreshTable();
    }

    // ================= GLOBAL DARK THEME =================

    private static void applyDarkTheme() {

        try {
            UIManager.setLookAndFeel(
                    UIManager.getCrossPlatformLookAndFeelClassName()
            );
        } catch (Exception ignored) {
        }

        UIManager.put("Panel.background", PANEL);
        UIManager.put("Label.foreground", TEXT);

        UIManager.put("OptionPane.background", PANEL);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("OptionPane.foreground", TEXT);

        UIManager.put("TextField.background", PANEL_ALT);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", TEXT);
        UIManager.put("TextField.selectionBackground", SELECTION);
        UIManager.put("TextField.selectionForeground", Color.WHITE);

        UIManager.put("ComboBox.background", PANEL_ALT);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("ComboBox.selectionBackground", SELECTION);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("ComboBox.buttonBackground", PANEL_ALT);

        UIManager.put("ScrollPane.background", PANEL);
        UIManager.put("Viewport.background", PANEL);

        UIManager.put("ScrollBar.background", PANEL);
        UIManager.put("ScrollBar.track", PANEL);
        UIManager.put("ScrollBar.thumb", BORDER_COL);
        UIManager.put("ScrollBar.thumbShadow", BORDER_COL);
        UIManager.put("ScrollBar.thumbHighlight", BORDER_COL);
        UIManager.put("ScrollBar.thumbDarkShadow", BORDER_COL);

        UIManager.put("ToolTip.background", PANEL_ALT);
        UIManager.put("ToolTip.foreground", TEXT);

        UIManager.put("Button.background", SLATE);
        UIManager.put("Button.foreground", Color.WHITE);
    }

    // ================= STYLE HELPERS =================

    private static Border titledBorder(String title) {

        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_COL, 1, true),
                " " + title + " ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13),
                ACCENT
        );

        return border;
    }

    private static void styleField(JTextField field) {

        field.setBackground(PANEL_ALT);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COL, 1, true),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
    }

    private static JLabel styledLabel(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return label;
    }

    private static void styleScrollPane(JScrollPane scroll) {

        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COL));
        scroll.getViewport().setBackground(PANEL);
        scroll.setBackground(PANEL);
    }

    // ================= MODERN BUTTON =================

    private static class ModernButton extends JButton {

        private final Color baseColor;
        private boolean hovered = false;

        ModernButton(String text, Color baseColor) {

            super(text);
            this.baseColor = baseColor;

            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setMargin(new Insets(0, 4, 0, 4));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {

                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            Color color = baseColor;

            if (getModel().isPressed()) {
                color = baseColor.darker();
            } else if (hovered) {
                color = baseColor.brighter();
            }

            g2.setColor(color);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();

            super.paintComponent(g);
        }
    }

    // ================= HEADER =================

    private void createHeader() {

        JLabel heading = new JLabel(
                "PROCESS MANAGEMENT SIMULATOR",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Segoe UI", Font.BOLD, 26));
        heading.setForeground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout()) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setPaint(new GradientPaint(
                        0, 0, HEADER_BG,
                        getWidth(), 0, new Color(30, 45, 85)
                ));
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(ACCENT);
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);

                g2.dispose();
            }
        };

        header.setOpaque(false);
        header.setBorder(
                BorderFactory.createEmptyBorder(12, 10, 12, 10)
        );

        header.add(heading, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);
    }

    // ================= MAIN DASHBOARD =================

    private void createMainPanel() {

        JPanel mainPanel = new JPanel(new GridBagLayout());

        mainPanel.setBackground(BG);
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridy = 0;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;

        gbc.gridx = 0;
        gbc.weightx = 0;
        mainPanel.add(createProcessPanel(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        mainPanel.add(createTable(), gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.5;
        mainPanel.add(createOutputPanel(), gbc);

        add(mainPanel, BorderLayout.CENTER);
    }

    // ================= PROCESS CREATION PANEL =================

    private JPanel createProcessPanel() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(PANEL);

        panel.setBorder(BorderFactory.createCompoundBorder(
                titledBorder("Create New Process"),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        panel.setPreferredSize(new Dimension(350, 290));
        panel.setMinimumSize(new Dimension(350, 290));

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE;

        nameField = new JTextField();
        arrivalField = new JTextField();
        burstField = new JTextField();
        priorityField = new JTextField();

        JTextField[] fields = {
                nameField, arrivalField, burstField, priorityField
        };

        String[] labels = {
                "Process Name:", "Arrival Time:", "Burst Time:", "Priority:"
        };

        Dimension fieldSize = new Dimension(160, 32);

        for (JTextField field : fields) {
            field.setPreferredSize(fieldSize);
            field.setMinimumSize(fieldSize);
            field.setMaximumSize(fieldSize);
            styleField(field);
        }

        for (int i = 0; i < fields.length; i++) {

            gbc.gridy = i;
            gbc.gridx = 0;
            gbc.weightx = 0;

            JLabel label = styledLabel(labels[i]);
            label.setPreferredSize(new Dimension(105, 30));
            panel.add(label, gbc);

            gbc.gridx = 1;
            panel.add(fields[i], gbc);
        }

        JButton createButton = new ModernButton("Create Process", BLUE);
        JButton terminateButton = new ModernButton("Terminate Process", RED);

        Dimension buttonSize = new Dimension(150, 36);

        createButton.setPreferredSize(buttonSize);
        terminateButton.setPreferredSize(buttonSize);

        createButton.setMinimumSize(buttonSize);
        terminateButton.setMinimumSize(buttonSize);

        createButton.addActionListener(e -> createProcess());
        terminateButton.addActionListener(e -> terminateProcess());

        JPanel buttonPanel = new JPanel(new FlowLayout(
                FlowLayout.CENTER, 5, 2
        ));

        buttonPanel.setBackground(PANEL);
        buttonPanel.add(createButton);
        buttonPanel.add(terminateButton);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;

        panel.add(buttonPanel, gbc);

        gbc.gridy = 5;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.VERTICAL;

        panel.add(Box.createVerticalGlue(), gbc);

        return panel;
    }

    // ================= PROCESS TABLE =================

    private JPanel createTable() {

        String[] columns = {
                "ID", "Name", "Arrival", "Burst",
                "Priority", "Remaining", "State"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        processTable = new JTable(tableModel);
        processTable.setRowHeight(32);
        processTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        processTable.setBackground(PANEL);
        processTable.setForeground(TEXT);
        processTable.setGridColor(BORDER_COL);
        processTable.setShowVerticalLines(false);
        processTable.setIntercellSpacing(new Dimension(0, 1));
        processTable.setSelectionBackground(SELECTION);
        processTable.setSelectionForeground(Color.WHITE);
        processTable.setFillsViewportHeight(true);

        // Dark, centered renderer for normal cells (with row striping)
        processTable.setDefaultRenderer(Object.class, new DarkCellRenderer());

        // Dark header
        processTable.getTableHeader().setDefaultRenderer(
                new DarkHeaderRenderer()
        );
        processTable.getTableHeader().setReorderingAllowed(false);
        processTable.getTableHeader().setPreferredSize(
                new Dimension(0, 34)
        );

        processTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        // Apply color renderer to the State column
        processTable.getColumnModel()
                .getColumn(6)
                .setCellRenderer(new StateCellRenderer());

        int[] colWidths = {38, 58, 60, 52, 60, 80, 100};
        int[] colMinWidths = {32, 45, 50, 45, 52, 75, 95};

        for (int i = 0; i < colWidths.length; i++) {
            processTable.getColumnModel().getColumn(i)
                    .setPreferredWidth(colWidths[i]);
            processTable.getColumnModel().getColumn(i)
                    .setMinWidth(colMinWidths[i]);
        }

        JScrollPane scrollPane = new JScrollPane(processTable);
        styleScrollPane(scrollPane);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL);

        panel.setBorder(BorderFactory.createCompoundBorder(
                titledBorder("Process Control Block (PCB) Table"),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        panel.setPreferredSize(new Dimension(440, 290));
        panel.setMinimumSize(new Dimension(420, 290));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ================= TABLE RENDERERS =================

    private static class DarkCellRenderer extends DefaultTableCellRenderer {

        DarkCellRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            super.getTableCellRendererComponent(
                    table, value, isSelected, false, row, column
            );

            setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

            if (isSelected) {
                setBackground(SELECTION);
                setForeground(Color.WHITE);
            } else {
                setBackground(row % 2 == 0 ? PANEL : PANEL_ALT);
                setForeground(TEXT);
            }

            return this;
        }
    }

    private static class DarkHeaderRenderer extends DefaultTableCellRenderer {

        DarkHeaderRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            super.getTableCellRendererComponent(
                    table, value, false, false, row, column
            );

            setBackground(new Color(38, 47, 66));
            setForeground(ACCENT);
            setFont(new Font("Segoe UI", Font.BOLD, 12));

            setBorder(BorderFactory.createMatteBorder(
                    0, 0, 2, 0, ACCENT
            ));

            return this;
        }
    }

    // ================= STATE COLOR RENDERER =================

    private static class StateCellRenderer extends DefaultTableCellRenderer {

        public StateCellRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column) {

            super.getTableCellRendererComponent(
                    table, value, isSelected, false, row, column
            );

            setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));

            if (isSelected) {
                setBackground(SELECTION);
                setForeground(Color.WHITE);
                return this;
            }

            String state = value == null
                    ? ""
                    : value.toString().toUpperCase();

            switch (state) {

                case "NEW":
                    setBackground(new Color(30, 50, 90));
                    setForeground(new Color(130, 180, 255));
                    break;

                case "READY":
                    setBackground(new Color(25, 65, 45));
                    setForeground(new Color(110, 220, 150));
                    break;

                case "RUNNING":
                    setBackground(new Color(80, 55, 20));
                    setForeground(new Color(255, 190, 100));
                    break;

                case "TERMINATED":
                    setBackground(new Color(50, 52, 58));
                    setForeground(new Color(160, 165, 175));
                    break;

                default:
                    setBackground(row % 2 == 0 ? PANEL : PANEL_ALT);
                    setForeground(TEXT);
                    break;
            }

            return this;
        }
    }

    // ================= SIMULATION OUTPUT =================

    private JPanel createOutputPanel() {

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        outputArea.setBackground(new Color(10, 13, 19));
        outputArea.setForeground(new Color(120, 230, 160));
        outputArea.setCaretColor(TEXT);
        outputArea.setMargin(new Insets(8, 8, 8, 8));
        outputArea.setLineWrap(false);

        JScrollPane outputScroll = new JScrollPane(outputArea);
        styleScrollPane(outputScroll);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL);

        panel.setBorder(BorderFactory.createCompoundBorder(
                titledBorder("Simulation Output"),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        panel.setPreferredSize(new Dimension(400, 290));
        panel.setMinimumSize(new Dimension(400, 290));
        panel.add(outputScroll, BorderLayout.CENTER);

        return panel;
    }

    // ================= BOTTOM: GANTT CHART + SCHEDULING CONTROLS =================

    private void createBottomSection() {

        // ----- Gantt chart (centered, full width) -----

        ganttChart = new GanttChartPanel();

        JScrollPane chartScroll = new JScrollPane(ganttChart);
        chartScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        chartScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_NEVER
        );
        styleScrollPane(chartScroll);
        chartScroll.getViewport().setBackground(new Color(22, 27, 38));

        JPanel ganttPanel = new JPanel(new BorderLayout());
        ganttPanel.setBackground(PANEL);

        ganttPanel.setBorder(BorderFactory.createCompoundBorder(
                titledBorder("Gantt Chart"),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        ganttPanel.setPreferredSize(new Dimension(100, 215));
        ganttPanel.add(chartScroll, BorderLayout.CENTER);

        JPanel ganttWrapper = new JPanel(new BorderLayout());
        ganttWrapper.setBackground(BG);
        ganttWrapper.setBorder(
                BorderFactory.createEmptyBorder(0, 10, 0, 10)
        );
        ganttWrapper.add(ganttPanel, BorderLayout.CENTER);

        // ----- Scheduling controls -----

        JPanel controls = new JPanel(new FlowLayout(
                FlowLayout.CENTER, 15, 8
        ));

        controls.setBackground(PANEL);

        controls.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 10, 10, 10),
                titledBorder("CPU Scheduling Controls")
        ));

        String[] algorithms = {
                "FCFS", "SJF", "SRTF", "Priority", "Round Robin"
        };

        algorithmBox = new JComboBox<>(algorithms);
        algorithmBox.setPreferredSize(new Dimension(150, 34));
        algorithmBox.setBackground(PANEL_ALT);
        algorithmBox.setForeground(TEXT);
        algorithmBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        algorithmBox.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );

                setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                setBackground(isSelected ? SELECTION : PANEL_ALT);
                setForeground(isSelected ? Color.WHITE : TEXT);

                return this;
            }
        });

        quantumField = new JTextField("2", 5);
        quantumField.setPreferredSize(new Dimension(65, 34));
        quantumField.setHorizontalAlignment(SwingConstants.CENTER);
        styleField(quantumField);

        JButton runButton = new ModernButton("Run Scheduling", GREEN);
        runButton.setPreferredSize(new Dimension(150, 36));
        runButton.addActionListener(e -> runScheduling());

        JButton resetButton = new ModernButton("Reset Processes", SLATE);
        resetButton.setPreferredSize(new Dimension(150, 36));

        resetButton.addActionListener(e -> {
            manager.resetAllProcesses();
            outputArea.setText("");
            ganttChart.setSegments(List.of());
            refreshTable();
        });

        controls.add(styledLabel("Algorithm:"));
        controls.add(algorithmBox);
        controls.add(styledLabel("Time Quantum:"));
        controls.add(quantumField);
        controls.add(runButton);
        controls.add(resetButton);

        // ----- Combine: Gantt chart on top, controls below it -----

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(BG);
        bottom.add(ganttWrapper, BorderLayout.CENTER);
        bottom.add(controls, BorderLayout.SOUTH);

        add(bottom, BorderLayout.SOUTH);
    }

    // ================= CREATE PROCESS =================

    private void createProcess() {

        try {

            String name = nameField.getText().trim();

            int arrival = Integer.parseInt(arrivalField.getText().trim());
            int burst = Integer.parseInt(burstField.getText().trim());
            int priority = Integer.parseInt(priorityField.getText().trim());

            if (name.isEmpty() || arrival < 0 ||
                    burst <= 0 || priority <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter valid process information."
                );
                return;
            }

            manager.createProcess(name, arrival, burst, priority);

            refreshTable();

            nameField.setText("");
            arrivalField.setText("");
            burstField.setText("");
            priorityField.setText("");

            outputArea.append("\nNew process added: " + name + "\n");

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid numbers."
            );
        }
    }

    // ================= TERMINATE PROCESS =================

    private void terminateProcess() {

        String input = JOptionPane.showInputDialog(
                this,
                "Enter Process ID to terminate:"
        );

        if (input == null) {
            return;
        }

        try {

            int id = Integer.parseInt(input);
            manager.terminateProcess(id);
            refreshTable();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid Process ID."
            );
        }
    }

    // ================= REFRESH TABLE =================

    private void refreshTable() {

        tableModel.setRowCount(0);

        for (Process p : manager.getProcesses()) {

            tableModel.addRow(new Object[]{
                    p.getProcessId(),
                    p.getName(),
                    p.getArrivalTime(),
                    p.getBurstTime(),
                    p.getPriority(),
                    p.getRemainingTime(),
                    p.getState()
            });
        }
    }

    // ================= RUN SCHEDULING =================

    private void runScheduling() {

        if (manager.getProcesses().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please create processes first."
            );
            return;
        }

        String selected = (String) algorithmBox.getSelectedItem();

        String algorithm = selected.equals("Round Robin")
                ? "RR" : selected;

        int quantum = 0;

        if (algorithm.equals("RR")) {

            try {

                quantum = Integer.parseInt(quantumField.getText().trim());

                if (quantum <= 0) {
                    throw new NumberFormatException();
                }

            } catch (NumberFormatException e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Enter a valid positive time quantum."
                );
                return;
            }
        }

        outputArea.setText("");
        ganttChart.setSegments(List.of());

        List<Scheduler.ScheduleSegment> timeline = Scheduler.run(
                manager.getProcesses(),
                algorithm,
                quantum
        );

        ganttChart.setSegments(timeline);
        refreshTable();
    }

    // ================= CONSOLE OUTPUT REDIRECTION =================

    private void redirectConsoleOutput() {

        PrintStream printStream = new PrintStream(
                new OutputStream() {

                    @Override
                    public void write(int value) {
                        appendOutput(String.valueOf((char) value));
                    }

                    @Override
                    public void write(byte[] data, int offset, int length) {
                        appendOutput(new String(data, offset, length));
                    }
                },
                true
        );

        System.setOut(printStream);
    }

    private void appendOutput(String text) {

        SwingUtilities.invokeLater(() -> {

            outputArea.append(text);

            outputArea.setCaretPosition(
                    outputArea.getDocument().getLength()
            );
        });
    }

    // ================= GRAPHICAL GANTT CHART (CENTERED, DARK) =================

    private static class GanttChartPanel extends JPanel implements Scrollable {

        private List<Scheduler.ScheduleSegment> segments = List.of();

        private static final int UNIT_WIDTH = 65;
        private static final int MIN_UNIT_WIDTH = 30;
        private static final int SIDE_MARGIN = 40;
        private static final int BLOCK_HEIGHT = 60;
        private static final int TITLE_HEIGHT = 38;

        private final Map<String, Color> processColors = new HashMap<>();

        private final Color[] palette = {
                new Color(85, 140, 235),
                new Color(60, 175, 145),
                new Color(235, 155, 70),
                new Color(165, 120, 215),
                new Color(225, 105, 120),
                new Color(70, 170, 195),
                new Color(170, 170, 80)
        };

        GanttChartPanel() {
            setBackground(new Color(22, 27, 38));
            setOpaque(true);
        }

        public void setSegments(List<Scheduler.ScheduleSegment> newSegments) {

            segments = List.copyOf(newSegments);
            processColors.clear();

            int totalTime = 0;

            for (Scheduler.ScheduleSegment segment : segments) {

                totalTime = Math.max(totalTime, segment.getEndTime());

                String name = segment.getProcessName();

                if (!name.equals("IDLE") && !processColors.containsKey(name)) {
                    processColors.put(
                            name,
                            palette[processColors.size() % palette.length]
                    );
                }
            }

            int chartWidth = totalTime * MIN_UNIT_WIDTH + 2 * SIDE_MARGIN;

            setPreferredSize(new Dimension(
                    Math.max(350, chartWidth), 150
            ));

            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );
            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );

            int panelWidth = getWidth();
            int panelHeight = getHeight();

            // Centered title

            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2.setColor(TEXT);

            String title = "CPU EXECUTION TIMELINE";
            int titleWidth = g2.getFontMetrics().stringWidth(title);

            g2.drawString(title, (panelWidth - titleWidth) / 2, 24);

            if (segments.isEmpty()) {

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                g2.setColor(MUTED);

                String hint =
                        "Run a scheduling algorithm to display its Gantt chart.";

                int hintWidth = g2.getFontMetrics().stringWidth(hint);

                g2.drawString(
                        hint,
                        (panelWidth - hintWidth) / 2,
                        TITLE_HEIGHT + (panelHeight - TITLE_HEIGHT) / 2
                );

                g2.dispose();
                return;
            }

            int totalTime = 0;

            for (Scheduler.ScheduleSegment segment : segments) {
                totalTime = Math.max(totalTime, segment.getEndTime());
            }

            int unit = Math.min(UNIT_WIDTH, Math.max(MIN_UNIT_WIDTH,
                    (panelWidth - 2 * SIDE_MARGIN) / Math.max(1, totalTime)));

            int chartWidth = totalTime * unit;

            // Center the chart horizontally and vertically

            int offsetX = Math.max(SIDE_MARGIN, (panelWidth - chartWidth) / 2);

            int contentHeight = BLOCK_HEIGHT + 55;
            int y = TITLE_HEIGHT + Math.max(
                    5, (panelHeight - TITLE_HEIGHT - contentHeight) / 2
            );

            // Draw each execution block

            for (Scheduler.ScheduleSegment segment : segments) {

                int start = segment.getStartTime();
                int end = segment.getEndTime();
                int duration = end - start;

                int x = offsetX + start * unit;
                int width = duration * unit;

                boolean idle = segment.getProcessName().equals("IDLE");

                Color blockColor = idle
                        ? new Color(60, 68, 85)
                        : processColors.get(segment.getProcessName());

                g2.setColor(blockColor);

                g2.fill(new RoundRectangle2D.Double(
                        x + 1, y, width - 2, BLOCK_HEIGHT, 10, 10
                ));

                g2.setColor(blockColor.brighter());
                g2.setStroke(new BasicStroke(1.2f));

                g2.draw(new RoundRectangle2D.Double(
                        x + 1, y, width - 2, BLOCK_HEIGHT, 10, 10
                ));

                g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                g2.setColor(idle ? MUTED : Color.WHITE);

                String label = segment.getProcessName();

                FontMetrics metrics = g2.getFontMetrics();
                int labelWidth = metrics.stringWidth(label);

                if (labelWidth < width - 6) {
                    g2.drawString(
                            label,
                            x + (width - labelWidth) / 2,
                            y + (BLOCK_HEIGHT + metrics.getAscent()) / 2 - 3
                    );
                }
            }

            // Draw time markers

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(MUTED);

            for (int time = 0; time <= totalTime; time++) {

                int x = offsetX + time * unit;

                g2.drawLine(x, y + BLOCK_HEIGHT, x, y + BLOCK_HEIGHT + 8);

                String label = String.valueOf(time);
                int labelWidth = g2.getFontMetrics().stringWidth(label);

                g2.drawString(
                        label,
                        x - labelWidth / 2,
                        y + BLOCK_HEIGHT + 25
                );
            }

            // Centered axis caption

            g2.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            g2.setColor(MUTED);

            String caption = "Time Units";
            int captionWidth = g2.getFontMetrics().stringWidth(caption);

            g2.drawString(
                    caption,
                    offsetX + (chartWidth - captionWidth) / 2,
                    y + BLOCK_HEIGHT + 48
            );

            g2.dispose();
        }

        // ----- Scrollable: stretch to the viewport so the chart stays centered -----

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(
                Rectangle visibleRect, int orientation, int direction) {
            return 20;
        }

        @Override
        public int getScrollableBlockIncrement(
                Rectangle visibleRect, int orientation, int direction) {
            return 100;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return getParent() instanceof JViewport
                    && getParent().getWidth() > getPreferredSize().width;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return true;
        }
    }

    // ================= MAIN METHOD =================

    public static void main(String[] args) {

        applyDarkTheme();

        SwingUtilities.invokeLater(() -> {

            GUI window = new GUI();
            window.setVisible(true);
        });
    }
}