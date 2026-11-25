import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class SchedulerGUI extends JFrame {
    private JTextField txtQuantum, txtCS, txtName, txtArrival, txtBurst, txtPriority;
    private DefaultTableModel inputTableModel;
    private JTable inputTable;
    private JTabbedPane tabbedPane;

    private final Color[] palette = {
        new Color(52, 152, 219), new Color(46, 204, 113), new Color(155, 89, 182),
        new Color(230, 126, 34), new Color(26, 188, 156), new Color(241, 196, 15),
        new Color(231, 76, 60),  new Color(52, 73, 94)
    };
    private Map<String, Color> processColors = new HashMap<>();

    public SchedulerGUI() {
        setTitle("EL TOP Scheduler Simulation");
        setSize(1050, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        JPanel configPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        configPanel.setBorder(BorderFactory.createTitledBorder("Simulation Parameters"));
        configPanel.add(new JLabel("Quantum (Q):"));
        txtQuantum = new JTextField("3", 5);
        configPanel.add(txtQuantum);

        configPanel.add(new JLabel("Context Switch (CS):"));
        txtCS = new JTextField("1", 5);
        configPanel.add(txtCS);

        JButton btnTest1 = new JButton("Load Test Case 1");
        JButton btnTest2 = new JButton("Load Test Case 2");
        JButton btnClear = new JButton("Clear All");
        configPanel.add(btnTest1);
        configPanel.add(btnTest2);
        configPanel.add(btnClear);

        JPanel addProcPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        addProcPanel.setBorder(BorderFactory.createTitledBorder("Add Process"));
        txtName = new JTextField("P1", 5);
        txtArrival = new JTextField("0", 5);
        txtBurst = new JTextField("5", 5);
        txtPriority = new JTextField("1", 5);
        JButton btnAdd = new JButton("Add Process");
        JButton btnRemove = new JButton("Remove Selected");

        addProcPanel.add(new JLabel("Name:")); addProcPanel.add(txtName);
        addProcPanel.add(new JLabel("Arrival:")); addProcPanel.add(txtArrival);
        addProcPanel.add(new JLabel("Burst:")); addProcPanel.add(txtBurst);
        addProcPanel.add(new JLabel("Priority:")); addProcPanel.add(txtPriority);
        addProcPanel.add(btnAdd);
        addProcPanel.add(btnRemove);

        JPanel northContainer = new JPanel(new GridLayout(2, 1, 5, 5));
        northContainer.add(configPanel);
        northContainer.add(addProcPanel);
        topPanel.add(northContainer, BorderLayout.NORTH);

        String[] cols = {"Process Name", "Arrival Time", "Burst Time", "Initial Priority"};
        inputTableModel = new DefaultTableModel(cols, 0);
        inputTable = new JTable(inputTableModel);
        JScrollPane tableScroll = new JScrollPane(inputTable);
        tableScroll.setPreferredSize(new Dimension(1000, 120));
        topPanel.add(tableScroll, BorderLayout.CENTER);

        JButton btnRun = new JButton("Run Simulation");
        btnRun.setFont(new Font("Arial", Font.BOLD, 15));
        btnRun.setBackground(new Color(39, 174, 96));
        btnRun.setForeground(Color.WHITE);
        btnRun.setFocusPainted(false);
        topPanel.add(btnRun, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        add(tabbedPane, BorderLayout.CENTER);

        btnAdd.addActionListener(e -> {
            try {
                String name = txtName.getText().trim();
                int arr = Integer.parseInt(txtArrival.getText().trim());
                int burst = Integer.parseInt(txtBurst.getText().trim());
                int prio = Integer.parseInt(txtPriority.getText().trim());
                if (name.isEmpty() || arr < 0 || burst <= 0 || prio < 1) throw new Exception();
                inputTableModel.addRow(new Object[]{name, arr, burst, prio});
                txtName.setText("P" + (inputTableModel.getRowCount() + 1));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid process values!", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnRemove.addActionListener(e -> {
            int row = inputTable.getSelectedRow();
            if (row != -1) inputTableModel.removeRow(row);
        });

        btnClear.addActionListener(e -> {
            inputTableModel.setRowCount(0);
            tabbedPane.removeAll();
            txtName.setText("P1");
        });

        btnTest1.addActionListener(e -> {
            txtQuantum.setText("3");
            txtCS.setText("0");
            inputTableModel.setRowCount(0);
            inputTableModel.addRow(new Object[]{"P1", 0, 4, 2});
            inputTableModel.addRow(new Object[]{"P2", 1, 7, 3});
            inputTableModel.addRow(new Object[]{"P3", 3, 2, 1});
        });

        btnTest2.addActionListener(e -> {
            txtQuantum.setText("3");
            txtCS.setText("1");
            inputTableModel.setRowCount(0);
            inputTableModel.addRow(new Object[]{"P1", 0, 5, 4});
            inputTableModel.addRow(new Object[]{"P2", 1, 6, 2});
            inputTableModel.addRow(new Object[]{"P3", 4, 4, 3});
        });

        btnRun.addActionListener(e -> runSimulation());

        btnTest2.doClick();
    }

    private void runSimulation() {
        if (inputTable.isEditing() && !inputTable.getCellEditor().stopCellEditing()) {
            JOptionPane.showMessageDialog(this, "Please finish editing the process values!", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (inputTableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Add at least one process first!");
            return;
        }

        try {
            int q = Integer.parseInt(txtQuantum.getText().trim());
            int cs = Integer.parseInt(txtCS.getText().trim());
            if (q <= 0 || cs < 0) throw new Exception();

            ArrayList<Process> baseList = new ArrayList<>();
            processColors.clear();
            for (int i = 0; i < inputTableModel.getRowCount(); i++) {
                String name = inputTableModel.getValueAt(i, 0).toString();
                int arr = Integer.parseInt(inputTableModel.getValueAt(i, 1).toString());
                int burst = Integer.parseInt(inputTableModel.getValueAt(i, 2).toString());
                int prio = Integer.parseInt(inputTableModel.getValueAt(i, 3).toString());
                if (name.trim().isEmpty() || arr < 0 || burst <= 0 || prio < 1) {
                    throw new Exception();
                }
                baseList.add(new Process(name, arr, burst, prio));
                processColors.put(name, palette[i % palette.length]);
            }

            ArrayList<Process> srjList = new ArrayList<>();
            ArrayList<Process> acsList = new ArrayList<>();
            for (Process p : baseList) {
                srjList.add(new Process(p));
                acsList.add(new Process(p));
            }

            PreemptiveSRJ srj = new PreemptiveSRJ(srjList, cs);
            srj.run();

            ACS acs = new ACS(acsList, q, cs);
            acs.run();

            tabbedPane.removeAll();
            tabbedPane.addTab("1. Preemptive SJF", createResultPanel(srjList, srj.timeline, null));
            tabbedPane.addTab("2. Adaptive Container Scheduler (ACS)", createResultPanel(acsList, acs.timeline, acs.stepLogs.toString()));

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid Quantum, Context Switch, or process values!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createResultPanel(ArrayList<Process> list, ArrayList<String> timeline, String logs) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        GanttPanel ganttPanel = new GanttPanel(timeline);
        JScrollPane ganttScroll = new JScrollPane(ganttPanel);
        ganttScroll.setPreferredSize(new Dimension(950, 110));
        ganttScroll.setBorder(BorderFactory.createTitledBorder("Gantt Chart Timeline"));
        panel.add(ganttScroll, BorderLayout.NORTH);

        String[] cols = {"Process", "Arrival", "Burst", "Finish", "Turnaround Time", "Waiting Time", "Response Time"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        double totalWait = 0, totalTurn = 0;

        for (Process p : list) {
            model.addRow(new Object[]{p.process, p.arrivalTime, p.burstTime, p.finishTime, p.turnaroundTime, p.waitingTime, p.responseTime});
            totalWait += p.waitingTime;
            totalTurn += p.turnaroundTime;
        }
        JTable resTable = new JTable(model);
        JScrollPane tableScroll = new JScrollPane(resTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Process Metrics"));

        if (logs != null && !logs.isEmpty()) {
            JTextArea txtLogs = new JTextArea(logs);
            txtLogs.setEditable(false);
            txtLogs.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JScrollPane logScroll = new JScrollPane(txtLogs);
            logScroll.setBorder(BorderFactory.createTitledBorder("Step-by-Step Tier Matrices"));
            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, logScroll);
            splitPane.setDividerLocation(520);
            panel.add(splitPane, BorderLayout.CENTER);
        } else {
            panel.add(tableScroll, BorderLayout.CENTER);
        }

        JPanel avgPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        avgPanel.setBackground(new Color(236, 240, 241));
        JLabel lblAvgWait = new JLabel(String.format("Average Waiting Time: %.2f", totalWait / list.size()));
        JLabel lblAvgTurn = new JLabel(String.format("Average Turnaround Time: %.2f", totalTurn / list.size()));
        lblAvgWait.setFont(new Font("Arial", Font.BOLD, 14));
        lblAvgTurn.setFont(new Font("Arial", Font.BOLD, 14));
        avgPanel.add(lblAvgWait);
        avgPanel.add(lblAvgTurn);
        panel.add(avgPanel, BorderLayout.SOUTH);

        return panel;
    }

    class GanttPanel extends JPanel {
        private ArrayList<String> timeline;
        private final int blockWidth = 42;

        public GanttPanel(ArrayList<String> timeline) {
            this.timeline = timeline;
            setPreferredSize(new Dimension(Math.max(900, timeline.size() * blockWidth + 40), 80));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int x = 15, y = 15, height = 38;
            for (int t = 0; t < timeline.size(); t++) {
                String label = timeline.get(t);
                if (label.equals("CS")) {
                    g2.setColor(new Color(149, 165, 166)); 
                } else if (label.equals("IDLE")) {
                    g2.setColor(Color.LIGHT_GRAY);
                } else {
                    g2.setColor(processColors.getOrDefault(label, Color.DARK_GRAY));
                }

                g2.fillRect(x, y, blockWidth, height);
                g2.setColor(Color.BLACK);
                g2.drawRect(x, y, blockWidth, height);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 12));
                g2.drawString(label, x + 8, y + 23);

                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Arial", Font.PLAIN, 11));
                g2.drawString(String.valueOf(t), x - 3, y + height + 15);

                x += blockWidth;
            }
            g2.drawString(String.valueOf(timeline.size()), x - 3, y + height + 15);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SchedulerGUI().setVisible(true));
    }
}