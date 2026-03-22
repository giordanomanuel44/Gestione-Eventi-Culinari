INSERT INTO Account(Username, Password, Email, Tipo) VALUES
('mrossi', 'rossi123', 'mario.rossi@example.com', 'Partecipante'), -- Inizio Account Partecipanti
('lbianchi', 'bianchi123', 'luca.bianchi@example.com', 'Partecipante'),
('gverdi', 'verdi123', 'giovanni.verdi@example.com', 'Partecipante'),
('sneri', 'neri123', 'sara.neri@example.com', 'Partecipante'),
('drossi', 'rossi456', 'davide.rossi@example.com', 'Partecipante'),
('aferrari', 'ferrari123', 'alessia.ferrari@example.com', 'Partecipante'),
('gromano', 'romano123', 'giulia.romano@example.com', 'Partecipante'),
('cmancini', 'mancini123', 'carlo.mancini@example.com', 'Partecipante'),
('lgiuliani', 'giuliani123', 'lorenzo.giuliani@example.com', 'Partecipante'),
('pconti', 'conti123', 'paolo.conti@example.com', 'Partecipante'), -- Fine Account Partecipanti
('mconti', 'conti456', 'marco.conti@example.com', 'Insegnante'), -- Inizio Account Insegnanti
('asanna', 'sanna456', 'anna.sanna@example.com', 'Insegnante'),
('ggreco', 'greco456', 'giorgio.greco@example.com', 'Insegnante'),
('fbianchi', 'bianchi456', 'francesca.bianchi@example.com', 'Insegnante'),
('psimoni', 'simoni456', 'paolo.simoni@example.com', 'Insegnante'), -- Fine Account Insegnanti
('pizzalover', 'pizza123', 'contact@pizzalover.com', 'FoodTruck'), -- Inizio Account FoodTruck
('sushiking', 'sushi123', 'contact@sushiking.com', 'FoodTruck'),
('burgerking', 'burger123', 'contact@burgerking.com', 'FoodTruck'),
('tacotown', 'taco123', 'contact@tacotown.com', 'FoodTruck'),
('coffeeexpress', 'coffee123', 'contact@coffeeexpress.com', 'FoodTruck'); -- Fine Account FoodTruck


INSERT INTO Recapito (Username, NumeroTelefono) VALUES 
('mrossi', '0000000000'), -- Inizio Account Partecipanti
('lbianchi', '1111111111'),
('gverdi', '2222222222'),
('sneri', '3333333333'),
('drossi', '4444444444'),
('aferrari', '5555555555'),
('gromano', '6666666666'),
('cmancini', '7777777777'),
('lgiuliani', '8888888888'),
('pconti', '9999999999'), -- Fine Account Partecipanti
('mconti', '1234567890'), -- Inizio Account Insegnanti
('asanna', '9876543210'),
('ggreco', '7410852963'),
('fbianchi', '0147258369'),
('psimoni', '9638527410'), -- Fine Account Insegnanti
('pizzalover', '7894561230'), -- Inizio Account FoodTruck
('sushiking', '7896541230'),
('burgerking', '7496851230'),
('tacotown', '1425367890'),
('coffeeexpress', '7539864120'); -- Fine Account FoodTruck

INSERT INTO Partecipante (Username, CodiceFiscale, Nome, Cognome, DataDiNascita) VALUES 
('mrossi', 'RSSMRA80A01H501Z', 'Mario', 'Rossi', '1980-01-01'),
('lbianchi', 'BNCLCU85B02F205Y', 'Luca', 'Bianchi', '1985-02-15'),
('gverdi', 'VRDGIO90A01H501X', 'Giovanni', 'Verdi', '1990-03-20'),
('sneri', 'SNERSA85B01F205Z', 'Sara', 'Neri', '1985-07-10'),
('drossi', 'DROSSD80C02H205Y', 'Davide', 'Rossi', '1980-03-05'),
('aferrari', 'AFERRA90D03M205W', 'Alessia', 'Ferrari', '1990-04-12'),
('gromano', 'GROMOA80E04H205V', 'Giulia', 'Romano', '1980-05-08'),
('cmancini', 'CMANCI80F05H205U', 'Carlo', 'Mancini', '1980-06-15'),
('lgiuliani', 'LGIULA85G06H205T', 'Lorenzo', 'Giuliani', '1985-07-20'),
('pconti', 'PCONTI80H07H205S', 'Paolo', 'Conti', '1980-08-30');

