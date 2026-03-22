package Testing;

import Connessione_Login.DBConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class QueryExecutorGUI extends JFrame {
    private JComboBox<String> queryComboBox;
    private JTextArea resultTextArea;
    private JButton executeButton;

    public QueryExecutorGUI() {
        setTitle("Esecuzione Query - Eventi Culinari");
        setSize(1000, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        setLocationRelativeTo(null);

        // Combo box con tutte le query
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Seleziona Query:"));
        String[] opList = {
                "OP 1: Registrare un nuovo Partecipante",
                "OP 2: Registrare un nuovo Food Truck",
                "OP 3: Registrare un nuovo Insegnante",
                "OP 4: Inserire un nuovo prodotto nel menu di un Food Truck",
                "OP 5: Creare un nuovo ordine",
                "OP 6: Inserire una nuova riga ordine",
                "OP 7: Registrare una recensione da un partecipante",
                "OP 8: Inserire una valutazione da un giudice",
                "OP 9: Creare un nuovo corso di cucina",
                "OP 10: Iscrivere un partecipante al corso",
                "OP 11: Visualizzare i prodotti disponibili nel menu di un Food Truck",
                "OP 12: Selezionare tutti gli ordini effettuati da un Partecipante",
                "OP 13: Selezionare tutte le righe ordine associate a un ordine specifico",
                "OP 14: Calcolare il totale di un ordine",
                "OP 15: Selezionare il totale delle recensioni per un Food Truck",
                "OP 16: Selezionare il punteggio medio dei Food Truck per una categoria culinaria specifica",
                "OP 17: Visualizzare il totale delle vendite effettuate da un Food Truck",
                "OP 18: Visualizzare il numero di stelle (media) di un Food Truck",
                "OP 19: Visualizzare il numero di partecipanti che partecipano ai Corsi",
                "OP 20: Modificare i dati di un account",
                "OP 21: Modificare la quantità di un prodotto in un ordine",
                "OP 22: Modificare un prodotto nel menu",
                "OP 23: Eliminare una riga ordine",
                "OP 24: Cancellare un ordine e i relativi dettagli",
                "OP 25: Selezionare gli insegnanti che hanno tenuto corsi di cucina di un determinato tipo a cui ha partecipato uno specifico Partecipante",
                "OP 26: Selezionare tutte le recensioni che hanno un particolare numero di stelle per una categoria effettuate da uno specifico Partecipante",
                "OP 27: Stampare l'elenco dei prodotti ordinati in una specifica data da uno specifico Partecipante",
                "OP 28: Stampare l'elenco dei prodotti a cui un partecipante non è allergico"
        };
        queryComboBox = new JComboBox<>(opList);
        topPanel.add(queryComboBox);
        add(topPanel, BorderLayout.NORTH);

        // Area di testo per visualizzare i risultati
        resultTextArea = new JTextArea();
        resultTextArea.setEditable(false);
        resultTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(resultTextArea);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        executeButton = new JButton("Esegui Query");
        bottomPanel.add(executeButton);
        add(bottomPanel, BorderLayout.SOUTH);

        executeButton.addActionListener(e -> executeSelectedQuery());
    }

    private void executeSelectedQuery() {
        String selectedOp = (String) queryComboBox.getSelectedItem();
        String query = "";
        boolean isSelect = false;

        switch (selectedOp) {
            case "OP 1: Registrare un nuovo Partecipante":
                query = """
            INSERT INTO Account(Username, Password, Email, Tipo)
            VALUES ('gfranchi', 'password123', 'giovanni.franchi@example.com', NULL);
            INSERT INTO Partecipante (Username, CodiceFiscale, Nome, Cognome, DataDiNascita)
            VALUES ('gfranchi', 'FRNGIO90C12H501Y', 'Giovanni', 'Franchi', '1990-03-12')
            """;
                break;
            case "OP 2: Registrare un nuovo Food Truck":
                query = """
            INSERT INTO Account(Username, Password, Email, Tipo)
            VALUES ('gourmet1', 'passfd4', 'contact@gourmetexpress.com', NULL);
            INSERT INTO FoodTruck (Username, Targa, Nome, OrariEsercizio, MediaRecensioni, CategoriaCulinaria, NomeMenu)
            VALUES ('gourmet1', 'EF456GH', 'Gourmet Express', '10:00 - 23:00', 0.0, 'Cucina Gourmet', 'Menu Degustazione')
            """;
                break;
            case "OP 3: Registrare un nuovo Insegnante":
                query = """
            INSERT INTO Account (Username, Password, Email, Tipo)
            VALUES ('lmarini', 'passluca', 'luca.marini@example.com', NULL);
            INSERT INTO Insegnante (Username, CodiceFiscale, Nome, Cognome, Specializzazione)
            VALUES ('lmarini', 'MRNLUA85D09H205Z', 'Marco', 'Conti', 'Cucina Mediterranea')
            """;
                break;
            case "OP 4: Inserire un nuovo prodotto nel menu di un Food Truck":
                query = """
            INSERT INTO Prodotto (ID_Prodotto, Titolo, Prezzo, Descrizione, Disponibilità, Username_FoodTruck)
            VALUES ('P011', 'Margherita DOP', 22, 'Pizza Margherita DOP Carlo Cracco', TRUE, 'gourmet1')
            """;
                break;
            case "OP 5: Creare un nuovo ordine":
                query = """
            INSERT INTO Ordine (DataOrdine, DataRitiro, Stato, Username_Partecipante, Username_FoodTruck)
            VALUES ('2024-06-15 12:30:00', '2024-06-15 12:50:00', 'Ritirato', 'gfranchi', 'gourmet1')
            """;
                break;
            case "OP 6: Inserire una nuova riga ordine":
                query = "INSERT INTO Riga_Ordine (ID_Ordine, ID_Prodotto, Quantita) VALUES (11, 'P011', 1)";
                break;
            case "OP 7: Registrare una recensione da un partecipante":
                query = """
            INSERT INTO Recensione (ID_Recensione, ID_Ordine, Username_Partecipante, Username_FoodTruck, Categoria, Testo, NumeroStelleServizio, NumeroStelleCibo, NumeroStelleVelocita)
            VALUES ('REC008', 11, 'gfranchi', 'gourmet1', 'Urbana', 'Servizio basico, prodotti buoni e velocità spaziale!', 3, 4, 5)
            """;
                break;
            case "OP 8: Inserire una valutazione da un giudice":
                query = """
            INSERT INTO Valutazione (ID_Valutazione, Username_Giudice, Username_FoodTruck, Punteggio, Categoria)
            VALUES ('VAL021', 'mconti', 'gourmet1', 6, 'Gara Pizza')
            """;
                break;
            case "OP 9: Creare un nuovo corso di cucina":
                query = """
            INSERT INTO Corso (ID_Corso, TipoDiCucina, OrariCorso, NumeroPartecipanti, NumeroMassimoPartecipanti)
            VALUES ('CORSO5', 'Cucina Giapponese', '2024-06-20 18:00:00', 0, 12)
            """;
                break;
            case "OP 10: Iscrivere un partecipante al corso":
                query = """
            INSERT INTO Partecipante_Segue_Corso (Username, ID_Corso)
            VALUES ('gfranchi', 'CORSO5')
            """;
                break;
            case "OP 11: Visualizzare i prodotti disponibili nel menu di un Food Truck":
                query = """
            SELECT ID_Prodotto, Titolo, Prezzo, Descrizione, Disponibilità
            FROM Prodotto
            WHERE Username_FoodTruck = 'pizzalover'
            """;
                break;
            case "OP 12: Selezionare tutti gli ordini effettuati da un Partecipante":
                query = """
            SELECT *
            FROM Ordine
            WHERE Username_Partecipante = 'mrossi'
            """;
                break;
            case "OP 13: Selezionare tutte le righe ordine associate a un ordine specifico":
                query = """
            SELECT *
            FROM Riga_Ordine
            WHERE ID_Ordine = 1
            """;
                break;
            case "OP 14: Calcolare il totale di un ordine":
                query = """
            SELECT O.ID_Ordine, SUM(P.Prezzo * R.Quantita) AS TotaleOrdine
            FROM Ordine O
            JOIN Riga_Ordine R ON O.ID_Ordine = R.ID_Ordine
            JOIN Prodotto P ON R.ID_Prodotto = P.ID_Prodotto
            WHERE O.ID_Ordine = 1
            GROUP BY O.ID_Ordine
            """;
                break;
            case "OP 15: Selezionare il totale delle recensioni per un Food Truck":
                query = """
            SELECT Username_FoodTruck, COUNT(*) AS TotaleRecensioni
            FROM Recensione
            WHERE Username_FoodTruck = 'pizzalover'
            GROUP BY Username_FoodTruck
            """;
                break;
            case "OP 16: Selezionare il punteggio medio dei Food Truck per una categoria culinaria specifica":
                query = """
            SELECT F.Username, F.Targa, AVG(V.Punteggio) AS PunteggioMedio
            FROM Valutazione V
            JOIN FoodTruck F ON V.Username_FoodTruck = F.Username
            WHERE V.Categoria = 'Gara Pizza'
            GROUP BY F.Username
            """;
                break;
            case "OP 17: Visualizzare il totale delle vendite effettuate da un Food Truck":
                query = """
            SELECT O.Username_FoodTruck, SUM(P.ImportoNetto) AS TotaleVendite
            FROM Ordine O
            JOIN Pagamento_Online P ON O.ID_Ordine = P.ID_Ordine
            WHERE O.Username_FoodTruck = 'pizzalover'
            GROUP BY O.Username_FoodTruck
            """;
                break;
            case "OP 18: Visualizzare il numero di stelle (media) di un Food Truck":
                query = """
            SELECT Nome, MediaRecensioni
            FROM FoodTruck
            WHERE Username = 'pizzalover'
            """;
                break;
            case "OP 19: Visualizzare il numero di partecipanti che partecipano ai Corsi":
                query = """
            SELECT ID_Corso, COUNT(*) AS NumeroPartecipanti
            FROM Partecipante_Segue_Corso
            GROUP BY ID_Corso
            """;
                break;
            case "OP 20: Modificare i dati di un account":
                query = """
            UPDATE Account
            SET Email = 'nuovo.mario.rossi@example.com', Password = 'nuovapassword'
            WHERE Username = 'mrossi'
            """;
                break;
            case "OP 21: Modificare la quantità di un prodotto in un ordine":
                query = """
            UPDATE Riga_Ordine
            SET Quantita = 3
            WHERE ID_Ordine = 1
              AND ID_Prodotto = 'P001'
            """;
                break;
            case "OP 22: Modificare un prodotto nel menu":
                query = """
            UPDATE Prodotto
            SET Prezzo = 9.00, Disponibilità = TRUE
            WHERE ID_Prodotto = 'P001'
            """;
                break;
            case "OP 23: Eliminare una riga ordine":
                query = """
            DELETE FROM Riga_Ordine
            WHERE ID_Ordine = 1
              AND ID_Prodotto = 'P002'
            """;
                break;
            case "OP 24: Cancellare un ordine e i relativi dettagli":
                query = """
            DELETE FROM Ordine
            WHERE ID_Ordine = 2
            """;
                break;
            case "OP 25: Selezionare gli insegnanti che hanno tenuto corsi di cucina di un determinato tipo a cui ha partecipato uno specifico Partecipante":
                query = """
            SELECT Nome, Cognome
            FROM Insegnante
            WHERE Username IN (
                SELECT ITC.Username
                FROM Insegnante_Tiene_Corso ITC
                WHERE ITC.ID_Corso IN (
                    SELECT PSC.ID_Corso
                    FROM Partecipante_Segue_Corso PSC
                    WHERE PSC.Username = 'mrossi'
                      AND PSC.ID_Corso IN (
                          SELECT C.ID_Corso
                          FROM Corso C
                          WHERE C.TipoDiCucina = 'Cucina Italiana'
                      )
                )
            )
            """;
                break;
            case "OP 26: Selezionare tutte le recensioni che hanno un particolare numero di stelle per una categoria effettuate da uno specifico Partecipante":
                query = """
            SELECT *
            FROM Recensione
            WHERE ID_Ordine IN (
                SELECT O.ID_Ordine
                FROM Ordine O
                WHERE O.ID_Ordine IN (
                    SELECT O2.ID_Ordine
                    FROM Ordine O2
                    WHERE O2.Username_Partecipante = 'mrossi'
                )
                AND O.Stato = 'Ritirato'
                AND O.ID_Ordine IN (
                    SELECT R.ID_Ordine
                    FROM Recensione R
                    WHERE R.Categoria = 'Urbana'
                      AND R.NumeroStelleServizio = 5
                )
            )
            """;
                break;
            case "OP 27: Stampare l'elenco dei prodotti ordinati in una specifica data da uno specifico Partecipante":
                query = """
                SELECT T.ID_Ordine, T.ID_Prodotto, T.Titolo, T.Quantita, T.Prezzo, (T.Prezzo * T.Quantita) AS Totale
                FROM (
                    SELECT R.ID_Ordine, R.ID_Prodotto, R.Quantita,
                        (SELECT P.Titolo FROM Prodotto P WHERE P.ID_Prodotto = R.ID_Prodotto) AS Titolo,
                        (SELECT P.Prezzo FROM Prodotto P WHERE P.ID_Prodotto = R.ID_Prodotto) AS Prezzo
                    FROM Riga_Ordine R
                    WHERE R.ID_Ordine IN (
                        SELECT O.ID_Ordine
                        FROM Ordine O
                        WHERE O.Username_Partecipante = 'mrossi' AND DATE(O.DataOrdine) = '2024-06-15'
                    )
                ) AS T
            """;
                break;
            case "OP 28: Stampare l'elenco dei prodotti a cui un partecipante non è allergico":
                query = """
                SELECT P.ID_Prodotto, P.Titolo, P.Prezzo, P.Descrizione, P.Disponibilità, P.Username_FoodTruck
                FROM Prodotto P
                WHERE P.ID_Prodotto NOT IN (
                    SELECT PA.ID_Prodotto
                    FROM Prodotto_Contiene_Allergeni PA
                    JOIN Partecipante_EAllergico_Allergeni A ON PA.ID_Allergene = A.ID_Allergene
                    WHERE A.Username = 'mrossi'
                )
                """;
                break;

            default:
                query = "";
        }

        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleziona un'opzione valida!", "Errore", JOptionPane.ERROR_MESSAGE);
            return;
        }

        isSelect = query.trim().toUpperCase().startsWith("SELECT");

        try (Connection conn = DBConnection.getConnection()) {
            if (isSelect) {
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(query)) {
                    resultTextArea.setText("");
                    ResultSetMetaData meta = rs.getMetaData();
                    int colCount = meta.getColumnCount();

                    // Stampa intestazione colonne
                    for (int i = 1; i <= colCount; i++) {
                        resultTextArea.append(meta.getColumnLabel(i) + "\t");
                    }
                    resultTextArea.append("\n");

                    // Stampa righe risultato
                    while (rs.next()) {
                        for (int i = 1; i <= colCount; i++) {
                            resultTextArea.append(rs.getString(i) + "\t");
                        }
                        resultTextArea.append("\n");
                    }
                }
            } else {
                // Operazioni DML
                try (Statement stmt = conn.createStatement()) {
                    int rowsAffected = stmt.executeUpdate(query);
                    resultTextArea.setText("Operazione eseguita. Righe interessate: " + rowsAffected);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Errore nell'esecuzione della query: " + ex.getMessage(), "Errore", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new QueryExecutorGUI().setVisible(true));
    }
}