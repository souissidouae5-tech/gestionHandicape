package uir.ac.gestionhandicape.dao;

import uir.ac.gestionhandicape.service.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class CompteDAO extends DaoSupport {

    public boolean login(String login, String motDePasse) {

        String sql =
                "SELECT id_compte, mot_de_passe FROM compte WHERE login = ? AND actif = TRUE";

        try {
            Connection connection = getConnection();
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, login);

            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                return false;
            }

            String storedPassword = rs.getString("mot_de_passe");
            boolean valid = PasswordHasher.verify(motDePasse, storedPassword);

            if (valid && !PasswordHasher.isHashed(storedPassword)) {
                modifierMotDePasse(rs.getInt("id_compte"), motDePasse);
            }

            return valid;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int ajouterCompte(String login,
                             String motDePasse,
                             String email,
                             String role) {

        String sql =
                "INSERT INTO compte " +
                        "(login, mot_de_passe, email, role) " +
                        "VALUES (?, ?, ?, ?)";

        try {
            Connection connection = getConnection();
            PreparedStatement ps =
                    connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, login);
            ps.setString(2, PasswordHasher.hash(motDePasse));
            ps.setString(3, email);
            ps.setString(4, role);

            if (ps.executeUpdate() == 0) {
                return -1;
            }

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    public int trouverIdParLogin(String login) {

        String sql =
                "SELECT id_compte FROM compte WHERE login = ?";

        try {
            Connection connection = getConnection();
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setString(1, login);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("id_compte");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    public boolean existeLogin(String login) {

        String sql =
                "SELECT 1 FROM compte WHERE login = ?";

        try {
            Connection connection = getConnection();
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setString(1, login);

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
            return true;
        }
    }

    public boolean existeEmail(String email) {

        String sql =
                "SELECT 1 FROM compte WHERE email = ?";

        try {
            Connection connection = getConnection();
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
            return true;
        }
    }

    public String trouverRoleParLogin(String login) {

        String sql =
                "SELECT role FROM compte WHERE login = ?";

        try {
            Connection connection = getConnection();
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setString(1, login);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("role");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean modifierMotDePasse(int idCompte,
                                      String nouveauMotDePasse) {

        String sql =
                "UPDATE compte SET mot_de_passe = ? WHERE id_compte = ?";

        try {
            Connection connection = getConnection();
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setString(1, PasswordHasher.hash(nouveauMotDePasse));
            ps.setInt(2, idCompte);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean modifierActif(int idCompte,
                                 boolean actif) {

        String sql =
                "UPDATE compte SET actif = ? WHERE id_compte = ?";

        try {
            Connection connection = getConnection();
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setBoolean(1, actif);
            ps.setInt(2, idCompte);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean modifierEmail(int idCompte,
                                 String email) {

        String sql =
                "UPDATE compte SET email = ? WHERE id_compte = ?";

        try {
            Connection connection = getConnection();
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setString(1, email);
            ps.setInt(2, idCompte);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean supprimerCompte(int idCompte) {

        String sql =
                "DELETE FROM compte WHERE id_compte = ?";

        try {
            Connection connection = getConnection();
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setInt(1, idCompte);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