INSERT INTO Corso (ID_Corso, TipoDiCucina, OrariCorso, NumeroPartecipanti, NumeroMassimoPartecipanti) VALUES 
('CORSO1', 'Cucina Italiana', '2024-06-10 18:00:00', 0, 10),
('CORSO2', 'Pasticceria', '2024-06-12 15:00:00', 0, 8),
('CORSO3', 'Cucina Vegetariana', '2024-06-15 10:00:00', 0, 6),
('CORSO4', 'Cucina Francese', '2024-06-20 14:00:00', 0, 3);

INSERT INTO Partecipante_Segue_Corso (Username, ID_Corso) VALUES 
('mrossi', 'CORSO1'),
('lbianchi', 'CORSO2'),
('gverdi', 'CORSO3'),
('sneri', 'CORSO1'),
('drossi', 'CORSO4'),
('aferrari', 'CORSO4'),
('gromano', 'CORSO4');

INSERT INTO Insegnante (Username, CodiceFiscale, Nome, Cognome, Specializzazione) VALUES
('mconti', 'CNTMAR85M01F205X', 'Marco', 'Conti', 'Cucina Italiana'),
('asanna', 'SNNALC88D04M220X', 'Anna', 'Sanna', 'Pasticceria'),
('ggreco', 'GRECGI80A02H205Z', 'Giorgio', 'Greco', 'Cucina Mediterranea'),
('fbianchi', 'BNCCLA82B05F345Z', 'Francesca', 'Bianchi', 'Cucina Tradizionale'),
('psimoni', 'SIMOPL80B07M205Y', 'Paolo', 'Simoni', 'Cucina Moderna');

INSERT INTO Insegnante_Tiene_Corso (Username, ID_Corso) VALUES
('mconti', 'CORSO1'),
('mconti', 'CORSO2'),
('asanna', 'CORSO3'),
('ggreco', 'CORSO4'),
('ggreco', 'CORSO1');

INSERT INTO Giudice (Username, AnniDiEsperienza) VALUES
('mconti', 10),
('asanna', 8);

INSERT INTO FoodTruck (Username, Targa, Nome, OrariEsercizio, MediaRecensioni, CategoriaCulinaria, NomeMenu) VALUES
('pizzalover', 'AB123CD', 'Pizza Lover', '10:00 - 22:00', 0.0, 'Pizza', 'Menu Pizza'),
('sushiking', 'EF456GH', 'Sushi King', '11:30 - 23:00', 0.0, 'Sushi', 'Menu Sushi'),
('burgerking', 'ZZ123YY', 'Burger King', '09:00 - 21:30', 0.0, 'Fast Food', 'Menu Burger'),
('tacotown', 'VH987ZY', 'Taco Town', '12:00 - 00:00', 0.0, 'Messicano', 'Menu Tacos'),
('coffeeexpress', 'BBQ789TR', 'Coffee Express', '07:00 - 18:00', 0.0, 'Caffetteria', 'Menu Caffè');

