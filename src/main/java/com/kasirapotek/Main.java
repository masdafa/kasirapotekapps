package com.kasirapotek;

import com.formdev.flatlaf.FlatLightLaf;
import com.kasirapotek.dao.DatabaseHelper;
import com.kasirapotek.ui.LoginFrame;

import javax.swing.*;
import java.awt.*;

public class Main {

    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));

        DatabaseHelper.getInstance().initDatabase();

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
