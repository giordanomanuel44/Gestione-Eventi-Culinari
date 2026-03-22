package Connessione_Login;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginGUI extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton, registerButton;

    public LoginGUI() {
        setTitle("Login - Eventi Culinari");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 1, 10, 10));

        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        inputPanel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        inputPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();

        inputPanel.add(usernameField);
        inputPanel.add(passwordField);
        add(inputPanel);

        JPanel buttonPanel = new JPanel();
        loginButton = new JButton("Login");
        registerButton = new JButton("Registrati");

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        add(buttonPanel);

        loginButton.addActionListener(e -> checkLogin());
        registerButton.addActionListener(e -> openRegistration());

        setVisible(true);
    }

    private void checkLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Compila tutti i campi!", "Errore", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String ruolo = null;
        try (Connection conn = DBConnection.getConnection()) {
            // Controlla se l'username e password sono presenti nella tabella Account, se si ricava il tipo
            try (PreparedStatement stmt = conn.prepareStatement("SELECT Username, Password, Tipo FROM Account WHERE Username = ? AND Password = ?")) {
                stmt.setString(1, username);
                stmt.setString(2, password);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    ruolo = rs.getString("Tipo");
                }
            }

            if (ruolo != null) {
                JOptionPane.showMessageDialog(this, "Accesso riuscito! Ruolo: " + ruolo);
                dispose();
                new MainGUI(username, ruolo).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Credenziali errate!", "Errore", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Errore nel database!", "Errore", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openRegistration() {
        dispose();
        new RegisterGUI().setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginGUI().setVisible(true));
    }
}