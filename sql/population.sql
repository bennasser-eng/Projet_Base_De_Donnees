-- ============
-- POPULATION 
-- ===========

-- Table Producteur
INSERT INTO Producteur VALUES (1, 'Martin', 'Pierre', '12 Rue des Pommiers, Lyon', 45.75, 4.85, 'pierre.martin@email.com', '0601020304');
INSERT INTO Producteur VALUES (2, 'Dubois', 'Marie', '8 Avenue du Miel, Grenoble', 45.18, 5.72, 'marie.dubois@email.com', '0605060708');
INSERT INTO Producteur VALUES (3, 'Bernard', 'Luc', '45 Route des Fromages, Annecy', 45.90, 6.12, 'luc.bernard@email.com', '0708091011');

-- Table ActiviteProducteur
INSERT INTO ActiviteProducteur VALUES ('Maraichage');
INSERT INTO ActiviteProducteur VALUES ('Apiculture');
INSERT INTO ActiviteProducteur VALUES ('Fromagerie');

-- Table ProducteurActivite
INSERT INTO ProducteurActivite VALUES ('Maraichage', 1);
INSERT INTO ProducteurActivite VALUES ('Apiculture', 2);
INSERT INTO ProducteurActivite VALUES ('Fromagerie', 3);

-- Table Marchandise (10 produits + 3 contenants)
INSERT INTO Marchandise VALUES (1);
INSERT INTO Marchandise VALUES (2);
INSERT INTO Marchandise VALUES (3);
INSERT INTO Marchandise VALUES (4);
INSERT INTO Marchandise VALUES (5);
INSERT INTO Marchandise VALUES (6);
INSERT INTO Marchandise VALUES (7);
INSERT INTO Marchandise VALUES (8);
INSERT INTO Marchandise VALUES (9);
INSERT INTO Marchandise VALUES (10);
INSERT INTO Marchandise VALUES (11); -- Pour contenants
INSERT INTO Marchandise VALUES (12); -- Pour contenants  
INSERT INTO Marchandise VALUES (13); -- Pour contenants

-- Table Produit
INSERT INTO Produit VALUES (1, 1, 1, 'Pommes Golden', 'Fruits', 'Pommes golden bio', 1, 'AB', 'Lyon');
INSERT INTO Produit VALUES (2, 2, 2, 'Miel toutes fleurs', 'Miel', 'Miel artisanal', 1, NULL, 'Grenoble');
INSERT INTO Produit VALUES (3, 3, 3, 'Fromage de chevre', 'Fromage', 'Fromage de chevre fermier', 0, 'DELAI_3', 'Annecy');
INSERT INTO Produit VALUES (4, 4, 1, 'Carottes', 'Legumes', 'Carottes bio', 1, 'AB', 'Lyon');
INSERT INTO Produit VALUES (5, 5, 2, 'Confiture fraises', 'Confiture', 'Confiture maison', 1, 'DELAI_10', 'Grenoble');
INSERT INTO Produit VALUES (6, 6, 1, 'Lentilles vertes', 'Legumineuses', 'Lentilles du Puy', 1, 'AOP', 'Lyon');
INSERT INTO Produit VALUES (7, 7, 1, 'Riz basmati', 'Cereales', 'Riz basmati bio', 1, 'AB', 'Lyon');
INSERT INTO Produit VALUES (8, 8, 3, 'Yaourt nature', 'Laitage', 'Yaourt au lait entier', 1, NULL, 'Annecy');
INSERT INTO Produit VALUES (9, 9, 1, 'Amandes', 'Fruits secs', 'Amandes decortiquees', 1, NULL, 'Lyon');
INSERT INTO Produit VALUES (10, 10, 2, 'Pains d epices', 'Biscuits', 'Pains d epices au miel', 0, NULL, 'Grenoble');

-- Table ProduitPrec
INSERT INTO ProduitPrec VALUES (1);
INSERT INTO ProduitPrec VALUES (3);
INSERT INTO ProduitPrec VALUES (8);
INSERT INTO ProduitPrec VALUES (10);

-- Table Preconditionnement
INSERT INTO Preconditionnement VALUES (1, 1.0, 2.00, 3.50);
INSERT INTO Preconditionnement VALUES (1, 2.0, 3.50, 6.00);
INSERT INTO Preconditionnement VALUES (3, 0.2, 3.00, 5.00);
INSERT INTO Preconditionnement VALUES (8, 4.0, 3.00, 4.50);
INSERT INTO Preconditionnement VALUES (10, 0.3, 2.50, 4.00);

