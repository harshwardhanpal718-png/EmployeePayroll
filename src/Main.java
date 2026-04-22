import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.List;

// Employee Class
abstract class Employee {
    protected int id;
    protected String name;
    protected String email;
    protected String phone;
    protected String department;
    protected String type;
    protected double salary;
    protected int attendance;

    public Employee(int id, String name, String email, String phone, String department, String type, double salary) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.type = type;
        this.salary = salary;
        this.attendance = 0;
    }

    public void markAttendance() {
        attendance++;
    }

    public double getBonus() {
        if (attendance >= 25) return salary * 0.10;
        if (attendance >= 20) return salary * 0.05;
        return 0;
    }

    public double getNetSalary() {
        double tax = salary * 0.10;
        return salary + getBonus() - tax;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getDepartment() { return department; }
    public String getType() { return type; }
    public double getSalary() { return salary; }
    public int getAttendance() { return attendance; }
}

// Permanent Employee
class PermanentEmployee extends Employee {
    public PermanentEmployee(int id, String name, String email, String phone, String department, double salary) {
        super(id, name, email, phone, department, "Permanent", salary);
    }
}

// Contract Employee
class ContractEmployee extends Employee {
    public ContractEmployee(int id, String name, String email, String phone, String department, double salary) {
        super(id, name, email, phone, department, "Contract", salary);
    }
}

// Intern Employee
class InternEmployee extends Employee {
    public InternEmployee(int id, String name, String email, String phone, String department, double salary) {
        super(id, name, email, phone, department, "Intern", salary);
    }
}

// Payroll System
class PayrollSystem {
    private Map<Integer, Employee> employees = new HashMap<>();
    private int nextId = 1000;

    public PayrollSystem() {
        // Demo employees - user can add more
        addEmployee(new PermanentEmployee(1001, "Rajesh Kumar", "rajesh@comp.com", "9876543210", "IT", 75000));
        addEmployee(new PermanentEmployee(1002, "Priya Sharma", "priya@comp.com", "9876543211", "HR", 65000));
        addEmployee(new ContractEmployee(1003, "Amit Verma", "amit@comp.com", "9876543212", "Marketing", 40000));
        addEmployee(new InternEmployee(1004, "Sneha Patel", "sneha@comp.com", "9876543213", "Finance", 25000));
    }

    public void addEmployee(Employee e) {
        employees.put(e.getId(), e);
    }

    public void removeEmployee(int id) {
        employees.remove(id);
    }

    public Employee getEmployee(int id) {
        return employees.get(id);
    }

    public List<Employee> getAllEmployees() {
        return new ArrayList<>(employees.values());
    }

    public List<Employee> searchByName(String name) {
        List<Employee> result = new ArrayList<>();
        for (Employee e : employees.values()) {
            if (e.getName().toLowerCase().contains(name.toLowerCase())) {
                result.add(e);
            }
        }
        return result;
    }

    public List<Employee> searchByDepartment(String department) {
        List<Employee> result = new ArrayList<>();
        for (Employee e : employees.values()) {
            if (e.getDepartment().equalsIgnoreCase(department)) {
                result.add(e);
            }
        }
        return result;
    }

    public double getTotalPayroll() {
        double total = 0;
        for (Employee e : employees.values()) {
            total += e.getNetSalary();
        }
        return total;
    }

    public int getNextId() {
        return ++nextId;
    }

    public int getEmployeeCount() {
        return employees.size();
    }
}

// Export Manager
class ExportManager {
    public static void exportToCSV(List<Employee> employees, String filePath) throws IOException {
        try (PrintWriter w = new PrintWriter(new FileWriter(filePath))) {
            w.println("ID,Name,Email,Phone,Department,Type,Salary,Attendance Days,Bonus,Tax,Net Salary");
            for (Employee e : employees) {
                w.printf("%d,%s,%s,%s,%s,%s,%.2f,%d,%.2f,%.2f,%.2f\n",
                        e.getId(), e.getName(), e.getEmail(), e.getPhone(),
                        e.getDepartment(), e.getType(), e.getSalary(), e.getAttendance(),
                        e.getBonus(), e.getSalary() * 0.10, e.getNetSalary());
            }
        }
    }

