--=======================================================
--  PROCÉDURES SQL pour commande
--=======================================================


CREATE OR REPLACE PROCEDURE Verifier_Et_Creer_Client (
    p_email IN VARCHAR2,
    p_nom IN VARCHAR2,
    p_prenom IN VARCHAR2,
    p_telephone IN VARCHAR2,
    p_permission IN NUMBER,
    p_idClient OUT INT
) AS
    v_client_existe INT;
BEGIN
    -- "SELECT COUNT(*) FROM Client WHERE email = ?"
    SELECT COUNT(*) INTO v_client_existe
    FROM Client
    WHERE emailClient = p_email;

    IF v_client_existe = 0 THEN
        -- "INSERT INTO ClientId VALUES ((SELECT MAX(idClient)+1...))"
        INSERT INTO ClientId (idClient) 
        VALUES ((SELECT NVL(MAX(idClient), 0) + 1 FROM ClientId))
        RETURNING idClient INTO p_idClient;

        INSERT INTO Client (emailClient, idClient, nomClient, prenomClient, telephone, PermissionOublie)
        VALUES (p_email, p_idClient, p_nom, p_prenom, p_telephone, p_permission);
        
        DBMS_OUTPUT.PUT_LINE('Nouveau client créé - ID: ' || p_idClient);
    ELSE
        -- "SELECT idClient FROM Client WHERE email = ?"
        SELECT idClient INTO p_idClient
        FROM Client
        WHERE emailClient = p_email;
        
        DBMS_OUTPUT.PUT_LINE('Client existant - ID: ' || p_idClient);
    END IF;
END;
/

CREATE OR REPLACE PROCEDURE Creer_Commande_En_Creation (
    p_idClient IN INT,
    p_modeRecup IN VARCHAR2,
    p_idAdresse IN INT DEFAULT NULL,
    p_idCommande OUT INT
) AS
BEGIN
    -- "INSERT INTO Commande VALUES ((SELECT MAX(idCommande)+1...))"
    INSERT INTO Commande (
        idCommande, idClient, dateCommande, heure,
        statut, modePaiement, modeRecuperation, totalPrix
    )
    VALUES (
        (SELECT NVL(MAX(idCommande), 0) + 1 FROM Commande),
        p_idClient, SYSDATE, EXTRACT(HOUR FROM SYSTIMESTAMP),
        'En création', 'En ligne', p_modeRecup, 0
    )
    RETURNING idCommande INTO p_idCommande;
    
    DBMS_OUTPUT.PUT_LINE('Commande créée - ID: ' || p_idCommande || ' | Statut: En création');
END;
/

-- 3. Vérification stock SANS verrou (lecture seule)
CREATE OR REPLACE PROCEDURE Verifier_Produit_Commande (
    p_idProduit IN INT,
    p_quantite IN FLOAT,
    p_stock_suffisant OUT BOOLEAN,
    p_en_saison OUT BOOLEAN
) AS
    v_stock_total FLOAT;
    v_saison_count INT;
    v_idMarchandise INT;
BEGIN
    -- "SELECT idMarchandise FROM Produit WHERE idProduit = ?"
    SELECT idMarchandise INTO v_idMarchandise
    FROM Produit
    WHERE idProduit = p_idProduit;

    -- "SELECT SUM(quantiteDisponible) FROM Lot..."
    SELECT NVL(SUM(quantiteDisponible), 0) INTO v_stock_total
    FROM Lot
    WHERE idMarchandise = v_idMarchandise;

    p_stock_suffisant := (v_stock_total >= p_quantite);

    -- Vérification saisonnalité (lecture )
    SELECT COUNT(*) INTO v_saison_count
    FROM PeriodeDispoParProduit pdp
    JOIN PeriodeDisponibilite pd ON pdp.idDisponibilite = pd.idDisponibilite
    WHERE pdp.idProduit = p_idProduit
    AND SYSDATE BETWEEN pd.debut AND pd.fin;

    p_en_saison := (v_saison_count > 0);

END;
/