-- Table ProduitVrac
INSERT INTO ProduitVrac VALUES (2, 8.00, 12.00);
INSERT INTO ProduitVrac VALUES (4, 1.50, 2.80);
INSERT INTO ProduitVrac VALUES (5, 4.00, 6.50);
INSERT INTO ProduitVrac VALUES (6, 3.00, 4.80);
INSERT INTO ProduitVrac VALUES (7, 1.80, 3.00);
INSERT INTO ProduitVrac VALUES (9, 10.00, 15.00);

-- Table Allergene
INSERT INTO Allergene VALUES ('Lait');
INSERT INTO Allergene VALUES ('Fruits a coque');
INSERT INTO Allergene VALUES ('Gluten');

-- Table ProduitComporteAllergene
INSERT INTO ProduitComporteAllergene VALUES (3, 'Lait');
INSERT INTO ProduitComporteAllergene VALUES (8, 'Lait');
INSERT INTO ProduitComporteAllergene VALUES (9, 'Fruits a coque');
INSERT INTO ProduitComporteAllergene VALUES (10, 'Gluten');

-- Table PeriodeDisponibilite
INSERT INTO PeriodeDisponibilite VALUES (1, DATE '2025-09-01', DATE '2025-12-15');
INSERT INTO PeriodeDisponibilite VALUES (2, DATE '2025-06-01', DATE '2025-08-31');
INSERT INTO PeriodeDisponibilite VALUES (3, DATE '2025-01-01', DATE '2025-12-31');

-- Table PeriodeDispoParProduit
INSERT INTO PeriodeDispoParProduit VALUES (1, 1);
INSERT INTO PeriodeDispoParProduit VALUES (2, 5);
INSERT INTO PeriodeDispoParProduit VALUES (3, 2);

-- Table Lot (PRODUITS) - IDLOT unique pour chaque conditionnement
INSERT INTO Lot VALUES (1, 1, 'Pre-conditionne', 2.00, 3.50, 1.0, DATE '2025-11-20', DATE '2025-12-05', 50, 'DLC');  -- Pommes précond 1kg
INSERT INTO Lot VALUES (2, 1, 'Vrac', 1.80, 3.20, NULL, DATE '2025-11-22', DATE '2025-12-10', 25, 'DLC');           -- Pommes vrac
INSERT INTO Lot VALUES (3, 2, 'Vrac', 8.00, 12.00, NULL, DATE '2025-10-15', DATE '2026-10-15', 30, 'DLUO');        -- Miel vrac
INSERT INTO Lot VALUES (4, 3, 'Pre-conditionne', 3.00, 5.00, 0.2, DATE '2025-11-25', DATE '2025-12-10', 20, 'DLC'); -- Fromage précond 200g
INSERT INTO Lot VALUES (5, 4, 'Vrac', 1.50, 2.80, NULL, DATE '2025-11-28', DATE '2026-01-28', 100, 'DLC');         -- Carottes vrac
INSERT INTO Lot VALUES (6, 5, 'Vrac', 4.00, 6.50, NULL, DATE '2025-09-10', DATE '2026-09-10', 40, 'DLUO');         -- Confiture vrac
INSERT INTO Lot VALUES (7, 6, 'Vrac', 3.00, 4.80, NULL, DATE '2025-10-20', DATE '2026-10-20', 80, 'DLUO');         -- Lentilles vrac
INSERT INTO Lot VALUES (8, 7, 'Vrac', 1.80, 3.00, NULL, DATE '2025-11-10', DATE '2026-11-10', 60, 'DLUO');         -- Riz vrac
INSERT INTO Lot VALUES (9, 8, 'Pre-conditionne', 3.00, 4.50, 4.0, DATE '2025-11-29', DATE '2025-12-03', 25, 'DLC'); -- Yaourt précond 4kg
INSERT INTO Lot VALUES (10, 9, 'Vrac', 10.00, 15.00, NULL, DATE '2025-10-25', DATE '2026-04-25', 35, 'DLUO');      -- Amandes vrac
INSERT INTO Lot VALUES (11, 10, 'Pre-conditionne', 2.50, 4.00, 0.3, DATE '2025-11-15', DATE '2026-05-15', 45, 'DLUO'); -- Pains d'épices précond 300g

