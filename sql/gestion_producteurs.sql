/* Passage d'une commande par un client */

-- 1. Création commande en 'En création'
CREATE OR REPLACE PROCEDURE Creer_Commande_En_Creation (
    p_idClient IN INT,
    p_modeRecup IN VARCHAR2,
    p_idCommande OUT INT
) AS
BEGIN
    INSERT INTO Commande (
        idCommande, idClient, dateCommande, heure,
        statut, modePaiement, modeRecuperation, totalPrix
    )
    VALUES (
        (SELECT NVL(MAX(idCommande), 0) + 1 FROM Commande),
        p_idClient, SYSDATE, EXTRACT(HOUR FROM SYSTIMESTAMP),
        'En création', 'En ligne', p_modeRecup, 0  -- ← 'En création'
    )
    RETURNING idCommande INTO p_idCommande;
    
    DBMS_OUTPUT.PUT_LINE('Commande créée - ID: ' || p_idCommande || ' | Statut: En création');
END;
/

-- 2. Vérification stock
CREATE OR REPLACE FUNCTION Verifier_Stock_Suffisant (
    p_idProduit IN INT,
    p_quantite IN FLOAT
) RETURN BOOLEAN AS
    v_stock_total FLOAT;
    v_idMarchandise INT;
BEGIN
    -- Récupérer ID marchandise
    SELECT idMarchandise INTO v_idMarchandise
    FROM Produit
    WHERE idProduit = p_idProduit;

    -- Vérification (pas de réservation)
    SELECT NVL(SUM(quantiteDisponible), 0) INTO v_stock_total
    FROM Lot
    WHERE idMarchandise = v_idMarchandise;

    RETURN (v_stock_total >= p_quantite);
END;
/

-- 3. Vérification saisonnalité:
CREATE OR REPLACE FUNCTION Verifier_Saisonnalite_Produit (
    p_idProduit IN INT
) RETURN BOOLEAN AS
    v_en_saison INT;
BEGIN
    SELECT COUNT(*) INTO v_en_saison
    FROM PeriodeDispoParProduit pdp
    JOIN PeriodeDisponibilite pd ON pdp.idDisponibilite = pd.idDisponibilite
    WHERE pdp.idProduit = p_idProduit
    AND SYSDATE BETWEEN pd.debut AND pd.fin;

    RETURN (v_en_saison > 0);
END;
/

-- 4. Ajout ligne commande:
CREATE OR REPLACE PROCEDURE Ajouter_Ligne_Commande_Java (
    p_idCommande IN INT,
    p_idProduit IN INT,
    p_quantite IN FLOAT
) AS
    v_idMarchandise INT;
    v_prixUnitaire FLOAT;
    v_next_ligne INT;
    v_stock_ok BOOLEAN;
    v_saison_ok BOOLEAN;
BEGIN
    v_stock_ok := Verifier_Stock_Suffisant(p_idProduit, p_quantite);
    v_saison_ok := Verifier_Saisonnalite_Produit(p_idProduit);

    IF NOT v_stock_ok THEN
        DBMS_OUTPUT.PUT_LINE('Stock insuffisant pour produit: ' || p_idProduit);
        RETURN;
    END IF;

    IF NOT v_saison_ok THEN
        DBMS_OUTPUT.PUT_LINE('Produit hors saison: ' || p_idProduit);
        RETURN;
    END IF;

    -- Récupérer ID marchandise et prix
    SELECT p.idMarchandise, 
           CASE 
               WHEN pv.idProduit IS NOT NULL THEN pv.PrixVente
               WHEN prec.idProduit IS NOT NULL THEN prec.PrixVente
           END INTO v_idMarchandise, v_prixUnitaire
    FROM Produit p
    LEFT JOIN ProduitVrac pv ON p.idProduit = pv.idProduit
    LEFT JOIN Preconditionnement prec ON p.idProduit = prec.idProduit
    WHERE p.idProduit = p_idProduit;

    -- Numéro de ligne suivant
    SELECT NVL(MAX(numLigneCommande), 0) + 1 INTO v_next_ligne
    FROM LigneCommande
    WHERE idCommande = p_idCommande;

    -- Insérer ligne commande
    INSERT INTO LigneCommande (numLigneCommande, idCommande, idMarchandise, quantite, prixUnite)
    VALUES (v_next_ligne, p_idCommande, v_idMarchandise, p_quantite, v_prixUnitaire);

    DBMS_OUTPUT.PUT_LINE('Ligne ajoutée - Produit: ' || p_idProduit || ' | Quantité: ' || p_quantite);
END;
/

-- 5. Paiement et passage en 'En préparation
CREATE OR REPLACE PROCEDURE Payer_Commande_Client (
    p_idCommande IN INT,
    p_modePaiement IN VARCHAR2,
    p_modeRecupFinal IN VARCHAR2
) AS
    v_montant_produits FLOAT;
    v_frais_livraison FLOAT := 0;
    v_statut_actuel VARCHAR2(50);