-- 4. Ajout ligne SANS déduction stock
CREATE OR REPLACE PROCEDURE Ajouter_Ligne_Commande (
    p_idCommande IN INT,
    p_idProduit IN INT,
    p_quantite IN FLOAT
) AS
    v_idMarchandise INT;
    v_prixUnitaire FLOAT;
    v_next_ligne INT;
BEGIN
    -- "SELECT p.idMarchandise, pv.PrixVente..."
    SELECT p.idMarchandise, 
           CASE 
               WHEN pv.idProduit IS NOT NULL THEN pv.PrixVente
               WHEN prec.idProduit IS NOT NULL THEN prec.PrixVente
           END INTO v_idMarchandise, v_prixUnitaire
    FROM Produit p
    LEFT JOIN ProduitVrac pv ON p.idProduit = pv.idProduit
    LEFT JOIN Preconditionnement prec ON p.idProduit = prec.idProduit
    WHERE p.idProduit = p_idProduit;

    -- "SELECT MAX(numLigneCommande)+1..."
    SELECT NVL(MAX(numLigneCommande), 0) + 1 INTO v_next_ligne
    FROM LigneCommande
    WHERE idCommande = p_idCommande;

    -- "INSERT INTO LigneCommande VALUES (?, ?, ?, ?, ?)"
    INSERT INTO LigneCommande (numLigneCommande, idCommande, idMarchandise, quantite, prixUnite)
    VALUES (v_next_ligne, p_idCommande, v_idMarchandise, p_quantite, v_prixUnitaire);

    DBMS_OUTPUT.PUT_LINE('Ligne ajoutée - Produit: ' || p_idProduit || ' | Quantité: ' || p_quantite);
END;
/

-- 5. Finalisation SANS déduction stock
CREATE OR REPLACE PROCEDURE Finaliser_Et_Payer_Commande (
    p_idCommande IN INT,
    p_modePaiement IN VARCHAR2
) AS
    v_montant_total FLOAT;
    v_frais_livraison FLOAT := 0;
    v_mode_recup VARCHAR2(50);
BEGIN
    -- "SELECT SUM(quantite * prixUnite)..."
    SELECT SUM(quantite * prixUnite) INTO v_montant_total
    FROM LigneCommande
    WHERE idCommande = p_idCommande;

    -- "SELECT modeRecuperation FROM Commande..."
    SELECT modeRecuperation INTO v_mode_recup
    FROM Commande
    WHERE idCommande = p_idCommande;

    IF v_mode_recup = 'Livraison à domicile' THEN
        SELECT NVL(distanceBoutique * 0.5, 5) INTO v_frais_livraison
        FROM Adresse a
        JOIN AdresseClient ac ON a.idAdresse = ac.idAdresse
        JOIN Client c ON ac.emailClient = c.emailClient
        JOIN Commande cmd ON c.idClient = cmd.idClient
        WHERE cmd.idCommande = p_idCommande;
    END IF;

    -- "UPDATE Commande SET statut = 'En préparation'..."
    UPDATE Commande
    SET statut = 'En préparation',
        modePaiement = p_modePaiement,
        totalPrix = v_montant_total + v_frais_livraison
    WHERE idCommande = p_idCommande;

    DBMS_OUTPUT.PUT_LINE('Commande finalisée - ID: ' || p_idCommande);
    DBMS_OUTPUT.PUT_LINE('Montant total: ' || (v_montant_total + v_frais_livraison) || ' €');
    DBMS_OUTPUT.PUT_LINE('Statut: En préparation');
    DBMS_OUTPUT.PUT_LINE('[NOTE JAVA] Le stock n est toujours pas déduit à ce stade');

END;
/