-- Table Lot (CONTENANTS) - TOUJOURS IDLOT = 0
INSERT INTO Lot VALUES (0, 11, 'Pre-conditionne', 0.80, 1.50, NULL, DATE '2025-11-01', NULL, 50, NULL);  -- Pot en verre
INSERT INTO Lot VALUES (0, 12, 'Pre-conditionne', 0.10, 0.20, NULL, DATE '2025-11-01', NULL, 100, NULL); -- Sac papier
INSERT INTO Lot VALUES (0, 13, 'Pre-conditionne', 0.08, 0.15, NULL, DATE '2025-11-01', NULL, 80, NULL);  -- Sachet kraft


-- Table ClientId
INSERT INTO ClientId VALUES (1);
INSERT INTO ClientId VALUES (2);
INSERT INTO ClientId VALUES (3);

-- Table Client
INSERT INTO Client VALUES ('jean.dupont@email.com', 1, 'Dupont', 'Jean', '0610203040', 0);
INSERT INTO Client VALUES ('marie.martin@email.com', 2, 'Martin', 'Marie', '0620304050', 1);
INSERT INTO Client VALUES ('pierre.durand@email.com', 3, 'Durand', 'Pierre', '0630405060', 0);

-- Table Adresse
INSERT INTO Adresse VALUES (1, 'France', 'Lyon', '15 Rue Centrale', 69001, 2.5);
INSERT INTO Adresse VALUES (2, 'France', 'Grenoble', '8 Avenue Jean Jaures', 38000, 1.2);
INSERT INTO Adresse VALUES (3, 'France', 'Chambery', '5 Place du Centre', 73000, 8.0);

-- Table AdresseClient
INSERT INTO AdresseClient VALUES (1, 'jean.dupont@email.com');
INSERT INTO AdresseClient VALUES (2, 'marie.martin@email.com');
INSERT INTO AdresseClient VALUES (3, 'pierre.durand@email.com');

-- Table Contenant
INSERT INTO Contenant VALUES (1, 11, 'Pot en verre', 1.50, 0.5, 50, 1);
INSERT INTO Contenant VALUES (2, 12, 'Sac papier', 0.20, 1.0, 100, 0);
INSERT INTO Contenant VALUES (3, 13, 'Sachet kraft', 0.15, 0.5, 80, 0);

-- Table ContenantAcheteAvecVrac
INSERT INTO ContenantAcheteAvecVrac VALUES (1, 2);
INSERT INTO ContenantAcheteAvecVrac VALUES (2, 4);
INSERT INTO ContenantAcheteAvecVrac VALUES (3, 6);

-- Table Commande
INSERT INTO Commande VALUES (1, 'Livree', 2, DATE '2014-01-01', 11, NULL, 'En ligne', 'Livraison à domicile', 22.2);
INSERT INTO Commande VALUES (2, 'Prete', 1, DATE '2025-12-01', 14, NULL, 'En ligne', 'En boutique', 13.10);
INSERT INTO Commande VALUES (3, 'En préparation', 2, DATE '2025-11-30', 16, NULL, 'En ligne', 'Livraison à domicile', 28.50);
INSERT INTO Commande VALUES (4, 'En creation', 3, DATE '2025-11-28', 10, NULL, 'En boutique', 'En boutique', 15.20);
INSERT INTO Commande VALUES (5, 'Livree', 1, DATE '2025-11-25', 11, DATE '2025-11-26', 'En ligne', 'Livraison à domicile', 42.00);
INSERT INTO Commande VALUES (6, 'Annulee', 2, DATE '2025-11-27', 9, NULL, 'En ligne', 'En boutique', 18.50);

-- Table LigneCommande
INSERT INTO LigneCommande VALUES (1, 1, 1, 2, 1.60);
INSERT INTO LigneCommande VALUES (2, 2, 1, 1, 9.00);
INSERT INTO LigneCommande VALUES (1, 4, 2, 3, 2.00);
INSERT INTO LigneCommande VALUES (2, 6, 2, 2, 4.20);
INSERT INTO LigneCommande VALUES (1, 3, 3, 1, 5.00);
INSERT INTO LigneCommande VALUES (2, 8, 3, 1, 4.00);
INSERT INTO LigneCommande VALUES (1, 1, 4, 5, 1.60);
INSERT INTO LigneCommande VALUES (2, 2, 4, 2, 9.00);
INSERT INTO LigneCommande VALUES (1, 9, 5, 1, 12.00);
INSERT INTO LigneCommande VALUES (1, 9, 6, 1, 12.00);

COMMIT;