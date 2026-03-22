DELIMITER //
CREATE TRIGGER Check_FoodTruck_Consistency
BEFORE INSERT ON Riga_Ordine
FOR EACH ROW
BEGIN
    DECLARE FoodTruck_Username VARCHAR(20);
    
    -- Ottieni il food truck associato all'ordine (basato solo su Username)
    SELECT Username_FoodTruck 
      INTO FoodTruck_Username
      FROM Ordine 
      WHERE ID_Ordine = NEW.ID_Ordine;
      
    -- Verifica che il prodotto appartenga allo stesso FoodTruck
    IF (SELECT Username_FoodTruck FROM Prodotto WHERE ID_Prodotto = NEW.ID_Prodotto) <> FoodTruck_Username THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Errore: Non puoi aggiungere prodotti di food truck diversi nello stesso ordine!';
    END IF;
END;
// DELIMITER ;

DELIMITER //
CREATE TRIGGER Check_MaxPartecipanti
BEFORE INSERT ON Partecipante_Segue_Corso
FOR EACH ROW
BEGIN
    DECLARE NumIscritti INT;
    DECLARE MaxIscritti INT;

    -- Conta quanti partecipanti sono già iscritti al corso
    SELECT COUNT(*) INTO NumIscritti FROM Partecipante_Segue_Corso WHERE ID_Corso = NEW.ID_Corso;

    -- Prendi il numero massimo di partecipanti consentiti
    SELECT NumeroMassimoPartecipanti INTO MaxIscritti FROM Corso WHERE ID_Corso = NEW.ID_Corso;

    -- Se il corso è pieno, blocca l’inserimento
    IF NumIscritti >= MaxIscritti THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Errore: Il corso ha già raggiunto il numero massimo di partecipanti.';
    END IF;
END;
// DELIMITER ;

