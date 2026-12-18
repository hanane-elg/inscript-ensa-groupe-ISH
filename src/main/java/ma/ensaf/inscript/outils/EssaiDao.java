package ma.ensaf.inscript.outils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import ma.ensaf.inscript.dao.ModuleDaoJdbc;
import ma.ensaf.inscript.model.Module;

/** Essai du DAO sans Tomcat : Run As > Java Application. */
public class EssaiDao {

    private static final String URL = "jdbc:mysql://localhost:3306/inscript_ensa";
    private static final String UTILISATEUR = "inscript";
    private static final String MOT_DE_PASSE = "inscript2026";

    public static void main(String[] args) throws Exception {
        ModuleDaoJdbc dao = new ModuleDaoJdbc(URL, UTILISATEUR, MOT_DE_PASSE);

        System.out.println("--- findByFiliere(\"GI\")");
        for (Module m : dao.findByFiliere("GI")) {
            System.out.println(m.getCode() + " " + m.getIntitule() + " (" + m.getPlaces() + " places)");
        }
        Module m233 = dao.findByCode("M233");
        System.out.println("--- findByCode(\"M233\") : " + m233.getCode() + ", " + m233.getPlaces() + " place");
        System.out.println("--- findByCode(\"Z999\") : " + dao.findByCode("Z999"));

        // Étape 6 : l'injection SQL
        String piege = "GI' OR '1'='1";
        System.out.println("--- PreparedStatement avec " + piege);
        System.out.println(dao.findByFiliere(piege).size() + " module(s)");
        System.out.println("--- Statement concaténé avec " + piege);
        System.out.println(findByFiliereConcatene(piege).size() + " module(s)");
    }

    /** VOLONTAIREMENT FAUTIVE : à ne jamais mettre dans l'application. */
    private static List<String> findByFiliereConcatene(String filiere) throws SQLException {
        String sql = "SELECT code FROM module WHERE filiere = '" + filiere + "'";
        System.out.println("SQL envoyé : " + sql);
        List<String> codes = new ArrayList<>();
        try (Connection cx = DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE);
                Statement st = cx.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                codes.add(rs.getString("code"));
            }
        }
        return codes;
    }
}