    public static void exportToText(List<Employee> employees, String filePath) throws IOException {
        try (PrintWriter w = new PrintWriter(new FileWriter(filePath))) {
            w.println("========================================");
            w.println("       EMPLOYEE PAYROLL REPORT");
            w.println("========================================");
            w.println("Date: " + LocalDate.now());
            w.println("Total Employees: " + employees.size());
            w.println("========================================\n");

            for (Employee e : employees) {
                w.println("----------------------------------------");
                w.println("ID: " + e.getId());
                w.println("Name: " + e.getName());
                w.println("Email: " + e.getEmail());
                w.println("Phone: " + e.getPhone());
                w.println("Department: " + e.getDepartment());
                w.println("Type: " + e.getType());
                w.printf("Basic Salary: ₹%.2f\n", e.getSalary());
                w.println("Attendance Days: " + e.getAttendance());
                w.printf("Bonus: ₹%.2f\n", e.getBonus());
                w.printf("Tax: ₹%.2f\n", e.getSalary() * 0.10);
                w.printf("Net Salary: ₹%.2f\n", e.getNetSalary());
                w.println("----------------------------------------");
            }

            double total = 0;
            for (Employee e : employees) {
                total += e.getNetSalary();
            }
            w.println("\nTOTAL MONTHLY PAYROLL: ₹" + total);
            w.println("========================================");
        }
    }
}

// Main GUI Class
public class Main extends JFrame {
    private PayrollSystem system;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private JLabel empCountLabel;
    private JLabel payrollLabel;
    private JTable table;

    public Main() {
        system = new PayrollSystem();
        initUI();
        loadTable();
        updateStats();
    }

    private void initUI() {
        setTitle("Employee Payroll System");
        setSize(1300, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(41, 128, 185));
        header.setPreferredSize(new Dimension(0, 80));

        JLabel title = new JLabel("EMPLOYEE PAYROLL SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JPanel statsPanel = new JPanel(new FlowLayout());
        statsPanel.setBackground(new Color(41, 128, 185));
        empCountLabel = new JLabel("Employees: 0");
        payrollLabel = new JLabel("Total Payroll: ₹0");
        empCountLabel.setForeground(Color.WHITE);
        payrollLabel.setForeground(Color.WHITE);
        empCountLabel.setFont(new Font("Arial", Font.BOLD, 14));
        payrollLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statsPanel.add(empCountLabel);
        statsPanel.add(payrollLabel);

        header.add(title, BorderLayout.CENTER);
        header.add(statsPanel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // Tabbed Pane
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 13));
        tabs.addTab("Employees", createEmployeePanel());
        tabs.addTab("Add Employee", createAddPanel());
        tabs.addTab("Export Data", createExportPanel());
        tabs.addTab("Mark Attendance", createAttendancePanel());
        tabs.addTab("Dashboard", createDashboardPanel());

        add(tabs, BorderLayout.CENTER);

        // Status Bar
        JPanel statusBar = new JPanel();
        statusBar.setBackground(new Color(52, 73, 94));
        statusBar.setPreferredSize(new Dimension(0, 30));
        statusLabel = new JLabel(" System Ready | Add as many employees as you want");
        statusLabel.setForeground(Color.WHITE);
        statusBar.add(statusLabel);
        add(statusBar, BorderLayout.SOUTH);
    }

    private JPanel createEmployeePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search & Filter"));

        JTextField searchField = new JTextField(20);
        JButton searchBtn = new JButton("Search by Name");
        JButton refreshBtn = new JButton("Refresh");
        JButton deptFilterBtn = new JButton("Filter by Dept");
        JTextField deptField = new JTextField(10);

        searchBtn.addActionListener(e -> {
            List<Employee> list = system.searchByName(searchField.getText());
            updateTable(list);
            statusLabel.setText(" Found " + list.size() + " employees");
        });

        refreshBtn.addActionListener(e -> {
            loadTable();
            searchField.setText("");
            deptField.setText("");
            statusLabel.setText(" Showing all " + system.getEmployeeCount() + " employees");
        });

