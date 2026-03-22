package Connessione_Login;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RegisterGUI extends JFrame {
    private JTextField usernameField, emailField, codiceFiscaleField, targaField, orariField, specializzazioneField;
    private JTextField nomeField, cognomeField, nomeFoodTruckField, categoriaCulinariaField, nomeMenuField;
    private JPasswordField passwordField, confirmPasswordField;
    private JComboBox<String> roleBox;
    private JPanel extraFieldsPanel;
    private JButton registerButton, backButton;

    public RegisterGUI() {
        setTitle("Registrazione - Eventi Culinari");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        add(mainPanel, BorderLayout.NORTH);

        mainPanel.add(new JLabel("Username:")); usernameField = new JTextField(); mainPanel.add(usernameField);
        mainPanel.add(new JLabel("Email:")); emailField = new JTextField(); mainPanel.add(emailField);
        mainPanel.add(new JLabel("Password:")); passwordField = new JPasswordField(); mainPanel.add(passwordField);
        mainPanel.add(new JLabel("Conferma Password:")); confirmPasswordField = new JPasswordField(); mainPanel.add(confirmPasswordField);
        mainPanel.add(new JLabel("Ruolo:"));
        roleBox = new JComboBox<>(new String[]{"Partecipante", "Food Truck", "Insegnante"});
        mainPanel.add(roleBox);

        extraFieldsPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        add(extraFieldsPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        registerButton = new JButton("Registrati");
        backButton = new JButton("Indietro");
        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH);

        roleBox.addActionListener(e -> updateExtraFields());
        registerButton.addActionListener(e -> registerUser());
        backButton.addActionListener(e -> goBack());

        setVisible(true);
    }

    private void updateExtraFields() {
        extraFieldsPanel.removeAll();
        extraFieldsPanel.setLayout(new GridLayout(4, 2, 5, 5));

        String selectedRole = (String) roleBox.getSelectedItem();

        if ("Partecipante".equals(selectedRole) || "Insegnante".equals(selectedRole)) {
            extraFieldsPanel.add(new JLabel("Nome:")); nomeField = new JTextField(); extraFieldsPanel.add(nomeField);
            extraFieldsPanel.add(new JLabel("Cognome:")); cognomeField = new JTextField(); extraFieldsPanel.add(cognomeField);
            extraFieldsPanel.add(new JLabel("Codice Fiscale:")); codiceFiscaleField = new JTextField(); extraFieldsPanel.add(codiceFiscaleField);

            if ("Insegnante".equals(selectedRole)) {
                extraFieldsPanel.add(new JLabel("Specializzazione:")); specializzazioneField = new JTextField(); extraFieldsPanel.add(specializzazioneField);
            }
        } else if ("Food Truck".equals(selectedRole)) {
            extraFieldsPanel.setLayout(new GridLayout(6, 2, 5, 5)); // Più campi, più righe
            extraFieldsPanel.add(new JLabel("Nome Food Truck:")); nomeFoodTruckField = new JTextField(); extraFieldsPanel.add(nomeFoodTruckField);
            extraFieldsPanel.add(new JLabel("Targa:")); targaField = new JTextField(); extraFieldsPanel.add(targaField);
            extraFieldsPanel.add(new JLabel("Orari Esercizio:")); orariField = new JTextField(); extraFieldsPanel.add(orariField);
            extraFieldsPanel.add(new JLabel("Categoria Culinaria:")); categoriaCulinariaField = new JTextField(); extraFieldsPanel.add(categoriaCulinariaField);
            extraFieldsPanel.add(new JLabel("Nome Menu:")); nomeMenuField = new JTextField(); extraFieldsPanel.add(nomeMenuField);
        }

        extraFieldsPanel.revalidate();
        extraFieldsPanel.repaint();
    }

    private void registerUser() {
        String username = usernameField.getText().trim(), email = emailField.getText().trim(),
                password = new String(passwordField.getPassword()), confirmPassword = new String(confirmPasswordField.getPassword()),
                ruolo = (String) roleBox.getSelectedItem();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || !password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Compila tutti i campi correttamente!", "Errore", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            // Controllo esistenza username
            try (PreparedStatement checkStmt = conn.prepareStatement("SELECT Username FROM Account WHERE Username = ?")) {
                checkStmt.setString(1, username);
                if (checkStmt.executeQuery().next()) {
                    JOptionPane.showMessageDialog(this, "Username già in uso!", "Errore", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            // Inserisci account
            try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO Account (Username, Password, Email, Tipo) VALUES (?, ?, ?, ?)")) {
                stmt.setString(1, username);
                stmt.setString(2, password);
                stmt.setString(3, email);
                stmt.setString(4, ruolo);
                stmt.executeUpdate();
            }

            // Query dinamica per il ruolo selezionato
            String insertSQL = switch (ruolo) {
                case "Partecipante", "Insegnante" -> "INSERT INTO " + ruolo + " (Username, CodiceFiscale, Nome, Cognome) VALUES (?, ?, ?, ?)";
                case "Food Truck" -> "INSERT INTO FoodTruck (Username, Nome, Targa, OrariEsercizio, CategoriaCulinaria, NomeMenu) VALUES (?, ?, ?, ?, ?, ?)";
                default -> null;
            };

            if (insertSQL != null) {
                try (PreparedStatement stmt = conn.prepareStatement(insertSQL)) {
                    stmt.setString(1, username);
                    if ("Food Truck".equals(ruolo)) {
                        stmt.setString(2, nomeFoodTruckField.getText());
                        stmt.setString(3, targaField.getText());
                        stmt.setString(4, orariField.getText());
                        stmt.setString(5, categoriaCulinariaField.getText());
                        stmt.setString(6, nomeMenuField.getText());
                    } else {
                        stmt.setString(2, codiceFiscaleField.getText());
                        stmt.setString(3, nomeField.getText());
                        stmt.setString(4, cognomeField.getText());
                        if ("Insegnante".equals(ruolo)) {
                            stmt.setString(5, specializzazioneField.getText());
                        }
                    }
                    stmt.executeUpdate();
                }
            }

            conn.commit();
            JOptionPane.showMessageDialog(this, "Registrazione completata!");
            dispose();
            new LoginGUI().setVisible(true);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Errore nel database!", "Errore", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void goBack() {
        dispose();
        new LoginGUI().setVisible(true);
    }
}