import java.sql.*;
import java.util.Scanner;

public class InterfaceTextuelleClient {
    private Scanner scanner;
    private Connection conn;
    
    public InterfaceTextuelleClient() {
        this.scanner = new Scanner(System.in);
    }
    
    public static void main(String[] args) {
        new InterfaceTextuelleClient().demarrer();
    }
    
    public void demarrer() {
        System.out.println("==========================================");
        System.out.println("   EPICERIE AU VALAISAN - INTERFACE CLIENT");
        System.out.println("==========================================");
        if (!connecterBase()) {
            System.out.println("Impossible de se connecter a la base Oracle");
            return;
        }
        
        menuPrincipalClient();
    }
    
    private boolean connecterBase() {
        try {
            String URL = "jdbc:oracle:thin:@oracle1.ensimag.fr:1521:oracle1";
            String USER = "bennassa";
            String PASSWD = "bennassa";
            
            DriverManager.registerDriver(new oracle.jdbc.driver.OracleDriver());
            conn = DriverManager.getConnection(URL, USER, PASSWD);
            conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            System.out.println("Connexion Oracle etablie");
            return true;
            
        } catch (SQLException e) {
            System.out.println("Erreur connexion: " + e.getMessage());
            return false;
        }
    }

    private void menuPrincipalClient() {
        while (true) {
            System.out.println("\n--- MENU CLIENT ---");
            System.out.println("1. Consulter catalogue produits");
            System.out.println("2. Consulter catalogue contenants");
            System.out.println("3. Voir producteurs et origines");        
            System.out.println("4. Consulter allergènes produits");  
            System.out.println("5. Produits sur commande");
            System.out.println("6. Voir alertes péremption");
            System.out.println("\n");
            System.out.println("7. Passer une commande");
            System.out.println("8. Payer une commande");
            System.out.println("9. Annuler une commande");
            System.out.println("10. Marquer commande comme recuperee");
            System.out.println("11. Quitter");                         
            System.out.print("Choix (1-11): ");
        
            int choix = scanner.nextInt();
            scanner.nextLine();
        
            switch (choix) {
                case 1: consulterCatalogueProduits(); break;
                case 2: consulterCatalogueContenants(); break;
                case 3: voirProducteursEtOrigines(); break;
                case 4: consulterAllergenesProduits(); break;  
                case 5: consulterProduitsSurCommande(); break;    
                case 6: voirAlertesPeremption(); break;
                case 7: passerCommande(); break;
                case 8: payerCommandeClient(); break;
                case 9: annulerCommandeClient(); break;
                case 10: marquerCommandeRecuperee(); break;  
                case 11: 
                    try { if (conn != null) conn.close(); } catch (SQLException e) {}
                    System.out.println("Au revoir !");
                    return;
                default: System.out.println("Choix invalide");
            }
        }
    }

    private void voirProducteursEtOrigines() {
        System.out.println("\n--- PRODUCTEURS LOCAUX ET ORIGINES ---");
        
        try {
            String sql = "SELECT p.idProducteur, p.nomProducteur, p.prenomProducteur, " +
                        "p.adresseProducteur, p.emailProducteur, " +
                        "LISTAGG(pa.activite, ', ') WITHIN GROUP (ORDER BY pa.activite) as activites, " +
                        "COUNT(prod.idProduit) as nbProduits " +
                        "FROM Producteur p " +
                        "LEFT JOIN ProducteurActivite pa ON p.idProducteur = pa.idProducteur " +
                        "LEFT JOIN Produit prod ON p.idProducteur = prod.idProducteur " +
                        "GROUP BY p.idProducteur, p.nomProducteur, p.prenomProducteur, " +
                        "p.adresseProducteur, p.emailProducteur " +
                        "ORDER BY p.nomProducteur";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            System.out.printf("%-8s %-20s %-15s %-25s %-30s %-20s%n",
                "ID", "NOM", "PRENOM", "ADRESSE", "EMAIL", "ACTIVITES");
            System.out.println("========================================================================================================================");
            
            boolean hasProducteurs = false;
            while (rs.next()) {
                hasProducteurs = true;
                System.out.printf("%-8d %-20s   %-15s     %-25s   %-30s        %-20s%n",
                    rs.getInt("idProducteur"),
                    rs.getString("nomProducteur"),
                    rs.getString("prenomProducteur"),
                    rs.getString("adresseProducteur"),
                    rs.getString("emailProducteur"),
                    rs.getString("activites"));
            }
        
            if (!hasProducteurs) {
                System.out.println("Aucun producteur local enregistré.");
            }
            
            rs.close();
            stmt.close();
            
            System.out.println("\n--- ORIGINE GÉOGRAPHIQUE DES PRODUITS ---");
            String sqlOrigines = "SELECT pr.nomProduit, pr.origineProduit, " +
                            "p.nomProducteur || ' ' || p.prenomProducteur as producteur " +
                            "FROM Produit pr " +
                            "JOIN Producteur p ON pr.idProducteur = p.idProducteur " +
                            "WHERE pr.origineProduit IS NOT NULL " +
                            "ORDER BY pr.origineProduit, pr.nomProduit";
            
            PreparedStatement stmtOrigines = conn.prepareStatement(sqlOrigines);
            ResultSet rsOrigines = stmtOrigines.executeQuery();
            
            System.out.printf("%-25s %-20s %-25s%n", "PRODUIT", "ORIGINE", "PRODUCTEUR");
            System.out.println("=========================================================================");
            
            boolean hasOrigines = false;
            while (rsOrigines.next()) {
                hasOrigines = true;
                System.out.printf("%-25s %-20s %-25s%n",
                    rsOrigines.getString("nomProduit"),
                    rsOrigines.getString("origineProduit"),
                    rsOrigines.getString("producteur"));
            }
            
            if (!hasOrigines) {
                System.out.println("Aucune information d'origine géographique disponible.");
            }
            
            rsOrigines.close();
            stmtOrigines.close();
            
        } catch (SQLException e) {
            System.out.println("Erreur consultation producteurs: " + e.getMessage());
        }
    }

    private void consulterAllergenesProduits() {
        System.out.println("\n--- ALLERGÈNES DANS LES PRODUITS ---");
        
        try {
            System.out.println("\n=== LISTE DES ALLERGÈNES ===");
            String sqlAllergenes = "SELECT nomAllergene FROM Allergene ORDER BY nomAllergene";
            PreparedStatement stmtAllergenes = conn.prepareStatement(sqlAllergenes);
            ResultSet rsAllergenes = stmtAllergenes.executeQuery();
            
            System.out.print("Allergènes référencés: ");
            boolean first = true;
            while (rsAllergenes.next()) {
                if (!first) System.out.print(", ");
                System.out.print(rsAllergenes.getString("nomAllergene"));
                first = false;
            }
            System.out.println();
            rsAllergenes.close();
            stmtAllergenes.close();
        
            System.out.println("\n=== PRODUITS ET LEURS ALLERGÈNES ===");
            String sql = "SELECT p.idProduit, p.nomProduit, p.categorieProduit, " +
                        "LISTAGG(a.nomAllergene, ', ') WITHIN GROUP (ORDER BY a.nomAllergene) as allergenes " +
                        "FROM Produit p " +
                        "LEFT JOIN ProduitComporteAllergene pca ON p.idProduit = pca.idProduit " +
                        "LEFT JOIN Allergene a ON pca.nomAllergene = a.nomAllergene " +
                        "GROUP BY p.idProduit, p.nomProduit, p.categorieProduit " +
                        "HAVING COUNT(pca.nomAllergene) > 0 " +
                        "ORDER BY p.categorieProduit, p.nomProduit";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            System.out.printf("%-6s %-25s %-15s %-30s%n", "ID", "PRODUIT", "CATÉGORIE", "ALLERGÈNES");
            System.out.println("===============================================================================");
            
            boolean hasAllergenes = false;
            while (rs.next()) {
                hasAllergenes = true;
                System.out.printf("%-6d %-25s %-15s %-30s%n",
                    rs.getInt("idProduit"),
                    rs.getString("nomProduit"),
                    rs.getString("categorieProduit"),
                    rs.getString("allergenes"));
            }
            
            if (!hasAllergenes) {
                System.out.println("Aucun allergène déclaré dans les produits.");
            }
            
            rs.close();
            stmt.close();
            
            System.out.println("\n=== PRODUITS SANS ALLERGÈNES DÉCLARÉS ===");
            String sqlSansAllergenes = "SELECT p.idProduit, p.nomProduit, p.categorieProduit " +
                                    "FROM Produit p " +
                                    "WHERE p.idProduit NOT IN (SELECT idProduit FROM ProduitComporteAllergene) " +
                                    "ORDER BY p.categorieProduit, p.nomProduit";
            
            PreparedStatement stmtSans = conn.prepareStatement(sqlSansAllergenes);
            ResultSet rsSans = stmtSans.executeQuery();
            
            System.out.printf("%-6s %-25s %-15s%n", "ID", "PRODUIT", "CATÉGORIE");
            System.out.println("==============================================");
            
            int countSans = 0;
            while (rsSans.next()) {
                countSans++;
                System.out.printf("%-6d %-25s %-15s%n",
                    rsSans.getInt("idProduit"),
                    rsSans.getString("nomProduit"),
                    rsSans.getString("categorieProduit"));
            }
            
            if (countSans > 0) {
                System.out.println("Total produits sans allergènes déclarés: " + countSans);
            }
            
            rsSans.close();
            stmtSans.close();
            
        } catch (SQLException e) {
            System.out.println("Erreur consultation allergènes: " + e.getMessage());
        }
    }

