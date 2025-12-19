import java.sql.*;
import java.nio.file.*;

public class Suppression {
    public static void main(String[] args) {
        try {
            Connection conn = DriverManager.getConnection(
                "jdbc:oracle:thin:@oracle1.ensimag.fr:1521:oracle1", 
                "bennassa", "bennassa"
            );
            System.out.println("Connexion réussie");
            
            // Lire le fichier SQL
            String sqlContent = new String(Files.readAllBytes(Paths.get("./sql/suppression.sql")));
            
            // Exécuter chaque commande
            Statement stmt = conn.createStatement();
            String[] requetes = sqlContent.split(";");
            
            for (String requete : requetes) {
                String req = requete.trim();
                if (!req.isEmpty() && !req.startsWith("--")) {
                    System.out.println("Exécution: " + req.substring(0, Math.min(50, req.length())) + "...");
                    try {
                        stmt.execute(req);
                        System.out.println(" Succès");
                    } catch (SQLException e) {
                        System.out.println(" Erreur: " + e.getMessage());
                    }
                }
            }
            
            stmt.close();
            conn.close();
            System.out.println("Toutes les tables et contraintes ont été supprimées !");
            
        } catch (Exception e) {
            System.out.println("Erreur: " + e.getMessage());
        }
    }
}