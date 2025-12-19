import java.sql.*;
import java.nio.file.*;
import java.io.*;

public class Population{
    public static void main(String[] args) {
        try {
            // Chemin vers le fichier SQL
            String cheminSQL = "./sql/population.sql"; 
            
            // Connexion à la base
            Connection conn = DriverManager.getConnection(
                "jdbc:oracle:thin:@oracle1.ensimag.fr:1521:oracle1", 
                "bennassa", "bennassa"
            );
            System.out.println("Connexion réussie");
            
            // Lire le fichier SQL
            String sql = new String(Files.readAllBytes(Paths.get(cheminSQL)));
            
            // Exécuter les requêtes
            Statement stmt = conn.createStatement();
            String[] requetes = sql.split(";");
            
            for (String requete : requetes) {
                if (!requete.trim().isEmpty()) {
                    System.out.println("Exécution: " + requete.trim().substring(0, Math.min(30, requete.trim().length())) + "...");
                    stmt.execute(requete);
                }
            }
            
            stmt.close();
            conn.close();
            System.out.println("la polpulation est exécuté avec succès!");
            
        } catch (Exception e) {
            System.out.println("Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }
}