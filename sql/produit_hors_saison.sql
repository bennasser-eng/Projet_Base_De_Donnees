/* Consulter produits hors saison*/

CREATE OR REPLACE PROCEDURE Consulter_Produits_Hors_Saison AS
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== PRODUITS HORS SAISON ===');
    
    FOR produit_hors_saison IN (
        SELECT p.idProduit, p.nomProduit, p.categorieProduit,
               pd.debut as prochaine_debut, pd.fin as prochaine_fin
        FROM Produit p
        JOIN PeriodeDispoParProduit pdp ON p.idProduit = pdp.idProduit
        JOIN PeriodeDisponibilite pd ON pdp.idDisponibilite = pd.idDisponibilite
        WHERE SYSDATE NOT BETWEEN pd.debut AND pd.fin
        AND pd.debut > SYSDATE
        ORDER BY pd.debut
    ) LOOP
        DBMS_OUTPUT.PUT_LINE(
            'ID: ' || produit_hors_saison.idProduit ||
            ' | Produit: ' || produit_hors_saison.nomProduit ||
            ' | Catégorie: ' || produit_hors_saison.categorieProduit ||
            ' | Prochaine saison: ' || TO_CHAR(produit_hors_saison.prochaine_debut, 'DD/MM/YYYY') || 
            ' - ' || TO_CHAR(produit_hors_saison.prochaine_fin, 'DD/MM/YYYY')
        );
    END LOOP;
END;
/