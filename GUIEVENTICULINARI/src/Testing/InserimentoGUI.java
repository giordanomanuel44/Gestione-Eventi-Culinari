package Testing;

import Connessione_Login.DBConnection;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InserimentoGUI extends JFrame {
    private JComboBox<String> tableComboBox;
    private JPanel inputPanel;
    private JButton loadFieldsButton, insertButton;
    private List<JTextField> inputFields;
    private List<String> columnNames;

    public InserimentoGUI() {
        setTitle("Inserisci Tupla in una Tabella");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        // Pannello superiore per la selezione della tabella
        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.add(new JLabel("Seleziona una tabella:"));
        tableComboBox = new JComboBox<>(getTableNames().toArray(new String[0]));
        topPanel.add(tableComboBox);

        loadFieldsButton = new JButton("Carica Campi");
        topPanel.add(loadFieldsButton);
        add(topPanel, BorderLayout.NORTH);

        // Pannello centrale per gli input dinamici
        inputPanel = new JPanel();
        inputPanel.setLayout(new GridLayout(0, 2, 5, 5));
        add(new JScrollPane(inputPanel), BorderLayout.CENTER);

        // Bottone per inserire dati
        insertButton = new JButton("Inserisci Dati");
        insertButton.setEnabled(false); // Disabilitato fino a quando non si caricano i campi
        add(insertButton, BorderLayout.SOUTH);
        loadFieldsButton.addActionListener(this::loadFields);
        insertButton.addActionListener(this::insertData);

        setVisible(true);
    }

    // Recupera dinamicamente i nomi delle tabelle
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

    // Carica i campi della tabella selezionata
    private void loadFields(ActionEvent e) {
        inputPanel.removeAll();
        inputFields = new ArrayList<>();
        columnNames = new ArrayList<>();
        String selectedTable = (String) tableComboBox.getSelectedItem();
        if (selectedTable == null) return;

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             // Recupero i Metadati delle tabelle e creo tanti campi di input tanti quanti sono presenti
             ResultSet rs = stmt.executeQuery("SELECT * FROM " + selectedTable + " LIMIT 1")) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            for (int i = 1; i <= columnCount; i++) {
                String columnName = metaData.getColumnName(i);
                columnNames.add(columnName);

                inputPanel.add(new JLabel(columnName + ":"));
                JTextField field = new JTextField(15);
                inputFields.add(field);
                inputPanel.add(field);
            }
            insertButton.setEnabled(true);
            inputPanel.revalidate();
            inputPanel.repaint();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Errore nel recupero dei campi!", "Errore", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    // Genera la query dinamica e inserisce la tupla
    private void insertData(ActionEvent e) {
        String selectedTable = (String) tableComboBox.getSelectedItem();
        if (selectedTable == null || columnNames.isEmpty()) return;

        StringBuilder query = new StringBuilder("INSERT INTO " + selectedTable + " (");
        StringBuilder valuesPlaceholder = new StringBuilder(" VALUES (");
        List<String> values = new ArrayList<>();

        // Recupera uno alla volta tutti i dati inseriti nei campi di input e compongo la query
        for (int i = 0; i < columnNames.size(); i++) {
            query.append(columnNames.get(i));
            valuesPlaceholder.append("?");
            if (i < columnNames.size() - 1) {
                query.append(", ");
                valuesPlaceholder.append(", ");
            }
            values.add(inputFields.get(i).getText());
        }

        query.append(")").append(valuesPlaceholder).append(")");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query.toString())) {

            for (int i = 0; i < values.size(); i++) {
                pstmt.setString(i + 1, values.get(i));
            }
            int rowsAffected = pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Inserimento riuscito! Righe inserite: " + rowsAffected);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Errore nell'inserimento!", "Errore", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(InserimentoGUI::new);
    }
}