    private void consulterCatalogueContenants() {
        System.out.println("\n--- CATALOGUE CONTENANTS ---");
        
        try {
            String sql = "SELECT c.IDCONTENANT, c.TYPE, c.PRIXC, c.CAPACITE, c.STOCK, " +
                        "CASE WHEN c.REUTILISABLE = 1 THEN 'Oui' ELSE 'Non' END as REUTILISABLE " +
                        "FROM CONTENANT c " +
                        "WHERE c.STOCK > 0 " +
                        "ORDER BY c.TYPE, c.CAPACITE";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            System.out.printf("%-8s %-20s %-10s %-10s %-8s %-12s%n",
                "ID", "TYPE", "PRIX", "CAPACITE", "STOCK", "REUTILISABLE");
            System.out.println("=========================================================================");
            
            boolean hasContenants = false;
            while (rs.next()) {
                hasContenants = true;
                System.out.printf("%-8d %-20s %-10.2f %-10.1f %-8d %-12s%n",
                    rs.getInt("IDCONTENANT"),
                    rs.getString("TYPE"),
                    rs.getDouble("PRIXC"),
                    rs.getDouble("CAPACITE"),
                    rs.getInt("STOCK"),
                    rs.getString("REUTILISABLE"));
            }
            
            if (!hasContenants) {
                System.out.println("Aucun contenant disponible.");
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.out.println("Erreur consultation contenants: " + e.getMessage());
        }
    }

    private void voirAlertesPeremption() {
        System.out.println("\n--- ALERTES PÉREMPTION (7 prochains jours) ---");
        
        try {
            String sql = "SELECT l.IDLOT, p.NOMPRODUIT, l.DATELIMITE, l.TYPEDATE, " +
                        "l.PRIXVENTE as PRIX_ORIGINAL, " +
                        "CASE " +
                        "  WHEN l.DATELIMITE - SYSDATE <= 7 THEN l.PRIXVENTE * 0.7 " +
                        "  ELSE l.PRIXVENTE " +
                        "END as PRIX_ACTUEL, " +
                        "l.QUANTITEDISPONIBLE, " +
                        "ROUND(l.DATELIMITE - SYSDATE) as JOURS_RESTANTS " +
                        "FROM LOT l " +
                        "JOIN PRODUIT p ON l.IDMARCHANDISE = p.IDMARCHANDISE " +
                        "WHERE l.DATELIMITE BETWEEN SYSDATE AND SYSDATE + 7 " +
                        "AND l.QUANTITEDISPONIBLE > 0 " +
                        "ORDER BY l.DATELIMITE";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            System.out.printf("%-6s %-25s %-12s %-6s %-10s %-10s %-10s %-15s%n",
                "LOT", "PRODUIT", "DATE LIMITE", "TYPE", "PRIX ORIG", "PRIX Sugg", "STOCK", "JOURS RESTANT");
            System.out.println("==========================================================================================");
            
            boolean hasAlertes = false;
            while (rs.next()) {
                hasAlertes = true;
                System.out.printf("%-6d %-25s %-12s %-6s %-10.2f %-10.2f %-10.1f %-15d%n",
                    rs.getInt("IDLOT"),
                    rs.getString("NOMPRODUIT"),
                    rs.getDate("DATELIMITE"),
                    rs.getString("TYPEDATE"),
                    rs.getDouble("PRIX_ORIGINAL"),
                    rs.getDouble("PRIX_ACTUEL"),
                    rs.getDouble("QUANTITEDISPONIBLE"),
                    rs.getInt("JOURS_RESTANTS"));
            }
            
            if (!hasAlertes) {
                System.out.println("Aucune alerte de péremption pour les 7 prochains jours.");
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.out.println("Erreur consultation alertes péremption: " + e.getMessage());
        }
    }

    private void consulterProduitsSurCommande() {
        System.out.println("\n--- PRODUITS SUR COMMANDE (AVEC DÉLAIS) ---");
        
        try {
            String sql = "SELECT p.idProduit, p.nomProduit, p.categorieProduit, " +
                        "p.label, " +
                        "pr.nomProducteur || ' ' || pr.prenomProducteur as producteur, " +
                        "CASE " +
                        "  WHEN p.label LIKE 'DELAI_72H%' THEN '3 jours (72h)' " +
                        "  WHEN p.label LIKE 'DELAI_1_SEMAINE%' THEN '1 semaine' " +
                        "  WHEN p.label LIKE 'DELAI_10_JOURS%' THEN '10 jours' " +
                        "  WHEN p.label LIKE 'DELAI_3_JOURS%' THEN '3 jours' " +
                        "  WHEN p.label LIKE 'DELAI_%' THEN " +
                        "    SUBSTR(p.label, 7)" + 
                        "  ELSE 'Délai standard' " +
                        "END as delai " +
                        "FROM Produit p " +
                        "JOIN Producteur pr ON p.idProducteur = pr.idProducteur " +
                        "WHERE p.label LIKE ? " + 
                        "ORDER BY p.categorieProduit, p.nomProduit";
                                        
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, "DELAI_%");
            ResultSet rs = stmt.executeQuery();
            
            System.out.printf("%-6s %-25s %-20s %-15s %-25s%n", 
                "ID", "PRODUIT", "CATÉGORIE", "DÉLAI", "PRODUCTEUR");
            System.out.println("=======================================================================================");
            
            boolean hasProduitsSurCommande = false;
            while (rs.next()) {
                hasProduitsSurCommande = true;
                System.out.printf("%-6d %-25s %-20s %-15s %-25s%n",
                    rs.getInt("idProduit"),
                    rs.getString("nomProduit"),
                    rs.getString("categorieProduit"),
                    rs.getString("delai"),
                    rs.getString("producteur"));
            }
            
            if (!hasProduitsSurCommande) {
                System.out.println(" Tous les produits sont disponibles en stock immédiat !");
                System.out.println("Aucun produit ne nécessite de commande spéciale.");
            } else {
                System.out.println("\n Ces produits sont disponibles SUR COMMANDE.");
                System.out.println("Veuillez prévoir le délai indiqué pour la préparation.");
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.out.println("Erreur consultation produits sur commande: " + e.getMessage());
        }
    }
    
    








private void afficherCatalogueAvecStockReel() {
    try {
        /*
         *   PRODUITS EN VRAC
         */
        System.out.println("\n--- PRODUITS EN VRAC (Stock Réel) ---");

        String sqlVrac =
            "SELECT p.IDPRODUIT, p.IDMARCHANDISE, p.NOMPRODUIT, p.CATEGORIEPRODUIT, pv.PRIXVENTE AS PRIX, " +
            "       NVL(SUM(l.QUANTITEDISPONIBLE), 0) AS STOCK_REEL " +
            "FROM PRODUIT p " +
            "JOIN PRODUITVRAC pv ON p.IDPRODUIT = pv.IDPRODUIT " +
            "LEFT JOIN LOT l ON l.IDMARCHANDISE = p.IDMARCHANDISE " +
            "GROUP BY p.IDPRODUIT, p.IDMARCHANDISE, p.NOMPRODUIT, p.CATEGORIEPRODUIT, pv.PRIXVENTE " +
            "ORDER BY p.CATEGORIEPRODUIT, p.NOMPRODUIT";

        PreparedStatement stmtVrac = conn.prepareStatement(sqlVrac);
        ResultSet rsVrac = stmtVrac.executeQuery();

        System.out.printf("%-6s %-12s %-25s %-15s %-10s %-12s%n",
            "IDPROD", "IDMARCH", "NOM", "CATEGORIE", "PRIX/KG", "STOCK");

        System.out.println("==================================================================");

        while (rsVrac.next()) {
            System.out.printf("%-6d %-12d %-25s %-15s %-10.2f %-12.1f%n",
                rsVrac.getInt("IDPRODUIT"), rsVrac.getInt("IDMARCHANDISE"),
                rsVrac.getString("NOMPRODUIT"), rsVrac.getString("CATEGORIEPRODUIT"),
                rsVrac.getDouble("PRIX"), rsVrac.getDouble("STOCK_REEL"));
        }

        rsVrac.close();
        stmtVrac.close();



        /*
         *   PRODUITS PRE-CONDITIONNES
         */
        System.out.println("\n--- PRODUITS PRE-CONDITIONNES (Stock Réel) ---");

        String sqlPrec =
            "SELECT p.IDPRODUIT, p.IDMARCHANDISE, p.NOMPRODUIT, p.CATEGORIEPRODUIT, " +
            "       prec.POIDSFIXE, prec.PRIXVENTE AS PRIX, " +
            "       NVL(SUM(l.QUANTITEDISPONIBLE), 0) AS STOCK_REEL " +
            "FROM PRODUIT p " +
            "JOIN PRECONDITIONNEMENT prec ON p.IDPRODUIT = prec.IDPRODUIT " +
            "LEFT JOIN LOT l ON l.IDMARCHANDISE = p.IDMARCHANDISE AND l.POIDSFIXE = prec.POIDSFIXE " +
            "GROUP BY p.IDPRODUIT, p.IDMARCHANDISE, p.NOMPRODUIT, p.CATEGORIEPRODUIT, prec.POIDSFIXE, prec.PRIXVENTE " +
            "ORDER BY p.CATEGORIEPRODUIT, p.NOMPRODUIT, prec.POIDSFIXE";

        PreparedStatement stmtPrec = conn.prepareStatement(sqlPrec);
        ResultSet rsPrec = stmtPrec.executeQuery();

        System.out.printf("%-6s %-12s %-25s %-15s %-10s %-10s %-12s%n",
            "IDPROD", "IDMARCH", "NOM", "CATEGORIE", "POIDS", "PRIX", "STOCK");

        System.out.println("=============================================================================");

        while (rsPrec.next()) {

            double poidsFixe = rsPrec.getDouble("POIDSFIXE");
            String poidsAffichage =
                (poidsFixe >= 1 ? String.format("%.1f kg", poidsFixe)
                                : String.format("%.0f g", poidsFixe * 1000));

            System.out.printf("%-6d %-12d %-25s %-15s %-10s %-10.2f %-12.1f%n",
                rsPrec.getInt("IDPRODUIT"), rsPrec.getInt("IDMARCHANDISE"),
                rsPrec.getString("NOMPRODUIT"), rsPrec.getString("CATEGORIEPRODUIT"),
                poidsAffichage, rsPrec.getDouble("PRIX"), rsPrec.getDouble("STOCK_REEL"));
        }

        rsPrec.close();
        stmtPrec.close();


    } catch (SQLException e) {
        System.out.println("Erreur affichage catalogue: " + e.getMessage());
    }
}

    


























    private void consulterCatalogueProduits() {
        System.out.println("\n--- CATALOGUE COMPLET DES PRODUITS ---");
        afficherCatalogueAvecStockReel();
    }



    private boolean verifierStockSuffisantPreconditionne(int idProduit, double poids, int quantiteUnites) {
        try {
            int idMarchandise = getIdMarchandiseFromProduit(idProduit);
            if (idMarchandise == -1) {
                return false;
            }
            
            // Vérifier que le poids existe pour ce produit
            String sqlVerifPoids = "SELECT 1 FROM PRECONDITIONNEMENT WHERE IDPRODUIT = ? AND POIDSFIXE = ?";
            PreparedStatement stmtVerif = conn.prepareStatement(sqlVerifPoids);
            stmtVerif.setInt(1, idProduit);
            stmtVerif.setDouble(2, poids);
            boolean poidsExiste = stmtVerif.executeQuery().next();
            stmtVerif.close();
            
            if (!poidsExiste) {
                return false;
            }
            
            // CHANGEMENT IMPORTANT : Filtrer les lots par poidsFixe
            String sqlStock = "SELECT NVL(SUM(l.QUANTITEDISPONIBLE), 0) as STOCK_UNITES " +
                            "FROM LOT l " +
                            "WHERE l.IDMARCHANDISE = ? AND l.POIDSFIXE = ? " +
                            "AND l.QUANTITEDISPONIBLE > 0";
            
            PreparedStatement stmtStock = conn.prepareStatement(sqlStock);
            stmtStock.setInt(1, idMarchandise);
            stmtStock.setDouble(2, poids);
            ResultSet rsStock = stmtStock.executeQuery();
            
            double stockUnites = 0;
            if (rsStock.next()) {
                stockUnites = rsStock.getDouble("STOCK_UNITES");
            }
            rsStock.close();
            stmtStock.close();
            
            System.out.println("Stock vérification - Produit: " + idProduit + ", Poids: " + poids + 
                            ", Stock unités: " + stockUnites + ", Demandé: " + quantiteUnites);
            
            return stockUnites >= quantiteUnites;
            
        } catch (SQLException e) {
            System.out.println("Erreur vérification stock préconditionné: " + e.getMessage());
            return false;
        }
    }









    private void passerCommande() {
        System.out.println("\n--- NOUVELLE COMMANDE ---");
        
        try {
            System.out.print("Email du client: ");
            String email = scanner.nextLine();
            
            if (!verifierClient(email)) {
                System.out.println("Client non trouve. Creation d'un nouveau client.");
                if (!creerNouveauClient(email)) {
                    return;
                }
            }
            
            int idClient = getIdClientByEmail(email);
            if (idClient == -1) {
                System.out.println("ERREUR: Impossible de trouver l'ID client");
                return;
            }
            
            System.out.println("\n--- MODE DE RECUPERATION ---");
            System.out.println("1. Retrait en boutique");
            System.out.println("2. Livraison à domicile");
            System.out.print("Choix (1-2): ");
            int modeRecup = scanner.nextInt();
            scanner.nextLine();
            
            int idAdresseLivraison = -1;
            if (modeRecup == 2) {
                idAdresseLivraison = gererAdresseLivraison(email);
                if (idAdresseLivraison == -1) {
                    System.out.println("Erreur gestion adresse. Commande annulee.");
                    return;
                }
            }
            
            int idCommande = creerCommandeEnCreation(idClient, modeRecup, idAdresseLivraison);
            if (idCommande == -1) {
                System.out.println("ERREUR creation commande");
                return;
            }
            
            System.out.println("Commande " + idCommande + " creee");
            
            boolean continuer = true;
            int numLigne = 1;
            
            while (continuer) {
                System.out.println("\n--- AJOUT D'UN PRODUIT ---");
                afficherCatalogueAvecStockReel();
                
                System.out.print("\nID du produit a commander (0 pour terminer): ");
                int idProduit = scanner.nextInt();
                scanner.nextLine();
                
                if (idProduit == 0) {
                    continuer = false;
                    continue;
                }
                
                if (!produitExiste(idProduit)) {
                    System.out.println("Produit introuvable");
                    continue;
                }
                
                System.out.print("Poids du conditionnement (0 pour vrac): ");
                double poids = scanner.nextDouble();
                scanner.nextLine();
                
                if (poids == 0) {
                    if (!estProduitVrac(idProduit)) {
                        System.out.println("Ce produit n'est pas disponible en vrac");
                        continue;
                    }
                    
                    System.out.print("Quantite en kg: ");
                    double quantite = scanner.nextDouble();
                    scanner.nextLine();
                    
                    if (quantite <= 0) {
                        System.out.println("ERREUR: La quantite doit etre strictement positive");
                        continue;
                    }
                    
                    if (!verifierStockSuffisant(idProduit, quantite)) {
                        System.out.println("Stock insuffisant");
                        continue;
                    }
                    
                    if (!verifierSaisonnaliteProduit(idProduit)) {
                        continue;
                    }
                    
                    if (ajouterLigneCommandeProduit(idCommande, numLigne, idProduit, quantite)) {
                        System.out.println("Produit vrac ajoute a la commande");
                        numLigne++;
                            
                        proposerEtAjouterContenant(idCommande, numLigne, idProduit);
                        numLigne++;
                    }
                    
                } else {
                    if (!estProduitPreconditionne(idProduit)) {
                        System.out.println("Ce produit n'est pas disponible en pre-conditionne");
                        continue;
                    }
                    
                    if (!poidsExistePourProduit(idProduit, poids)) {
                        System.out.println("Ce poids n'existe pas pour ce produit");
                        continue;
                    }
                    
                    System.out.print("Nombre d'unites: ");
                    int quantiteUnites = scanner.nextInt();
                    scanner.nextLine();
                    
                    if (quantiteUnites <= 0) {
                        System.out.println("ERREUR: Le nombre d'unites doit etre strictement positif");
                        continue;
                    }
                    
                    if (!verifierStockSuffisantPreconditionne(idProduit, poids, quantiteUnites)) {
                        System.out.println("Stock insuffisant pour ce conditionnement ");
                        continue;
                    }

                    
                    if (!verifierSaisonnaliteProduit(idProduit)) {
                        continue;
                    }
                    
                    if (ajouterLigneCommandeProduitPreconditionne(idCommande, numLigne, idProduit, poids, quantiteUnites)) {
                        System.out.println("Produit pre-conditionne ajoute a la commande");
                        numLigne++;
                    }
                }
            }
        
            if (numLigne == 1) {
                supprimerCommandeVide(idCommande);
                System.out.println("Commande annulee (aucun produit)");
                return;
            }
            
            double montantTotal = calculerMontantCommande(idCommande);

            try {
                String sqlUpdatePrix = "UPDATE COMMANDE SET TOTALPRIX = ? WHERE IDCOMMANDE = ?";
                PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdatePrix);
                stmtUpdate.setDouble(1, montantTotal);
                stmtUpdate.setInt(2, idCommande);
                stmtUpdate.executeUpdate();
                stmtUpdate.close();
            } catch (SQLException e) {
                System.out.println("Erreur mise à jour prix: " + e.getMessage());
            }

            System.out.printf("\nMontant total: %.2f euros%n", montantTotal);

            System.out.println("\n--- FINALISATION DE LA COMMANDE ---");
            System.out.println("La commande est maintenant en statut 'En creation'");
            System.out.println("Veuillez proceder au paiement pour la passer en 'En préparation'");

        } catch (Exception e) {
            System.out.println("Erreur lors de la commande: " + e.getMessage());
        }
    }

    private void supprimerCommandeVide(int idCommande) {
        try {
            String sqlDeleteLignes = "DELETE FROM LIGNECOMMANDE WHERE IDCOMMANDE = ?";
            PreparedStatement stmtDeleteLignes = conn.prepareStatement(sqlDeleteLignes);
            stmtDeleteLignes.setInt(1, idCommande);
            stmtDeleteLignes.executeUpdate();
            stmtDeleteLignes.close();
            
            String sqlDeleteCommande = "DELETE FROM COMMANDE WHERE IDCOMMANDE = ?";
            PreparedStatement stmtDeleteCommande = conn.prepareStatement(sqlDeleteCommande);
            stmtDeleteCommande.setInt(1, idCommande);
            stmtDeleteCommande.executeUpdate();
            stmtDeleteCommande.close();
            
        } catch (SQLException e) {
            System.out.println("Erreur suppression commande vide: " + e.getMessage());
        }
    }
    
    












    private void payerCommandeClient() {
        System.out.println("\n--- PAIEMENT D'UNE COMMANDE ---");
        
        try {
            String sqlCommandes = "SELECT c.IDCOMMANDE, c.IDCLIENT, cl.NOMCLIENT, cl.PRENOMCLIENT, c.DATECOMMANDE, c.TOTALPRIX, c.MODERECUPERATION " +
                                "FROM COMMANDE c " +
                                "JOIN CLIENT cl ON c.IDCLIENT = cl.IDCLIENT " +
                                "WHERE c.STATUT = 'En creation' " +
                                "ORDER BY c.DATECOMMANDE";
            
            PreparedStatement stmt = conn.prepareStatement(sqlCommandes);
            ResultSet rs = stmt.executeQuery();
            
            System.out.println("Commandes en attente de paiement:");
            System.out.printf("%-8s %-15s %-20s %-15s %-10s %-15s%n", 
                "ID", "CLIENT", "NOM", "DATE", "MONTANT", "LIVRAISON");
            System.out.println("==========================================================================");
            
            boolean hasCommandes = false;
            while (rs.next()) {
                hasCommandes = true;
                String modeLivraison = rs.getString("MODERECUPERATION");
                String livraisonAffichage = "En boutique";
                if ("Livraison à domicile".equals(modeLivraison)) {
                    livraisonAffichage = "Livraison";
                }
                
                System.out.printf("%-8d %-15d %-20s %-15s %-10.2f %-15s%n",
                    rs.getInt("IDCOMMANDE"),
                    rs.getInt("IDCLIENT"),
                    rs.getString("PRENOMCLIENT") + " " + rs.getString("NOMCLIENT"),
                    rs.getDate("DATECOMMANDE"),
                    rs.getDouble("TOTALPRIX"),
                    livraisonAffichage);
            }
            rs.close();
            stmt.close();
        
            if (!hasCommandes) {
                System.out.println("Aucune commande en attente de paiement.");
                return;
            }
            
            System.out.print("\nID de la commande a payer: ");
            int idCommande = scanner.nextInt();
            scanner.nextLine();
            
            String sqlVerif = "SELECT STATUT, MODERECUPERATION FROM COMMANDE WHERE IDCOMMANDE = ?";
            PreparedStatement stmtVerif = conn.prepareStatement(sqlVerif);
            stmtVerif.setInt(1, idCommande);
            ResultSet rsVerif = stmtVerif.executeQuery();
            
            if (!rsVerif.next()) {
                System.out.println("Commande non trouvee.");
                rsVerif.close();
                stmtVerif.close();
                return;
            }
        
            String statut = rsVerif.getString("STATUT");
            String modeRecupExistante = rsVerif.getString("MODERECUPERATION");
            rsVerif.close();
            stmtVerif.close();
            
            if (!"En creation".equals(statut)) {
                System.out.println("Cette commande n'est pas en attente de paiement. Statut: " + statut);
                return;
            }
            
            System.out.println("\n--- MODE DE PAIEMENT ---");
            System.out.println("1. Paiement en ligne (Carte bancaire)");
            System.out.println("2. Paiement en boutique");
            System.out.print("Choix (1-2): ");
            int modePaiement = scanner.nextInt();
            scanner.nextLine();
            
            String modeRecupFinal = modeRecupExistante;
            boolean modeRecupDejaChoisi = "Livraison à domicile".equals(modeRecupExistante) || "En boutique".equals(modeRecupExistante);
            
            if (!modeRecupDejaChoisi) {
                System.out.println("\n--- MODE DE RECUPERATION ---");
                System.out.println("1. Retrait en boutique");
                System.out.println("2. Livraison à domicile");
                System.out.print("Choix (1-2): ");
                int modeRecup = scanner.nextInt();
                scanner.nextLine();
                modeRecupFinal = (modeRecup == 1) ? "En boutique" : "Livraison à domicile";
            } else {
                System.out.println("\nMode de recuperation deja choisi: " + modeRecupExistante);
            }
        
            double fraisLivraison = 0;
            if ("Livraison à domicile".equals(modeRecupFinal)) {
                fraisLivraison = calculerFraisLivraison(idCommande);
                System.out.printf("Frais de livraison: %.2f euros%n", fraisLivraison);
            }
            
            double montantProduits = calculerMontantCommande(idCommande);
            double montantTotal = montantProduits + fraisLivraison;
            
            System.out.println("\n--- RECAPITULATIF DE PAIEMENT ---");
            System.out.printf("Montant produits: %.2f euros%n", montantProduits);
            if (fraisLivraison > 0) {
                System.out.printf("Frais de livraison: %.2f euros%n", fraisLivraison);
            }
            System.out.printf("MONTANT TOTAL A PAYER: %.2f euros%n", montantTotal);
            
            System.out.print("Confirmer le paiement? (oui/non): ");
            String confirmation = scanner.nextLine();
            
            if ("oui".equalsIgnoreCase(confirmation)) {
                String modePaiementStr = (modePaiement == 1) ? "En ligne" : "En boutique";
                
                // Mettre à jour le statut en "En préparation" - stock reste disponible
                String sqlUpdate = "UPDATE COMMANDE SET STATUT = 'En préparation', MODEPAIEMENT = ?, MODERECUPERATION = ?, TOTALPRIX = ? " +
                                "WHERE IDCOMMANDE = ?";
                
                PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
                stmtUpdate.setString(1, modePaiementStr);
                stmtUpdate.setString(2, modeRecupFinal);
                stmtUpdate.setDouble(3, montantTotal);
                stmtUpdate.setInt(4, idCommande);
                
                try {
                    int rows = stmtUpdate.executeUpdate();
                    stmtUpdate.close();
                    
                    if (rows > 0) {
                        System.out.println(" Paiement effectue avec succes !");
                        System.out.println(" Commande passee en préparation.");
                        System.out.println(" Mode de recuperation: " + modeRecupFinal);
                        System.out.println(" Mode de paiement: " + modePaiementStr);
                        System.out.println(" Montant total: " + montantTotal + " euros");
                        System.out.println(" Vous pouvez encore annuler la commande tant qu'elle n'est pas passee en 'Prete'");
                        
                        if ("Livraison à domicile".equals(modeRecupFinal)) {
                            afficherDetailsLivraison(idCommande);
                        }
                    } else {
                        System.out.println("Erreur: Aucune commande mise a jour.");
                    }
                } catch (SQLException e) {
                    if (e.getMessage().contains("ORA-02290")) {
                        System.out.println(" ERREUR: Violation de contrainte CHECK.");
                        System.out.println("Les valeurs doivent etre parmi celles autorisees:");
                        System.out.println("- STATUT: 'En préparation', 'Prete', 'En livraison', 'Recuperee', 'Livree', 'Annulee'");
                        System.out.println("- MODEPAIEMENT: 'En ligne', 'En boutique'");
                        System.out.println("- MODERECUPERATION: 'En boutique', 'Livraison à domicile'");
                    } else {
                        System.out.println("Erreur lors du paiement: " + e.getMessage());
                    }
                }
            } else {
                System.out.println("Paiement annule");
            }
        
        } catch (SQLException e) {
            System.out.println("Erreur paiement: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void annulerCommandeClient() {
        System.out.println("\n--- ANNULATION D'UNE COMMANDE ---");
        
        try {
            String sqlCommandes = "SELECT c.IDCOMMANDE, c.IDCLIENT, cl.NOMCLIENT, cl.PRENOMCLIENT, c.DATECOMMANDE, c.STATUT " +
                                "FROM COMMANDE c " +
                                "JOIN CLIENT cl ON c.IDCLIENT = cl.IDCLIENT " +
                                "WHERE c.STATUT = 'En préparation' " +
                                "ORDER BY c.DATECOMMANDE";
            
            PreparedStatement stmt = conn.prepareStatement(sqlCommandes);
            ResultSet rs = stmt.executeQuery();
            
            System.out.println("Commandes annulables (En préparation):");
            System.out.printf("%-8s %-15s %-20s %-15s %-15s%n", "ID", "CLIENT", "NOM", "DATE", "STATUT");
            System.out.println("=================================================================");
            
            boolean hasCommandes = false;
            while (rs.next()) {
                hasCommandes = true;
                System.out.printf("%-8d %-15d %-20s %-15s %-15s%n",
                    rs.getInt("IDCOMMANDE"),
                    rs.getInt("IDCLIENT"),
                    rs.getString("PRENOMCLIENT") + " " + rs.getString("NOMCLIENT"),
                    rs.getDate("DATECOMMANDE"),
                    rs.getString("STATUT"));
            }
            rs.close();
            stmt.close();
            
            if (!hasCommandes) {
                System.out.println("Aucune commande annulable.");
                return;
            }
            
            System.out.print("\nID de la commande a annuler: ");
            int idCommande = scanner.nextInt();
            scanner.nextLine();
            
            System.out.print("Confirmer l'annulation? (oui/non): ");
            String confirmation = scanner.nextLine();
            
            if ("oui".equalsIgnoreCase(confirmation)) {
                annulerCommande(idCommande);
                System.out.println("Commande " + idCommande + " annulee avec succes");
            }
            
        } catch (SQLException e) {
            System.out.println("Erreur annulation: " + e.getMessage());
        }
    }

    private void annulerCommande(int idCommande) {
        try {
            conn.setAutoCommit(false);
            
            // Supprimer les lignes de commande
            String sqlDeleteLignes = "DELETE FROM LIGNECOMMANDE WHERE IDCOMMANDE = ?";
            PreparedStatement stmtDeleteLignes = conn.prepareStatement(sqlDeleteLignes);
            stmtDeleteLignes.setInt(1, idCommande);
            stmtDeleteLignes.executeUpdate();
            stmtDeleteLignes.close();
            
            // Marquer la commande comme annulée
            String sqlUpdate = "UPDATE COMMANDE SET STATUT = 'Annulee' WHERE IDCOMMANDE = ?";
            PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
            stmtUpdate.setInt(1, idCommande);
            stmtUpdate.executeUpdate();
            stmtUpdate.close();
            
            conn.commit();
            
            System.out.println("Commande " + idCommande + " annulee (stock non affecte car pas encore deduit)");
            
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {}
            System.out.println("Erreur annulation commande: " + e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ex) {}
        }
    }

    // NOUVELLE MÉTHODE : Pour l'épicier - annulation même après "Prete"
    private void annulerCommandeEpicier(int idCommande) {
        try {
            conn.setAutoCommit(false);
            
            // Vérifier que la commande n'est pas déjà récupérée/livrée
            String sqlVerif = "SELECT STATUT FROM COMMANDE WHERE IDCOMMANDE = ?";
            PreparedStatement stmtVerif = conn.prepareStatement(sqlVerif);
            stmtVerif.setInt(1, idCommande);
            ResultSet rs = stmtVerif.executeQuery();
            
            if (!rs.next()) {
                System.out.println("Commande non trouvee.");
                rs.close();
                stmtVerif.close();
                return;
            }
            
            String statut = rs.getString("STATUT");
            rs.close();
            stmtVerif.close();
            
            if ("Recuperee".equals(statut) || "Livree".equals(statut)) {
                System.out.println("Impossible d'annuler une commande deja recuperee/livree.");
                return;
            }
            
            // Si la commande est "Prete" ou "En livraison", retourner le stock
            if ("Prete".equals(statut) || "En livraison".equals(statut)) {
                retournerStockCommande(idCommande);
            }
            
            // Marquer la commande comme annulée
            String sqlUpdate = "UPDATE COMMANDE SET STATUT = 'Annulee' WHERE IDCOMMANDE = ?";
            PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
            stmtUpdate.setInt(1, idCommande);
            stmtUpdate.executeUpdate();
            stmtUpdate.close();
            
            conn.commit();
            
            System.out.println("Commande " + idCommande + " annulee par l'epicier");
            if ("Prete".equals(statut) || "En livraison".equals(statut)) {
                System.out.println("Stock retourne dans les lots");
            }
            
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {}
            System.out.println("Erreur annulation commande epicier: " + e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ex) {}
        }
    }

    // NOUVELLE MÉTHODE : Retourner le stock quand l'épicier annule après "Prete"
    private void retournerStockCommande(int idCommande) {
        try {
            String sqlLignes = "SELECT lc.IDMARCHANDISE, lc.QUANTITE " +
                             "FROM LIGNECOMMANDE lc " +
                             "WHERE lc.IDCOMMANDE = ?";
            
            PreparedStatement stmt = conn.prepareStatement(sqlLignes);
            stmt.setInt(1, idCommande);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                int idMarchandise = rs.getInt("IDMARCHANDISE");
                double quantite = rs.getDouble("QUANTITE");
                retournerStockLots(idMarchandise, quantite);
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.out.println("Erreur retour stock commande: " + e.getMessage());
        }
    }


    private void retournerStockLots(int idMarchandise, double quantite) {
        try {
            // Récupérer le poids du préconditionnement si c'est un produit préconditionné
            String sqlPoids = "SELECT prec.POIDSFIXE " +
                            "FROM PRECONDITIONNEMENT prec " +
                            "JOIN PRODUIT p ON prec.IDPRODUIT = p.IDPRODUIT " +
                            "WHERE p.IDMARCHANDISE = ? AND ROWNUM = 1";
            
            PreparedStatement stmtPoids = conn.prepareStatement(sqlPoids);
            stmtPoids.setInt(1, idMarchandise);
            ResultSet rsPoids = stmtPoids.executeQuery();
            
            Double poidsFixe = null;
            if (rsPoids.next()) {
                poidsFixe = rsPoids.getDouble("POIDSFIXE");
            }
            rsPoids.close();
            stmtPoids.close();
            
            double quantiteARetourner = quantite;
            
            // Retourner le stock dans les lots
            String sqlLots;
            if (poidsFixe != null) {
                // Préconditionnement - filtrer par poids
                sqlLots = "SELECT IDLOT, QUANTITEDISPONIBLE FROM LOT " +
                        "WHERE IDMARCHANDISE = ? AND POIDSFIXE = ? " +
                        "ORDER BY DATERECEPTION DESC";
            } else {
                // Vrac
                sqlLots = "SELECT IDLOT, QUANTITEDISPONIBLE FROM LOT " +
                        "WHERE IDMARCHANDISE = ? " +
                        "ORDER BY DATERECEPTION DESC";
            }
            
            PreparedStatement stmtLots = conn.prepareStatement(sqlLots);
            stmtLots.setInt(1, idMarchandise);
            if (poidsFixe != null) {
                stmtLots.setDouble(2, poidsFixe);
            }
            ResultSet rs = stmtLots.executeQuery();
            
            while (rs.next() && quantiteARetourner > 0) {
                int idLot = rs.getInt("IDLOT");
                
                String sqlUpdate;
                if (poidsFixe != null) {
                    sqlUpdate = "UPDATE LOT SET QUANTITEDISPONIBLE = QUANTITEDISPONIBLE + ? " +
                            "WHERE IDLOT = ? AND IDMARCHANDISE = ? AND POIDSFIXE = ?";
                } else {
                    sqlUpdate = "UPDATE LOT SET QUANTITEDISPONIBLE = QUANTITEDISPONIBLE + ? " +
                            "WHERE IDLOT = ? AND IDMARCHANDISE = ?";
                }
                
                PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
                stmtUpdate.setDouble(1, quantiteARetourner);
                stmtUpdate.setInt(2, idLot);
                stmtUpdate.setInt(3, idMarchandise);
                if (poidsFixe != null) {
                    stmtUpdate.setDouble(4, poidsFixe);
                }
                stmtUpdate.executeUpdate();
                stmtUpdate.close();
                
                quantiteARetourner = 0;
            }
            
            rs.close();
            stmtLots.close();
            
        } catch (SQLException e) {
            System.out.println("Erreur retour stock lots: " + e.getMessage());
        }
    }
            

    private void marquerCommandeRecuperee() {
        System.out.println("\n--- RECUPERATION COMMANDE ---");
        
        try {
            String sqlCommandes = "SELECT c.IDCOMMANDE, c.IDCLIENT, cl.NOMCLIENT, cl.PRENOMCLIENT, c.DATECOMMANDE, c.STATUT, c.MODERECUPERATION " +
                                "FROM COMMANDE c " +
                                "JOIN CLIENT cl ON c.IDCLIENT = cl.IDCLIENT " +
                                "WHERE c.STATUT IN ('Prete' , 'En livraison') " +
                                "ORDER BY c.DATECOMMANDE";
            
            PreparedStatement stmt = conn.prepareStatement(sqlCommandes);
            ResultSet rs = stmt.executeQuery();
            
            System.out.println("Commandes pretes a recuperer:");
            System.out.printf("%-8s %-15s %-20s %-15s %-15s %-20s%n", "ID", "CLIENT", "NOM", "DATE", "STATUT", "MODE RECUP");
            System.out.println("==================================================================================");
            
            boolean hasCommandes = false;
            while (rs.next()) {
                hasCommandes = true;
                System.out.printf("%-8d %-15d %-20s %-15s %-15s %-20s%n",
                    rs.getInt("IDCOMMANDE"),
                    rs.getInt("IDCLIENT"),
                    rs.getString("PRENOMCLIENT") + " " + rs.getString("NOMCLIENT"),
                    rs.getDate("DATECOMMANDE"),
                    rs.getString("STATUT"),
                    rs.getString("MODERECUPERATION"));
            }
            rs.close();
            stmt.close();
            
            if (!hasCommandes) {
                System.out.println("Aucune commande prete a recuperer.");
                return;
            }
            
            System.out.print("\nID de la commande recuperee: ");
            int idCommande = scanner.nextInt();
            scanner.nextLine();
            
            String sqlMode = "SELECT MODERECUPERATION FROM COMMANDE WHERE IDCOMMANDE = ?";
            PreparedStatement stmtMode = conn.prepareStatement(sqlMode);
            stmtMode.setInt(1, idCommande);
            ResultSet rsMode = stmtMode.executeQuery();
            
            String statutFinal = "Recuperee";
            if (rsMode.next()) {
                if ("Livraison à domicile".equals(rsMode.getString("MODERECUPERATION"))) {
                    statutFinal = "Livree";
                }
            }
            rsMode.close();
            stmtMode.close();
            
            String sqlUpdate = "UPDATE COMMANDE SET STATUT = ? WHERE IDCOMMANDE = ?";
            PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
            stmtUpdate.setString(1, statutFinal);
            stmtUpdate.setInt(2, idCommande);
            int rows = stmtUpdate.executeUpdate();
            stmtUpdate.close();
            
            if (rows > 0) {
                System.out.println("Commande " + idCommande + " marquee comme " + statutFinal);
            } else {
                System.out.println("Commande non trouvee ou deja recuperee");
            }
            
        } catch (SQLException e) {
            System.out.println("Erreur recuperation commande: " + e.getMessage());
        }
    }

    // NOUVELLE MÉTHODE : Pour passer une commande en "Prete" (déduction stock)
    private void marquerCommandePrete(int idCommande) {
        try {
            conn.setAutoCommit(false);
            
            // Déduire le stock des lots
            deduireStockCommande(idCommande);
            
            // Mettre à jour le statut
            String sqlUpdate = "UPDATE COMMANDE SET STATUT = 'Prete' WHERE IDCOMMANDE = ?";
            PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
            stmtUpdate.setInt(1, idCommande);
            stmtUpdate.executeUpdate();
            stmtUpdate.close();
            
            conn.commit();
            
            System.out.println("Commande " + idCommande + " marquee comme Prete - Stock deduit");
            
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {}
            System.out.println("Erreur marquage commande prete: " + e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ex) {}
        }
    }


    private void deduireStockCommande(int idCommande) {
        try {
            // Récupérer les lignes de commande avec les informations de préconditionnement
            String sqlLignes = "SELECT lc.IDMARCHANDISE, lc.QUANTITE, " +
                            "       p.IDPRODUIT, prec.POIDSFIXE " +
                            "FROM LIGNECOMMANDE lc " +
                            "LEFT JOIN PRODUIT p ON lc.IDMARCHANDISE = p.IDMARCHANDISE " +
                            "LEFT JOIN PRECONDITIONNEMENT prec ON p.IDPRODUIT = prec.IDPRODUIT " +
                            "WHERE lc.IDCOMMANDE = ?";
            
            PreparedStatement stmt = conn.prepareStatement(sqlLignes);
            stmt.setInt(1, idCommande);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                int idMarchandise = rs.getInt("IDMARCHANDISE");
                double quantite = rs.getDouble("QUANTITE");
                Double poidsFixe = rs.getObject("POIDSFIXE") != null ? rs.getDouble("POIDSFIXE") : null;
                
                if (poidsFixe != null) {
                    // C'est un préconditionnement - utiliser la nouvelle méthode avec poids
                    deduireStockLots(idMarchandise, poidsFixe, quantite);
                } else {
                    // C'est un produit vrac - utiliser l'ancienne méthode (sans poids)
                    deduireStockLotsVrac(idMarchandise, quantite);
                }
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.out.println("Erreur deduction stock commande: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }




    

    private void deduireStockLotsVrac(int idMarchandise, double quantite) {
        try {
            conn.setAutoCommit(false);
            
            double quantiteADeduire = quantite;
            
            // Ancienne méthode sans filtre par poids (pour vrac)
            String sqlLots = "SELECT IDLOT, QUANTITEDISPONIBLE FROM LOT " +
                        "WHERE IDMARCHANDISE = ? AND QUANTITEDISPONIBLE > 0 " +
                        "ORDER BY DATERECEPTION " +
                        "FOR UPDATE";
            
            PreparedStatement stmtLots = conn.prepareStatement(sqlLots);
            stmtLots.setInt(1, idMarchandise);
            ResultSet rs = stmtLots.executeQuery();
            
            while (rs.next() && quantiteADeduire > 0) {
                int idLot = rs.getInt("IDLOT");
                double quantiteDispo = rs.getDouble("QUANTITEDISPONIBLE");
                
                double quantiteDeduite = Math.min(quantiteADeduire, quantiteDispo);
                
                String sqlUpdate = "UPDATE LOT SET QUANTITEDISPONIBLE = QUANTITEDISPONIBLE - ? " +
                                "WHERE IDLOT = ? AND IDMARCHANDISE = ?";
                PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
                stmtUpdate.setDouble(1, quantiteDeduite);
                stmtUpdate.setInt(2, idLot);
                stmtUpdate.setInt(3, idMarchandise);
                stmtUpdate.executeUpdate();
                stmtUpdate.close();
                
                quantiteADeduire -= quantiteDeduite;
            }
            
            rs.close();
            stmtLots.close();
            
            if (quantiteADeduire > 0) {
                throw new SQLException("Stock insuffisant pour la deduction");
            }
            
            conn.commit();
            
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {}
            System.out.println("Erreur deduction stock lots vrac: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private void deduireStockLots(int idMarchandise, double poids, double quantite) {
        try {
            conn.setAutoCommit(false);
            
            double quantiteADeduire = quantite;
            
            // CHANGEMENT : Ajouter le filtre par poidsFixe
            String sqlLots = "SELECT IDLOT, QUANTITEDISPONIBLE FROM LOT " +
                        "WHERE IDMARCHANDISE = ? AND POIDSFIXE = ? AND QUANTITEDISPONIBLE > 0 " +
                        "ORDER BY DATERECEPTION " +
                        "FOR UPDATE";
            
            PreparedStatement stmtLots = conn.prepareStatement(sqlLots);
            stmtLots.setInt(1, idMarchandise);
            stmtLots.setDouble(2, poids);
            ResultSet rs = stmtLots.executeQuery();
            
            while (rs.next() && quantiteADeduire > 0) {
                int idLot = rs.getInt("IDLOT");
                double quantiteDispo = rs.getDouble("QUANTITEDISPONIBLE");
                
                double quantiteDeduite = Math.min(quantiteADeduire, quantiteDispo);
                
                String sqlUpdate = "UPDATE LOT SET QUANTITEDISPONIBLE = QUANTITEDISPONIBLE - ? " +
                                "WHERE IDLOT = ? AND IDMARCHANDISE = ? AND POIDSFIXE = ?";
                PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
                stmtUpdate.setDouble(1, quantiteDeduite);
                stmtUpdate.setInt(2, idLot);
                stmtUpdate.setInt(3, idMarchandise);
                stmtUpdate.setDouble(4, poids);
                stmtUpdate.executeUpdate();
                stmtUpdate.close();
                
                quantiteADeduire -= quantiteDeduite;
            }
            
            rs.close();
            stmtLots.close();
            
            if (quantiteADeduire > 0) {
                throw new SQLException("Stock insuffisant pour la deduction");
            }
            
            conn.commit();
            
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {}
            System.out.println("Erreur deduction stock lots: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }






    private void afficherDetailsLivraison(int idCommande) {
        try {
            String sql = "SELECT a.PAYS, a.VILLE, a.RUE, a.CODEPOSTALE, a.DISTANCEBOUTIQUE " +
                       "FROM ADRESSE a " +
                       "JOIN ADRESSECLIENT ac ON a.IDADRESSE = ac.IDADRESSE " +
                       "JOIN CLIENT c ON ac.EMAILCLIENT = c.EMAILCLIENT " +
                       "JOIN COMMANDE cmd ON c.IDCLIENT = cmd.IDCLIENT " +
                       "WHERE cmd.IDCOMMANDE = ?";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idCommande);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                System.out.println("\n--- DETAILS LIVRAISON ---");
                System.out.println(" Adresse de livraison:");
                System.out.println("   " + rs.getString("RUE"));
                System.out.println("   " + rs.getInt("CODEPOSTALE") + " " + rs.getString("VILLE"));
                System.out.println("   " + rs.getString("PAYS"));
                System.out.printf("   Distance: %.1f km%n", rs.getDouble("DISTANCEBOUTIQUE"));
                
                double distance = rs.getDouble("DISTANCEBOUTIQUE");
                int delaiJours = (int) Math.ceil(distance / 50);
                if (delaiJours < 1) delaiJours = 1;
                
                System.out.println(" Delai de livraison estime: " + delaiJours + " jour(s)");
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.out.println("Erreur affichage details livraison: " + e.getMessage());
        }
    }

    private boolean verifierClient(String email) {
        try {
            String sql = "SELECT NOMCLIENT, PRENOMCLIENT, IDCLIENT FROM CLIENT WHERE EMAILCLIENT = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            boolean existe = rs.next();
            if (existe) {
                System.out.println("Client trouve: " + rs.getString("PRENOMCLIENT") + " " + rs.getString("NOMCLIENT") +
                                 " (ID: " + rs.getInt("IDCLIENT") + ")");
            }
            
            rs.close();
            stmt.close();
            return existe;
            
        } catch (SQLException e) {
            System.out.println("Erreur verification client: " + e.getMessage());
            return false;
        }
    }

    private boolean creerNouveauClient(String email) {
        try {
            System.out.print("Nom: ");
            String nom = scanner.nextLine();
            System.out.print("Prenom: ");
            String prenom = scanner.nextLine();
            System.out.print("Telephone: ");
            String telephone = scanner.nextLine();
            System.out.print("Supprimer vos donnees personnelles apres la commande? (1=Oui, 0=Non): ");
            int permissionOublie = scanner.nextInt();
            scanner.nextLine();

            String sqlClientId = "INSERT INTO CLIENTID (IDCLIENT) VALUES ((SELECT NVL(MAX(IDCLIENT), 0) + 1 FROM CLIENTID))";
            PreparedStatement stmtId = conn.prepareStatement(sqlClientId);
            stmtId.executeUpdate();
            stmtId.close();

            String sqlGetId = "SELECT MAX(IDCLIENT) as NOUVEAUID FROM CLIENTID";
            PreparedStatement stmtGetId = conn.prepareStatement(sqlGetId);
            ResultSet rs = stmtGetId.executeQuery();
            int nouveauId = 1;
            if (rs.next()) {
                nouveauId = rs.getInt("NOUVEAUID");
            }
            rs.close();
            stmtGetId.close();

            String sqlClient = "INSERT INTO CLIENT (EMAILCLIENT, IDCLIENT, NOMCLIENT, PRENOMCLIENT, TELEPHONE, PERMISSIONOUBLIE) " +
                             "VALUES (?, ?, ?, ?, ?, ?)";
            
            PreparedStatement stmtClient = conn.prepareStatement(sqlClient);
            stmtClient.setString(1, email);
            stmtClient.setInt(2, nouveauId);
            stmtClient.setString(3, nom);
            stmtClient.setString(4, prenom);
            stmtClient.setString(5, telephone);
            stmtClient.setInt(6, permissionOublie);

            int rowsInserted = stmtClient.executeUpdate();
            stmtClient.close();

            if (rowsInserted > 0) {
                System.out.println("Nouveau client cree avec succes !");
                System.out.println("ID Client: " + nouveauId);
                return true;
            } else {
                System.out.println("Erreur lors de la creation du client");
                return false;
            }
            
        } catch (SQLException e) {
            System.out.println("Erreur creation client: " + e.getMessage());
            return false;
        }
    }

    private int getIdClientByEmail(String email) {
        try {
            String sql = "SELECT IDCLIENT FROM CLIENT WHERE EMAILCLIENT = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            int idClient = -1;
            if (rs.next()) {
                idClient = rs.getInt("IDCLIENT");
            }
            
            rs.close();
            stmt.close();
            return idClient;
            
        } catch (SQLException e) {
            System.out.println("Erreur recuperation ID client: " + e.getMessage());
            return -1;
        }
    }

    private int creerCommandeEnCreation(int idClient, int modeRecup, int idAdresse) {
        try {
            int idCommande = genererNouvelIdCommande();
            
            String modeRecupStr = (modeRecup == 1) ? "En boutique" : "Livraison à domicile";
            String modePaiementInitial = "En ligne";
             
            String sql = "INSERT INTO COMMANDE (IDCOMMANDE, IDCLIENT, DATECOMMANDE, HEURE, STATUT, MODEPAIEMENT, MODERECUPERATION, TOTALPRIX) " +
                       "VALUES (?, ?, SYSDATE, EXTRACT(HOUR FROM SYSTIMESTAMP), 'En creation', ?, ?, 0)";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idCommande);
            stmt.setInt(2, idClient);
            stmt.setString(3, modePaiementInitial);
            stmt.setString(4, modeRecupStr);
            stmt.executeUpdate();
            stmt.close();
            
            System.out.println("Commande " + idCommande + " creee avec succes (Statut: En creation)");
            System.out.println("Mode recuperation: " + modeRecupStr);
            if (modeRecup == 2) {
                System.out.println("Adresse de livraison: ID " + idAdresse);
            }
            
            return idCommande;
            
        } catch (SQLException e) {
            System.out.println("ERREUR creation commande: " + e.getMessage());
            return -1;
        }
    }

    private int genererNouvelIdCommande() throws SQLException {
        String sql = "SELECT NVL(MAX(IDCOMMANDE), 0) + 1 as NOUVEAU_ID FROM COMMANDE";
        PreparedStatement stmt = conn.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();
        int nouvelId = 1;
        if (rs.next()) {
            nouvelId = rs.getInt("NOUVEAU_ID");
        }
        rs.close();
        stmt.close();
        return nouvelId;
    }

    private boolean verifierStockSuffisant(int idProduit, double quantite) {
        try {
            int idMarchandise = getIdMarchandiseFromProduit(idProduit);
            
            String sql = "SELECT NVL(SUM(QUANTITEDISPONIBLE), 0) as STOCK " +
                    "FROM LOT WHERE IDMARCHANDISE = ?";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idMarchandise);
            ResultSet rs = stmt.executeQuery();
            
            double stock = 0;
            if (rs.next()) {
                stock = rs.getDouble("STOCK");
            }
            
            rs.close();
            stmt.close();
            return stock >= quantite;
            
        } catch (SQLException e) {
            System.out.println("Erreur vérification stock: " + e.getMessage());
            return false;
        }
    }

    private boolean produitExiste(int idProduit) {
        try {
            String sql = "SELECT 1 FROM PRODUIT WHERE IDPRODUIT = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idProduit);
            ResultSet rs = stmt.executeQuery();
            boolean existe = rs.next();
            rs.close();
            stmt.close();
            return existe;
        } catch (SQLException e) {
            System.out.println("Erreur verification produit: " + e.getMessage());
            return false;
        }
    }

    private boolean estProduitVrac(int idProduit) {
        try {
            String sql = "SELECT 1 FROM PRODUITVRAC WHERE IDPRODUIT = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idProduit);
            ResultSet rs = stmt.executeQuery();
            boolean estVrac = rs.next();
            rs.close();
            stmt.close();
            return estVrac;
        } catch (SQLException e) {
            System.out.println("Erreur verification type produit: " + e.getMessage());
            return false;
        }
    }

    private boolean estProduitPreconditionne(int idProduit) {
        try {
            String sql = "SELECT 1 FROM PRODUITPREC WHERE IDPRODUIT = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idProduit);
            ResultSet rs = stmt.executeQuery();
            boolean estPrec = rs.next();
            rs.close();
            stmt.close();
            return estPrec;
        } catch (SQLException e) {
            System.out.println("Erreur verification produit pre-conditionne: " + e.getMessage());
            return false;
        }
    }

    private boolean poidsExistePourProduit(int idProduit, double poids) {
        try {
            String sql = "SELECT 1 FROM PRECONDITIONNEMENT WHERE IDPRODUIT = ? AND POIDSFIXE = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idProduit);
            stmt.setDouble(2, poids);
            ResultSet rs = stmt.executeQuery();
            boolean existe = rs.next();
            rs.close();
            stmt.close();
            return existe;
        } catch (SQLException e) {
            System.out.println("Erreur verification poids: " + e.getMessage());
            return false;
        }
    }

    private boolean verifierSaisonnaliteProduit(int idProduit) {
        try {
            String sqlSaison = "SELECT COUNT(*) as EN_SAISON " +
                             "FROM PERIODEDISPOPARPRODUIT pdp " +
                             "JOIN PERIODEDISPONIBILITE pd ON pd.IDDISPONIBILITE = pdp.IDDISPONIBILITE " +
                             "WHERE pdp.IDPRODUIT = ? AND SYSDATE BETWEEN pd.DEBUT AND pd.FIN";
            
            PreparedStatement stmtSaison = conn.prepareStatement(sqlSaison);
            stmtSaison.setInt(1, idProduit);
            ResultSet rsSaison = stmtSaison.executeQuery();
            
            if (rsSaison.next()) {
                int enSaison = rsSaison.getInt("EN_SAISON");
                if (enSaison == 0) {
                    System.out.println("Produit hors saison: ID " + idProduit);
                    System.out.print("Commander quand meme? (oui/non): ");
                    String reponse = scanner.nextLine();
                    rsSaison.close();
                    stmtSaison.close();
                    return "oui".equalsIgnoreCase(reponse);
                }
            }
            rsSaison.close();
            stmtSaison.close();
            return true;
            
        } catch (SQLException e) {
            System.out.println("Erreur verification saisonnalite: " + e.getMessage());
            return false;
        }
    }

    private int getIdMarchandiseFromProduit(int idProduit) {
        try {
            String sql = "SELECT IDMARCHANDISE FROM PRODUIT WHERE IDPRODUIT = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idProduit);
            ResultSet rs = stmt.executeQuery();
            
            int idMarchandise = -1;
            if (rs.next()) {
                idMarchandise = rs.getInt("IDMARCHANDISE");
            }
            
            rs.close();
            stmt.close();
            return idMarchandise;
            
        } catch (SQLException e) {
            System.out.println("Erreur recuperation ID marchandise: " + e.getMessage());
            return -1;
        }
    }

    private double getPrixProduit(int idProduit) throws SQLException {
        String sql = "SELECT " +
                "  CASE WHEN pp.IDPRODUIT IS NOT NULL THEN prec.PRIXVENTE " +
                "       WHEN pv.IDPRODUIT IS NOT NULL THEN pv.PRIXVENTE " +
                "  END as PRIX " +
                "FROM PRODUIT p " +
                "LEFT JOIN PRODUITPREC pp ON p.IDPRODUIT = pp.IDPRODUIT " +
                "LEFT JOIN PRODUITVRAC pv ON p.IDPRODUIT = pv.IDPRODUIT " +
                "LEFT JOIN PRECONDITIONNEMENT prec ON p.IDPRODUIT = prec.IDPRODUIT " +
                "WHERE p.IDPRODUIT = ?";
        
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, idProduit);
        ResultSet rs = stmt.executeQuery();
        
        double prix = 0;
        if (rs.next()) {
            prix = rs.getDouble("PRIX");
        }
        rs.close();
        stmt.close();
        return prix;
    }

    private boolean ajouterLigneCommandeProduit(int idCommande, int numLigne, int idProduit, double quantite) {
        try {
            int idMarchandise = getIdMarchandiseFromProduit(idProduit);
            if (idMarchandise == -1) {
                System.out.println("Produit sans ID marchandise");
                return false;
            }
            
            double prixUnitaire = getPrixProduit(idProduit);
            
            String sql = "INSERT INTO LIGNECOMMANDE (NUMLIGNECOMMANDE, IDCOMMANDE, IDMARCHANDISE, QUANTITE, PRIXUNITE) " +
                    "VALUES (?, ?, ?, ?, ?)";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, numLigne);
            stmt.setInt(2, idCommande);
            stmt.setInt(3, idMarchandise);
            stmt.setDouble(4, quantite);
            stmt.setDouble(5, prixUnitaire);
            stmt.executeUpdate();
            stmt.close();
            
            return true;
            
        } catch (SQLException e) {
            System.out.println("Erreur ajout ligne commande produit: " + e.getMessage());
            return false;
        }
    }
            


    private boolean ajouterLigneCommandeProduitPreconditionne(int idCommande, int numLigne, int idProduit, double poids, int quantiteUnites) {
        try {
            
            int idMarchandise = getIdMarchandiseFromProduit(idProduit);
            if (idMarchandise == -1) {
                System.out.println("Préconditionnement spécifique non trouvé");
                return false;
            }
            
            double prixUnitaire = getPrixPreconditionne(idProduit, poids);
            
            String sql = "INSERT INTO LIGNECOMMANDE (NUMLIGNECOMMANDE, IDCOMMANDE, IDMARCHANDISE, QUANTITE, PRIXUNITE) " +
                    "VALUES (?, ?, ?, ?, ?)";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, numLigne);
            stmt.setInt(2, idCommande);
            stmt.setInt(3, idMarchandise);
            stmt.setInt(4, quantiteUnites);
            stmt.setDouble(5, prixUnitaire);
            stmt.executeUpdate();
            stmt.close();
            
            return true;
            
        } catch (SQLException e) {
            System.out.println("Erreur ajout produit pre-conditionne: " + e.getMessage());
            return false;
        }
    }


    private double getPrixPreconditionne(int idProduit, double poids) throws SQLException {
        String sql = "SELECT PRIXVENTE FROM PRECONDITIONNEMENT WHERE IDPRODUIT = ? AND POIDSFIXE = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, idProduit);
        stmt.setDouble(2, poids);
        ResultSet rs = stmt.executeQuery();
        
        double prix = 0;
        if (rs.next()) {
            prix = rs.getDouble("PRIXVENTE");
        }
        rs.close();
        stmt.close();
        return prix;
    }

    private void proposerEtAjouterContenant(int idCommande, int numLigne, int idProduitVrac) {
        System.out.println("\nCe produit est en vrac. Souhaitez-vous un contenant?");
        System.out.print("Ajouter un contenant? (oui/non): ");
        String reponse = scanner.nextLine();
        
        if ("oui".equalsIgnoreCase(reponse)) {
            System.out.println("\nContenants disponibles:");
            String sql = "SELECT IDCONTENANT, IDMARCHANDISE, TYPE, PRIXC, CAPACITE FROM CONTENANT WHERE STOCK > 0 ORDER BY TYPE";
            
            try {
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery();
                
                System.out.printf("%-6s %-12s %-20s %-10s %-10s%n", "IDCONT", "IDMARCH", "TYPE", "PRIX", "CAPACITE");
                System.out.println("====================================================");
                
                while (rs.next()) {
                    System.out.printf("%-6d %-12d %-20s %-10.2f %-10.1f%n",
                        rs.getInt("IDCONTENANT"), rs.getInt("IDMARCHANDISE"), rs.getString("TYPE"), 
                        rs.getDouble("PRIXC"), rs.getDouble("CAPACITE"));
                }
                rs.close();
                stmt.close();
                
                System.out.print("\nID du contenant souhaite: ");
                int idContenant = scanner.nextInt();
                scanner.nextLine();
                
                if (ajouterLigneCommandeContenant(idCommande, numLigne, idContenant)) {
                    System.out.println("Contenant ajoute a la commande");
                }
                
            } catch (SQLException e) {
                System.out.println("Erreur ajout contenant: " + e.getMessage());
            }
        }
    }

    private boolean ajouterLigneCommandeContenant(int idCommande, int numLigne, int idContenant) {
        try {
            int idMarchandise = getIdMarchandiseFromContenant(idContenant);
            if (idMarchandise == -1) {
                System.out.println("Contenant sans ID marchandise");
                return false;
            }
            
            double prixUnitaire = getPrixContenant(idContenant);
            
            String sql = "INSERT INTO LIGNECOMMANDE (NUMLIGNECOMMANDE, IDCOMMANDE, IDMARCHANDISE, QUANTITE, PRIXUNITE) " +
                    "VALUES (?, ?, ?, 1, ?)";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, numLigne);
            stmt.setInt(2, idCommande);
            stmt.setInt(3, idMarchandise);
            stmt.setDouble(4, prixUnitaire);
            stmt.executeUpdate();
            stmt.close();
            
            return true;
            
        } catch (SQLException e) {
            System.out.println("Erreur ajout ligne commande contenant: " + e.getMessage());
            return false;
        }
    }

    private int getIdMarchandiseFromContenant(int idContenant) {
        try {
            String sql = "SELECT IDMARCHANDISE FROM CONTENANT WHERE IDCONTENANT = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idContenant);
            ResultSet rs = stmt.executeQuery();
            
            int idMarchandise = -1;
            if (rs.next()) {
                idMarchandise = rs.getInt("IDMARCHANDISE");
            }
            
            rs.close();
            stmt.close();
            return idMarchandise;
            
        } catch (SQLException e) {
            System.out.println("Erreur recuperation ID marchandise contenant: " + e.getMessage());
            return -1;
        }
    }

    private double getPrixContenant(int idContenant) throws SQLException {
        String sql = "SELECT PRIXC FROM CONTENANT WHERE IDCONTENANT = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, idContenant);
        ResultSet rs = stmt.executeQuery();
        
        double prix = 0;
        if (rs.next()) {
            prix = rs.getDouble("PRIXC");
        }
        rs.close();
        stmt.close();
        return prix;
    }

    private double calculerMontantCommande(int idCommande) {
        try {
            String sql = "SELECT SUM(QUANTITE * PRIXUNITE) as TOTAL " +
                    "FROM LIGNECOMMANDE " +
                    "WHERE IDCOMMANDE = ?";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idCommande);
            ResultSet rs = stmt.executeQuery();
            
            double total = 0;
            if (rs.next()) {
                total = rs.getDouble("TOTAL");
            }
            
            rs.close();
            stmt.close();
            return total;
            
        } catch (SQLException e) {
            System.out.println("Erreur calcul montant commande: " + e.getMessage());
            return 0;
        }
    }

    private int gererAdresseLivraison(String emailClient) {
        try {
            System.out.println("\n--- GESTION ADRESSE LIVRAISON ---");
            
            String sqlAdressesExistantes = "SELECT a.IDADRESSE, a.PAYS, a.VILLE, a.RUE, a.CODEPOSTALE, a.DISTANCEBOUTIQUE " +
                                         "FROM ADRESSE a " +
                                         "JOIN ADRESSECLIENT ac ON a.IDADRESSE = ac.IDADRESSE " +
                                         "WHERE ac.EMAILCLIENT = ? " +
                                         "ORDER BY a.IDADRESSE";
            
            PreparedStatement stmtAdresses = conn.prepareStatement(sqlAdressesExistantes);
            stmtAdresses.setString(1, emailClient);
            ResultSet rsAdresses = stmtAdresses.executeQuery();
            
            boolean hasAdresses = false;
            while (rsAdresses.next()) {
                if (!hasAdresses) {
                    System.out.println("\nAdresses existantes:");
                    System.out.printf("%-3s %-15s %-15s %-20s %-10s %-10s%n", 
                        "ID", "PAYS", "VILLE", "RUE", "CP", "DISTANCE");
                    System.out.println("=========================================================================");
                    hasAdresses = true;
                }
                
                System.out.printf("%-3d %-15s %-15s %-20s %-10d %-10.1f%n",
                    rsAdresses.getInt("IDADRESSE"),
                    rsAdresses.getString("PAYS"),
                    rsAdresses.getString("VILLE"),
                    rsAdresses.getString("RUE"),
                    rsAdresses.getInt("CODEPOSTALE"),
                    rsAdresses.getDouble("DISTANCEBOUTIQUE"));
            }
            rsAdresses.close();
            stmtAdresses.close();
            
            if (hasAdresses) {
                System.out.print("\nUtiliser une adresse existante? (ID de l'adresse ou 0 pour nouvelle): ");
                int choixAdresse = scanner.nextInt();
                scanner.nextLine();
                
                if (choixAdresse > 0) {
                    String sqlVerif = "SELECT 1 FROM ADRESSECLIENT WHERE EMAILCLIENT = ? AND IDADRESSE = ?";
                    PreparedStatement stmtVerif = conn.prepareStatement(sqlVerif);
                    stmtVerif.setString(1, emailClient);
                    stmtVerif.setInt(2, choixAdresse);
                    ResultSet rsVerif = stmtVerif.executeQuery();
                    
                    if (rsVerif.next()) {
                        rsVerif.close();
                        stmtVerif.close();
                        return choixAdresse;
                    } else {
                        System.out.println("Adresse non trouvee pour ce client.");
                        rsVerif.close();
                        stmtVerif.close();
                    }
                }
            }
            
            System.out.println("\n--- NOUVELLE ADRESSE ---");
            System.out.print("Pays: ");
            String pays = scanner.nextLine();
            System.out.print("Ville: ");
            String ville = scanner.nextLine();
            System.out.print("Rue: ");
            String rue = scanner.nextLine();
            System.out.print("Code postal: ");
            int codePostal = scanner.nextInt();
            scanner.nextLine();
            System.out.print("Distance de la boutique (km): ");
            double distance = scanner.nextDouble();
            scanner.nextLine();
            
            int nouvelleAdresseId = genererNouvelIdAdresse();
            
            String sqlInsertAdresse = "INSERT INTO ADRESSE (IDADRESSE, PAYS, VILLE, RUE, CODEPOSTALE, DISTANCEBOUTIQUE) " +
                                    "VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement stmtInsertAdresse = conn.prepareStatement(sqlInsertAdresse);
            stmtInsertAdresse.setInt(1, nouvelleAdresseId);
            stmtInsertAdresse.setString(2, pays);
            stmtInsertAdresse.setString(3, ville);
            stmtInsertAdresse.setString(4, rue);
            stmtInsertAdresse.setInt(5, codePostal);
            stmtInsertAdresse.setDouble(6, distance);
            stmtInsertAdresse.executeUpdate();
            stmtInsertAdresse.close();
            
            String sqlLinkAdresse = "INSERT INTO ADRESSECLIENT (IDADRESSE, EMAILCLIENT) VALUES (?, ?)";
            PreparedStatement stmtLink = conn.prepareStatement(sqlLinkAdresse);
            stmtLink.setInt(1, nouvelleAdresseId);
            stmtLink.setString(2, emailClient);
            stmtLink.executeUpdate();
            stmtLink.close();
            
            System.out.println("Nouvelle adresse creee avec succes! ID: " + nouvelleAdresseId);
            return nouvelleAdresseId;
            
        } catch (SQLException e) {
            System.out.println("Erreur gestion adresse: " + e.getMessage());
            return -1;
        }
    }

    private int genererNouvelIdAdresse() throws SQLException {
        String sql = "SELECT NVL(MAX(IDADRESSE), 0) + 1 as NOUVEAU_ID FROM ADRESSE";
        PreparedStatement stmt = conn.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();
        int nouvelId = 1;
        if (rs.next()) {
            nouvelId = rs.getInt("NOUVEAU_ID");
        }
        rs.close();
        stmt.close();
        return nouvelId;
    }

    private double calculerFraisLivraison(int idCommande) {
        try {
            String sql = "SELECT a.DISTANCEBOUTIQUE, a.PAYS " +
                       "FROM ADRESSE a " +
                       "JOIN ADRESSECLIENT ac ON a.IDADRESSE = ac.IDADRESSE " +
                       "JOIN CLIENT c ON ac.EMAILCLIENT = c.EMAILCLIENT " +
                       "JOIN COMMANDE cmd ON c.IDCLIENT = cmd.IDCLIENT " +
                       "WHERE cmd.IDCOMMANDE = ? AND cmd.MODERECUPERATION = 'Livraison à domicile'";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idCommande);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                double distance = rs.getDouble("DISTANCEBOUTIQUE");
                String pays = rs.getString("PAYS");
                
                double fraisBase = 5.0;
                double fraisDistance = distance * 0.5;
                
                double majoration = 1.0;
                if (pays != null && (pays.equalsIgnoreCase("Guadeloupe") || 
                                     pays.equalsIgnoreCase("Martinique") ||
                                     pays.equalsIgnoreCase("Guyane") ||
                                     pays.equalsIgnoreCase("Réunion") ||
                                     pays.equalsIgnoreCase("Mayotte"))) {
                    majoration = 2.0;
                }
                
                double fraisTotaux = (fraisBase + fraisDistance) * majoration;
                
                rs.close();
                stmt.close();
                return fraisTotaux;
            }
            
            rs.close();
            stmt.close();
            return 5.0;
            
        } catch (SQLException e) {
            System.out.println("Erreur calcul frais livraison: " + e.getMessage());
            return 5.0;
        }
    }
}