DELIMITER //
CREATE TRIGGER Check_Allergie
BEFORE INSERT ON Riga_Ordine
FOR EACH ROW
BEGIN
    DECLARE Allergene_Rilevato VARCHAR(50);

    -- Verifica se il partecipante (preso dall'ordine) è allergico a un ingrediente del prodotto ordinato
    SELECT A.ID_Allergene INTO Allergene_Rilevato
		FROM Partecipante_EAllergico_Allergeni A
		JOIN Prodotto_Contiene_Allergeni PA ON PA.ID_Allergene = A.ID_Allergene
		WHERE A.Username = (SELECT Username_Partecipante FROM Ordine WHERE ID_Ordine = NEW.ID_Ordine)
		AND PA.ID_Prodotto = NEW.ID_Prodotto
		LIMIT 1;

    IF Allergene_Rilevato IS NOT NULL THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Errore: Stai cercando di ordinare un prodotto a cui sei allergico!';
    END IF;
END;
// DELIMITER ;

DELIMITER //
CREATE TRIGGER Check_Recensione_Unica
BEFORE INSERT ON Recensione
FOR EACH ROW
BEGIN
    DECLARE cnt INT;

    SELECT COUNT(*) INTO cnt 
    FROM Recensione 
    WHERE Username_FoodTruck = NEW.Username_FoodTruck 
      AND Username_Partecipante = NEW.Username_Partecipante;
      
    IF cnt > 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Errore: Puoi recensire un food truck solo una volta.';
    END IF;
END;
// DELIMITER ;

DELIMITER //
CREATE TRIGGER Check_Prodotto_Disponibile
BEFORE INSERT ON Riga_Ordine
FOR EACH ROW
BEGIN
    DECLARE Disponibile BOOLEAN;

    -- Controlla se il prodotto è disponibile
    SELECT Disponibilità INTO Disponibile 
    FROM Prodotto 
    WHERE ID_Prodotto = NEW.ID_Prodotto;

    -- Se il prodotto non è disponibile, blocca l'inserimento
    IF Disponibile = FALSE THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Errore: Questo prodotto non è attualmente disponibile.';
    END IF;
END;
// DELIMITER ;

DELIMITER //
CREATE TRIGGER Update_Media_Recensioni
AFTER INSERT ON Recensione
FOR EACH ROW
BEGIN
    UPDATE FoodTruck
    SET MediaRecensioni = (
        SELECT AVG((NumeroStelleServizio + NumeroStelleCibo + NumeroStelleVelocita) / 3.0)
        FROM Recensione
        WHERE Recensione.Username_FoodTruck = FoodTruck.Username
    )
    WHERE FoodTruck.Username = NEW.Username_FoodTruck;
END;
// DELIMITER ;

DELIMITER //
CREATE TRIGGER Update_Media_Recensioni_Delete
AFTER DELETE ON Recensione
FOR EACH ROW
BEGIN
    UPDATE FoodTruck
    SET MediaRecensioni = (
        SELECT IFNULL(AVG((NumeroStelleServizio + NumeroStelleCibo + NumeroStelleVelocita) / 3.0), 0)
        FROM Recensione
        WHERE Recensione.Username_FoodTruck = FoodTruck.Username
    )
    WHERE FoodTruck.Username = OLD.Username_FoodTruck;
END;
// DELIMITER ;

DELIMITER //
CREATE TRIGGER Update_Numero_Partecipanti_After_Insert
AFTER INSERT ON Partecipante_Segue_Corso
FOR EACH ROW
BEGIN
    -- Aggiorna il numero di partecipanti per il corso interessato
    UPDATE Corso
    SET NumeroPartecipanti = (
        SELECT COUNT(*) FROM Partecipante_Segue_Corso
        WHERE Partecipante_Segue_Corso.ID_Corso = NEW.ID_Corso
    )
    WHERE Corso.ID_Corso = NEW.ID_Corso;
END;
// DELIMITER ;

DELIMITER //
CREATE TRIGGER Update_Numero_Partecipanti_After_Delete
AFTER DELETE ON Partecipante_Segue_Corso
FOR EACH ROW
BEGIN
    -- Aggiorna il numero di partecipanti rimuovendo chi si è disiscritto
    UPDATE Corso
    SET NumeroPartecipanti = (
        SELECT COUNT(*) FROM Partecipante_Segue_Corso
        WHERE Partecipante_Segue_Corso.ID_Corso = OLD.ID_Corso
    )
    WHERE Corso.ID_Corso = OLD.ID_Corso;
END;
// DELIMITER ;

DELIMITER //
CREATE TRIGGER Check_Orario_FoodTruck
BEFORE INSERT ON Ordine
FOR EACH ROW
BEGIN
    DECLARE Apertura TIME;
    DECLARE Chiusura TIME;
    
    -- Estrai gli orari di apertura e chiusura
    SELECT SUBSTRING_INDEX(OrariEsercizio, ' - ', 1),
           SUBSTRING_INDEX(OrariEsercizio, ' - ', -1)
    INTO Apertura, Chiusura
    FROM FoodTruck
    WHERE Username = NEW.Username_FoodTruck;

    -- Controllo per orari normali e overnight
    IF (Apertura <= Chiusura AND TIME(NEW.DataRitiro) NOT BETWEEN Apertura AND Chiusura) OR
       (Apertura > Chiusura AND TIME(NEW.DataRitiro) NOT BETWEEN Apertura AND '23:59:59' 
                            AND TIME(NEW.DataRitiro) NOT BETWEEN '00:00:00' AND Chiusura) THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Errore: Orario di ritiro non valido per il FoodTruck.';
    END IF;
END;
// DELIMITER ;

DELIMITER //
CREATE TRIGGER Check_Recensione_Ordine_Ritirato
BEFORE INSERT ON Recensione
FOR EACH ROW
BEGIN
    DECLARE StatoOrdine ENUM('In Lavorazione', 'Completato', 'Ritirato', 'Annullato');

    -- Recupera lo stato dell'ordine
    SELECT Stato INTO StatoOrdine
    FROM Ordine
    WHERE ID_Ordine = NEW.ID_Ordine;

    -- Se l'ordine non è "Ritirato", blocca l'inserimento della recensione
    IF StatoOrdine <> 'Ritirato' THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Errore: Puoi recensire solo ordini con stato "Ritirato".';
    END IF;
END;
// DELIMITER ;

DELIMITER //
CREATE TRIGGER Check_Account_Tipo_Partecipante
BEFORE INSERT ON Partecipante
FOR EACH ROW
BEGIN
    DECLARE tipo_corrente ENUM('Partecipante', 'Foodtruck', 'Insegnante');

    -- Ottieni il tipo attuale dell'account
    SELECT Tipo INTO tipo_corrente FROM Account WHERE Username = NEW.Username;

    -- Se il tipo è NULL o 'Non Selezionato', aggiorna il tipo a 'Partecipante'
    IF tipo_corrente IS NULL THEN
        UPDATE Account SET Tipo = 'Partecipante' WHERE Username = NEW.Username;
    -- Se il tipo è diverso, blocca l'inserimento
    ELSEIF tipo_corrente <> 'Partecipante' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Errore: L''account non è di tipo Partecipante!';
    END IF;
END;
// DELIMITER ;

DELIMITER //
CREATE TRIGGER Check_Account_Tipo_FoodTruck
BEFORE INSERT ON FoodTruck
FOR EACH ROW
BEGIN
    DECLARE tipo_corrente ENUM('Partecipante', 'Foodtruck', 'Insegnante');

    SELECT Tipo INTO tipo_corrente FROM Account WHERE Username = NEW.Username;

    IF tipo_corrente IS NULL THEN
        UPDATE Account SET Tipo = 'Foodtruck' WHERE Username = NEW.Username;
    ELSEIF tipo_corrente <> 'Foodtruck' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Errore: L''account non è di tipo Foodtruck!';
    END IF;
END;
// DELIMITER ;

DELIMITER //
CREATE TRIGGER Check_Account_Tipo_Insegnante
BEFORE INSERT ON Insegnante
FOR EACH ROW
BEGIN
    DECLARE tipo_corrente ENUM('Partecipante', 'Foodtruck', 'Insegnante');

    SELECT Tipo INTO tipo_corrente FROM Account WHERE Username = NEW.Username;

    IF tipo_corrente IS NULL THEN
        UPDATE Account SET Tipo = 'Insegnante' WHERE Username = NEW.Username;
    ELSEIF tipo_corrente <> 'Insegnante' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Errore: L''account non è di tipo Insegnante!';
    END IF;
END;
// DELIMITER ;

DELIMITER //
CREATE TRIGGER Check_Stato_Ordine
BEFORE UPDATE ON Ordine
FOR EACH ROW
BEGIN
    DECLARE Riga_Ordine_Count INT;

    -- Conta il numero di righe ordine associate a questo ordine
    SELECT COUNT(*) INTO Riga_Ordine_Count
    FROM Riga_Ordine
    WHERE ID_Ordine = NEW.ID_Ordine;

    -- Se si tenta di impostare lo stato su "Completato" o "Ritirato" senza righe ordine, blocca l'operazione
    IF (NEW.Stato IN ('Completato', 'Ritirato') AND Riga_Ordine_Count = 0) THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Errore: Non puoi impostare lo stato su "Completato" o "Ritirato" senza righe ordine!';
    END IF;
END;
// DELIMITER ;