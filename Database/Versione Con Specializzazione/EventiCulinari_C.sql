CREATE DATABASE EventiCulinari;
USE EventiCulinari;

CREATE TABLE Account (
	Username VARCHAR(20) PRIMARY KEY,
    Password VARCHAR(20) NOT NULL,
    Email VARCHAR(50) UNIQUE NOT NULL,
    Tipo ENUM ('Partecipante', 'FoodTruck', 'Insegnante') DEFAULT NULL
);

CREATE TABLE Recapito (
    Username VARCHAR(20) PRIMARY KEY,
    NumeroTelefono VARCHAR(20) NOT NULL,
    FOREIGN KEY (Username) REFERENCES Account(Username) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE Partecipante (
    Username VARCHAR(20) PRIMARY KEY,
    CodiceFiscale CHAR(16) UNIQUE,
    Nome VARCHAR(20) NOT NULL,
    Cognome VARCHAR(20) NOT NULL,
    DataDiNascita DATE NOT NULL,
    FOREIGN KEY (Username) REFERENCES Account(Username) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE Corso (
	ID_Corso VARCHAR(20) PRIMARY KEY,
    TipoDiCucina VARCHAR(50) NOT NULL,
    OrariCorso DATETIME NOT NULL,
    NumeroPartecipanti INT DEFAULT 0 NOT NULL,
    NumeroMassimoPartecipanti INT NOT NULL
);

CREATE TABLE Partecipante_Segue_Corso (
    Username VARCHAR(20),
    ID_Corso VARCHAR(20),
    PRIMARY KEY (Username, ID_Corso),
    FOREIGN KEY (Username) REFERENCES Partecipante(Username) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (ID_Corso) REFERENCES Corso(ID_Corso) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE Insegnante (
	Username VARCHAR(20) PRIMARY KEY,
    CodiceFiscale CHAR(16) UNIQUE,
    Nome VARCHAR(20) NOT NULL,
    Cognome VARCHAR(20) NOT NULL,
    Specializzazione VARCHAR(20) NOT NULL,
    FOREIGN KEY (Username) REFERENCES Account(Username) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE Insegnante_Tiene_Corso (
    Username VARCHAR(20),
    ID_Corso VARCHAR(20),
    PRIMARY KEY (Username, ID_Corso),
    FOREIGN KEY (Username) REFERENCES Insegnante(Username) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (ID_Corso) REFERENCES Corso(ID_Corso) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE Giudice (
	Username VARCHAR(20) PRIMARY KEY,
    AnniDiEsperienza INT NOT NULL,
    FOREIGN KEY (Username) REFERENCES Insegnante(Username) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE FoodTruck (
    Username VARCHAR(20) PRIMARY KEY,
    Targa VARCHAR(10) UNIQUE,
    Nome VARCHAR(20) NOT NULL,
    OrariEsercizio VARCHAR(20) NOT NULL,
    MediaRecensioni DECIMAL(3 , 2 ) DEFAULT 0,
    CategoriaCulinaria VARCHAR(20) NOT NULL,
    NomeMenu VARCHAR(20) NOT NULL,
    FOREIGN KEY (Username) REFERENCES Account(Username) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE Valutazione (
	ID_Valutazione VARCHAR(20) PRIMARY KEY,
	Username_Giudice VARCHAR(20) NOT NULL,
    Username_FoodTruck VARCHAR(20) NOT NULL,
    Punteggio INT NOT NULL,
    Categoria VARCHAR(50) NOT NULL,
    FOREIGN KEY (Username_Giudice) REFERENCES Giudice(Username) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (Username_FoodTruck) REFERENCES FoodTruck(Username) ON DELETE CASCADE ON UPDATE CASCADE,
    CHECK (Punteggio BETWEEN 1 and 10)
);

CREATE TABLE Prodotto (
    ID_Prodotto VARCHAR(20) PRIMARY KEY,
    Titolo VARCHAR(20) NOT NULL,
    Prezzo FLOAT NOT NULL CHECK(Prezzo >= 0),
    Descrizione TEXT,
    Disponibilità BOOLEAN DEFAULT TRUE,
    Username_FoodTruck VARCHAR(20) NOT NULL,
    FOREIGN KEY (Username_FoodTruck) REFERENCES FoodTruck(Username) ON DELETE CASCADE ON UPDATE CASCADE,
    CHECK (Disponibilità = TRUE)
);

CREATE TABLE Allergeni (
    ID_Allergene VARCHAR(20) PRIMARY KEY,
    Allergene VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE Prodotto_Contiene_Allergeni(
	ID_Allergene VARCHAR(20),
    ID_Prodotto VARCHAR(20),
    PRIMARY KEY (ID_Allergene, ID_Prodotto),
    FOREIGN KEY (ID_Prodotto) REFERENCES Prodotto(ID_Prodotto) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (ID_Allergene) REFERENCES Allergeni(ID_Allergene) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE Partecipante_EAllergico_Allergeni(
    Username VARCHAR(20),
    ID_Allergene VARCHAR(20),
    PRIMARY KEY (Username, ID_Allergene),
    FOREIGN KEY (Username) REFERENCES Partecipante(Username) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (ID_Allergene) REFERENCES Allergeni(ID_Allergene) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE Ordine (
    ID_Ordine INT AUTO_INCREMENT PRIMARY KEY,
    DataOrdine DATETIME NOT NULL,
    DataRitiro DATETIME NOT NULL,
    Stato ENUM('In Lavorazione', 'Completato', 'Ritirato', 'Annullato') NOT NULL,
    Username_Partecipante VARCHAR(20) NOT NULL,
    Username_FoodTruck VARCHAR(20) NOT NULL,
    FOREIGN KEY (Username_Partecipante) REFERENCES Partecipante(Username) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (Username_FoodTruck) REFERENCES FoodTruck(Username) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE Riga_Ordine (
    ID_Ordine INT,
    ID_Prodotto VARCHAR(20),
    Quantita INT NOT NULL CHECK (Quantita > 0),
    PRIMARY KEY (ID_Ordine , ID_Prodotto),
    FOREIGN KEY (ID_Ordine) REFERENCES Ordine (ID_Ordine) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (ID_Prodotto) REFERENCES Prodotto (ID_Prodotto) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE Recensione (
	ID_Recensione VARCHAR(20) PRIMARY KEY,
    ID_Ordine INT UNIQUE NOT NULL,
    Username_Partecipante VARCHAR(20) NOT NULL,
    Username_FoodTruck VARCHAR(20) NOT NULL,
    Categoria VARCHAR(50) NOT NULL,
    Testo TEXT NOT NULL,
    NumeroStelleServizio INT NOT NULL CHECK(NumeroStelleServizio BETWEEN 1 AND 5),
    NumeroStelleCibo INT NOT NULL CHECK(NumeroStelleCibo BETWEEN 1 AND 5),
    NumeroStelleVelocita INT NOT NULL CHECK(NumeroStelleVelocita BETWEEN 1 AND 5),
    FOREIGN KEY (Username_Partecipante) REFERENCES Partecipante(Username) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (Username_FoodTruck) REFERENCES FoodTruck(Username) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (ID_Ordine) REFERENCES Ordine(ID_Ordine) ON DELETE CASCADE ON UPDATE CASCADE,
    UNIQUE (Username_Partecipante, Username_FoodTruck)
);

CREATE TABLE Pagamento_Online (
    ID_Ordine INT NOT NULL,
    ID_Pagamento VARCHAR(20) PRIMARY KEY,
    IVA FLOAT NOT NULL CHECK(IVA >= 0),
    dataPagamento DATETIME NOT NULL,
    ImportoNetto FLOAT NOT NULL CHECK(ImportoNetto >= 0),
    Imponibile FLOAT NOT NULL CHECK(Imponibile >= 0),
    FOREIGN KEY (ID_Ordine) REFERENCES Ordine(ID_Ordine) ON DELETE CASCADE ON UPDATE CASCADE
);