--=======================================================
-- 6. PROCÉDURE SPÉCIALE : Déduction stock au statut "Prêt'
--=======================================================
CREATE OR REPLACE PROCEDURE Deduire_Stock_Au_Statut_Pret (
    p_idCommande IN INT
) AS
    v_lignes_traitees INT := 0;
    v_lignes_erreur INT := 0;
    v_error_details VARCHAR2(4000) := '';
    
    CURSOR c_lignes IS
        SELECT lc.idMarchandise, lc.quantite, p.idProduit
        FROM LigneCommande lc
        JOIN Produit p ON lc.idMarchandise = p.idMarchandise
        WHERE lc.idCommande = p_idCommande;
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== DÉBUT DÉDUCTION STOCK (logique Java) ===');
    DBMS_OUTPUT.PUT_LINE('Commande: ' || p_idCommande);
    
    -- Pour chaque produit dans la commande
    FOR ligne IN c_lignes LOOP
        DECLARE
            v_stock_dispo FLOAT;
            v_quantite_restante FLOAT := ligne.quantite;
            v_succes BOOLEAN := FALSE;
        BEGIN
            DBMS_OUTPUT.PUT_LINE('--- Traitement produit: ' || ligne.idProduit || 
                               ', Quantité: ' || ligne.quantite);
            
            -- "SELECT quantiteDisponible FROM Lot... FOR UPDATE"
            
            FOR lot IN (
                SELECT idLot, quantiteDisponible
                FROM Lot
                WHERE idMarchandise = ligne.idMarchandise
                AND quantiteDisponible > 0
                ORDER BY datePeremption
                FOR UPDATE NOWAIT        
            ) LOOP
                EXIT WHEN v_quantite_restante <= 0;
                
                DECLARE
                    v_prelevement FLOAT;
                BEGIN
                    v_prelevement := LEAST(lot.quantiteDisponible, v_quantite_restante);
                    
                    -- DÉDUCTION RÉELLE
                    UPDATE Lot
                    SET quantiteDisponible = quantiteDisponible - v_prelevement
                    WHERE idLot = lot.idLot
                    AND quantiteDisponible >= v_prelevement;  -
                    
                    IF SQL%ROWCOUNT > 0 THEN
                        v_quantite_restante := v_quantite_restante - v_prelevement;
                        v_lignes_traitees := v_lignes_traitees + 1;
                        
                        DBMS_OUTPUT.PUT_LINE('  Lot ' || lot.idLot || 
                                          ' - Déduit: ' || v_prelevement || 
                                          ' - Reste: ' || v_quantite_restante);
                    END IF;
                END;
            END LOOP;
            
            IF v_quantite_restante > 0 THEN
                v_lignes_erreur := v_lignes_erreur + 1;
                v_error_details := v_error_details || 'Produit ' || ligne.idProduit || 
                                 ': manque ' || v_quantite_restante || '. ';
                DBMS_OUTPUT.PUT_LINE('  [ERREUR] Stock insuffisant');
            END IF;
            
        EXCEPTION
            WHEN OTHERS THEN
                v_lignes_erreur := v_lignes_erreur + 1;
                v_error_details := v_error_details || 'Produit ' || ligne.idProduit || 
                                 ': ' || SQLERRM || '. ';
        END;
    END LOOP;
    
    -- Résultat final
    IF v_lignes_erreur = 0 THEN
        UPDATE Commande
        SET statut = 'Prêt',
            datePret = SYSDATE
        WHERE idCommande = p_idCommande;
        
        COMMIT;
        DBMS_OUTPUT.PUT_LINE('=== SUCCÈS ===');
        DBMS_OUTPUT.PUT_LINE('Commande ' || p_idCommande || ' maintenant PRÊTE');
        DBMS_OUTPUT.PUT_LINE('Stock déduit pour ' || v_lignes_traitees || ' lignes');
    ELSE
        -- ÉCHEC : Annuler/rollback
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('=== ÉCHEC ===');
        DBMS_OUTPUT.PUT_LINE('Commande ' || p_idCommande || ' - Stock insuffisant');
        DBMS_OUTPUT.PUT_LINE('Détails: ' || v_error_details);
        
        -- marquer commande comme annulée
        UPDATE Commande
        SET statut = 'Annulée - Stock insuffisant',
            commentaireAnnulation = v_error_details
        WHERE idCommande = p_idCommande;
        
        COMMIT;
    END IF;
    
END;
/

--=======================================================
-- 7. PROCÉDURE COMPLÈTE 

CREATE OR REPLACE PROCEDURE Processus_Commande_Complet_Java_Logique AS
    v_idClient INT;
    v_idCommande INT;
    v_stock_ok BOOLEAN;
    v_saison_ok BOOLEAN;
