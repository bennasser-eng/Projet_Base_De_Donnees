/* Calcul des marges pour comptabilité */

CREATE OR REPLACE PROCEDURE Calcul_Marges AS
    v_marge_vrac FLOAT;
    v_marge_prec FLOAT;
    v_marge_totale FLOAT := 0;
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== CALCUL DES MARGES ===');
    
    -- Calcul marge produits VRAC
    FOR marge_vrac IN (
        SELECT p.nomProduit, pv.PrixAchat, pv.PrixVente,
               ROUND(pv.PrixVente - pv.PrixAchat, 2) as marge
        FROM Produit p
        JOIN ProduitVrac pv ON p.idProduit = pv.idProduit
    ) LOOP
        DBMS_OUTPUT.PUT_LINE(
            'VRAC - ' || marge_vrac.nomProduit || 
            ' | Marge: ' || marge_vrac.marge || ' €'
        );
        v_marge_totale := v_marge_totale + marge_vrac.marge;
    END LOOP;
    
    -- Calcul marge produits PRÉ-CONDITIONNÉS
    FOR marge_prec IN (
        SELECT p.nomProduit, prec.PrixAchat, prec.PrixVente,
               ROUND(prec.PrixVente - prec.PrixAchat, 2) as marge
        FROM Produit p
        JOIN Preconditionnement prec ON p.idProduit = prec.idProduit
    ) LOOP
        DBMS_OUTPUT.PUT_LINE(
            'PRÉ-CONDITIONNÉ - ' || marge_prec.nomProduit || 
            ' | Marge: ' || marge_prec.marge || ' €'
        );
        v_marge_totale := v_marge_totale + marge_prec.marge;
    END LOOP;
    
    -- 3. Affichage marge totale
    DBMS_OUTPUT.PUT_LINE('--- MARGE TOTALE: ' || v_marge_totale || ' € ---');
    
END Calcul_Marges;
/

-- Appel de la procédure
BEGIN
    Calcul_Marges;
END;
/