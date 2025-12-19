/* Gestion droit à l'oubli */

-- 1. Consultation clients avec commandes finalisées
CREATE OR REPLACE PROCEDURE Gestion_Droit_Oubli AS
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== GESTION DROIT A L OUBLI ===');
    
    -- Clients avec commandes finalisées
    FOR client IN (
        SELECT c.IDCLIENT, c.EMAILCLIENT, c.NOMCLIENT, c.PRENOMCLIENT, c.PERMISSIONOUBLIE
        FROM CLIENT c
        WHERE EXISTS (
            SELECT 1 FROM COMMANDE cmd 
            WHERE cmd.IDCLIENT = c.IDCLIENT 
            AND cmd.STATUT IN ('Recuperee', 'Livree')
        )
        ORDER BY c.IDCLIENT
    ) LOOP
        DBMS_OUTPUT.PUT_LINE(
            'ID: ' || client.IDCLIENT ||
            ' | Email: ' || client.EMAILCLIENT ||
            ' | Nom: ' || client.PRENOMCLIENT || ' ' || client.NOMCLIENT ||
            ' | Droit oubli: ' || CASE WHEN client.PERMISSIONOUBLIE = 1 THEN 'AUTORISE' ELSE 'REFUSE' END
        );
    END LOOP;
END;
/

-- 2. Anonymisation client
CREATE OR REPLACE PROCEDURE Anonymiser_Client (
    p_idClient IN INT
) AS
    v_email CLIENT.EMAILCLIENT%TYPE;
    v_permission CLIENT.PERMISSIONOUBLIE%TYPE;
    v_adresses_supprimees INT;
    v_client_supprime INT;
BEGIN
    -- Vérifier le client
    SELECT EMAILCLIENT, PERMISSIONOUBLIE INTO v_email, v_permission
    FROM CLIENT
    WHERE IDCLIENT = p_idClient;

    DBMS_OUTPUT.PUT_LINE('Client trouvé: ' || v_email);
    DBMS_OUTPUT.PUT_LINE('Permission oubli: ' || v_permission);

    END IF;

    -- Confirmation
    DBMS_OUTPUT.PUT_LINE('Confirmer l''anonymisation?');

    -- SUPPRESSION des adresses
    DELETE FROM ADRESSECLIENT 
    WHERE EMAILCLIENT = v_email;
    
    v_adresses_supprimees := SQL%ROWCOUNT;

    -- SUPPRESSION du client
    DELETE FROM CLIENT 
    WHERE IDCLIENT = p_idClient;
    
    v_client_supprime := SQL%ROWCOUNT;

    DBMS_OUTPUT.PUT_LINE('Client supprime avec succes.');
    DBMS_OUTPUT.PUT_LINE(v_adresses_supprimees || ' adresse(s) supprimee(s)');
    DBMS_OUTPUT.PUT_LINE('Les commandes restent liees a CLIENTID pour l''historique');
    
    COMMIT;
EXCEPTION
    WHEN NO_DATA_FOUND THEN
        DBMS_OUTPUT.PUT_LINE('Client non trouve.');
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Erreur suppression client: ' || SQLERRM);
        ROLLBACK;
        RAISE;
END;
/



-- 3. Suppression anciennes commandes (> 10 ans)
CREATE OR REPLACE PROCEDURE Suppression_Anciennes_Commandes AS
    v_lignes_supprimees INT;
    v_commandes_supprimees INT;
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== SUPPRESSION COMMANDES > 10 ANS ===');
    
    -- Afficher commandes à supprimer
    FOR ancienne_commande IN (
        SELECT IDCOMMANDE, IDCLIENT, DATECOMMANDE, STATUT, TOTALPRIX
        FROM COMMANDE 
        WHERE DATECOMMANDE <= ADD_MONTHS(SYSDATE, -120)
    ) LOOP
        DBMS_OUTPUT.PUT_LINE(
            'ID: ' || ancienne_commande.IDCOMMANDE ||
            ' | Client: ' || ancienne_commande.IDCLIENT ||
            ' | Date: ' || TO_CHAR(ancienne_commande.DATECOMMANDE, 'DD/MM/YYYY') ||
            ' | Statut: ' || ancienne_commande.STATUT ||
            ' | Montant: ' || ancienne_commande.TOTALPRIX
        );
    END LOOP;

    -- Demander confirmation
    DBMS_OUTPUT.PUT_LINE('Supprimer ces commandes?');

    -- Supprimer lignes de commande
    DELETE FROM LIGNECOMMANDE 
    WHERE IDCOMMANDE IN (
        SELECT IDCOMMANDE FROM COMMANDE 
        WHERE DATECOMMANDE <= ADD_MONTHS(SYSDATE, -120)
    );
    
    v_lignes_supprimees := SQL%ROWCOUNT;

    -- Supprimer commandes
    DELETE FROM COMMANDE 
    WHERE DATECOMMANDE <= ADD_MONTHS(SYSDATE, -120);
    
    v_commandes_supprimees := SQL%ROWCOUNT;

    DBMS_OUTPUT.PUT_LINE(v_lignes_supprimees || ' lignes et ' || v_commandes_supprimees || ' commandes supprimees.');
    
    COMMIT;
END;
/





-- PROCÉDURE PRINCIPALE
CREATE OR REPLACE PROCEDURE Test_Droit_Oubli_Complet AS
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== TEST DROIT A L''OUBLI COMPLET ===');
    
    -- 1. Consultation
    Gestion_Droit_Oubli;
    
    DBMS_OUTPUT.PUT_LINE('---');
    
    -- 2. Anonymisation client
    BEGIN
        Anonymiser_Client(1);
    EXCEPTION
        WHEN OTHERS THEN
            DBMS_OUTPUT.PUT_LINE('Erreur lors de l''anonymisation: ' || SQLERRM);
    END;
    
    DBMS_OUTPUT.PUT_LINE('---');
    
    -- 3. Suppression anciennes commandes
    Suppression_Anciennes_Commandes;
    
    DBMS_OUTPUT.PUT_LINE('=== TEST TERMINE ===');
END;
/
