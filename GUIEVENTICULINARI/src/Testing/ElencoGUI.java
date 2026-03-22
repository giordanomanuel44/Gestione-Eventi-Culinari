package Testing;

import Connessione_Login.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ElencoGUI extends JFrame {
    private JComboBox<String> tableComboBox;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private JButton loadButton, closeButton;

    public ElencoGUI() {
        setTitle("Visualizza Tabelle Database");
        setSize(1500, 900);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        // Recupera i nomi delle tabelle dal database
        List<String> tableNames = getTableNames();
        if (tableNames.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Errore nel recupero delle tabelle!", "Errore", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Pannello superiore con il selettore e il bottone
        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.add(new JLabel("Seleziona una tabella:"));
        tableComboBox = new JComboBox<>(tableNames.toArray(new String[0]));
        topPanel.add(tableComboBox);
        loadButton = new JButton("Carica Dati");
        closeButton = new JButton("Chiudi");
        topPanel.add(loadButton);
        topPanel.add(closeButton);
        add(topPanel, BorderLayout.NORTH);

        // Tabella per i risultati
        tableModel = new DefaultTableModel();
        resultTable = new JTable(tableModel);
        add(new JScrollPane(resultTable), BorderLayout.CENTER);

        loadButton.addActionListener(e -> loadData());
        closeButton.addActionListener(e -> dispose());

        setVisible(true);
    }

    // Metodo per recuperare i nomi delle tabelle dal database
    private List<String> getTableNames() {
        List<String> tables = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             ResultSet rs = conn.getMetaData().getTables(null, null, "%", new String[]{"TABLE"})) {
            while (rs.next()) {
                tables.add(rs.getString("TABLE_NAME"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tables;
    }

    // Metodo per caricare i dati della tabella selezionata
    private void loadData() {
        tableModel.setRowCount(0);
        tableModel.setColumnCount(0);
        String selectedTable = (String) tableComboBox.getSelectedItem();
        if (selectedTable == null) {
            JOptionPane.showMessageDialog(this, "Nessuna tabella selezionata!", "Errore", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String query = "SELECT * FROM " + selectedTable; // Query dinamica sulla tabella scelta

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            // Imposta i nomi delle colonne nella tabella
            for (int i = 1; i <= columnCount; i++) {
                tableModel.addColumn(metaData.getColumnLabel(i));
            }

            // Riempie la tabella con i dati
            while (rs.next()) {
                Object[] rowData = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    rowData[i - 1] = rs.getObject(i);
                }
                tableModel.addRow(rowData);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Errore nel caricamento dei dati!", "Errore", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ElencoGUI::new);
    }
}