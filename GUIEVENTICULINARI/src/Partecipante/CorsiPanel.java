package Partecipante;

import Connessione_Login.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CorsiPanel extends JPanel {
    private JTable tableCorsi;
    private DefaultTableModel modelCorsi;
    private JButton iscriviCorsoButton;
    private String username;

    public CorsiPanel(String username) {
        this.username = username;
        setLayout(new BorderLayout());
        modelCorsi = new DefaultTableModel(new String[]{"ID", "Tipo Cucina", "Posti Disponibili"}, 0);
        tableCorsi = new JTable(modelCorsi);
        iscriviCorsoButton = new JButton("Iscriviti al Corso");
        iscriviCorsoButton.addActionListener(e -> iscriviAlCorso());

        add(new JScrollPane(tableCorsi), BorderLayout.CENTER);
        add(iscriviCorsoButton, BorderLayout.SOUTH);
        loadCorsi();
    }

    private void loadCorsi() {
        modelCorsi.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
             // Recupero tutte le righe della tabella e le inserisco nella tabella
             PreparedStatement stmt = conn.prepareStatement("SELECT ID_Corso, TipoDiCucina, NumeroMassimoPartecipanti - NumeroPartecipanti AS PostiDisponibili FROM Corso");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                modelCorsi.addRow(new Object[]{
                        rs.getString("ID_Corso"),
                        rs.getString("TipoDiCucina"),
                        rs.getInt("PostiDisponibili")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void iscriviAlCorso() {
        int selectedRow = tableCorsi.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleziona un corso!", "Errore", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // Dopo aver selezionato il corso effettuo la query per inserire il partecipante nel corso, se i posti sono disponibili e non è già iscritto
        String idCorso = (String) modelCorsi.getValueAt(selectedRow, 0);
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO Partecipante_Segue_Corso (Username, ID_Corso) VALUES (?, ?)")) {
            stmt.setString(1, username);
            stmt.setString(2, idCorso);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Iscrizione avvenuta con successo!");
            loadCorsi();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Errore nell'iscrizione al corso!", "Errore", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}