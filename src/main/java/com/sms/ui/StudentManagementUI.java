package com.sms.ui;

import com.sms.model.Student;
import com.sms.model.User;
import com.sms.service.StudentService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

/**
 * Swing desktop UI for managing student records.
 */
public class StudentManagementUI extends JFrame {

    private static final Color NAVY = new Color(15, 53, 86);
    private static final Color ACCENT = new Color(14, 116, 144);
    private static final String[] COLUMNS = {
            "ID", "Roll No", "Name", "Email", "Phone", "Course", "Year", "Gender", "Address"
    };

    private final StudentService studentService;
    private final User currentUser;
    private final Runnable onLogout;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField idField = new JTextField("Auto");
    private final JTextField rollNumberField = new JTextField();
    private final JTextField fullNameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField courseField = new JTextField();
    private final JComboBox<Integer> yearCombo = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
    private final JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    private final JTextField addressField = new JTextField();
    private final JTextField searchField = new JTextField(22);

    private Integer selectedId;

    public StudentManagementUI(StudentService studentService, User currentUser, Runnable onLogout) {
        super("Student Management System");
        this.studentService = studentService;
        this.currentUser = currentUser;
        this.onLogout = onLogout;
        this.tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.table = new JTable(tableModel);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1200, 760));
        setSize(1280, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(241, 245, 249));

        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        add(buildFormPanel(), BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
        searchField.addActionListener(e -> searchStudents());

        loadStudents();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel title = new JLabel("Student Management System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JLabel subtitle = new JLabel("Java · JDBC · MySQL");
        subtitle.setForeground(new Color(186, 230, 253));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel titles = new JPanel(new BorderLayout(0, 4));
        titles.setOpaque(false);
        titles.add(title, BorderLayout.NORTH);
        titles.add(subtitle, BorderLayout.SOUTH);
        header.add(titles, BorderLayout.WEST);

        JPanel account = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        account.setOpaque(false);
        JLabel welcome = new JLabel("Logged in as " + currentUser.getFullName());
        welcome.setForeground(Color.WHITE);
        welcome.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JButton logout = actionButton("Logout", new Color(185, 28, 28), this::logout);
        logout.setPreferredSize(new Dimension(110, 34));
        account.add(welcome);
        account.add(logout);
        header.add(account, BorderLayout.EAST);
        return header;
    }

    private void logout() {
        dispose();
        onLogout.run();
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new BorderLayout(0, 12));
        form.setPreferredSize(new Dimension(400, 0));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(203, 213, 225)),
                new EmptyBorder(16, 16, 16, 16)
        ));

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        fields.setBorder(new EmptyBorder(0, 4, 0, 4));

        GridBagConstraints gbc = new GridBagConstraints();
        int row = 0;

        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        fields.add(sectionLabel("Student details"), gbc);

        addFormRow(fields, gbc, row++, "ID", idField);
        addFormRow(fields, gbc, row++, "Roll number", rollNumberField);
        addFormRow(fields, gbc, row++, "Full name", fullNameField);
        addFormRow(fields, gbc, row++, "Email", emailField);
        addFormRow(fields, gbc, row++, "Phone", phoneField);
        addFormRow(fields, gbc, row++, "Course", courseField);
        addFormRow(fields, gbc, row++, "Year of study", yearCombo);
        addFormRow(fields, gbc, row++, "Gender", genderCombo);
        addFormRow(fields, gbc, row++, "Address", addressField);

        JPanel buttons = new JPanel(new GridLayout(3, 2, 8, 8));
        buttons.setOpaque(false);
        buttons.add(actionButton("Add", ACCENT, this::addStudent));
        buttons.add(actionButton("Update", new Color(37, 99, 235), this::updateStudent));
        buttons.add(actionButton("Delete", new Color(185, 28, 28), this::deleteStudent));
        buttons.add(actionButton("Clear", new Color(71, 85, 105), this::clearForm));
        buttons.add(actionButton("Refresh", new Color(15, 118, 110), this::loadStudents));

        JPanel filler = new JPanel();
        filler.setOpaque(false);
        buttons.add(filler);

        JScrollPane fieldScroll = new JScrollPane(fields);
        fieldScroll.setBorder(null);
        fieldScroll.setOpaque(false);
        fieldScroll.getViewport().setOpaque(false);
        fieldScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        fieldScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        form.add(fieldScroll, BorderLayout.CENTER);
        form.add(buttons, BorderLayout.SOUTH);
        return form;
    }

    private void addFormRow(JPanel form, GridBagConstraints gbc, int row, String label, java.awt.Component field) {
        field.setPreferredSize(new Dimension(220, 28));
        field.setMinimumSize(new Dimension(120, 28));
        if (field == idField) {
            idField.setEditable(false);
            idField.setToolTipText("Assigned automatically by the database");
            idField.setBackground(new Color(241, 245, 249));
        }

        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.gridheight = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 0, 10, 8);
        gbc.gridx = 0;
        form.add(fieldLabel(label), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 0, 10, 0);
        form.add(field, gbc);
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setOpaque(false);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setOpaque(false);
        JLabel searchLabel = new JLabel("Search");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JButton searchButton = actionButton("Search", ACCENT, this::searchStudents);
        searchButton.setPreferredSize(new Dimension(110, 34));
        searchField.setToolTipText("Search by ID, roll number, name, email, or course");
        searchBar.add(searchLabel);
        searchBar.add(searchField);
        searchBar.add(searchButton);

        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(70);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)));

        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void addStudent() {
        try {
            studentService.addStudent(readForm());
            showInfo("Student added successfully.");
            clearForm();
            loadStudents();
        } catch (Exception e) {
            handleError(e);
        }
    }

    private void updateStudent() {
        try {
            Student student = readForm();
            student.setId(selectedId == null ? 0 : selectedId);
            studentService.updateStudent(student);
            showInfo("Student updated successfully.");
            loadStudents();
        } catch (Exception e) {
            handleError(e);
        }
    }

    private void deleteStudent() {
        if (selectedId == null) {
            showError("Select a student to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete the selected student record?",
                "Confirm delete",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            studentService.deleteStudent(selectedId);
            showInfo("Student deleted successfully.");
            clearForm();
            loadStudents();
        } catch (Exception e) {
            handleError(e);
        }
    }

    private void searchStudents() {
        try {
            refreshTable(studentService.searchStudents(searchField.getText()));
        } catch (SQLException e) {
            handleError(e);
        }
    }

    private void loadStudents() {
        try {
            refreshTable(studentService.getAllStudents());
        } catch (SQLException e) {
            handleError(e);
        }
    }

    private void refreshTable(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student student : students) {
            tableModel.addRow(new Object[]{
                    student.getId(),
                    student.getRollNumber(),
                    student.getFullName(),
                    student.getEmail(),
                    student.getPhone(),
                    student.getCourse(),
                    student.getYearOfStudy(),
                    student.getGender(),
                    student.getAddress()
            });
        }
    }

    private void fillFormFromSelection() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        selectedId = (Integer) tableModel.getValueAt(modelRow, 0);
        idField.setText(String.valueOf(selectedId));
        rollNumberField.setText(String.valueOf(tableModel.getValueAt(modelRow, 1)));
        fullNameField.setText(String.valueOf(tableModel.getValueAt(modelRow, 2)));
        emailField.setText(String.valueOf(tableModel.getValueAt(modelRow, 3)));
        phoneField.setText(String.valueOf(tableModel.getValueAt(modelRow, 4)));
        courseField.setText(String.valueOf(tableModel.getValueAt(modelRow, 5)));
        yearCombo.setSelectedItem(tableModel.getValueAt(modelRow, 6));
        genderCombo.setSelectedItem(String.valueOf(tableModel.getValueAt(modelRow, 7)));
        addressField.setText(String.valueOf(tableModel.getValueAt(modelRow, 8)));
    }

    private Student readForm() {
        Student student = new Student();
        student.setRollNumber(rollNumberField.getText());
        student.setFullName(fullNameField.getText());
        student.setEmail(emailField.getText());
        student.setPhone(phoneField.getText());
        student.setCourse(courseField.getText());
        student.setYearOfStudy((Integer) yearCombo.getSelectedItem());
        student.setGender((String) genderCombo.getSelectedItem());
        student.setAddress(addressField.getText());
        return student;
    }

    private void clearForm() {
        selectedId = null;
        idField.setText("Auto");
        rollNumberField.setText("");
        fullNameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        courseField.setText("");
        yearCombo.setSelectedIndex(0);
        genderCombo.setSelectedIndex(0);
        addressField.setText("");
        table.clearSelection();
        searchField.setText("");
    }

    private void handleError(Exception e) {
        if (e instanceof IllegalArgumentException) {
            showError(e.getMessage());
            return;
        }
        if (e instanceof SQLIntegrityConstraintViolationException) {
            showError("Roll number or email already exists.");
            return;
        }
        if (e instanceof SQLException) {
            showError("Database error: " + e.getMessage());
            return;
        }
        showError("Unexpected error: " + e.getMessage());
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(NAVY);
        return label;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(new Color(51, 65, 85));
        return label;
    }

    private JButton actionButton(String text, Color background, Runnable action) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = background;
                if (!isEnabled()) {
                    fill = new Color(148, 163, 184);
                } else if (getModel().isPressed()) {
                    fill = background.darker();
                } else if (getModel().isRollover()) {
                    fill = background.brighter();
                }
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(140, 36));
        button.setMinimumSize(new Dimension(100, 36));
        button.addActionListener(e -> action.run());
        return button;
    }

    public static void applyTheme() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
            // Use the platform default look and feel.
        }
    }
}