BEGIN
    DBMS_OUTPUT.PUT_LINE('══════════════════════════════════════════');
    DBMS_OUTPUT.PUT_LINE('  SIMULATION LOGIQUE JAVA EN PURE SQL');
    DBMS_OUTPUT.PUT_LINE('  (Mêmes faiblesses, même workflow)');
    DBMS_OUTPUT.PUT_LINE('══════════════════════════════════════════');
    
    -- Étape 1: Client 
    DBMS_OUTPUT.PUT_LINE('ÉTAPE 1: Client (MAX()+1, race condition possible)');
    Verifier_Et_Creer_Client(
        p_email => 'client@example.com',
        p_nom => 'Dupont',
        p_prenom => 'Jean',
        p_telephone => '0123456789',
        p_permission => 1,
        p_idClient => v_idClient
    );

    -- Étape 2: Commande 
    DBMS_OUTPUT.PUT_LINE('ÉTAPE 2: Commande (MAX()+1, race condition possible)');
    Creer_Commande_En_Creation(
        p_idClient => v_idClient,
        p_modeRecup => 'En boutique',
        p_idCommande => v_idCommande
    );

    -- Étape 3: Vérification indicative (sans verrou)
    DBMS_OUTPUT.PUT_LINE('ÉTAPE 3: Vérification stock (lecture seule, sans verrou)');
    Verifier_Produit_Commande(101, 2.5, v_stock_ok, v_saison_ok);
    
    IF v_stock_ok AND v_saison_ok THEN
        Ajouter_Ligne_Commande(v_idCommande, 101, 2.5);
        DBMS_OUTPUT.PUT_LINE(' Produit ajouté (mais stock non déduit)');
    ELSE
        DBMS_OUTPUT.PUT_LINE('Produit non disponible selon vérification');
    END IF;

    -- Étape 4: Paiement
    DBMS_OUTPUT.PUT_LINE('ÉTAPE 4: Paiement commande');
    Finaliser_Et_Payer_Commande(v_idCommande, 'Carte bancaire');
    DBMS_OUTPUT.PUT_LINE(' Paiement accepté, statut: En préparation');
    DBMS_OUTPUT.PUT_LINE('  [RAPPEL] Stock toujours pas déduit!');

    -- Pause simulée (temps de "préparation")
    DBMS_OUTPUT.PUT_LINE('--- Pause simulation ---');
    DBMS_LOCK.SLEEP(3);

    -- Étape 5: DÉDUCTION RÉELLE (seulement maintenant!)
    DBMS_OUTPUT.PUT_LINE('ÉTAPE 5: Déduction stock réelle (au statut "Prêt")');
    DBMS_OUTPUT.PUT_LINE('  C''est ici que le Java ferait les UPDATE avec FOR UPDATE');
    Deduire_Stock_Au_Statut_Pret(v_idCommande);

    DBMS_OUTPUT.PUT_LINE('  PROCESSUS TERMINÉ');
    
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE(' ERREUR: ' || SQLERRM);
        ROLLBACK;
        RAISE;
END;
/

--=======================================================
-- 8. EXÉCUTION DE TEST
--=======================================================
BEGIN
    -- Nettoyer pour test propre
    DELETE FROM LigneCommande WHERE idCommande IN (
        SELECT idCommande FROM Commande WHERE idClient IN (
            SELECT idClient FROM Client WHERE emailClient = 'client@example.com'
        )
    );
    
    DELETE FROM Commande WHERE idClient IN (
        SELECT idClient FROM Client WHERE emailClient = 'client@example.com'
    );
    
    DELETE FROM Client WHERE emailClient = 'client@example.com';
    
    DELETE FROM ClientId WHERE idClient NOT IN (SELECT idClient FROM Client);
    
    COMMIT;
    
    -- Exécuter le processus
    DBMS_OUTPUT.PUT_LINE('>>> DÉBUT TEST: <<<');
    Processus_Commande_Complet_Java_Logique();
    DBMS_OUTPUT.PUT_LINE('>>> TEST TERMINÉ <<<');
    
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('ERREUR TEST: ' || SQLERRM);
END;
/