BEGIN
    -- Vérifier que commande est en 'En création'
    SELECT statut INTO v_statut_actuel
    FROM Commande
    WHERE idCommande = p_idCommande;

    IF v_statut_actuel != 'En création' THEN
        DBMS_OUTPUT.PUT_LINE('Commande non en attente de paiement. Statut: ' || v_statut_actuel);
        RETURN;
    END IF;

    -- Calcul montant produits
    SELECT NVL(SUM(quantite * prixUnite), 0) INTO v_montant_produits
    FROM LigneCommande
    WHERE idCommande = p_idCommande;

    -- Calcul frais livraison :
    IF p_modeRecupFinal = 'Livraison à domicile' THEN
        SELECT NVL(distanceBoutique * 0.5, 5) INTO v_frais_livraison
        FROM Adresse a
        JOIN AdresseClient ac ON a.idAdresse = ac.idAdresse
        JOIN Client c ON ac.emailClient = c.emailClient
        JOIN Commande cmd ON c.idClient = cmd.idClient
        WHERE cmd.idCommande = p_idCommande;
    END IF;

    -- Mettre à jour commande (passage en 'En préparation')
    UPDATE Commande
    SET statut = 'En préparation',           -- Changement de statut
        modePaiement = p_modePaiement,
        modeRecuperation = p_modeRecupFinal,
        totalPrix = v_montant_produits + v_frais_livraison
    WHERE idCommande = p_idCommande;

    DBMS_OUTPUT.PUT_LINE('Paiement effectué - Commande: ' || p_idCommande);
    DBMS_OUTPUT.PUT_LINE('Nouveau statut: En préparation');
    DBMS_OUTPUT.PUT_LINE('Montant total: ' || (v_montant_produits + v_frais_livraison) || ' €');

END;
/

-- 6. Gestion concurrence pour déduction stock :
CREATE OR REPLACE PROCEDURE Déduire_Stock_Reel (
    p_idCommande IN INT
) AS
BEGIN
    FOR ligne_commande IN (
        SELECT lc.idMarchandise, lc.quantite
        FROM LigneCommande lc
        WHERE lc.idCommande = p_idCommande
    ) LOOP
        DECLARE
            v_quantite_restante FLOAT := ligne_commande.quantite;
        BEGIN
            FOR lot IN (
                SELECT idLot, quantiteDisponible
                FROM Lot
                WHERE idMarchandise = ligne_commande.idMarchandise
                AND quantiteDisponible > 0
                ORDER BY dateReception
                FOR UPDATE              -- Gestion concurrence 
            ) LOOP
                EXIT WHEN v_quantite_restante <= 0;

                IF lot.quantiteDisponible <= v_quantite_restante THEN
                    -- Prendre tout le lot
                    UPDATE Lot
                    SET quantiteDisponible = 0
                    WHERE idLot = lot.idLot;
                    
                    v_quantite_restante := v_quantite_restante - lot.quantiteDisponible;
                ELSE
                    -- Prendre partiellement
                    UPDATE Lot
                    SET quantiteDisponible = quantiteDisponible - v_quantite_restante
                    WHERE idLot = lot.idLot;
                    
                    v_quantite_restante := 0;
                END IF;
            END LOOP;

            IF v_quantite_restante > 0 THEN
                RAISE_APPLICATION_ERROR(-20001, 'Stock insuffisant pour marchandise: ' || ligne_commande.idMarchandise);
            END IF;
        END;
    END LOOP;
END;
/

-- 7 Marquer commande comme prête:
CREATE OR REPLACE PROCEDURE Marquer_Commande_Prete (
    p_idCommande IN INT
) AS
    v_statut_actuel VARCHAR2(50);
BEGIN
    -- Vérifier statut
    SELECT statut INTO v_statut_actuel
    FROM Commande
    WHERE idCommande = p_idCommande;

    IF v_statut_actuel != 'En préparation' THEN
        DBMS_OUTPUT.PUT_LINE('Commande non en préparation. Statut: ' || v_statut_actuel);
        RETURN;
    END IF;

    -- Dédure le stock (avec gestion concurrence)
    Déduire_Stock_Reel(p_idCommande);

    -- Marquer comme prête
    UPDATE Commande
    SET statut = 'Prete'
    WHERE idCommande = p_idCommande;

    DBMS_OUTPUT.PUT_LINE('Commande prête - ID: ' || p_idCommande);
    DBMS_OUTPUT.PUT_LINE('Stock déduit - client ne peut plus annuler');

END;
/

-- 8. PROCÉDURE PRINCIPALE 
CREATE OR REPLACE PROCEDURE Processus_Commande_Java_Complet AS
    v_idClient INT;
    v_idCommande INT;
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== PROCESSUS COMMANDE (Version Java) ===');

    -- Étape 1: Création commande 'En création'
    Creer_Commande_En_Creation(
        p_idClient => 1,              -- Client existant
        p_modeRecup => 'En boutique',
        p_idCommande => v_idCommande
    );

    -- Étape 2: Ajout produits
    Ajouter_Ligne_Commande_Java(v_idCommande, 101, 2.5);
    Ajouter_Ligne_Commande_Java(v_idCommande, 102, 1.0);
    Ajouter_Ligne_Commande_Java(v_idCommande, 103, 3.0);

    -- Étape 3: Paiement ---> 'En préparation'
    Payer_Commande_Client(
        p_idCommande => v_idCommande,
        p_modePaiement => 'En ligne',
        p_modeRecupFinal => 'En boutique'
    );

    -- Étape 4: 'Préparation' ---> 'Prête' (avec déduction stock)
    Marquer_Commande_Prete(v_idCommande);

    DBMS_OUTPUT.PUT_LINE('=== PROCESSUS TERMINÉ ===');

EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('ERREUR: ' || SQLERRM);
        ROLLBACK;
        RAISE;
END;
/

-- APPEL au process
BEGIN
    Processus_Commande_Java_Complet;
END;
/