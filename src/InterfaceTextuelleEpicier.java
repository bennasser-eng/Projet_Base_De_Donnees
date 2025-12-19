import java.sql.*;
import java.util.Scanner;
import java.util.Arrays;
import java.util.List;

public class InterfaceTextuelleEpicier {
    private Scanner scanner;
    private Connection conn;
    
    // CONSTANTES pour uniformiser les statuts selon le cahier des charges et l'interface client
    private static class OrderStatus {
        public static final String EN_CREATION = "En creation";
        public static final String EN_PREPARATION = "En préparation";
        public static final String PRETE = "Prete";
        public static final String EN_LIVRAISON = "En livraison";
        public static final String RECUPEREE = "Recuperee";
        public static final String LIVREE = "Livree";
        public static final String ANNULEE = "Annulee";
    }
    
    public InterfaceTextuelleEpicier() {
        this.scanner = new Scanner(System.in);
    }
    
    public static void main(String[] args) {
        new InterfaceTextuelleEpicier().demarrer();
    }
    
    public void demarrer() {
        System.out.println("==========================================");
        System.out.println("   EPICERIE AU VALAISAN - INTERFACE EPICIER");
        System.out.println("==========================================");
        if (!connecterBase()) {
            System.out.println("Impossible de se connecter a la base Oracle");
            return;
        }
        
        
        menuPrincipalEpicier();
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
    
    private void menuPrincipalEpicier() {
        while (true) {
            System.out.println("\n--- MENU EPICIER ---");
            System.out.println("1. Consulter commandes en preparation");
            System.out.println("2. Marquer commande comme prete");
            System.out.println("3. Marquer commande comme expediee");
            System.out.println("4. Annuler une commande");
            System.out.println("5. Consulter alertes peremption");
            System.out.println("6. Ajuster prix peremption MANUEL");
            System.out.println("7. APPLIQUER reductions automatiques");
            System.out.println("8. Visualiser stocks");
            System.out.println("9. Enregistrer perte (vol/casse)");
            System.out.println("10. Consulter produits hors saison");
            System.out.println("11. Gestion droit a l'oubli");     
            System.out.println("12. Suppression Anciennes Commande");      
            System.out.println("13. Quitter");
            System.out.print("Choix (1-13): ");
            
            int choix = scanner.nextInt();
            scanner.nextLine();
            
            switch (choix) {
                case 1: consulterCommandesEnPreparation(); break;
                case 2: marquerCommandePrete(); break;
                case 3: marquerCommandeExpediee(); break;
                case 4: annulerCommandeEpicier(); break;
                case 5: consulterAlertesPeremption(); break;
                case 6: ajusterPrixPeremption(); break;
                case 7: appliquerReductionsAutomatiques(); break;
                case 8: visualiserStocks(); break;
                case 9: enregistrerPerte(); break;
                case 10: consulterProduitsHorsSaison(); break;
                case 11: gestionDroitOubli(); break;
                case 12: suppressionAnciennesCommandes(); break;
                case 13: 
                    try { if (conn != null) conn.close(); } catch (SQLException e) {}
                    System.out.println("Au revoir !");
                    return;
                default: System.out.println("Choix invalide");
            }
        }
    }

    private void consulterCommandesEnPreparation() {
        System.out.println("\n--- COMMANDES EN PREPARATION ---");
        
        try {
            String sql = "SELECT c.IDCOMMANDE, c.IDCLIENT, cl.NOMCLIENT, cl.PRENOMCLIENT, " +
                        "       c.DATECOMMANDE, c.TOTALPRIX, c.MODERECUPERATION, " +
                        "       (SELECT COUNT(*) FROM LIGNECOMMANDE lc WHERE lc.IDCOMMANDE = c.IDCOMMANDE) as NB_ARTICLES " +
                        "FROM COMMANDE c " +
                        "JOIN CLIENT cl ON c.IDCLIENT = cl.IDCLIENT " +
                        "WHERE c.STATUT = ? " +
                        "ORDER BY c.DATECOMMANDE";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, OrderStatus.EN_PREPARATION);
            ResultSet rs = stmt.executeQuery();
            
            System.out.printf("%-8s %-15s %-20s %-15s %-10s %-15s %-10s%n", 
                "ID", "CLIENT", "NOM", "DATE", "MONTANT", "MODE RECUP", "ARTICLES");
            System.out.println("=======================================================================================");
            
            boolean hasCommandes = false;
            while (rs.next()) {
                hasCommandes = true;
                System.out.printf("%-8d %-15d %-20s %-15s %-10.2f %-15s %-10d%n",
                    rs.getInt("IDCOMMANDE"),
                    rs.getInt("IDCLIENT"),
                    rs.getString("PRENOMCLIENT") + " " + rs.getString("NOMCLIENT"),
                    rs.getDate("DATECOMMANDE"),
                    rs.getDouble("TOTALPRIX"),
                    rs.getString("MODERECUPERATION"),
                    rs.getInt("NB_ARTICLES"));
            }
            
            if (!hasCommandes) {
                System.out.println("Aucune commande en preparation.");
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.out.println("Erreur consultation commandes: " + e.getMessage());
        }
    }

    private void marquerCommandePrete() {
        System.out.println("\n--- MARQUER COMMANDE COMME PRETE ---");
        
        try {
            String sqlCommandes = "SELECT c.IDCOMMANDE, c.IDCLIENT, cl.NOMCLIENT, cl.PRENOMCLIENT, c.DATECOMMANDE, c.MODERECUPERATION " +
                                "FROM COMMANDE c " +
                                "JOIN CLIENT cl ON c.IDCLIENT = cl.IDCLIENT " +
                                "WHERE c.STATUT = ? " +
                                "ORDER BY c.DATECOMMANDE";
            
            PreparedStatement stmt = conn.prepareStatement(sqlCommandes);
            stmt.setString(1, OrderStatus.EN_PREPARATION);
            ResultSet rs = stmt.executeQuery();
            
            System.out.println("Commandes en preparation:");
            System.out.printf("%-8s %-15s %-20s %-15s %-20s%n", "ID", "CLIENT", "NOM", "DATE", "MODE RECUP");
            System.out.println("=========================================================================");
            
            boolean hasCommandes = false;
            while (rs.next()) {
                hasCommandes = true;
                System.out.printf("%-8d %-15d %-20s %-15s %-20s%n",
                    rs.getInt("IDCOMMANDE"),
                    rs.getInt("IDCLIENT"),
                    rs.getString("PRENOMCLIENT") + " " + rs.getString("NOMCLIENT"),
                    rs.getDate("DATECOMMANDE"),
                    rs.getString("MODERECUPERATION"));
            }
            rs.close();
            stmt.close();
            
            if (!hasCommandes) {
                System.out.println("Aucune commande en preparation.");
                return;
            }
            
            System.out.print("\nID de la commande a marquer comme prete: ");
            int idCommande = scanner.nextInt();
            scanner.nextLine();
            
            // Vérifier que la commande existe et est bien en préparation
            String sqlVerif = "SELECT STATUT FROM COMMANDE WHERE IDCOMMANDE = ? AND STATUT = ?";
            PreparedStatement stmtVerif = conn.prepareStatement(sqlVerif);
            stmtVerif.setInt(1, idCommande);
            stmtVerif.setString(2, OrderStatus.EN_PREPARATION);
            ResultSet rsVerif = stmtVerif.executeQuery();
            
            if (!rsVerif.next()) {
                System.out.println("Commande non trouvee ou pas en statut 'En préparation'");
                rsVerif.close();
                stmtVerif.close();
                return;
            }
            rsVerif.close();
            stmtVerif.close();
            
            System.out.print("Confirmer que la commande est prete? (oui/non): ");
            String confirmation = scanner.nextLine();
            
            if ("oui".equalsIgnoreCase(confirmation)) {
                conn.setAutoCommit(false);
                
                try {
                    // DÉDUCTION DU STOCK RÉEL
                    deduireStockReel(idCommande);
                    
                    // Mise à jour du statut
                    String sqlUpdate = "UPDATE COMMANDE SET STATUT = ? WHERE IDCOMMANDE = ?";
                    PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
                    stmtUpdate.setString(1, OrderStatus.PRETE);
                    stmtUpdate.setInt(2, idCommande);
                    int rows = stmtUpdate.executeUpdate();
                    stmtUpdate.close();
                    
                    if (rows > 0) {
                        conn.commit();
                        System.out.println("Commande " + idCommande + " marquee comme prete.");
                        System.out.println("Le stock a ete deduit et le client ne peut plus annuler.");
                    } else {
                        conn.rollback();
                        System.out.println("Commande non trouvee.");
                    }
                    
                } catch (SQLException e) {
                    conn.rollback();
                    System.out.println("Erreur lors du marquage de la commande: " + e.getMessage());
                } finally {
                    conn.setAutoCommit(true);
                }
            }
            
        } catch (SQLException e) {
            System.out.println("Erreur: " + e.getMessage());
        }
    }

    private void deduireStockReel(int idCommande) throws SQLException {
        String sqlLignes = "SELECT lc.IDMARCHANDISE, lc.QUANTITE " +
                         "FROM LIGNECOMMANDE lc " +
                         "WHERE lc.IDCOMMANDE = ?";
        
        PreparedStatement stmtSelect = conn.prepareStatement(sqlLignes);
        stmtSelect.setInt(1, idCommande);
        ResultSet rs = stmtSelect.executeQuery();
        
        while (rs.next()) {
            int idMarchandise = rs.getInt("IDMARCHANDISE");
            double quantite = rs.getDouble("QUANTITE");
            
            double quantiteADeduire = quantite;
            
            // Sélection des lots par ordre de péremption (FIFO)
            String sqlLots = "SELECT IDLOT, QUANTITEDISPONIBLE " +
                           "FROM LOT " +
                           "WHERE IDMARCHANDISE = ? AND QUANTITEDISPONIBLE > 0 " +
                           "ORDER BY DATERECEPTION " +
                           "FOR UPDATE";
            
            PreparedStatement stmtLots = conn.prepareStatement(sqlLots);
            stmtLots.setInt(1, idMarchandise);
            ResultSet rsLots = stmtLots.executeQuery();
            
            while (rsLots.next() && quantiteADeduire > 0) {
                int idLot = rsLots.getInt("IDLOT");
                double quantiteDispo = rsLots.getDouble("QUANTITEDISPONIBLE");
                
                double quantiteDeduite = Math.min(quantiteADeduire, quantiteDispo);
                
                // CORRECTION : Déduction uniquement du stock disponible (pas de réservation)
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
            rsLots.close();
            stmtLots.close();
            
            if (quantiteADeduire > 0) {
                throw new SQLException("Stock insuffisant pour la marchandise ID: " + idMarchandise);
            }
        }
        rs.close();
        stmtSelect.close();
    }

    private void marquerCommandeExpediee() {
        System.out.println("\n--- MARQUER COMMANDE COMME EXPEDIEE ---");
        
        try {
            // Seulement les commandes "Prêtes" en mode "Livraison a domicile"
            String sqlCommandes = "SELECT c.IDCOMMANDE, c.IDCLIENT, cl.NOMCLIENT, cl.PRENOMCLIENT, c.DATECOMMANDE " +
                                "FROM COMMANDE c " +
                                "JOIN CLIENT cl ON c.IDCLIENT = cl.IDCLIENT " +
                                "WHERE c.STATUT = ? " +
                                "AND c.MODERECUPERATION = 'Livraison à domicile' " +
                                "ORDER BY c.DATECOMMANDE";
            
            PreparedStatement stmt = conn.prepareStatement(sqlCommandes);
            stmt.setString(1, OrderStatus.PRETE);
            ResultSet rs = stmt.executeQuery();
            
            System.out.println("Commandes pretes pour livraison:");
            System.out.printf("%-8s %-15s %-20s %-15s%n", "ID", "CLIENT", "NOM", "DATE");
            System.out.println("====================================================");
            
            boolean hasCommandes = false;
            while (rs.next()) {
                hasCommandes = true;
                System.out.printf("%-8d %-15d %-20s %-15s%n",
                    rs.getInt("IDCOMMANDE"),
                    rs.getInt("IDCLIENT"),
                    rs.getString("PRENOMCLIENT") + " " + rs.getString("NOMCLIENT"),
                    rs.getDate("DATECOMMANDE"));
            }
            rs.close();
            stmt.close();
            
            if (!hasCommandes) {
                System.out.println("Aucune commande prete pour livraison.");
                return;
            }
            
            System.out.print("\nID de la commande a marquer comme expediee: ");
            int idCommande = scanner.nextInt();
            scanner.nextLine();
            
            String sqlUpdate = "UPDATE COMMANDE SET STATUT = ? WHERE IDCOMMANDE = ?";
            PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
            stmtUpdate.setString(1, OrderStatus.EN_LIVRAISON);
            stmtUpdate.setInt(2, idCommande);
            int rows = stmtUpdate.executeUpdate();
            stmtUpdate.close();
            
            if (rows > 0) {
                System.out.println("Commande " + idCommande + " marquee comme expediee (En livraison).");
            } else {
                System.out.println("Commande non trouvee ou pas prete pour livraison.");
            }
            
        } catch (SQLException e) {
            System.out.println("Erreur: " + e.getMessage());
        }
    }

    private void annulerCommandeEpicier() {
        System.out.println("\n--- ANNULATION COMMANDE PAR EPICIER ---");
        
        try {
            // L'épicier peut annuler jusqu'au statut "En livraison"
            List<String> statuts = Arrays.asList(
                OrderStatus.EN_PREPARATION, 
                OrderStatus.PRETE, 
                OrderStatus.EN_LIVRAISON
            );
            
            StringBuilder placeholders = new StringBuilder();
            for (int i = 0; i < statuts.size(); i++) {
                placeholders.append("?");
                if (i < statuts.size() - 1) placeholders.append(", ");
            }
            
            String sqlCommandes = "SELECT c.IDCOMMANDE, c.IDCLIENT, cl.NOMCLIENT, cl.PRENOMCLIENT, c.DATECOMMANDE, c.STATUT " +
                                "FROM COMMANDE c " +
                                "JOIN CLIENT cl ON c.IDCLIENT = cl.IDCLIENT " +
                                "WHERE c.STATUT IN (" + placeholders + ") " +
                                "ORDER BY c.DATECOMMANDE";
            
            PreparedStatement stmt = conn.prepareStatement(sqlCommandes);
            for (int i = 0; i < statuts.size(); i++) {
                stmt.setString(i + 1, statuts.get(i));
            }
            ResultSet rs = stmt.executeQuery();
            
            System.out.println("Commandes annulables par l'epicier:");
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
            
            System.out.print("Raison de l'annulation: ");
            String raison = scanner.nextLine();
            
            System.out.print("Confirmer l'annulation? (oui/non): ");
            String confirmation = scanner.nextLine();
            
            if ("oui".equalsIgnoreCase(confirmation)) {
                annulerCommandeEtLibererStock(idCommande, raison);
                System.out.println("Commande " + idCommande + " annulee par l'epicier.");
            }
            
        } catch (SQLException e) {
            System.out.println("Erreur annulation: " + e.getMessage());
        }
    }

    private void annulerCommandeEtLibererStock(int idCommande, String raison) {
        try {
            conn.setAutoCommit(false);
            
            // Si la commande était "Prête", il faut remettre le stock
            String sqlStatut = "SELECT STATUT FROM COMMANDE WHERE IDCOMMANDE = ?";
            PreparedStatement stmtStatut = conn.prepareStatement(sqlStatut);
            stmtStatut.setInt(1, idCommande);
            ResultSet rsStatut = stmtStatut.executeQuery();
            
            String statutActuel = "";
            if (rsStatut.next()) {
                statutActuel = rsStatut.getString("STATUT");
            }
            rsStatut.close();
            stmtStatut.close();
            
            // Si la commande était "Prête", on remet le stock
            if (OrderStatus.PRETE.equals(statutActuel)) {
                remettreStockAnnulation(idCommande);
            }
            
            // Marquer comme annulée
            String sqlUpdate = "UPDATE COMMANDE SET STATUT = ? WHERE IDCOMMANDE = ?";
            PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
            stmtUpdate.setString(1, OrderStatus.ANNULEE);
            stmtUpdate.setInt(2, idCommande);
            stmtUpdate.executeUpdate();
            stmtUpdate.close();
            
            conn.commit();
            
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

    private void remettreStockAnnulation(int idCommande) throws SQLException {
        String sqlLignes = "SELECT lc.IDMARCHANDISE, lc.QUANTITE " +
                         "FROM LIGNECOMMANDE lc " +
                         "WHERE lc.IDCOMMANDE = ?";
        
        PreparedStatement stmtSelect = conn.prepareStatement(sqlLignes);
        stmtSelect.setInt(1, idCommande);
        ResultSet rs = stmtSelect.executeQuery();
        
        while (rs.next()) {
            int idMarchandise = rs.getInt("IDMARCHANDISE");
            double quantite = rs.getDouble("QUANTITE");
            
            // Remettre le stock dans le dernier lot (simplifié)
            String sqlUpdate = "UPDATE LOT SET QUANTITEDISPONIBLE = QUANTITEDISPONIBLE + ? " +
                             "WHERE IDLOT = (SELECT MAX(IDLOT) FROM LOT WHERE IDMARCHANDISE = ?)";
            PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
            stmtUpdate.setDouble(1, quantite);
            stmtUpdate.setInt(2, idMarchandise);
            stmtUpdate.executeUpdate();
            stmtUpdate.close();
        }
        rs.close();
        stmtSelect.close();
    }

    private void consulterAlertesPeremption() {
        System.out.println("\n--- ALERTES PEREMPTION (7 prochains jours) ---");
        
        try {
            String sql = "SELECT p.NOMPRODUIT, p.IDMARCHANDISE, l.IDLOT, l.DATELIMITE, l.QUANTITEDISPONIBLE, " +
                        "       TRUNC(l.DATELIMITE - SYSDATE) as JOURS_RESTANTS, l.PRIXVENTE, " +
                        "       l.PRIXVENTE * 0.7 as PRIX_SUGGERE " +
                        "FROM PRODUIT p " +
                        "JOIN LOT l ON p.IDMARCHANDISE = l.IDMARCHANDISE " +
                        "WHERE l.DATELIMITE IS NOT NULL " +
                        "AND l.DATELIMITE BETWEEN SYSDATE AND SYSDATE + 7 " +
                        "AND l.QUANTITEDISPONIBLE > 0 " +
                        "ORDER BY l.DATELIMITE";
        
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            System.out.printf("%-25s %-8s %-12s %-15s %-10s %-15s %-10s %-12s%n",
                "PRODUIT", "IDLOT", "IDMARCH", "PEREMPTION", "QUANTITE", "JOURS RESTANTS", "PRIX ACTUEL", "PRIX SUGGERE");
            System.out.println("==========================================================================================================");
            
            boolean hasAlerts = false;
            while (rs.next()) {
                hasAlerts = true;
                System.out.printf("%-25s %-8d %-12d %-15s %-10.1f %-15d %-10.2f %-12.2f%n",
                    rs.getString("NOMPRODUIT"),
                    rs.getInt("IDLOT"),
                    rs.getInt("IDMARCHANDISE"),
                    rs.getDate("DATELIMITE"),
                    rs.getDouble("QUANTITEDISPONIBLE"),
                    rs.getInt("JOURS_RESTANTS"),
                    rs.getDouble("PRIXVENTE"),
                    rs.getDouble("PRIX_SUGGERE"));
            }
            
            if (!hasAlerts) {
                System.out.println("Aucune alerte de peremption dans les 7 prochains jours.");
            } else {
                System.out.println("\n Utilisez l'option 'APPLIQUER reductions automatiques' pour reduire les prix de 30%.");
                System.out.println("\n Utilisez l'option 'Ajuster prix peremption MANUEL' pour reduire les prix a votre choix.");
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.out.println("Erreur consultation alertes: " + e.getMessage());
        }
    }

    private void ajusterPrixPeremption() {
        System.out.println("\n--- AJUSTEMENT MANUEL PRIX PEREMPTION ---");
        
        try {
            String sql = "SELECT p.IDPRODUIT, p.NOMPRODUIT, l.IDLOT, l.IDMARCHANDISE, l.DATELIMITE, " +
                        "       l.PRIXVENTE as PRIX_ACTUEL, " +
                        "       TRUNC(l.DATELIMITE - SYSDATE) as JOURS_RESTANTS " +
                        "FROM PRODUIT p " +
                        "JOIN LOT l ON p.IDMARCHANDISE = l.IDMARCHANDISE " +
                        "WHERE l.DATELIMITE IS NOT NULL " +
                        "AND l.DATELIMITE <= SYSDATE + 7 " +
                        "AND l.QUANTITEDISPONIBLE > 0 " +
                        "ORDER BY l.DATELIMITE";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            System.out.println("Produits a ajuster:");
            System.out.printf("%-6s %-25s %-8s %-12s %-15s %-12s %-15s%n",
                "ID", "PRODUIT", "IDLOT", "IDMARCH", "PEREMPTION", "PRIX ACTUEL", "JOURS RESTANTS");
            System.out.println("========================================================================================");
            
            boolean hasProducts = false;
            while (rs.next()) {
                hasProducts = true;
                System.out.printf("%-6d %-25s %-8d %-12d %-15s %-12.2f %-15d%n",
                    rs.getInt("IDPRODUIT"),
                    rs.getString("NOMPRODUIT"),
                    rs.getInt("IDLOT"),
                    rs.getInt("IDMARCHANDISE"),
                    rs.getDate("DATELIMITE"),
                    rs.getDouble("PRIX_ACTUEL"),
                    rs.getInt("JOURS_RESTANTS"));
            }
            rs.close();
            stmt.close();
            
            if (!hasProducts) {
                System.out.println("Aucun produit a ajuster.");
                return;
            }
            
            System.out.print("\nID du lot a ajuster: ");
            int idLot = scanner.nextInt();
            System.out.print("ID de la marchandise: ");
            int idMarchandise = scanner.nextInt();
            scanner.nextLine();
            
            System.out.print("Nouveau prix: ");
            double nouveauPrix = scanner.nextDouble();
            scanner.nextLine();
            
            String sqlUpdate = "UPDATE LOT SET PRIXVENTE = ? WHERE IDLOT = ? AND IDMARCHANDISE = ?";
            PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
            stmtUpdate.setDouble(1, nouveauPrix);
            stmtUpdate.setInt(2, idLot);
            stmtUpdate.setInt(3, idMarchandise);
            int rows = stmtUpdate.executeUpdate();
            stmtUpdate.close();
            
            if (rows > 0) {
                System.out.println("Prix ajuste avec succes.");
            } else {
                System.out.println("Lot non trouve.");
            }
            
        } catch (SQLException e) {
            System.out.println("Erreur ajustement prix: " + e.getMessage());
        }
    }

    private void appliquerReductionsAutomatiques() {
        System.out.println("\n--- APPLICATION REDUCTIONS AUTOMATIQUES ---");
        
        try {
            conn.setAutoCommit(false);
            
            // 1. Identifier les lots à réduire
            String sqlSelect = "SELECT l.IDLOT, l.IDMARCHANDISE, p.NOMPRODUIT, l.DATELIMITE, " +
                             "       l.PRIXVENTE as PRIX_ACTUEL, l.PRIXVENTE * 0.7 as NOUVEAU_PRIX, " +
                             "       TRUNC(l.DATELIMITE - SYSDATE) as JOURS_RESTANTS " +
                             "FROM LOT l " +
                             "JOIN PRODUIT p ON l.IDMARCHANDISE = p.IDMARCHANDISE " +
                             "WHERE l.DATELIMITE IS NOT NULL " +
                             "AND l.DATELIMITE BETWEEN SYSDATE AND SYSDATE + 7 " +
                             "AND l.QUANTITEDISPONIBLE > 0 " +
                             "ORDER BY l.DATELIMITE";
            
            PreparedStatement stmtSelect = conn.prepareStatement(sqlSelect);
            ResultSet rs = stmtSelect.executeQuery();
            
            System.out.println("Application des réductions automatiques (30%)...");
            System.out.printf("%-8s %-12s %-25s %-15s %-10s %-10s %-15s%n",
                "IDLOT", "IDMARCH", "PRODUIT", "PEREMPTION", "JOURS", "ANCIEN", "NOUVEAU");
            System.out.println("======================================================================================");
            
            int nbReductions = 0;
            while (rs.next()) {
                int idLot = rs.getInt("IDLOT");
                int idMarchandise = rs.getInt("IDMARCHANDISE");
                double nouveauPrix = rs.getDouble("NOUVEAU_PRIX");
                
                // Appliquer la réduction
                String sqlUpdate = "UPDATE LOT SET PRIXVENTE = ? WHERE IDLOT = ? AND IDMARCHANDISE = ?";
                PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
                stmtUpdate.setDouble(1, nouveauPrix);
                stmtUpdate.setInt(2, idLot);
                stmtUpdate.setInt(3, idMarchandise);
                stmtUpdate.executeUpdate();
                stmtUpdate.close();
                
                nbReductions++;
                
                System.out.printf("%-8d %-12d %-25s %-15s %-10d %-10.2f %-10.2f%n",
                    idLot,
                    idMarchandise,
                    rs.getString("NOMPRODUIT"),
                    rs.getDate("DATELIMITE"),
                    rs.getInt("JOURS_RESTANTS"),
                    rs.getDouble("PRIX_ACTUEL"),
                    nouveauPrix);
            }
            rs.close();
            stmtSelect.close();
            
            conn.commit();
            System.out.println("\n" + nbReductions + " reductions automatiques appliquees avec succes.");
            
        } catch (SQLException e) {
            try {
                conn.rollback();
                System.out.println("Erreur lors de l'application des reductions: " + e.getMessage());
            } catch (SQLException ex) {}
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ex) {}
        }
    }

    private void visualiserStocks() {
        System.out.println("\n--- VISUALISATION COMPLETE DES STOCKS ---");
        
        try {
            // 1. PRODUITS EN VRAC - Correction GROUP BY
            System.out.println("\n=== PRODUITS EN VRAC (au kg) ===");
            String sqlVrac = "SELECT p.IDPRODUIT, p.NOMPRODUIT, p.CATEGORIEPRODUIT, " +
                            "       SUM(l.QUANTITEDISPONIBLE) as STOCK_DISPONIBLE_KG, " +
                            "       pv.PRIXVENTE as PRIX_KG " +
                            "FROM PRODUIT p " +
                            "JOIN PRODUITVRAC pv ON p.IDPRODUIT = pv.IDPRODUIT " +
                            "JOIN LOT l ON p.IDMARCHANDISE = l.IDMARCHANDISE " +
                            "GROUP BY p.IDPRODUIT, p.NOMPRODUIT, p.CATEGORIEPRODUIT, pv.PRIXVENTE " +
                            "ORDER BY p.CATEGORIEPRODUIT, p.NOMPRODUIT";
            
            PreparedStatement stmtVrac = conn.prepareStatement(sqlVrac);
            ResultSet rsVrac = stmtVrac.executeQuery();
            
        System.out.printf("%-6s %-25s %-15s %-15s %-10s %-10s%n",
            "ID", "PRODUIT", "CATEGORIE", "STOCK(KG)", "PRIX/KG" , "alerteStock");
        System.out.println("===========================================================================================");
        
        boolean hasVrac = false;
        while (rsVrac.next()) {
            hasVrac = true;
            double stock = rsVrac.getDouble("STOCK_DISPONIBLE_KG");
            String alerteStock = stock < 10 ? "FAIBLE" : "OK";
            
            System.out.printf("%-6d %-25s %-15s %-15.1f %-10.2f %s%n",
                rsVrac.getInt("IDPRODUIT"),
                rsVrac.getString("NOMPRODUIT"),
                rsVrac.getString("CATEGORIEPRODUIT"),
                stock,
                rsVrac.getDouble("PRIX_KG"),
                alerteStock);
        }
        
        if (!hasVrac) {
            System.out.println("Aucun produit en vrac en stock.");
        }
        rsVrac.close();
        stmtVrac.close();

        // 2. PRODUITS PRÉ-CONDITIONNÉS
        System.out.println("\n=== PRODUITS PRÉ-CONDITIONNÉS (par unité) ===");
        String sqlPrec = "SELECT p.IDPRODUIT, p.NOMPRODUIT, p.CATEGORIEPRODUIT, " +
                        "       prec.POIDSFIXE, " +
                        "       SUM(l.QUANTITEDISPONIBLE) as STOCK_DISPONIBLE_UNITES, " +
                        "       prec.PRIXVENTE as PRIX_UNITE " +
                        "FROM PRODUIT p " +
                        "JOIN PRODUITPREC pp ON p.IDPRODUIT = pp.IDPRODUIT " +
                        "JOIN PRECONDITIONNEMENT prec ON p.IDPRODUIT = prec.IDPRODUIT " +
                        "JOIN LOT l ON p.IDMARCHANDISE = l.IDMARCHANDISE " +
                        "GROUP BY p.IDPRODUIT, p.NOMPRODUIT, p.CATEGORIEPRODUIT, prec.POIDSFIXE, prec.PRIXVENTE " +
                        "ORDER BY p.CATEGORIEPRODUIT, p.NOMPRODUIT, prec.POIDSFIXE";
        
        PreparedStatement stmtPrec = conn.prepareStatement(sqlPrec);
        ResultSet rsPrec = stmtPrec.executeQuery();
        
        System.out.printf("%-6s %-25s %-15s %-10s %-12s %-10s  %-10s%n",
            "ID", "PRODUIT", "CATEGORIE", "POIDS", "STOCK(UN)", "PRIX/UN" , "AlerteStock");
        System.out.println("========================================================================================");
        
        boolean hasPrec = false;
        while (rsPrec.next()) {
            hasPrec = true;
            double poidsFixe = rsPrec.getDouble("POIDSFIXE");
            String poidsAffichage = poidsFixe >= 1 ? 
                String.format("%.1fkg", poidsFixe) : 
                String.format("%.0fg", poidsFixe * 1000);
            
            double stock = rsPrec.getDouble("STOCK_DISPONIBLE_UNITES");
            String alerteStock = stock < 5 ? "FAIBLE" : "OK";
            
            System.out.printf("%-6d %-25s %-15s %-10s %-12.0f %-10.2f %s%n",
                rsPrec.getInt("IDPRODUIT"),
                rsPrec.getString("NOMPRODUIT"),
                rsPrec.getString("CATEGORIEPRODUIT"),
                poidsAffichage,
                stock,
                rsPrec.getDouble("PRIX_UNITE"),
                alerteStock);
        }
        
        if (!hasPrec) {
            System.out.println("Aucun produit pré-conditionné en stock.");
        }
        rsPrec.close();
        stmtPrec.close();

        // 3. CONTENANTS
        System.out.println("\n=== CONTENANTS ===");
        String sqlContenants = "SELECT c.IDCONTENANT, c.TYPE, c.CAPACITE, " +
                              "       CASE WHEN c.REUTILISABLE = 1 THEN 'Oui' ELSE 'Non' END as REUTILISABLE, " +
                              "       c.STOCK as STOCK_DISPONIBLE, " +
                              "       c.PRIXC as PRIX_UNITE " +
                              "FROM CONTENANT c " +
                              "WHERE c.STOCK > 0 " +
                              "ORDER BY c.TYPE, c.CAPACITE";
        
        PreparedStatement stmtContenants = conn.prepareStatement(sqlContenants);
        ResultSet rsContenants = stmtContenants.executeQuery();
        
        System.out.printf("%-8s %-20s %-10s %-12s %-12s %-10s  %-10s%n",
            "ID", "TYPE", "CAPACITE", "REUTILISABLE", "STOCK", "PRIX" , "AlerteStock");
        System.out.println("============================================================================================");
        
        boolean hasContenants = false;
        while (rsContenants.next()) {
            hasContenants = true;
            double capacite = rsContenants.getDouble("CAPACITE");
            String capaciteAffichage = capacite >= 1 ? 
                String.format("%.1fL", capacite) : 
                String.format("%.0fml", capacite * 1000);
            
            int stock = rsContenants.getInt("STOCK_DISPONIBLE");
            String alerteStock = stock < 10 ? "FAIBLE" : "OK";
            
            System.out.printf("%-8d %-20s %-10s %-12s %-12d %-10.2f %s%n",
                rsContenants.getInt("IDCONTENANT"),
                rsContenants.getString("TYPE"),
                capaciteAffichage,
                rsContenants.getString("REUTILISABLE"),
                stock,
                rsContenants.getDouble("PRIX_UNITE"),
                alerteStock);
        }
        
        if (!hasContenants) {
            System.out.println("Aucun contenant en stock.");
        }
        rsContenants.close();
        stmtContenants.close();

        // 4. RÉSUMÉ GLOBAL SIMPLIFIÉ
        System.out.println("\n=== RÉSUMÉ GLOBAL DU STOCK ===");
        String sqlResume = "SELECT " +
                          "(SELECT COUNT(DISTINCT p.IDPRODUIT) FROM PRODUIT p JOIN LOT l ON p.IDMARCHANDISE = l.IDMARCHANDISE WHERE l.QUANTITEDISPONIBLE > 0) as NB_PRODUITS, " +
                          "(SELECT COUNT(*) FROM CONTENANT WHERE STOCK > 0) as NB_CONTENANTS, " +
                          "(SELECT SUM(QUANTITEDISPONIBLE) FROM LOT) as TOTAL_KG, " +
                          "(SELECT SUM(STOCK) FROM CONTENANT) as TOTAL_CONTENANTS, " +
                          "(SELECT COUNT(*) FROM COMMANDE WHERE STATUT = 'En préparation') as CMD_EN_PREPARATION " +
                          "FROM DUAL";
        
        PreparedStatement stmtResume = conn.prepareStatement(sqlResume);
        ResultSet rsResume = stmtResume.executeQuery();
        
        if (rsResume.next()) {
            System.out.println("Nombre de produits differents: " + rsResume.getInt("NB_PRODUITS"));
            System.out.println("Nombre de types de contenants: " + rsResume.getInt("NB_CONTENANTS"));
            System.out.println("Stock total produits (kg): " + rsResume.getDouble("TOTAL_KG"));
            System.out.println("Stock total contenants: " + rsResume.getInt("TOTAL_CONTENANTS"));
            System.out.println("Commandes en preparation: " + rsResume.getInt("CMD_EN_PREPARATION"));
        }
        rsResume.close();
        stmtResume.close();
        
        } catch (SQLException e) {
            System.out.println("Erreur visualisation stocks: " + e.getMessage());
            e.printStackTrace(); // Pour debug
        }
   }

    private void enregistrerPerte() {
        System.out.println("\n--- ENREGISTRER PERTE (VOL/CASSE) ---");
        
        try {
            // Afficher tous les produits disponibles avec leurs lots:
            System.out.println("\n=== PRODUITS ET LOTS DISPONIBLES ===");
            String sqlProduits = "SELECT p.IDPRODUIT, p.NOMPRODUIT, p.CATEGORIEPRODUIT, " +
                            "l.IDLOT, l.IDMARCHANDISE, l.QUANTITEDISPONIBLE, l.DATELIMITE " +
                            "FROM PRODUIT p " +
                            "JOIN LOT l ON p.IDMARCHANDISE = l.IDMARCHANDISE " +
                            "WHERE l.QUANTITEDISPONIBLE > 0 " +
                            "ORDER BY p.NOMPRODUIT, l.DATELIMITE";
            
            PreparedStatement stmtProduits = conn.prepareStatement(sqlProduits);
            ResultSet rsProduits = stmtProduits.executeQuery();
            
            System.out.printf("%-6s %-25s %-15s %-8s %-12s %-10s %-12s%n",
                "IDPROD", "PRODUIT", "CATEGORIE", "IDLOT", "IDMARCH", "STOCK", "PEREMPTION");
            System.out.println("===============================================================================");
            
            while (rsProduits.next()) {
                System.out.printf("%-6d %-25s %-15s %-8d %-12d %-10.1f %-12s%n",
                    rsProduits.getInt("IDPRODUIT"),
                    rsProduits.getString("NOMPRODUIT"),
                    rsProduits.getString("CATEGORIEPRODUIT"),
                    rsProduits.getInt("IDLOT"),
                    rsProduits.getInt("IDMARCHANDISE"),
                    rsProduits.getDouble("QUANTITEDISPONIBLE"),
                    rsProduits.getDate("DATELIMITE"));
            }
            rsProduits.close();
            stmtProduits.close();
        
            System.out.println("\n=== CONTENANTS DISPONIBLES ===");
            String sqlContenants = "SELECT c.IDCONTENANT, c.IDMARCHANDISE, c.TYPE, c.CAPACITE, c.STOCK " +
                                "FROM CONTENANT c " +
                                "WHERE c.STOCK > 0 " +
                                "ORDER BY c.TYPE";
            
            PreparedStatement stmtContenants = conn.prepareStatement(sqlContenants);
            ResultSet rsContenants = stmtContenants.executeQuery();
            
            System.out.printf("%-8s %-12s %-20s %-10s %-8s%n",
                "IDCONT", "IDMARCH", "TYPE", "CAPACITE", "STOCK");
            System.out.println("====================================================");
            
            while (rsContenants.next()) {
                System.out.printf("%-8d %-12d %-20s %-10.1f %-8d%n",
                    rsContenants.getInt("IDCONTENANT"),
                    rsContenants.getInt("IDMARCHANDISE"),
                    rsContenants.getString("TYPE"),
                    rsContenants.getDouble("CAPACITE"),
                    rsContenants.getInt("STOCK"));
            }
            rsContenants.close();
            stmtContenants.close();
        
            // Saisie des informations de la perte
            System.out.print("\nID de la marchandise: ");
            int idMarchandise = scanner.nextInt();
            System.out.print("ID du lot (0 pour contenant): ");
            int idLot = scanner.nextInt();
            System.out.print("Quantite perdue: ");
            double quantitePerte = scanner.nextDouble();
            scanner.nextLine();         
            System.out.print("Nature de la perte (vol/casse/produit_abime/autre): ");
            String naturePerte = scanner.nextLine();
            
            conn.setAutoCommit(false);
            
            try {
                // Vérifier que la marchandise existe
                String sqlVerif = "SELECT 1 FROM MARCHANDISE WHERE IDMARCHANDISE = ?";
                PreparedStatement stmtVerif = conn.prepareStatement(sqlVerif);
                stmtVerif.setInt(1, idMarchandise);
                ResultSet rsVerif = stmtVerif.executeQuery();
                
                if (!rsVerif.next()) {
                    System.out.println("ERREUR: Marchandise non trouvée");
                    conn.rollback();
                    return;
                }
                rsVerif.close();
                stmtVerif.close();
            
                boolean estContenant = false;
                if (idLot == 0) {
                    // Vérifier si c'est un contenant
                    String sqlVerifContenant = "SELECT 1 FROM CONTENANT WHERE IDMARCHANDISE = ?";
                    PreparedStatement stmtVerifContenant = conn.prepareStatement(sqlVerifContenant);
                    stmtVerifContenant.setInt(1, idMarchandise);
                    ResultSet rsVerifContenant = stmtVerifContenant.executeQuery();
                    estContenant = rsVerifContenant.next();
                    rsVerifContenant.close();
                    stmtVerifContenant.close();
                    
                    if (!estContenant) {
                        System.out.println("ATTENTION: ID lot = 0 mais la marchandise n'est pas un contenant");
                        System.out.print("Continuer quand même? (oui/non): ");
                        String reponse = scanner.nextLine();
                        if (!"oui".equalsIgnoreCase(reponse)) {
                            conn.rollback();
                            return;
                        }
                    }
                
                }
                
                // Générer un nouvel ID pour la perte
                int nouvelIdPerte = genererNouvelIdPerte(idLot, idMarchandise);
                
                // Enregistrer la perte selon le schéma exact
                String sqlInsert = "INSERT INTO PERTE (IDPERTE, IDLOT, IDMARCHANDISE, QUANTITEPERTE, NATUREPERTE, DATEPERTE) " +
                                "VALUES (?, ?, ?, ?, ?, SYSDATE)";
                PreparedStatement stmtInsert = conn.prepareStatement(sqlInsert);
                stmtInsert.setInt(1, nouvelIdPerte);
                stmtInsert.setInt(2, idLot);
                stmtInsert.setInt(3, idMarchandise);
                stmtInsert.setDouble(4, quantitePerte);
                stmtInsert.setString(5, naturePerte);
                stmtInsert.executeUpdate();
                stmtInsert.close();
                
                // Mettre à jour le stock selon le type
                if (idLot > 0) {
                    // Vérifier que le lot existe et a assez de stock
                    String sqlVerifLot = "SELECT QUANTITEDISPONIBLE FROM LOT WHERE IDLOT = ? AND IDMARCHANDISE = ?";
                    PreparedStatement stmtVerifLot = conn.prepareStatement(sqlVerifLot);
                    stmtVerifLot.setInt(1, idLot);
                    stmtVerifLot.setInt(2, idMarchandise);
                    ResultSet rsVerifLot = stmtVerifLot.executeQuery();
                    
                    if (!rsVerifLot.next()) {
                        System.out.println("ERREUR: Lot non trouvé");
                        conn.rollback();
                        return;
                    }
                    
                    double stockActuel = rsVerifLot.getDouble("QUANTITEDISPONIBLE");
                    if (stockActuel < quantitePerte) {
                        System.out.println("ERREUR: Stock insuffisant. Stock actuel: " + stockActuel);
                        conn.rollback();
                        return;
                    }
                    rsVerifLot.close();
                    stmtVerifLot.close();
                        
                    // Mettre à jour le lot:
                    String sqlUpdate = "UPDATE LOT SET QUANTITEDISPONIBLE = QUANTITEDISPONIBLE - ? " +
                                    "WHERE IDLOT = ? AND IDMARCHANDISE = ?";
                    PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
                    stmtUpdate.setDouble(1, quantitePerte);
                    stmtUpdate.setInt(2, idLot);
                    stmtUpdate.setInt(3, idMarchandise);
                    stmtUpdate.executeUpdate();
                    stmtUpdate.close();
                    
                } else if (idLot == 0) {
                    // Vérifier que le contenant existe et a assez de stock
                    String sqlVerifContenant = "SELECT STOCK FROM CONTENANT WHERE IDMARCHANDISE = ?";
                    PreparedStatement stmtVerifContenant = conn.prepareStatement(sqlVerifContenant);
                    stmtVerifContenant.setInt(1, idMarchandise);
                    ResultSet rsVerifContenant = stmtVerifContenant.executeQuery();
                    
                    if (!rsVerifContenant.next()) {
                        System.out.println("ERREUR: Contenant non trouvé");
                        conn.rollback();
                        return;
                    }
                    
                    int stockActuel = rsVerifContenant.getInt("STOCK");
                    if (stockActuel < quantitePerte) {
                        System.out.println("ERREUR: Stock insuffisant. Stock actuel: " + stockActuel);
                        conn.rollback();
                        return;
                    }
                    rsVerifContenant.close();
                    stmtVerifContenant.close();
                    
                    // Mettre à jour le contenant:
                    String sqlUpdate = "UPDATE CONTENANT SET STOCK = STOCK - ? " +
                                    "WHERE IDMARCHANDISE = ?";
                    PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
                    stmtUpdate.setDouble(1, quantitePerte);
                    stmtUpdate.setInt(2, idMarchandise);
                    stmtUpdate.executeUpdate();
                    stmtUpdate.close();
                }
                    
                conn.commit();
                System.out.println(" Perte enregistrée avec succès (ID Perte: " + nouvelIdPerte + ")");
                System.out.println("  - Quantité déduite: " + quantitePerte);
                System.out.println("  - Nature: " + naturePerte);
                
            } catch (SQLException e) {
                conn.rollback();
                System.out.println(" Erreur lors de l'enregistrement de la perte: " + e.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }
            
        } catch (SQLException e) {
            System.out.println("Erreur: " + e.getMessage());
        }
    }
    
    private int genererNouvelIdPerte(int idLot, int idMarchandise) throws SQLException {
        String sql = "SELECT NVL(MAX(IDPERTE), 0) + 1 as NOUVEAU_ID " +
                    "FROM PERTE " +
                    "WHERE IDLOT = ? AND IDMARCHANDISE = ?";
        
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, idLot);
        stmt.setInt(2, idMarchandise);
        ResultSet rs = stmt.executeQuery();
        
        int nouvelId = 1;
        if (rs.next()) {
            nouvelId = rs.getInt("NOUVEAU_ID");
        }
        rs.close();
        stmt.close();
        return nouvelId;
    }

    private void consulterProduitsHorsSaison() {
        System.out.println("\n--- PRODUITS HORS SAISON ---");
        
        try {
            String sql = "SELECT p.IDPRODUIT, p.NOMPRODUIT, p.CATEGORIEPRODUIT, " +
                        "       pd.DEBUT as PROCHAINE_DEBUT, pd.FIN as PROCHAINE_FIN " +
                        "FROM PRODUIT p " +
                        "JOIN PERIODEDISPOPARPRODUIT pdp ON p.IDPRODUIT = pdp.IDPRODUIT " +
                        "JOIN PERIODEDISPONIBILITE pd ON pdp.IDDISPONIBILITE = pd.IDDISPONIBILITE " +
                        "WHERE SYSDATE NOT BETWEEN pd.DEBUT AND pd.FIN " +
                        "AND pd.DEBUT > SYSDATE " +
                        "ORDER BY pd.DEBUT";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            System.out.printf("%-6s %-25s %-15s %-15s %-15s%n",
                "ID", "PRODUIT", "CATEGORIE", "PROCHAINE DEBUT", "PROCHAINE FIN");
            System.out.println("=========================================================================");
            
            boolean hasProduits = false;
            while (rs.next()) {
                hasProduits = true;
                System.out.printf("%-6d %-25s %-15s %-15s %-15s%n",
                    rs.getInt("IDPRODUIT"),
                    rs.getString("NOMPRODUIT"),
                    rs.getString("CATEGORIEPRODUIT"),
                    rs.getDate("PROCHAINE_DEBUT"),
                    rs.getDate("PROCHAINE_FIN"));
            }
            
            if (!hasProduits) {
                System.out.println("Aucun produit hors saison ou toutes les saisons sont en cours.");
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.out.println("Erreur consultation produits hors saison: " + e.getMessage());
        }
    }

    private void gestionDroitOubli() {
        System.out.println("\n--- GESTION DROIT A L'OUBLI ---");
        
        try {
            // Clients avec commandes finalisées
            String sql = "SELECT c.IDCLIENT, c.EMAILCLIENT, c.NOMCLIENT, c.PRENOMCLIENT, c.PERMISSIONOUBLIE " +
                    "FROM CLIENT c " +
                    "WHERE EXISTS (SELECT 1 FROM COMMANDE cmd WHERE cmd.IDCLIENT = c.IDCLIENT AND cmd.STATUT IN ('Recuperee', 'Livree')) " +
                    "ORDER BY c.IDCLIENT";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            System.out.println("Clients avec commandes finalisees:");
            System.out.printf("%-8s %-25s %-20s %-15s %-12s%n", 
                "ID", "EMAIL", "NOM", "PRENOM", "DROIT OUBLI");
            System.out.println("============================================================");
            
            boolean hasClients = false;
            while (rs.next()) {
                hasClients = true;
                String droitOubli = rs.getInt("PERMISSIONOUBLIE") == 1 ? "AUTORISE" : "REFUSE";
                
                System.out.printf("%-8d %-25s %-20s %-15s %-12s%n",
                    rs.getInt("IDCLIENT"),
                    rs.getString("EMAILCLIENT"),
                    rs.getString("NOMCLIENT"),
                    rs.getString("PRENOMCLIENT"),
                    droitOubli);
            }
            rs.close();
            stmt.close();
            
            if (!hasClients) {
                System.out.println("Aucun client avec commandes finalisees.");
                return;
            }
            
            System.out.print("\nID du client a anonymiser: ");
            int idClient = scanner.nextInt();
            scanner.nextLine();
        
            // Vérifier le client
            String sqlVerif = "SELECT EMAILCLIENT, PERMISSIONOUBLIE FROM CLIENT WHERE IDCLIENT = ?";
            PreparedStatement stmtVerif = conn.prepareStatement(sqlVerif);
            stmtVerif.setInt(1, idClient);
            ResultSet rsVerif = stmtVerif.executeQuery();
            
            if (!rsVerif.next()) {
                System.out.println("Client non trouve.");
                return;
            }
            
            String email = rsVerif.getString("EMAILCLIENT");
            int permissionOubli = rsVerif.getInt("PERMISSIONOUBLIE");
            rsVerif.close();
            stmtVerif.close();
            
            if (permissionOubli == 0) {
                System.out.print("Client a refuse le droit a l'oubli. Le supprimer comme meme? (oui/non): ");
                String reponse = scanner.nextLine();
                if (!"oui".equalsIgnoreCase(reponse)) return;
            }
        
            System.out.print("Confirmer l'anonymisation? (oui/non): ");
            String confirmation = scanner.nextLine();
            
            if ("oui".equalsIgnoreCase(confirmation)) {
                anonymiserClient(idClient, email);
            }
            
        } catch (SQLException e) {
            System.out.println("Erreur: " + e.getMessage());
        }
    }
    
    private void suppressionAnciennesCommandes() {
        System.out.println("\n--- Suppression COMMANDES > 10 ANS ---");
        
        try {
            String sql = "SELECT IDCOMMANDE, IDCLIENT, DATECOMMANDE, STATUT, TOTALPRIX " +
                    "FROM COMMANDE WHERE DATECOMMANDE <= ADD_MONTHS(SYSDATE, -120)";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            System.out.println("Commandes de plus de 10 ans:");
            System.out.printf("%-8s %-8s %-15s %-12s %-10s%n", 
                "ID CMD", "ID CLIENT", "DATE", "STATUT", "MONTANT");
            System.out.println("==================================================");
                
            boolean hasCommandes = false;
            while (rs.next()) {
                hasCommandes = true;
                System.out.printf("%-8d %-8d %-15s %-12s %-10.2f%n",
                    rs.getInt("IDCOMMANDE"),
                    rs.getInt("IDCLIENT"),
                    rs.getDate("DATECOMMANDE"),
                    rs.getString("STATUT"),
                    rs.getDouble("TOTALPRIX"));
            }
            rs.close();
            stmt.close();
        
            if (!hasCommandes) {
                System.out.println("Aucune commande a supprimerr.");
                return;
            }
            
            System.out.print("Supprimerr ces commandes? (oui/non): ");
            String confirmation = scanner.nextLine();
            
            if ("oui".equalsIgnoreCase(confirmation)) {
                supprimerCommandes();
            }
            
        } catch (SQLException e) {
            System.out.println("Erreur: " + e.getMessage());
        }
    }

    private void supprimerCommandes() {
        try {
            conn.setAutoCommit(false);
            
            // Supprimer lignes de commande
            String sqlLignes = "DELETE FROM LIGNECOMMANDE WHERE IDCOMMANDE IN " +
                            "(SELECT IDCOMMANDE FROM COMMANDE WHERE DATECOMMANDE <= ADD_MONTHS(SYSDATE, -120))";
            PreparedStatement stmtLignes = conn.prepareStatement(sqlLignes);
            int lignes = stmtLignes.executeUpdate(sqlLignes);
            stmtLignes.close();
        
            // Supprimer commandes
            String sqlCommandes = "DELETE FROM COMMANDE WHERE DATECOMMANDE <= ADD_MONTHS(SYSDATE, -120)";
            PreparedStatement stmtCommandes = conn.prepareStatement(sqlCommandes);
            int commandes = stmtCommandes.executeUpdate(sqlCommandes);
            stmtCommandes.close();
            
            conn.commit();
            System.out.println(lignes + " lignes et " + commandes + " commandes supprimees.");
            
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) {}
            System.out.println("Erreur suppression: " + e.getMessage());
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ex) {}
        }
    }

    private void anonymiserClient(int idClient, String email) {
        try {
            conn.setAutoCommit(false);
            
            // 1. Supprimer les adresses liées au client
            String sqlDeleteAdresses = "DELETE FROM ADRESSECLIENT WHERE EMAILCLIENT = ?";
            PreparedStatement stmtAdresses = conn.prepareStatement(sqlDeleteAdresses);
            stmtAdresses.setString(1, email);
            int adressesSupprimees = stmtAdresses.executeUpdate();
            stmtAdresses.close();
            
            // 2. Supprimer le client de la table CLIENT (pas de problème avec les commandes)
            String sqlDeleteClient = "DELETE FROM CLIENT WHERE IDCLIENT = ?";
            PreparedStatement stmtClient = conn.prepareStatement(sqlDeleteClient);
            stmtClient.setInt(1, idClient);
            int clientSupprime = stmtClient.executeUpdate();
            stmtClient.close();
            
            conn.commit();
            System.out.println("Client supprime avec succes.");
            System.out.println(adressesSupprimees + " adresse(s) supprimee(s)");
            System.out.println("Les commandes restent liees a CLIENTID pour l'historique");
            
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) {}
            System.out.println("Erreur suppression client: " + e.getMessage());
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ex) {}
        }
    }
}