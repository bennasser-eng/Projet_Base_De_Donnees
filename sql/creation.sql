-- ==========================================================
-- CRÉATION DES TABLES
-- ==========================================================

-- Table Producteur
CREATE TABLE Producteur (
    idProducteur INT PRIMARY KEY,
    nomProducteur VARCHAR(30),
    prenomProducteur VARCHAR(30),
    adresseProducteur VARCHAR(30),
    latitudeProducteur FLOAT CHECK (latitudeProducteur <= 90 AND latitudeProducteur >= -90),
    longitudeProducteur FLOAT CHECK (longitudeProducteur <= 180 AND longitudeProducteur >= -180),
    emailProducteur VARCHAR(50),
    telephoneProducteur VARCHAR(20)
);

-- Table ActiviteProducteur
CREATE TABLE ActiviteProducteur (
    activite VARCHAR(30) PRIMARY KEY
);

-- Table ProducteurActivite
CREATE TABLE ProducteurActivite (
    activite VARCHAR(30),
    idProducteur INT,
    PRIMARY KEY (activite, idProducteur),
    FOREIGN KEY (idProducteur) REFERENCES Producteur(idProducteur),
    FOREIGN KEY (activite) REFERENCES ActiviteProducteur(activite)
);

-- Table Marchandise
CREATE TABLE Marchandise (
    idMarchandise INT PRIMARY KEY
);

-- Table Produit
CREATE TABLE Produit (
    idProduit INT PRIMARY KEY,
    idMarchandise INT,
    idProducteur INT,
    nomProduit VARCHAR(30),
    categorieProduit VARCHAR(30),
    descriptionProduit VARCHAR(200),
    bio NUMBER(1),
    label VARCHAR(30),
    origineProduit VARCHAR(30),
    FOREIGN KEY (idMarchandise) REFERENCES Marchandise(idMarchandise),
    FOREIGN KEY (idProducteur) REFERENCES Producteur(idProducteur)
);

-- Table ProduitPrec
CREATE TABLE ProduitPrec (
    idProduit INT,
    FOREIGN KEY (idProduit) REFERENCES Produit(idProduit)
);

-- Table Preconditionnement
CREATE TABLE Preconditionnement (
    idProduit INT,
    PoidsFixe FLOAT CHECK (PoidsFixe >= 0),
    PrixAchat FLOAT CHECK (PrixAchat >= 0),
    PrixVente FLOAT CHECK (PrixVente >= 0),
    PRIMARY KEY (idProduit, PoidsFixe),
    FOREIGN KEY (idProduit) REFERENCES Produit(idProduit)
);

-- Table ProduitVrac
CREATE TABLE ProduitVrac (
    idProduit INT,
    PrixAchat FLOAT CHECK (PrixAchat >= 0),
    PrixVente FLOAT CHECK (PrixVente >= 0),
    PRIMARY KEY (idProduit),
    FOREIGN KEY (idProduit) REFERENCES Produit(idProduit)
);

-- Table Allergene
CREATE TABLE Allergene (
    nomAllergene VARCHAR(30) PRIMARY KEY
);

-- Table ProduitComporteAllergene
CREATE TABLE ProduitComporteAllergene (
    idProduit INT,
    nomAllergene VARCHAR(30),
    PRIMARY KEY (idProduit, nomAllergene),
    FOREIGN KEY (idProduit) REFERENCES Produit(idProduit),
    FOREIGN KEY (nomAllergene) REFERENCES Allergene(nomAllergene)
);

-- Table PeriodeDisponibilite
CREATE TABLE PeriodeDisponibilite (
    idDisponibilite INT PRIMARY KEY,
    debut DATE,
    fin DATE
);

-- Table PeriodeDispoParProduit
CREATE TABLE PeriodeDispoParProduit (
    idDisponibilite INT,
    idProduit INT,
    PRIMARY KEY (idDisponibilite, idProduit),
    FOREIGN KEY (idDisponibilite) REFERENCES PeriodeDisponibilite(idDisponibilite),
    FOREIGN KEY (idProduit) REFERENCES Produit(idProduit)
);

