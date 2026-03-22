/*OP 1 Registrare un nuovo Partecipante*/
INSERT INTO Account(Username, Password, Email, Tipo)
VALUES ('gfranchi', 'password123', 'giovanni.franchi@example.com', NULL);
INSERT INTO Partecipante (Username, CodiceFiscale, Nome, Cognome, DataDiNascita) 
VALUES ('gfranchi', 'FRNGIO90C12H501Y', 'Giovanni', 'Franchi', '1990-03-12');

/*OP 2 Registrare un nuovo Food Truck*/
INSERT INTO Account(Username, Password, Email, Tipo)
VALUES ('gourmet1', 'passfd4', 'contact@gourmetexpress.com', NULL);
INSERT INTO FoodTruck (Username, Targa, Nome, OrariEsercizio, MediaRecensioni, CategoriaCulinaria, NomeMenu) 
VALUES ('gourmet1', 'PL456GH', 'Gourmet Express', '10:00 - 23:00', 0.0, 'Cucina Gourmet', 'Menu Degustazione');

/*OP 3 Registrare un nuovo Insegnante*/
INSERT INTO Account (Username, Password, Email, Tipo)
VALUES ('lmarini', 'passluca', 'luca.marini@example.com', NULL);
INSERT INTO Insegnante (Username, CodiceFiscale, Nome, Cognome, Specializzazione) 
VALUES ('lmarini', 'MRNLUA85D09H205Z', 'Marco', 'Conti', 'Cucina Mediterranea');

/*OP 4 Inserire un nuovo prodotto nel menu di un food truck*/
INSERT INTO Prodotto (ID_Prodotto, Titolo, Prezzo, Descrizione, Disponibilità, Username_FoodTruck) 
VALUES ('P011', 'Margherita DOP', 22, 'Pizza Margherita DOP Carlo Cracco', TRUE, 'gourmet1');

/*OP 5 Creare un nuovo ordine*/
INSERT INTO Ordine (DataOrdine, DataRitiro, Stato, Username_Partecipante, Username_FoodTruck) 
VALUES ('2024-06-15 12:30:00', '2024-06-15 12:50:00', 'Ritirato', 'gfranchi', 'gourmet1');

/*OP 6 Inserire una nuova riga ordine*/
INSERT INTO Riga_Ordine (ID_Ordine, ID_Prodotto, Quantita) 
VALUES (11, 'P011', 1);

/*OP 7 Registrare una recensione da un partecipante*/
INSERT INTO Recensione (ID_Recensione, ID_Ordine, Username_Partecipante, Username_FoodTruck, Categoria, Testo, NumeroStelleServizio, NumeroStelleCibo, NumeroStelleVelocita) 
VALUES ('REC008', 11, 'gfranchi', 'gourmet1', 'Urbana', 'Servizio basico, prodotti buoni e velocità spaziale!', 3, 4, 5);

/*OP 8 Inserire una valutazione da un giudice*/
INSERT INTO Valutazione (ID_Valutazione, Username_Giudice, Username_FoodTruck, Punteggio, Categoria) 
VALUES ('VAL021', 'mconti', 'gourmet1', 6, 'Gara Pizza');

/*OP 9 Creare un nuovo corso di cucina*/
INSERT INTO Corso (ID_Corso, TipoDiCucina, OrariCorso, NumeroPartecipanti, NumeroMassimoPartecipanti) 
VALUES ('CORSO5', 'Cucina Giapponese', '2024-06-20 18:00:00', 0, 12);

/*OP 10 Iscrivere un partecipante al corso*/
INSERT INTO Partecipante_Segue_Corso (Username, ID_Corso) 
VALUES ('gfranchi', 'CORSO5');

/*OP 11 Visualizzare i prodotti disponibili nel menu di un Food Truck*/
SELECT ID_Prodotto, Titolo, Prezzo, Descrizione, Disponibilità
FROM Prodotto
WHERE Username_FoodTruck = 'pizzalover';

/*OP 12 Selezionare tutti gli ordini effettuati da un Partecipante*/
SELECT *
FROM Ordine
WHERE Username_Partecipante = 'mrossi';

/*OP 13 Selezionare tutte le righe ordine associate a un ordine specifico*/
SELECT *
FROM Riga_Ordine
WHERE ID_Ordine = 1;

/*OP 14 Calcolare il totale di un ordine*/
SELECT O.ID_Ordine, SUM(P.Prezzo * R.Quantita) AS TotaleOrdine
FROM Ordine O
JOIN Riga_Ordine R ON O.ID_Ordine = R.ID_Ordine
JOIN Prodotto P ON R.ID_Prodotto = P.ID_Prodotto
WHERE O.ID_Ordine = 1
GROUP BY O.ID_Ordine;

