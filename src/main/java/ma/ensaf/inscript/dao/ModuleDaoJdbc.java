package ma.ensaf.inscript.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ma.ensaf.inscript.model.Module;

/** ModuleDao en JDBC : la seule classe qui contient du SQL. Toujours des PreparedStatement. */
public class ModuleDaoJdbc implements ModuleDao {

    private static final String COLONNES = "SELECT code, intitule, filiere, semestre, places FROM module";

    private final String url;
    private final String utilisateur;
    private final String motDePasse;

    public ModuleDaoJdbc(String url, String utilisateur, String motDePasse) {
        this.url = url;
        this.utilisateur = utilisateur;
        this.motDePasse = motDePasse;
    }

    @Override
    public List<Module> findAll() {
        String sql = COLONNES + " ORDER BY filiere, semestre, code";
        try (Connection cx = ouvrir(); PreparedStatement ps = cx.prepareStatement(sql)) {
            return lireTous(ps);
        } catch (SQLException e) {
            throw new DaoException("Lecture des modules impossible", e);
        }
    }

    @Override
    public List<Module> findByFiliere(String filiere) {
        String sql = COLONNES + " WHERE filiere = ? ORDER BY semestre, code";
        try (Connection cx = ouvrir(); PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, filiere);                       // jamais de concaténation
            return lireTous(ps);
        } catch (SQLException e) {
            throw new DaoException("Lecture des modules impossible : " + filiere, e);
        }
    }

    @Override
    public Module findByCode(String code) {
        String sql = COLONNES + " WHERE code = ?";
        try (Connection cx = ouvrir(); PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? lire(rs) : null;
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture du module impossible : " + code, e);
        }
    }

    @Override
    public void save(Module m) {
        String sql = "INSERT INTO module (code, intitule, filiere, semestre, places) VALUES (?, ?, ?, ?, ?)";
        try (Connection cx = ouvrir(); PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, m.getCode());
            ps.setString(2, m.getIntitule());
            ps.setString(3, m.getFiliere());
            ps.setInt(4, m.getSemestre());
            ps.setInt(5, m.getPlaces());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Enregistrement du module impossible : " + m.getCode(), e);
        }
    }

    @Override
    public void delete(String code) {
        String sql = "DELETE FROM module WHERE code = ?";
        try (Connection cx = ouvrir(); PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Suppression du module impossible : " + code, e);
        }
    }

    /**
     * Vérifier « il reste une place » et la retirer, dans UNE instruction : la base exécute un UPDATE
     * sur une ligne de façon atomique, deux appels simultanés ne peuvent pas prendre la même dernière place.
     */
    @Override
    public boolean prendrePlace(String code) {
        String sql = "UPDATE module SET places = places - 1 WHERE code = ? AND places > 0";
        try (Connection cx = ouvrir(); PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, code);
            return ps.executeUpdate() == 1;                 // 1 : place prise ; 0 : complet (ou inconnu)
        } catch (SQLException e) {
            throw new DaoException("Prise de place impossible : " + code, e);
        }
    }

    private Connection ouvrir() throws SQLException {
        return DriverManager.getConnection(url, utilisateur, motDePasse);
    }

    private static List<Module> lireTous(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            List<Module> modules = new ArrayList<>();
            while (rs.next()) {
                modules.add(lire(rs));                      // une ligne -> un Module
            }
            return modules;
        }
    }

    private static Module lire(ResultSet rs) throws SQLException {
        return new Module(rs.getString("code"), rs.getString("intitule"), rs.getString("filiere"),
                rs.getInt("semestre"), rs.getInt("places"));
    }
}
