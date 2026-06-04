DROP TABLE IF EXISTS item_comanda;
DROP TABLE IF EXISTS comanda;
DROP TABLE IF EXISTS produs;
DROP TABLE IF EXISTS furnizor;
DROP TABLE IF EXISTS categorie;

CREATE TABLE categorie (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nume VARCHAR(100) NOT NULL,
    descriere VARCHAR(255)
);

CREATE TABLE furnizor (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nume VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    telefon VARCHAR(20)
);

CREATE TABLE produs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    cod_prefix VARCHAR(10) NOT NULL,
    cod_numar INTEGER NOT NULL,
    nume VARCHAR(100) NOT NULL,
    pret DOUBLE NOT NULL,
    stoc INTEGER NOT NULL DEFAULT 0,
    categorie_id INTEGER NOT NULL,
    tip VARCHAR(20) NOT NULL,
    data_expirare DATE,
    material VARCHAR(50),
    FOREIGN KEY (categorie_id) REFERENCES categorie(id)
);

CREATE TABLE comanda (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    furnizor_id INTEGER NOT NULL,
    data_comanda DATE NOT NULL,
    receptionata INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (furnizor_id) REFERENCES furnizor(id)
);

CREATE TABLE item_comanda (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    comanda_id INTEGER NOT NULL,
    produs_id INTEGER NOT NULL,
    cantitate INTEGER NOT NULL,
    FOREIGN KEY (comanda_id) REFERENCES comanda(id),
    FOREIGN KEY (produs_id) REFERENCES produs(id)
);