INSERT INTO Valutazione (ID_Valutazione, Username_Giudice, Username_FoodTruck, Punteggio, Categoria) VALUES
('VAL001', 'mconti', 'pizzalover', 10, 'Gara Pizza'), -- Gara Pizza
('VAL002', 'mconti', 'sushiking', 8, 'Gara Pizza'),
('VAL003', 'mconti', 'burgerking', 7, 'Gara Pizza'),
('VAL004', 'mconti', 'tacotown', 5, 'Gara Pizza'),
('VAL005', 'mconti', 'coffeeexpress', 6, 'Gara Pizza'),
('VAL006', 'asanna', 'pizzalover', 9, 'Gara Pizza'),
('VAL007', 'asanna', 'sushiking', 7, 'Gara Pizza'),
('VAL008', 'asanna', 'burgerking', 8, 'Gara Pizza'),
('VAL009', 'asanna', 'tacotown', 6, 'Gara Pizza'),
('VAL010', 'asanna', 'coffeeexpress', 5, 'Gara Pizza'),
('VAL011', 'mconti', 'pizzalover', 6, 'Gara BBQ'), -- Gara BBQ
('VAL012', 'mconti', 'sushiking', 8, 'Gara BBQ'),
('VAL013', 'mconti', 'burgerking', 10, 'Gara BBQ'),
('VAL014', 'mconti', 'tacotown', 8, 'Gara BBQ'),
('VAL015', 'mconti', 'coffeeexpress', 7, 'Gara BBQ'),
('VAL016', 'asanna', 'pizzalover', 7, 'Gara BBQ'),
('VAL017', 'asanna', 'sushiking', 9, 'Gara BBQ'),
('VAL018', 'asanna', 'burgerking', 9, 'Gara BBQ'),
('VAL019', 'asanna', 'tacotown', 8, 'Gara BBQ'),
('VAL020', 'asanna', 'coffeeexpress', 6, 'Gara BBQ');

INSERT INTO Prodotto (ID_Prodotto, Titolo, Prezzo, Descrizione, Disponibilità, Username_FoodTruck) VALUES
('P001', 'Margherita', 7.50, 'Pizza con pomodoro e mozzarella', TRUE, 'pizzalover'), -- Prodotti per Pizza Lover
('P002', 'Diavola', 8.50, 'Pizza con salame piccante e mozzarella', TRUE, 'pizzalover'),
('P003', 'Sushi Misto', 14.00, 'Selezione di sushi misto', TRUE, 'sushiking'), -- Prodotti per Sushi King
('P004', 'Sashimi di Salmone', 12.00, 'Fette di salmone fresco', TRUE, 'sushiking'),
('P005', 'Cheeseburger', 6.00, 'Hamburger con formaggio fuso', TRUE, 'burgerking'), -- Prodotti per Burger King
('P006', 'Chicken Nuggets', 5.50, 'Bocconcini di pollo croccanti', TRUE, 'burgerking'),
('P007', 'Taco di Carne', 9.00, 'Taco con carne di manzo e salsa piccante', TRUE, 'tacotown'), -- Prodotti per Taco Town
('P008', 'Nachos con Formaggio', 7.50, 'Nachos croccanti con salsa di formaggio', TRUE, 'tacotown'),
('P009', 'Cappuccino', 2.50, 'Caffè espresso con schiuma di latte', TRUE, 'coffeeexpress'), -- Prodotti per Coffee Express
('P010', 'Cornetto alla Crema', 1.80, 'Cornetto ripieno di crema pasticcera', TRUE, 'coffeeexpress');

INSERT INTO Allergeni(ID_Allergene, Allergene) VALUES
('A001', 'Frutta secca'),
('A002', 'Glutine'),
('A003', 'Latte');

INSERT INTO Prodotto_Contiene_Allergeni (ID_Allergene, ID_Prodotto) VALUES
('A001', 'P004'),
('A002', 'P005');

INSERT INTO Partecipante_EAllergico_Allergeni (Username, ID_Allergene) VALUES 
('mrossi', 'A002'),
('lbianchi', 'A001'),
('gverdi', 'A003');

