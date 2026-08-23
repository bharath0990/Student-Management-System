package com.sms;

import com.sms.dao.UserDAO;
import com.sms.service.AuthService;
import com.sms.ui.LoginFrame;
import com.sms.ui.StudentManagementUI;

import javax.swing.SwingUtilities;

/**
 * Application entry point.
 */
public class Main {

    public static void main(String[] args) {
        StudentManagementUI.applyTheme();
        AuthService authService = new AuthService(new UserDAO());

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(authService);
            loginFrame.setVisible(true);
        });
    }
}
