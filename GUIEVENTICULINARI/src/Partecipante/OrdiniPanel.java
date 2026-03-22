package Partecipante;

import Connessione_Login.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdiniPanel extends JPanel {
    private JTable tableOrdini;
    private DefaultTableModel modelOrdini;
    private JButton effettuaOrdineButton;
    private final String username;

    public OrdiniPanel(String username) {
        this.username = username;
        setLayout(new BorderLayout());

        modelOrdini = new DefaultTableModel(new String[]{"ID Ordine", "Food Truck", "Stato"}, 0);
        tableOrdini = new JTable(modelOrdini);
        effettuaOrdineButton = new JButton("Effettua Ordine");
        effettuaOrdineButton.addActionListener(e -> effettuaOrdine());

        add(new JScrollPane(tableOrdini), BorderLayout.CENTER);
        add(effettuaOrdineButton, BorderLayout.SOUTH);

        loadOrdini();
    }

    private void loadOrdini() {
        modelOrdini.setRowCount(0);
        String query = "SELECT ID_Ordine, Username_FoodTruck, Stato FROM Ordine WHERE Username_Partecipante = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                modelOrdini.addRow(new Object[]{
                        rs.getInt("ID_Ordine"),
                        rs.getString("Username_FoodTruck"),
                        rs.getString("Stato")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Errore nel caricamento degli ordini!", "Errore", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void effettuaOrdine() {
        JTextField dataOrdineField = new JTextField();
        JTextField dataRitiroField = new JTextField();
        JComboBox<String> statoBox = new JComboBox<>(new String[]{"In Lavorazione", "Completato", "Ritirato", "Annullato"});
        JTextField foodTruckUsernameField = new JTextField();

        Object[] message = {
                "Data Ordine (yyyy-MM-dd HH:mm:ss):", dataOrdineField,
                "Data Ritiro (yyyy-MM-dd HH:mm:ss):", dataRitiroField,
                "Stato Ordine:", statoBox,
                "Username Food Truck:", foodTruckUsernameField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Effettua Ordine", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String dataOrdine = dataOrdineField.getText();
            String dataRitiro = dataRitiroField.getText();
            String stato = (String) statoBox.getSelectedItem();
            String foodTruckUsername = foodTruckUsernameField.getText();

            if (dataOrdine.isEmpty() || dataRitiro.isEmpty() || foodTruckUsername.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Compila tutti i campi!", "Errore", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                         "INSERT INTO Ordine (DataOrdine, DataRitiro, Stato, Username_Partecipante, Username_FoodTruck) VALUES (?, ?, ?, ?, ?)",
                         Statement.RETURN_GENERATED_KEYS)) {

                stmt.setString(1, dataOrdine);
                stmt.setString(2, dataRitiro);
                stmt.setString(3, stato);
                stmt.setString(4, username);
                stmt.setString(5, foodTruckUsername);
                stmt.executeUpdate();

                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    int orderId = rs.getInt(1);
                    inserisciRigheOrdine(orderId, foodTruckUsername);
                }

                JOptionPane.showMessageDialog(this, "Ordine effettuato con successo!");
                loadOrdini();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Errore nell'effettuare l'ordine!", "Errore", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void inserisciRigheOrdine(int orderId, String foodTruckUsername) {
        List<String> prodotti = getProdottiDisponibili(foodTruckUsername);
        if (prodotti.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nessun prodotto disponibile per questo Food Truck!", "Errore", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JComboBox<String> prodottoBox = new JComboBox<>(prodotti.toArray(new String[0]));
        JTextField quantitaField = new JTextField();

        Object[] message = {
                "Seleziona Prodotto:", prodottoBox,
                "Quantità:", quantitaField
        };

        while (true) {
            int option = JOptionPane.showConfirmDialog(this, message, "Aggiungi Prodotto all'Ordine", JOptionPane.OK_CANCEL_OPTION);
            if (option != JOptionPane.OK_OPTION) break;

            String prodottoId = prodottoBox.getSelectedItem().toString();
            int quantita;
            try {
                quantita = Integer.parseInt(quantitaField.getText());
                if (quantita <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Inserisci una quantità valida!", "Errore", JOptionPane.ERROR_MESSAGE);
                continue;
            }

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                         "INSERT INTO Riga_Ordine (ID_Ordine, ID_Prodotto, Quantita) VALUES (?, ?, ?)")) {

                stmt.setInt(1, orderId);
                stmt.setString(2, prodottoId);
                stmt.setInt(3, quantita);
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Prodotto aggiunto con successo!");
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Errore nell'inserimento della riga ordine!", "Errore", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private List<String> getProdottiDisponibili(String foodTruckUsername) {
        List<String> prodotti = new ArrayList<>();
        String query = "SELECT ID_Prodotto FROM Prodotto WHERE Username_FoodTruck = ? AND Disponibilità = TRUE";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, foodTruckUsername);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                prodotti.add(rs.getString("ID_Prodotto"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Errore nel caricamento dei prodotti!", "Errore", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
        return prodotti;
    }
}