-- Table Lot
CREATE TABLE Lot (
    idLot INT,
    idMarchandise INT,
    typeConditionnement VARCHAR(30) CHECK (typeConditionnement IN ('Vrac', 'Pre-conditionne')),
    prixAchat FLOAT CHECK (prixAchat >= 0),
    prixVente FLOAT CHECK (prixVente >= 0),
    poidsFixe FLOAT CHECK (poidsFixe >= 0),
    dateReception DATE,
    dateLimite DATE,
    quantiteDisponible FLOAT CHECK (quantiteDisponible >= 0),
    typeDate VARCHAR(4) CHECK (typeDate IN ('DLC','DLUO')),
    PRIMARY KEY (idLot, idMarchandise),
    FOREIGN KEY (idMarchandise) REFERENCES Marchandise(idMarchandise)
);

-- Table Perte
CREATE TABLE Perte (
    idPerte INT,
    idLot INT,
    idMarchandise INT,
    quantitePerte FLOAT CHECK (quantitePerte >= 0),
    naturePerte VARCHAR(30),
    datePerte DATE,
    PRIMARY KEY (idLot, idPerte, idMarchandise),
    FOREIGN KEY (idLot, idMarchandise) REFERENCES Lot(idLot, idMarchandise)
);

-- Table ClientId
CREATE TABLE ClientId (
    idClient INT PRIMARY KEY
);

-- Table Client
CREATE TABLE Client (
    emailClient VARCHAR(100) PRIMARY KEY,
    idClient INT,
    nomClient VARCHAR(30),
    prenomClient VARCHAR(30),
    telephone VARCHAR(20),
    PermissionOublie NUMBER(1) DEFAULT 0,
    FOREIGN KEY (idClient) REFERENCES ClientId(idClient)
);

-- Table Commande
CREATE TABLE Commande (
    idCommande INT PRIMARY KEY,
    statut VARCHAR(30) CHECK (statut IN ('En creation','En préparation','Prete', 'En livraison', 'Recuperee', 'Livree', 'Annulee')),
    idClient INT,
    dateCommande DATE,
    heure INT CHECK (heure >= 0 AND heure <= 23),
    dateLivraison DATE,
    modePaiement VARCHAR(30) CHECK (modePaiement IN ('En ligne', 'En boutique')),
    modeRecuperation VARCHAR(30) CHECK (modeRecuperation IN ('En boutique', 'Livraison à domicile')),
    totalPrix FLOAT CHECK (totalPrix >= 0),
    FOREIGN KEY (idClient) REFERENCES ClientId(idClient)
);

-- Table LigneCommande
CREATE TABLE LigneCommande (
    numLigneCommande INT,
    idMarchandise INT,
    idCommande INT,
    quantite FLOAT CHECK (quantite >= 0),
    prixUnite FLOAT CHECK (prixUnite >= 0),
    PRIMARY KEY (numLigneCommande, idCommande),
    FOREIGN KEY (idMarchandise) REFERENCES Marchandise(idMarchandise),
    FOREIGN KEY (idCommande) REFERENCES Commande(idCommande)
);

-- Table Contenant
CREATE TABLE Contenant (
    idContenant INT PRIMARY KEY,
    idMarchandise INT,
    type VARCHAR(30),
    prixC FLOAT CHECK (prixC >= 0),
    capacite FLOAT CHECK (capacite >= 0),
    stock INT CHECK (stock >= 0),
    reutilisable NUMBER(1) DEFAULT 0,
    FOREIGN KEY (idMarchandise) REFERENCES Marchandise(idMarchandise)
);

-- Table ContenantAcheteAvecVrac
CREATE TABLE ContenantAcheteAvecVrac (
    idContenant INT,
    idProduit INT,
    PRIMARY KEY (idProduit, idContenant),
    FOREIGN KEY (idProduit) REFERENCES Produit(idProduit),
    FOREIGN KEY (idContenant) REFERENCES Contenant(idContenant)
);

-- Table Adresse
CREATE TABLE Adresse (
    idAdresse INT PRIMARY KEY,
    pays VARCHAR(30),
    ville VARCHAR(30),
    rue VARCHAR(30),
    codePostale INT CHECK (codePostale >= 0),
    distanceBoutique FLOAT CHECK (distanceBoutique >= 0)
);

-- Table AdresseClient
CREATE TABLE AdresseClient (
    idAdresse INT,
    emailClient VARCHAR(50),
    PRIMARY KEY (idAdresse, emailClient),
    FOREIGN KEY (emailClient) REFERENCES Client(emailClient),
    FOREIGN KEY (idAdresse) REFERENCES Adresse(idAdresse)
);



