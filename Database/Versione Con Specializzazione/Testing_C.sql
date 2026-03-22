/*Testing del popolamento*/

SELECT * FROM Partecipante;
SELECT * FROM Corso;
SELECT * FROM FoodTruck;
SELECT * FROM Ordine;
SELECT * FROM Recensione;

/* TEST 1: Aggiunta di un prodotto di un altro food truck a un ordine */
-- Dovrebbe fallire perché il prodotto 'P003' (Sushi King) non appartiene a Pizza Lover
INSERT INTO Riga_Ordine (ID_Ordine, ID_Prodotto, Quantita) 
VALUES (1, 'P003', 2); -- ERRORE

/* TEST 2: Superamento del numero massimo di partecipanti a un corso */
-- Se CORSO1 ha già raggiunto il massimo, questo test dovrebbe fallire
INSERT INTO Partecipante_Segue_Corso (Username, ID_Corso)
VALUES ('cmancini', 'CORSO4'); -- ERRORE se il numero massimo è stato raggiunto

/* TEST 3: Partecipante prova a ordinare un prodotto a cui è allergico */
-- 'mrossi' è allergico al glutine e 'P005' contiene glutine, dovrebbe fallire
INSERT INTO Riga_Ordine (ID_Ordine, ID_Prodotto, Quantita) 
VALUES (1, 'P005', 1); -- ERRORE

/* TEST 4: Un partecipante prova a recensire un food truck due volte */
-- 'mrossi' ha già recensito 'pizzalover', questo dovrebbe fallire
INSERT INTO Recensione (ID_Recensione, ID_Ordine, Username_Partecipante, Username_FoodTruck, Categoria, Testo, NumeroStelleServizio, NumeroStelleCibo, NumeroStelleVelocita)
VALUES ('REC008', 1, 'mrossi', 'pizzalover', 'Urbana', 'Ripeto la recensione.', 3, 3, 3); -- ERRORE

/* TEST 5: Aggiunta di un prodotto non disponibile */
-- 'P005' è segnato come NON disponibile, l'inserimento dovrebbe fallire
UPDATE Prodotto SET Disponibilità = FALSE WHERE ID_Prodotto = 'P005';
INSERT INTO Riga_Ordine (ID_Ordine, ID_Prodotto, Quantita) 
VALUES (1, 'P005', 1); -- ERRORE

/* TEST 6: Inserimento di un ordine con orario non valido */
-- 'tacotown' ha orario 12:00 - 00:00, questo ordine dovrebbe fallire
INSERT INTO Ordine (DataOrdine, DataRitiro, Stato, Username_Partecipante, Username_FoodTruck) 
VALUES ('2024-06-15 06:00:00', '2024-06-15 06:30:00', 'In Lavorazione', 'mrossi', 'tacotown'); -- ERRORE

/* TEST 7: Tentativo di recensire un ordine non ritirato */
-- l'ordine 4 non è stato ritirato, questa recensione dovrebbe fallire
INSERT INTO Recensione (ID_Recensione, ID_Ordine, Username_Partecipante, Username_FoodTruck, Categoria, Testo, NumeroStelleServizio, NumeroStelleCibo, NumeroStelleVelocita)
VALUES ('REC009', 4, 'sneri', 'sushiking', 'Urbana', 'Non posso recensire un ordine non ritirato.', 5, 5, 5); -- ERRORE

/* TEST 8: Tentativo di registrare un partecipante con un account di tipo errato */
-- l'account 'pizzalover' è di tipo FoodTruck, l'inserimento dovrebbe fallire
INSERT INTO Partecipante (Username, CodiceFiscale, Nome, Cognome, DataDiNascita) 
VALUES ('pizzalover', 'PLV1234567890123', 'Fake', 'User', '2000-01-01'); -- ERRORE

/* TEST 9: Inserimento valido di un partecipante */
-- 'nnuovo' è un account con Tipo NULL, il trigger lo aggiornerà a 'Partecipante'
INSERT INTO Account (Username, Password, Email, Tipo) 
VALUES ('nnuovo', 'password123', 'nuovo.email@example.com', NULL);
INSERT INTO Partecipante (Username, CodiceFiscale, Nome, Cognome, DataDiNascita) 
VALUES ('nnuovo', 'NUV1234567890123', 'Nuovo', 'Utente', '1999-05-15'); -- OK

/* TEST 10: Inserimento valido di un ordine rispettando gli orari */
-- 'pizzalover' è aperto dalle 10:00 alle 22:00, questo ordine è valido
INSERT INTO Ordine (DataOrdine, DataRitiro, Stato, Username_Partecipante, Username_FoodTruck) 
VALUES ('2024-06-16 12:00:00', '2024-06-16 12:30:00', 'In Lavorazione', 'mrossi', 'pizzalover'); -- OK