        deptFilterBtn.addActionListener(e -> {
            String dept = deptField.getText();
            if (!dept.isEmpty()) {
                List<Employee> list = system.searchByDepartment(dept);
                updateTable(list);
                statusLabel.setText(" Found " + list.size() + " employees in " + dept);
            }
        });

        searchPanel.add(new JLabel("Name:"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(new JLabel("  Dept:"));
        searchPanel.add(deptField);
        searchPanel.add(deptFilterBtn);
        searchPanel.add(refreshBtn);

        // Table
        String[] cols = {"ID", "Name", "Email", "Phone", "Department", "Type", "Salary", "Attendance", "Net Salary"};
        tableModel = new DefaultTableModel(cols, 0);
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(41, 128, 185));
        table.getTableHeader().setForeground(Color.WHITE);
        JScrollPane scroll = new JScrollPane(table);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton deleteBtn = new JButton("Delete Selected");
        JButton slipBtn = new JButton("View Salary Slip");

        deleteBtn.setBackground(new Color(231, 76, 60));
        deleteBtn.setForeground(Color.WHITE);
        slipBtn.setBackground(new Color(41, 128, 185));
        slipBtn.setForeground(Color.WHITE);

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) tableModel.getValueAt(row, 0);
                String name = (String) tableModel.getValueAt(row, 1);
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Delete " + name + "?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    system.removeEmployee(id);
                    loadTable();
                    updateStats();
                    statusLabel.setText(" Deleted: " + name);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select an employee");
            }
        });

        slipBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) tableModel.getValueAt(row, 0);
                Employee emp = system.getEmployee(id);
                String msg = "====================================\n" +
                        "           SALARY SLIP\n" +
                        "====================================\n" +
                        "ID: " + emp.getId() + "\n" +
                        "Name: " + emp.getName() + "\n" +
                        "Department: " + emp.getDepartment() + "\n" +
                        "Type: " + emp.getType() + "\n" +
                        "------------------------------------\n" +
                        "Basic Salary: ₹" + emp.getSalary() + "\n" +
                        "Attendance Days: " + emp.getAttendance() + "\n" +
                        "Bonus: ₹" + emp.getBonus() + "\n" +
                        "Tax (10%): ₹" + (emp.getSalary() * 0.10) + "\n" +
                        "------------------------------------\n" +
                        "NET SALARY: ₹" + emp.getNetSalary() + "\n" +
                        "====================================";
                JOptionPane.showMessageDialog(this, msg, "Salary Slip", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Please select an employee first");
            }
        });

        btnPanel.add(slipBtn);
        btnPanel.add(deleteBtn);

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createAddPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);

        JTextField nameTxt = new JTextField(25);
        JTextField emailTxt = new JTextField(25);
        JTextField phoneTxt = new JTextField(25);
        String[] depts = {"IT", "HR", "Finance", "Marketing", "Sales", "Operations", "Admin", "Support"};
        JComboBox<String> deptCombo = new JComboBox<>(depts);
        String[] types = {"Permanent", "Contract", "Intern"};
        JComboBox<String> typeCombo = new JComboBox<>(types);
        JTextField salaryTxt = new JTextField(25);

        int row = 0;

        JLabel title = new JLabel("Add New Employee");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(new Color(41, 128, 185));
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        formPanel.add(title, gbc);
        gbc.gridwidth = 1;

        // Form rows
        gbc.gridy = row++;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        formPanel.add(nameTxt, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        formPanel.add(emailTxt, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        formPanel.add(phoneTxt, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1;
        formPanel.add(deptCombo, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Employee Type:"), gbc);
        gbc.gridx = 1;
        formPanel.add(typeCombo, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Salary (₹):"), gbc);
        gbc.gridx = 1;
        formPanel.add(salaryTxt, gbc);

        JButton addBtn = new JButton("Add Employee");
        addBtn.setBackground(new Color(46, 204, 113));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFont(new Font("Arial", Font.BOLD, 14));
        addBtn.setPreferredSize(new Dimension(150, 40));

        JButton clearBtn = new JButton("Clear Form");
        clearBtn.setBackground(new Color(231, 76, 60));
        clearBtn.setForeground(Color.WHITE);
        clearBtn.setFont(new Font("Arial", Font.BOLD, 14));
        clearBtn.setPreferredSize(new Dimension(150, 40));

        addBtn.addActionListener(e -> {
            try {
                String name = nameTxt.getText().trim();
                String email = emailTxt.getText().trim();
                String phone = phoneTxt.getText().trim();
                String dept = (String) deptCombo.getSelectedItem();
                String type = (String) typeCombo.getSelectedItem();
                double salary = Double.parseDouble(salaryTxt.getText().trim());

                if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill all fields");
                    return;
                }

                int id = system.getNextId();
                Employee emp;
                if (type.equals("Permanent")) {
                    emp = new PermanentEmployee(id, name, email, phone, dept, salary);
                } else if (type.equals("Contract")) {
                    emp = new ContractEmployee(id, name, email, phone, dept, salary);
                } else {
                    emp = new InternEmployee(id, name, email, phone, dept, salary);
                }

                system.addEmployee(emp);
                loadTable();
                updateStats();

                nameTxt.setText("");
                emailTxt.setText("");
                phoneTxt.setText("");
                salaryTxt.setText("");

                JOptionPane.showMessageDialog(this,
                        "Employee Added Successfully!\n\nID: " + id + "\nName: " + name);
                statusLabel.setText(" Added new employee: " + name);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        clearBtn.addActionListener(e -> {
            nameTxt.setText("");
            emailTxt.setText("");
            phoneTxt.setText("");
            salaryTxt.setText("");
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(addBtn);
        btnPanel.add(clearBtn);

        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Color.WHITE);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        return mainPanel;
    }

    private JPanel createExportPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);

        JLabel title = new JLabel("Export Employee Data");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(new Color(41, 128, 185));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        String[] formats = {"CSV File (.csv)", "Text Report (.txt)"};
        JComboBox<String> formatCombo = new JComboBox<>(formats);
        formatCombo.setFont(new Font("Arial", Font.PLAIN, 14));

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("Select Format:"), gbc);
        gbc.gridx = 1;
        panel.add(formatCombo, gbc);

        JLabel infoLabel = new JLabel("Total employees to export: " + system.getEmployeeCount());
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(infoLabel, gbc);

        javax.swing.Timer timer = new javax.swing.Timer(500, e ->
                infoLabel.setText("Total employees to export: " + system.getEmployeeCount()));
        timer.start();

        JButton exportBtn = new JButton("EXPORT NOW");
        exportBtn.setBackground(new Color(46, 204, 113));
        exportBtn.setForeground(Color.WHITE);
        exportBtn.setFont(new Font("Arial", Font.BOLD, 16));
        exportBtn.setPreferredSize(new Dimension(200, 50));

        exportBtn.addActionListener(e -> {
            try {
                String format = (String) formatCombo.getSelectedItem();
                JFileChooser fc = new JFileChooser(".");

                if (format.contains("CSV")) {
                    fc.setSelectedFile(new File("Employees_" + LocalDate.now() + ".csv"));
                    if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                        ExportManager.exportToCSV(system.getAllEmployees(), fc.getSelectedFile().getPath());
                        JOptionPane.showMessageDialog(this, "CSV Exported Successfully!");
                        statusLabel.setText(" CSV exported");
                    }
                } else {
                    fc.setSelectedFile(new File("Report_" + LocalDate.now() + ".txt"));
                    if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                        ExportManager.exportToText(system.getAllEmployees(), fc.getSelectedFile().getPath());
                        JOptionPane.showMessageDialog(this, "Report Exported Successfully!");
                        statusLabel.setText(" Report exported");
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(exportBtn, gbc);

        return panel;
    }

    private JPanel createAttendancePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        JComboBox<Employee> empCombo = new JComboBox<>();
        refreshCombo(empCombo);

        empCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean hasFocus) {
                if (value instanceof Employee) {
                    Employee e = (Employee) value;
                    value = e.getId() + " - " + e.getName() + " (" + e.getDepartment() + ")";
                }
                return super.getListCellRendererComponent(list, value, index, isSelected, hasFocus);
            }
        });

        JButton refreshBtn = new JButton("Refresh List");
        refreshBtn.addActionListener(e -> refreshCombo(empCombo));

        JButton presentBtn = new JButton("Mark Present");
        presentBtn.setBackground(new Color(46, 204, 113));
        presentBtn.setForeground(Color.WHITE);
        presentBtn.setFont(new Font("Arial", Font.BOLD, 14));
        presentBtn.setPreferredSize(new Dimension(180, 45));

        presentBtn.addActionListener(e -> {
            Employee emp = (Employee) empCombo.getSelectedItem();
            if (emp != null) {
                emp.markAttendance();
                loadTable();
                updateStats();
                JOptionPane.showMessageDialog(this,
                        "Attendance marked for " + emp.getName() + "\nTotal days: " + emp.getAttendance());
                statusLabel.setText(" Marked attendance for " + emp.getName());
                refreshCombo(empCombo);
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Select Employee:"), gbc);
        gbc.gridx = 1;
        panel.add(empCombo, gbc);
        gbc.gridx = 2;
        panel.add(refreshBtn, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.gridwidth = 3;
        panel.add(presentBtn, gbc);

        JLabel info = new JLabel("Tip: Mark attendance daily to increase bonus");
        info.setFont(new Font("Arial", Font.ITALIC, 12));
        info.setForeground(new Color(41, 128, 185));
        gbc.gridy = 2;
        panel.add(info, gbc);

        return panel;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.BOTH;

        JPanel card1 = createDashboardCard("Total Employees", "0", new Color(41, 128, 185));
        JPanel card2 = createDashboardCard("Monthly Payroll", "₹0", new Color(46, 204, 113));
        JPanel card3 = createDashboardCard("Average Salary", "₹0", new Color(155, 89, 182));

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(card1, gbc);
        gbc.gridx = 1;
        panel.add(card2, gbc);
        gbc.gridx = 2;
        panel.add(card3, gbc);

        javax.swing.Timer timer = new javax.swing.Timer(500, e -> {
            int total = system.getEmployeeCount();
            double payroll = system.getTotalPayroll();
            double avg = total > 0 ? payroll / total : 0;

            ((JLabel)((JPanel)card1).getComponent(1)).setText(String.valueOf(total));
            ((JLabel)((JPanel)card2).getComponent(1)).setText(String.format("₹%.2f", payroll));
            ((JLabel)((JPanel)card3).getComponent(1)).setText(String.format("₹%.2f", avg));
        });
        timer.start();

        return panel;
    }

    private JPanel createDashboardCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        titleLabel.setForeground(Color.GRAY);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 22));
        valueLabel.setForeground(color);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private void refreshCombo(JComboBox<Employee> combo) {
        combo.removeAllItems();
        for (Employee e : system.getAllEmployees()) {
            combo.addItem(e);
        }
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        for (Employee e : system.getAllEmployees()) {
            tableModel.addRow(new Object[]{
                    e.getId(), e.getName(), e.getEmail(), e.getPhone(),
                    e.getDepartment(), e.getType(), String.format("₹%.2f", e.getSalary()),
                    e.getAttendance(), String.format("₹%.2f", e.getNetSalary())
            });
        }
    }

    private void updateTable(List<Employee> list) {
        tableModel.setRowCount(0);
        for (Employee e : list) {
            tableModel.addRow(new Object[]{
                    e.getId(), e.getName(), e.getEmail(), e.getPhone(),
                    e.getDepartment(), e.getType(), String.format("₹%.2f", e.getSalary()),
                    e.getAttendance(), String.format("₹%.2f", e.getNetSalary())
            });
        }
    }

    private void updateStats() {
        empCountLabel.setText("Employees: " + system.getEmployeeCount());
        payrollLabel.setText("Total Payroll: ₹" + String.format("%.2f", system.getTotalPayroll()));
        statusLabel.setText(" Total employees: " + system.getEmployeeCount());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}