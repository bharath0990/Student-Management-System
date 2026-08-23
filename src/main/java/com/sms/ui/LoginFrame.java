package com.sms.ui;

import com.sms.dao.StudentDAO;
import com.sms.model.User;
import com.sms.service.AuthService;
import com.sms.service.StudentService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

/**
 * Login and create-account screens shown before student data entry.
 */
public class LoginFrame extends JFrame {

    private static final Color NAVY = new Color(15, 53, 86);
    private static final Color ACCENT = new Color(14, 116, 144);
    private static final String LOGIN_CARD = "login";
    private static final String REGISTER_CARD = "register";

    private final AuthService authService;
    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);

    private final JTextField loginUsername = new JTextField();
    private final JPasswordField loginPassword = new JPasswordField();
    private final JTextField registerName = new JTextField();
    private final JTextField registerUsername = new JTextField();
    private final JPasswordField registerPassword = new JPasswordField();
    private final JPasswordField registerConfirm = new JPasswordField();

    public LoginFrame(AuthService authService) {
        super("Student Management System - Login");
        this.authService = authService;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 640);
        setMinimumSize(new Dimension(460, 600));
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildHeader(), BorderLayout.NORTH);
        cardPanel.add(buildLoginCard(), LOGIN_CARD);
        cardPanel.add(buildRegisterCard(), REGISTER_CARD);
        root.add(cardPanel, BorderLayout.CENTER);
        setContentPane(root);
        cards.show(cardPanel, LOGIN_CARD);

        loginPassword.addActionListener(e -> login());
        registerConfirm.addActionListener(e -> register());
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JLabel title = new JLabel("Student Management System", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JLabel subtitle = new JLabel("Create an account or log in to continue", SwingConstants.CENTER);
        subtitle.setForeground(new Color(186, 230, 253));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel titles = new JPanel(new BorderLayout(0, 6));
        titles.setOpaque(false);
        titles.add(title, BorderLayout.NORTH);
        titles.add(subtitle, BorderLayout.SOUTH);
        header.add(titles, BorderLayout.CENTER);
        return header;
    }

    private JPanel buildLoginCard() {
        JPanel card = formCard();
        int row = 0;
        row = addHeading(card, row, "Login");
        row = addLabeledField(card, row, "Username", loginUsername);
        row = addLabeledField(card, row, "Password", loginPassword);
        row = addButton(card, row, styledButton("Login", ACCENT, this::login));
        addButton(card, row, linkButton("New user? Create an account", () -> cards.show(cardPanel, REGISTER_CARD)));
        return card;
    }

    private JPanel buildRegisterCard() {
        JPanel card = formCard();
        int row = 0;
        row = addHeading(card, row, "Create account");
        row = addLabeledField(card, row, "Full name", registerName);
        row = addLabeledField(card, row, "Username", registerUsername);
        row = addLabeledField(card, row, "Password", registerPassword);
        row = addLabeledField(card, row, "Confirm password", registerConfirm);
        row = addButton(card, row, styledButton("Create account", ACCENT, this::register));
        addButton(card, row, linkButton("Already have an account? Login", () -> cards.show(cardPanel, LOGIN_CARD)));
        return card;
    }

    private JPanel formCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));
        return card;
    }

    private int addHeading(JPanel card, int row, String text) {
        GridBagConstraints gbc = baseConstraints(row);
        gbc.insets = new Insets(0, 0, 16, 0);
        card.add(section(text), gbc);
        return row + 1;
    }

    private int addLabeledField(JPanel card, int row, String label, JTextField field) {
        GridBagConstraints labelConstraints = baseConstraints(row);
        labelConstraints.insets = new Insets(0, 0, 4, 0);
        JLabel caption = new JLabel(label);
        caption.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        caption.setForeground(new Color(51, 65, 85));
        card.add(caption, labelConstraints);

        field.setPreferredSize(new Dimension(280, 32));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        GridBagConstraints fieldConstraints = baseConstraints(row + 1);
        fieldConstraints.insets = new Insets(0, 0, 12, 0);
        card.add(field, fieldConstraints);
        return row + 2;
    }

    private int addButton(JPanel card, int row, JButton button) {
        GridBagConstraints gbc = baseConstraints(row);
        gbc.insets = new Insets(4, 0, 8, 0);
        card.add(button, gbc);
        return row + 1;
    }

    private GridBagConstraints baseConstraints(int row) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        return gbc;
    }

    private JLabel section(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setForeground(NAVY);
        return label;
    }

    private void login() {
        try {
            User user = authService.login(loginUsername.getText(), new String(loginPassword.getPassword()));
            openMainWindow(user);
        } catch (Exception e) {
            showError(e);
        }
    }

    private void register() {
        try {
            User user = authService.register(
                    registerName.getText(),
                    registerUsername.getText(),
                    new String(registerPassword.getPassword()),
                    new String(registerConfirm.getPassword())
            );
            JOptionPane.showMessageDialog(
                    this,
                    "Account created. Welcome, " + user.getFullName() + ".",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
            openMainWindow(user);
        } catch (Exception e) {
            showError(e);
        }
    }

    private void openMainWindow(User user) {
        dispose();
        StudentService studentService = new StudentService(new StudentDAO());
        StudentManagementUI ui = new StudentManagementUI(studentService, user, () -> {
            LoginFrame loginFrame = new LoginFrame(authService);
            loginFrame.setVisible(true);
        });
        ui.setVisible(true);
    }

    private void showError(Exception e) {
        String message = e.getMessage();
        if (e instanceof SQLIntegrityConstraintViolationException) {
            message = "That username is already taken.";
        } else if (e instanceof SQLException) {
            message = "Database error: " + e.getMessage();
        }
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private JButton styledButton(String text, Color background, Runnable action) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = getModel().isPressed() ? background.darker()
                        : getModel().isRollover() ? background.brighter() : background;
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(280, 40));
        button.addActionListener(e -> action.run());
        return button;
    }

    private JButton linkButton(String text, Runnable action) {
        JButton button = new JButton(text);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setForeground(ACCENT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        button.addActionListener(e -> action.run());
        return button;
    }
}
