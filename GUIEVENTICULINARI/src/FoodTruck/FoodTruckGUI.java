package FoodTruck;

import Connessione_Login.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class FoodTruckGUI extends JFrame {
    private String username;
    private JTabbedPane tabbedPane;
    private JTable menuTable, ordiniTable, recensioniTable;
    private DefaultTableModel menuModel, ordiniModel, recensioniModel;
    private JButton logoutButton;

    public FoodTruckGUI(String username) {
        this.username = username;

        setTitle("Food Truck - " + username);
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Creazione delle schede
        tabbedPane = new JTabbedPane();

        // 1. Pannello Menu
        menuModel = new DefaultTableModel(new String[]{"ID", "Nome", "Prezzo", "Disponibilità"}, 0);
        menuTable = new JTable(menuModel);
        tabbedPane.addTab("Menu", new JScrollPane(menuTable));

        // 2. Pannello Ordini
        ordiniModel = new DefaultTableModel(new String[]{"ID Ordine", "Cliente", "Stato", "Totale"}, 0);
        ordiniTable = new JTable(ordiniModel);
        tabbedPane.addTab("Ordini", new JScrollPane(ordiniTable));

        // 3. Pannello Recensioni
        recensioniModel = new DefaultTableModel(new String[]{"Cliente", "Punteggio", "Testo"}, 0);
        recensioniTable = new JTable(recensioniModel);
        tabbedPane.addTab("Recensioni", new JScrollPane(recensioniTable));

        add(tabbedPane, BorderLayout.CENTER);

        // Pannello inferiore con bottone di logout
        JPanel bottomPanel = new JPanel();
        logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> dispose());
        bottomPanel.add(logoutButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // Carica i dati reali
        loadMenu();
        loadOrdini();
        loadRecensioni();

        setVisible(true);
    }

    private void loadMenu() {
        menuModel.setRowCount(0);
        String query = "SELECT ID_Prodotto, Titolo, Prezzo, Disponibilità FROM Prodotto WHERE Username_FoodTruck = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                menuModel.addRow(new Object[]{
                        rs.getString("ID_Prodotto"),
                        rs.getString("Titolo"),
                        rs.getDouble("Prezzo"),
                        rs.getBoolean("Disponibilità") ? "Disponibile" : "Non Disponibile"
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Carica gli ordini ricevuti dal Food Truck loggato
    private void loadOrdini() {
        ordiniModel.setRowCount(0);
        String query = """
                SELECT O.ID_Ordine, P.Username, O.Stato, SUM(R.Quantita * Pr.Prezzo) AS Totale
                FROM Ordine O
                JOIN Riga_Ordine R ON O.ID_Ordine = R.ID_Ordine
                JOIN Prodotto Pr ON R.ID_Prodotto = Pr.ID_Prodotto
                JOIN Partecipante P ON O.Username_Partecipante = P.Username
                WHERE Pr.Username_FoodTruck = ?
                GROUP BY O.ID_Ordine, P.Username, O.Stato
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                ordiniModel.addRow(new Object[]{
                        rs.getInt("ID_Ordine"),
                        rs.getString("Username"),
                        rs.getString("Stato"),
                        rs.getDouble("Totale")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Carica le recensioni ricevute dal Food Truck loggato
    private void loadRecensioni() {
        recensioniModel.setRowCount(0);
        String query = """
                SELECT O.Username_Partecipante AS Cliente,
                       (R.NumeroStelleServizio + R.NumeroStelleCibo + R.NumeroStelleVelocita) / 3.0 AS Punteggio,
                       R.Testo
                FROM Recensione R
                JOIN Ordine O ON R.ID_Ordine = O.ID_Ordine
                WHERE R.Username_FoodTruck = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                recensioniModel.addRow(new Object[]{
                        rs.getString("Cliente"),
                        String.format("%.2f", rs.getDouble("Punteggio")),
                        rs.getString("Testo")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FoodTruckGUI("pizzalover"));
    }
}