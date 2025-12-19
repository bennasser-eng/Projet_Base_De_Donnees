/* Alertes de péremption - Exactement comme le code Java */

-- 1. CONSULTER ALERTES PEREMPTION (comme Java)
CREATE OR REPLACE PROCEDURE Consulter_Alertes_Peremption AS
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- ALERTES PEREMPTION (7 prochains jours) ---');
    
    FOR alerte IN (
        SELECT p.NOMPRODUIT, p.IDMARCHANDISE, l.IDLOT, l.DATELIMITE, l.QUANTITEDISPONIBLE,
               TRUNC(l.DATELIMITE - SYSDATE) as JOURS_RESTANTS, l.PRIXVENTE,
               l.PRIXVENTE * 0.7 as PRIX_SUGGERE
        FROM PRODUIT p
        JOIN LOT l ON p.IDMARCHANDISE = l.IDMARCHANDISE
        WHERE l.DATELIMITE IS NOT NULL
        AND l.DATELIMITE BETWEEN SYSDATE AND SYSDATE + 7
        AND l.QUANTITEDISPONIBLE > 0
        ORDER BY l.DATELIMITE
    ) LOOP
        DBMS_OUTPUT.PUT_LINE(
            'Produit: ' || alerte.NOMPRODUIT ||
            ' | IDLot: ' || alerte.IDLOT ||
            ' | IDMarch: ' || alerte.IDMARCHANDISE ||
            ' | Péremption: ' || TO_CHAR(alerte.DATELIMITE, 'DD/MM/YYYY') ||
            ' | Quantité: ' || alerte.QUANTITEDISPONIBLE ||
            ' | Jours restants: ' || alerte.JOURS_RESTANTS ||
            ' | Prix actuel: ' || alerte.PRIXVENTE ||
            ' | Prix suggéré: ' || alerte.PRIX_SUGGERE
        );
    END LOOP;
END;
/

-- 2. APPLIQUER REDUCTIONS AUTOMATIQUES (comme Java)
CREATE OR REPLACE PROCEDURE Appliquer_Reductions_Automatiques AS
    v_nb_reductions INT := 0;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- APPLICATION REDUCTIONS AUTOMATIQUES ---');
    
    FOR lot_reduction IN (
        SELECT l.IDLOT, l.IDMARCHANDISE, p.NOMPRODUIT, l.DATELIMITE,
               l.PRIXVENTE as PRIX_ACTUEL, l.PRIXVENTE * 0.7 as NOUVEAU_PRIX,
               TRUNC(l.DATELIMITE - SYSDATE) as JOURS_RESTANTS
        FROM LOT l
        JOIN PRODUIT p ON l.IDMARCHANDISE = p.IDMARCHANDISE
        WHERE l.DATELIMITE IS NOT NULL
        AND l.DATELIMITE BETWEEN SYSDATE AND SYSDATE + 7
        AND l.QUANTITEDISPONIBLE > 0
        ORDER BY l.DATELIMITE
    ) LOOP
        UPDATE LOT
        SET PRIXVENTE = lot_reduction.NOUVEAU_PRIX
        WHERE IDLOT = lot_reduction.IDLOT AND IDMARCHANDISE = lot_reduction.IDMARCHANDISE;
        
        v_nb_reductions := v_nb_reductions + 1;
        
        DBMS_OUTPUT.PUT_LINE(
            'IDLot: ' || lot_reduction.IDLOT ||
            ' | IDMarch: ' || lot_reduction.IDMARCHANDISE ||
            ' | Produit: ' || lot_reduction.NOMPRODUIT ||
            ' | Ancien: ' || lot_reduction.PRIX_ACTUEL ||
            ' | Nouveau: ' || lot_reduction.NOUVEAU_PRIX
        );
    END LOOP;
    
    DBMS_OUTPUT.PUT_LINE(v_nb_reductions || ' reductions automatiques appliquees avec succes.');
    COMMIT;
END;
/

-- 3. AJUSTER PRIX PEREMPTION MANUEL (comme Java)
CREATE OR REPLACE PROCEDURE Ajuster_Prix_Peremption AS
    v_idLot LOT.IDLOT%TYPE;
    v_idMarchandise LOT.IDMARCHANDISE%TYPE;
    v_nouveauPrix LOT.PRIXVENTE%TYPE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- AJUSTEMENT MANUEL PRIX PEREMPTION ---');
    
    -- Afficher produits comme Java
    FOR produit IN (
        SELECT p.IDPRODUIT, p.NOMPRODUIT, l.IDLOT, l.IDMARCHANDISE, l.DATELIMITE,
               l.PRIXVENTE as PRIX_ACTUEL,
               TRUNC(l.DATELIMITE - SYSDATE) as JOURS_RESTANTS
        FROM PRODUIT p
        JOIN LOT l ON p.IDMARCHANDISE = l.IDMARCHANDISE
        WHERE l.DATELIMITE IS NOT NULL
        AND l.DATELIMITE <= SYSDATE + 7
        AND l.QUANTITEDISPONIBLE > 0
        ORDER BY l.DATELIMITE
    ) LOOP
        DBMS_OUTPUT.PUT_LINE(
            'ID: ' || produit.IDPRODUIT ||
            ' | Produit: ' || produit.NOMPRODUIT ||
            ' | IDLot: ' || produit.IDLOT ||
            ' | IDMarch: ' || produit.IDMARCHANDISE ||
            ' | Péremption: ' || TO_CHAR(produit.DATELIMITE, 'DD/MM/YYYY') ||
            ' | Prix actuel: ' || produit.PRIX_ACTUEL ||
            ' | Jours restants: ' || produit.JOURS_RESTANTS
        );
    END LOOP;
    
    -- Saisie directe comme Java (valeurs simulées)
    v_idLot := 1;
    v_idMarchandise := 1;
    v_nouveauPrix := 10.50;
    
    UPDATE LOT 
    SET PRIXVENTE = v_nouveauPrix
    WHERE IDLOT = v_idLot AND IDMARCHANDISE = v_idMarchandise;
    
    IF SQL%ROWCOUNT > 0 THEN
        DBMS_OUTPUT.PUT_LINE('Prix ajuste avec succes.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('Lot non trouve.');
    END IF;
END;
/