package Testing;

import Connessione_Login.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ClassificaFoodTruckGUI extends JFrame {
    private JComboBox<String> categoriaCulinariaBox, categoriaGaraBox;
    private JTable tableRecensioni, tableValutazioni;
    private DefaultTableModel modelRecensioni, modelValutazioni;
    private JButton loadRecensioniButton, loadValutazioniButton;

    public ClassificaFoodTruckGUI() {
        setTitle("Classifica FoodTruck - Recensioni e Valutazioni");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Pannello superiore con selezione categorie
        JPanel topPanel = new JPanel(new GridLayout(2, 2, 5, 5));

        // Selettore per categoria culinaria (Recensioni)
        topPanel.add(new JLabel("Categoria Culinaria:"));
        categoriaCulinariaBox = new JComboBox<>();
        loadCategorieCulinarie();
        topPanel.add(categoriaCulinariaBox);
        loadRecensioniButton = new JButton("Carica Recensioni");
        loadRecensioniButton.addActionListener(e -> loadRecensioni());
        topPanel.add(loadRecensioniButton);

        // Selettore per categoria gara (Valutazioni)
        topPanel.add(new JLabel("Categoria Gara:"));
        categoriaGaraBox = new JComboBox<>();
        loadCategorieGara();
        topPanel.add(categoriaGaraBox);
        loadValutazioniButton = new JButton("Carica Valutazioni");
        loadValutazioniButton.addActionListener(e -> loadValutazioni());
        topPanel.add(loadValutazioniButton);

        add(topPanel, BorderLayout.NORTH);

        // Modelli delle tabelle
        modelRecensioni = new DefaultTableModel(new String[]{"Posizione", "Nome", "Media Recensioni"}, 0);
        modelValutazioni = new DefaultTableModel(new String[]{"Posizione", "Nome", "Media Valutazioni"}, 0);

        // Tabelle
        tableRecensioni = new JTable(modelRecensioni);
        tableValutazioni = new JTable(modelValutazioni);

        // Pannello centrale con due tabelle
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tableRecensioni), new JScrollPane(tableValutazioni));
        splitPane.setResizeWeight(0.5);
        add(splitPane, BorderLayout.CENTER);
    }

    // Carica le categorie culinarie nel JComboBox
    private void loadCategorieCulinarie() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT DISTINCT Categoria FROM Recensione")) {
            while (rs.next()) {
                categoriaCulinariaBox.addItem(rs.getString("Categoria"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Errore caricamento categorie culinarie: " + e.getMessage(), "Errore", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Carica le categorie di gara nel JComboBox
    private void loadCategorieGara() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT DISTINCT Categoria FROM Valutazione")) {
            while (rs.next()) {
                categoriaGaraBox.addItem(rs.getString("Categoria"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Errore caricamento categorie gara: " + e.getMessage(), "Errore", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Carica la classifica delle recensioni per categoria culinaria
    private void loadRecensioni() {
        modelRecensioni.setRowCount(0);
        String categoria = (String) categoriaCulinariaBox.getSelectedItem();
        if (categoria == null) return;

        String query = """
            SELECT F.Nome, AVG((R.NumeroStelleServizio + R.NumeroStelleCibo + R.NumeroStelleVelocita) / 3) AS MediaRecensioni
            FROM FoodTruck F
            JOIN Recensione R ON F.Username = R.Username_FoodTruck
            WHERE R.Categoria = ?
            GROUP BY F.Nome
            ORDER BY MediaRecensioni DESC
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, categoria);
            ResultSet rs = stmt.executeQuery();
            int posizione = 1;
            while (rs.next()) {
                modelRecensioni.addRow(new Object[]{posizione++, rs.getString("Nome"), String.format("%.2f", rs.getDouble("MediaRecensioni"))});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Errore caricamento recensioni: " + e.getMessage(), "Errore", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Carica la classifica delle valutazioni per categoria di gara
    private void loadValutazioni() {
        modelValutazioni.setRowCount(0);
        String categoriaGara = (String) categoriaGaraBox.getSelectedItem();
        if (categoriaGara == null) return;

        String query = """
            SELECT F.Nome, AVG(V.Punteggio) AS MediaValutazioni
            FROM Valutazione V
            JOIN FoodTruck F ON V.Username_FoodTruck = F.Username
            WHERE V.Categoria = ?
            GROUP BY F.Nome
            ORDER BY MediaValutazioni DESC
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, categoriaGara);
            ResultSet rs = stmt.executeQuery();
            int posizione = 1;
            while (rs.next()) {
                modelValutazioni.addRow(new Object[]{posizione++, rs.getString("Nome"), String.format("%.2f", rs.getDouble("MediaValutazioni"))});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Errore caricamento valutazioni: " + e.getMessage(), "Errore", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClassificaFoodTruckGUI().setVisible(true));
    }
}