/*OP 15 Selezionare il totale delle recensioni per un Food Truck*/
SELECT Username_FoodTruck, COUNT(*) AS TotaleRecensioni
FROM Recensione
WHERE Username_FoodTruck = 'pizzalover'
GROUP BY Username_FoodTruck;

/*OP 16 Selezionare il punteggio medio dei Food Truck per una categoria culinaria specifica*/
SELECT F.Username, AVG(V.Punteggio) AS PunteggioMedio
FROM Valutazione V
JOIN FoodTruck F ON V.Username_FoodTruck = F.Username
WHERE V.Categoria = 'Gara Pizza'
GROUP BY F.Username;

/*OP 17 Visualizzare il totale delle vendite effettuate da un Food Truck*/
SELECT O.Username_FoodTruck, SUM(P.ImportoNetto) AS TotaleVendite
FROM Ordine O
JOIN Pagamento_Online P ON O.ID_Ordine = P.ID_Ordine
WHERE O.Username_FoodTruck = 'pizzalover'
GROUP BY O.Username_FoodTruck;

/*OP 18 Visualizzare il numero di stelle (media) di un Food Truck*/
SELECT Nome, MediaRecensioni
FROM FoodTruck
WHERE Username = 'pizzalover';

/*OP 19 Visualizzare il numero di partecipanti che partecipano ai Corsi*/
SELECT ID_Corso, COUNT(*) AS NumeroPartecipanti
FROM Partecipante_Segue_Corso
GROUP BY ID_Corso;

/*OP 20 Modificare i dati di un account (es. aggiornare email e password di un Partecipante)*/
UPDATE Account
SET Email = 'nuovo.mario.rossi@example.com', Password = 'nuovapassword'
WHERE Username = 'mrossi';

/*OP 21 Modificare la quantità di un prodotto in un ordine*/
UPDATE Riga_Ordine 
SET Quantita = 3 
WHERE ID_Ordine = 1 
  AND ID_Prodotto = 'P001';

/*OP 22 Modificare un prodotto nel menu*/
UPDATE Prodotto 
SET Prezzo = 9.00, Disponibilità = TRUE 
WHERE ID_Prodotto = 'P001';

/*OP 23 Eliminare una riga ordine (ad esempio per rimuovere un prodotto)*/
DELETE FROM Riga_Ordine 
WHERE ID_Ordine = 1 
  AND ID_Prodotto = 'P002';

/*OP 24 Cancellare un ordine e i relativi dettagli*/
DELETE FROM Ordine 
WHERE ID_Ordine = 2;

/*OP 25 Selezionare gli Insegnanti che hanno tenuto Corsi di cucina di un determinato tipo a cui ha partecipato uno specifico Partecipante*/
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
);

/*OP 26 Selezionare tutte le recensioni che hanno un particolare numero di stelle per una categoria effettuate da uno specifico Partecipante*/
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
);

/*OP 27 Stampare l'elenco dei prodotti ordinati in una specifica data da uno specifico Partecipante*/
SELECT T.ID_Ordine, T.ID_Prodotto, T.Titolo, T.Quantita, T.Prezzo, (T.Prezzo * T.Quantita) AS Totale
FROM (
    SELECT R.ID_Ordine, R.ID_Prodotto, R.Quantita,
           (SELECT P.Titolo FROM Prodotto P WHERE P.ID_Prodotto = R.ID_Prodotto) AS Titolo,
           (SELECT P.Prezzo FROM Prodotto P WHERE P.ID_Prodotto = R.ID_Prodotto) AS Prezzo
    FROM Riga_Ordine R
    WHERE R.ID_Ordine IN (
        SELECT O.ID_Ordine
        FROM Ordine O
        WHERE O.Username_Partecipante = 'mrossi'
          AND DATE(O.DataOrdine) = '2024-06-15'
    )
) AS T;

/*OP 28 Stampare l'elenco dei prodotti a cui un partecipante non è allergico*/
SELECT P.ID_Prodotto, P.Titolo, P.Prezzo, P.Descrizione, P.Disponibilità, P.Username_FoodTruck
FROM Prodotto P
WHERE P.ID_Prodotto NOT IN (
    SELECT PA.ID_Prodotto
    FROM Prodotto_Contiene_Allergeni PA
    JOIN Partecipante_EAllergico_Allergeni A ON PA.ID_Allergene = A.ID_Allergene
    WHERE A.Username = 'mrossi'
);