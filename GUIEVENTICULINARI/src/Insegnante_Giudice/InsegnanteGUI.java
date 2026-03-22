package Insegnante_Giudice;

import Connessione_Login.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class InsegnanteGUI extends JFrame {
    private String username;
    private JTabbedPane tabbedPane;
    private JTable corsiTable, valutazioniTable;
    private DefaultTableModel corsiModel, valutazioniModel;
    private JButton logoutButton;

    public InsegnanteGUI(String username){
        this.username = username;

        setTitle("Pannello Insegnante - " + username);
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Creazione delle schede
        tabbedPane = new JTabbedPane();

        // Pannello Corsi Tenuti
        corsiModel = new DefaultTableModel(new String[]{"ID Corso", "Tipo Cucina", "Orari", "Iscritti"}, 0);
        corsiTable = new JTable(corsiModel);
        tabbedPane.addTab("Corsi Tenuti", new JScrollPane(corsiTable));

        // Pannello Valutazioni Date
        valutazioniModel = new DefaultTableModel(new String[]{"Food Truck", "Targa", "Punteggio", "Categoria"}, 0);
        valutazioniTable = new JTable(valutazioniModel);
        tabbedPane.addTab("Valutazioni Date", new JScrollPane(valutazioniTable));

        add(tabbedPane, BorderLayout.CENTER);

        // Pannello inferiore con bottone di logout
        JPanel bottomPanel = new JPanel();
        logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> dispose());
        bottomPanel.add(logoutButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // Carica i dati reali
        loadCorsi();
        loadValutazioni();

        setVisible(true);
    }

    // Carica i corsi tenuti dall'insegnante loggato
    private void loadCorsi() {
        corsiModel.setRowCount(0);
        String query = """
                SELECT C.ID_Corso, C.TipoDiCucina, C.OrariCorso, COUNT(PSC.Username) AS Iscritti
                FROM Corso C
                JOIN Insegnante_Tiene_Corso ITC ON C.ID_Corso = ITC.ID_Corso
                LEFT JOIN Partecipante_Segue_Corso PSC ON C.ID_Corso = PSC.ID_Corso
                WHERE ITC.Username = ?
                GROUP BY C.ID_Corso, C.TipoDiCucina, C.OrariCorso
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                corsiModel.addRow(new Object[]{
                        rs.getString("ID_Corso"),
                        rs.getString("TipoDiCucina"),
                        rs.getString("OrariCorso"),
                        rs.getInt("Iscritti")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Carica le valutazioni date dall'insegnante loggato ai food truck
    private void loadValutazioni() {
        valutazioniModel.setRowCount(0);
        String query = """
        SELECT V.Username_FoodTruck, FT.Targa, V.Punteggio, V.Categoria
        FROM Valutazione V
        JOIN FoodTruck FT ON V.Username_FoodTruck = FT.Username
        WHERE V.Username_Giudice = ?
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();


            while (rs.next()) {
                valutazioniModel.addRow(new Object[]{
                        rs.getString("Username_FoodTruck"),
                        rs.getString("Targa"),
                        rs.getInt("Punteggio"),
                        rs.getString("Categoria")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new InsegnanteGUI("asanna"));
    }
}