INSERT INTO Ordine (DataOrdine, DataRitiro, Stato, Username_Partecipante, Username_FoodTruck) VALUES
('2024-06-15 12:30:00', '2024-06-15 12:50:00', 'Ritirato', 'mrossi', 'pizzalover'), -- Ordini per Pizza Lover
('2024-06-16 19:00:00', '2024-06-16 19:20:00', 'Ritirato', 'lbianchi', 'pizzalover'),
('2024-06-15 13:00:00', '2024-06-15 13:30:00', 'Ritirato', 'gverdi', 'sushiking'), -- Ordini per Sushi King
('2024-06-17 21:00:00', '2024-06-17 21:20:00', 'Completato', 'sneri', 'sushiking'),
('2024-06-16 14:30:00', '2024-06-16 14:50:00', 'Annullato', 'drossi', 'burgerking'), -- Ordini per Burger King
('2024-06-18 12:00:00', '2024-06-18 12:30:00', 'Ritirato', 'gromano', 'burgerking'),
('2024-06-15 18:00:00', '2024-06-15 18:30:00', 'Ritirato', 'cmancini', 'tacotown'), -- Ordini per Taco Town
('2024-06-19 20:15:00', '2024-06-19 20:45:00', 'In Lavorazione', 'lgiuliani', 'tacotown'),
('2024-06-16 08:30:00', '2024-06-16 08:40:00', 'Ritirato', 'mrossi', 'coffeeexpress'), -- Ordini per Coffee Express
('2024-06-20 10:00:00', '2024-06-20 10:10:00', 'Ritirato', 'lbianchi', 'coffeeexpress');

INSERT INTO Riga_Ordine (ID_Ordine, ID_Prodotto, Quantita) VALUES
-- Ordini per Pizza Lover
(1, 'P001', 2),
(1, 'P002', 1),
(2, 'P002', 3),
-- Ordini per Sushi King
(3, 'P003', 1),
(3, 'P004', 2),
(4, 'P003', 2),
-- Ordini per Burger King
(5, 'P005', 1),
(6, 'P005', 2),
(6, 'P006', 1),
-- Ordini per Taco Town
(7, 'P007', 3),
(8, 'P008', 2),
-- Ordini per Coffee Express
(9, 'P009', 1),
(9, 'P010', 1),
(10, 'P010', 2);

INSERT INTO Recensione (ID_Recensione, ID_Ordine, Username_Partecipante, Username_FoodTruck, Categoria, Testo, NumeroStelleServizio, NumeroStelleCibo, NumeroStelleVelocita) VALUES
('REC001', 1, 'mrossi', 'pizzalover', 'Urbana', 'Pizza buonissima, impasto leggero e croccante.', 5, 5, 4),
('REC002', 2, 'lbianchi', 'pizzalover', 'Urbana', 'Ottima pizza, ma tempi di attesa un po\' lunghi.', 4, 5, 3),
('REC003', 3, 'gverdi', 'sushiking', 'Urbana', 'Pesce freschissimo, sapori autentici.', 5, 5, 5),
('REC004', 6, 'gromano', 'burgerking', 'Urbana', 'Burger succosi e ben farciti, patatine croccanti.', 4, 4, 5),
('REC005', 7, 'cmancini', 'tacotown', 'Dolciaria', 'Tacos molto saporiti, porzioni abbondanti.', 5, 4, 5),
('REC006', 9, 'mrossi', 'coffeeexpress', 'Dolciaria', 'Espresso perfetto, cappuccino cremoso.', 5, 5, 5),
('REC007', 10, 'lbianchi', 'coffeeexpress', 'Dolciaria', 'Ottimo caffè, servizio gentile e rapido.', 5, 5, 4);

INSERT INTO Pagamento_Online (ID_Ordine, ID_Pagamento, IVA, dataPagamento, ImportoNetto, Imponibile) VALUES 
(1, 'PAY001', 22.00, '2024-06-10 12:30:00', 23.50, 19.26),
(2, 'PAY002', 22.00, '2024-06-11 14:00:00', 25.50, 20.90);