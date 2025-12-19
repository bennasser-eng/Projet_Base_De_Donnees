/* Visualisation complète des stocks */

CREATE OR REPLACE PROCEDURE Visualiser_Stocks AS
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== VISUALISATION COMPLÈTE DES STOCKS ===');
    
    -- 1. PRODUITS EN VRAC
    DBMS_OUTPUT.PUT_LINE('--- PRODUITS EN VRAC (au kg) ---');
    FOR vrac IN (
        SELECT p.idProduit, p.nomProduit, p.categorieProduit,
               SUM(l.quantiteDisponible) as stock_kg,
               pv.prixVente as prix_kg
        FROM Produit p
        JOIN ProduitVrac pv ON p.idProduit = pv.idProduit
        JOIN Lot l ON p.idMarchandise = l.idMarchandise
        GROUP BY p.idProduit, p.nomProduit, p.categorieProduit, pv.prixVente
        ORDER BY p.categorieProduit, p.nomProduit
    ) LOOP
        DBMS_OUTPUT.PUT_LINE(
            'ID: ' || vrac.idProduit ||
            ' | Produit: ' || vrac.nomProduit ||
            ' | Catégorie: ' || vrac.categorieProduit ||
            ' | Stock: ' || vrac.stock_kg || ' kg' ||
            ' | Prix: ' || vrac.prix_kg || ' €/kg'
        );
    END LOOP;
    
    -- 2. PRODUITS PRÉ-CONDITIONNÉS
    DBMS_OUTPUT.PUT_LINE('--- PRODUITS PRÉ-CONDITIONNÉS (par unité) ---');
    FOR prec IN (
        SELECT p.idProduit, p.nomProduit, p.categorieProduit,
               prec.poidsFixe,
               SUM(l.quantiteDisponible) as stock_unites,
               prec.prixVente as prix_unite
        FROM Produit p
        JOIN ProduitPrec pp ON p.idProduit = pp.idProduit
        JOIN Preconditionnement prec ON p.idProduit = prec.idProduit
        JOIN Lot l ON p.idMarchandise = l.idMarchandise
        GROUP BY p.idProduit, p.nomProduit, p.categorieProduit, prec.poidsFixe, prec.prixVente
        ORDER BY p.categorieProduit, p.nomProduit, prec.poidsFixe
    ) LOOP
        DBMS_OUTPUT.PUT_LINE(
            'ID: ' || prec.idProduit ||
            ' | Produit: ' || prec.nomProduit ||
            ' | Poids: ' || prec.poidsFixe || ' kg' ||
            ' | Stock: ' || prec.stock_unites || ' unités' ||
            ' | Prix: ' || prec.prix_unite || ' €/unité'
        );
    END LOOP;
    
    -- 3. CONTENANTS
    DBMS_OUTPUT.PUT_LINE('--- CONTENANTS ---');
    FOR contenant IN (
        SELECT idContenant, type, capacite, prixC, stock,
               CASE WHEN reutilisable = 1 THEN 'Oui' ELSE 'Non' END as reutilisable
        FROM Contenant
        WHERE stock > 0
        ORDER BY type, capacite
    ) LOOP
        DBMS_OUTPUT.PUT_LINE(
            'ID: ' || contenant.idContenant ||
            ' | Type: ' || contenant.type ||
            ' | Capacité: ' || contenant.capacite ||
            ' | Stock: ' || contenant.stock ||
            ' | Prix: ' || contenant.prixC || ' €' ||
            ' | Réutilisable: ' || contenant.reutilisable
        );
    END LOOP;
END;
/