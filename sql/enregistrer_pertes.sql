/* Enregistrer perte (vol/casse/....) */

CREATE OR REPLACE PROCEDURE Enregistrer_Perte (
    p_idMarchandise IN INT,
    p_idLot IN INT,
    p_quantite IN FLOAT,
    p_typePerte IN VARCHAR2,
    p_description IN VARCHAR2
) AS
    v_nouvelIdPerte INT;
    v_stock_actuel FLOAT;
BEGIN
    -- Vérifier marchandise existe
    DECLARE
        v_existe INT;
    BEGIN
        SELECT COUNT(*) INTO v_existe
        FROM Marchandise
        WHERE idMarchandise = p_idMarchandise;
        
        IF v_existe = 0 THEN
            DBMS_OUTPUT.PUT_LINE('ERREUR: Marchandise non trouvée');
            RETURN;
        END IF;
    END;

    -- Générer ID perte
    SELECT NVL(MAX(idPerte), 0) + 1 INTO v_nouvelIdPerte FROM Perte;

    -- Enregistrer perte
    INSERT INTO Perte (idPerte, idMarchandise, idLot, quantite, typePerte, description, datePerte)
    VALUES (v_nouvelIdPerte, p_idMarchandise, p_idLot, p_quantite, p_typePerte, p_description, SYSDATE);

    -- Mettre à jour stock
    IF p_idLot > 0 THEN
        -- Vérifier stock lot
        SELECT quantiteDisponible INTO v_stock_actuel
        FROM Lot
        WHERE idLot = p_idLot AND idMarchandise = p_idMarchandise;

        IF v_stock_actuel < p_quantite THEN
            DBMS_OUTPUT.PUT_LINE('ERREUR: Stock insuffisant. Actuel: ' || v_stock_actuel);
            ROLLBACK;
            RETURN;
        END IF;

        UPDATE Lot
        SET quantiteDisponible = quantiteDisponible - p_quantite
        WHERE idLot = p_idLot AND idMarchandise = p_idMarchandise;
    ELSE
        -- Pour contenants
        UPDATE Contenant
        SET stock = stock - p_quantite
        WHERE idMarchandise = p_idMarchandise;
    END IF;

    DBMS_OUTPUT.PUT_LINE('Perte enregistrée - ID: ' || v_nouvelIdPerte);
    COMMIT;
END;
/