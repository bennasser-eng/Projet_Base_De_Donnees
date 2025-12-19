/* Marquer commande comme expédiée */

CREATE OR REPLACE PROCEDURE Marquer_Commande_Expediee (
    p_idCommande IN INT
) AS
    v_statut_actuel VARCHAR2(50);
    v_mode_recup VARCHAR2(50);
BEGIN
    -- Vérifier commande
    SELECT statut, modeRecuperation INTO v_statut_actuel, v_mode_recup
    FROM Commande
    WHERE idCommande = p_idCommande;

    IF v_statut_actuel != 'Prete' THEN
        DBMS_OUTPUT.PUT_LINE('Commande non prête. Statut: ' || v_statut_actuel);
        RETURN;
    END IF;

    IF v_mode_recup != 'Livraison à domicile' THEN
        DBMS_OUTPUT.PUT_LINE('Commande non en livraison. Mode: ' || v_mode_recup);
        RETURN;
    END IF;

    -- Marquer comme expédiée
    UPDATE Commande
    SET statut = 'En livraison'
    WHERE idCommande = p_idCommande;

    DBMS_OUTPUT.PUT_LINE('Commande expédiée - ID: ' || p_idCommande);
END;
/