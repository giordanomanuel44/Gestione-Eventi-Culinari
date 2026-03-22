package Partecipante;

import Connessione_Login.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecensioniPanel extends JPanel {
    private JTable tableRecensioni;
    private DefaultTableModel modelRecensioni;
    private JButton lasciaRecensioneButton;
    private final String username;

    public RecensioniPanel(String username) {
        this.username = username;
        setLayout(new BorderLayout());

        modelRecensioni = new DefaultTableModel(new String[]{"Food Truck", "Media Stelle"}, 0);
        tableRecensioni = new JTable(modelRecensioni);
        lasciaRecensioneButton = new JButton("Lascia una Recensione");
        lasciaRecensioneButton.addActionListener(e -> lasciaRecensione());

        add(new JScrollPane(tableRecensioni), BorderLayout.CENTER);
        add(lasciaRecensioneButton, BorderLayout.SOUTH);
        loadRecensioni();
    }

    private void loadRecensioni() {
        modelRecensioni.setRowCount(0);
        String query = """
                SELECT R.Username_FoodTruck,
                       AVG((R.NumeroStelleServizio + R.NumeroStelleCibo + R.NumeroStelleVelocita) / 3.0) AS MediaStelle
                FROM Recensione R
                JOIN Ordine O ON R.ID_Ordine = O.ID_Ordine
                WHERE O.Username_Partecipante = ?
                GROUP BY R.Username_FoodTruck""";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                modelRecensioni.addRow(new Object[]{
                        rs.getString("Username_FoodTruck"),
                        String.format("%.2f", rs.getDouble("MediaStelle"))
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Errore nel caricamento delle recensioni!", "Errore", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void lasciaRecensione() {
        JDialog dialog = new JDialog((Frame) null, "Lascia una Recensione", true);
        dialog.setLayout(new GridLayout(7, 2, 5, 5));

        // Recupera ordini ritirati
        List<String> ordiniDisponibili = getOrdiniRitirati();
        if (ordiniDisponibili.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Non hai ordini ritirati da recensire!", "Errore", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JComboBox<String> comboOrdini = new JComboBox<>(ordiniDisponibili.toArray(new String[0]));
        JTextField txtCategoria = new JTextField();
        JTextArea txtTesto = new JTextArea(3, 20);
        JSpinner spinnerServizio = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));
        JSpinner spinnerCibo = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));
        JSpinner spinnerVelocita = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));

        JButton btnSalva = new JButton("Salva Recensione");
        JButton btnAnnulla = new JButton("Annulla");

        dialog.add(new JLabel("Ordine:")); dialog.add(comboOrdini);
        dialog.add(new JLabel("Categoria:")); dialog.add(txtCategoria);
        dialog.add(new JLabel("Testo Recensione:")); dialog.add(new JScrollPane(txtTesto));
        dialog.add(new JLabel("Stelle Servizio:")); dialog.add(spinnerServizio);
        dialog.add(new JLabel("Stelle Cibo:")); dialog.add(spinnerCibo);
        dialog.add(new JLabel("Stelle Velocità:")); dialog.add(spinnerVelocita);
        dialog.add(btnSalva); dialog.add(btnAnnulla);

        // Salvataggio recensione
        btnSalva.addActionListener(e -> {
            String selectedOrdine = (String) comboOrdini.getSelectedItem();
            String categoria = txtCategoria.getText().trim();
            String testo = txtTesto.getText().trim();
            int stelleServizio = (Integer) spinnerServizio.getValue();
            int stelleCibo = (Integer) spinnerCibo.getValue();
            int stelleVelocita = (Integer) spinnerVelocita.getValue();

            if (categoria.isEmpty() || testo.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Compila tutti i campi!", "Errore", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Estrai ID ordine e food truck dall'elemento selezionato
            String[] parts = selectedOrdine.split(" - ");
            int idOrdine = Integer.parseInt(parts[0]);
            String foodTruck = parts[1];

            // Genera un ID recensione univoco
            String idRecensione = "REC" + System.currentTimeMillis();

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("""
                         INSERT INTO Recensione (ID_Recensione, ID_Ordine, Username_Partecipante, Username_FoodTruck, Categoria, Testo, NumeroStelleServizio, NumeroStelleCibo, NumeroStelleVelocita)
                         VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""")) {

                stmt.setString(1, idRecensione);
                stmt.setInt(2, idOrdine);
                stmt.setString(3, username);
                stmt.setString(4, foodTruck);
                stmt.setString(5, categoria);
                stmt.setString(6, testo);
                stmt.setInt(7, stelleServizio);
                stmt.setInt(8, stelleCibo);
                stmt.setInt(9, stelleVelocita);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(dialog, "Recensione salvata con successo!");
                dialog.dispose();
                loadRecensioni();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Errore nel salvataggio della recensione!", "Errore", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        btnAnnulla.addActionListener(e -> dialog.dispose());

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private List<String> getOrdiniRitirati() {
        List<String> ordini = new ArrayList<>();
        String query = """
                SELECT ID_Ordine, Username_FoodTruck FROM Ordine
                WHERE Username_Partecipante = ? AND Stato = 'Ritirato'""";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                ordini.add(rs.getInt("ID_Ordine") + " - " + rs.getString("Username_FoodTruck"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Errore nel recupero degli ordini!", "Errore", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
        return ordini;
    }
}