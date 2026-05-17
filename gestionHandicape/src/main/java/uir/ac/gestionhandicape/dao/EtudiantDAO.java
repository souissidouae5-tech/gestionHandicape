package uir.ac.gestionhandicape.dao;

import uir.ac.gestionhandicape.database.DBConnection;
import uir.ac.gestionhandicape.model.EtudiantHandicape;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EtudiantDAO {

    private final Connection connection;

    public EtudiantDAO() {
        connection = DBConnection.getInstance().getConnection();
    }

    public boolean ajouterEtudiant(String cne,
                                   String nom,
                                   String prenom,
                                   String typeHandicape,
                                   String filliere,
                                   int annee,
                                   String tel,
                                   int idCompte) {

        String sql =
                "INSERT INTO etudiant_handicape " +
                        "(cne, nom, prenom, type_handicape, filliere, annee, tel, id_compte) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setString(1, cne);
            ps.setString(2, nom);
            ps.setString(3, prenom);
            ps.setString(4, typeHandicape);
            ps.setString(5, filliere);
            ps.setInt(6, annee);
            ps.setString(7, tel);
            ps.setInt(8, idCompte);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean existeCne(String cne) {

        String sql =
                "SELECT 1 FROM etudiant_handicape WHERE cne = ?";

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setString(1, cne);

            ResultSet rs =
                    ps.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
            return true;
        }
    }

    public List<EtudiantHandicape> listerEtudiants() {

        String sql =
                "SELECT c.id_compte, " +
                        "COALESCE(e.cne, '') AS cne, " +
                        "COALESCE(e.nom, c.login) AS nom, " +
                        "COALESCE(e.prenom, '') AS prenom, " +
                        "COALESCE(e.type_handicape, '') AS type_handicape, " +
                        "COALESCE(e.filliere, '') AS filliere, " +
                        "COALESCE(e.annee, 0) AS annee, " +
                        "COALESCE(e.tel, '') AS tel, " +
                        "c.login, c.mot_de_passe, c.email, c.date_creation, c.actif " +
                        "FROM compte c " +
                        "LEFT JOIN etudiant_handicape e ON e.id_compte = c.id_compte " +
                        "WHERE c.role = 'ETUDIANT' " +
                        "ORDER BY c.actif DESC, nom, prenom, c.email";

        List<EtudiantHandicape> etudiants = new ArrayList<>();

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {
                etudiants.add(mapperEtudiant(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return etudiants;
    }

    public EtudiantHandicape trouverParCompte(int idCompte) {

        String sql =
                "SELECT e.*, c.login, c.mot_de_passe, c.email, c.date_creation, c.actif " +
                        "FROM etudiant_handicape e " +
                        "INNER JOIN compte c ON e.id_compte = c.id_compte " +
                        "WHERE e.id_compte = ?";

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setInt(1, idCompte);

            ResultSet rs =
                    ps.executeQuery();

            if (rs.next()) {
                return mapperEtudiant(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean modifierEtudiant(String cne,
                                    String nom,
                                    String prenom,
                                    String typeHandicape,
                                    String filliere,
                                    int annee,
                                    String tel,
                                    int idCompte) {

        String sql =
                "UPDATE etudiant_handicape " +
                        "SET cne = ?, nom = ?, prenom = ?, type_handicape = ?, filliere = ?, annee = ?, tel = ? " +
                        "WHERE id_compte = ?";

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setString(1, cne);
            ps.setString(2, nom);
            ps.setString(3, prenom);
            ps.setString(4, typeHandicape);
            ps.setString(5, filliere);
            ps.setInt(6, annee);
            ps.setString(7, tel);
            ps.setInt(8, idCompte);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean supprimerEtudiant(int idCompte) {

        String sql =
                "DELETE FROM etudiant_handicape WHERE id_compte = ?";

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setInt(1, idCompte);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private EtudiantHandicape mapperEtudiant(ResultSet rs) throws SQLException {
        return new EtudiantHandicape(
                rs.getString("cne"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("type_handicape"),
                rs.getString("filliere"),
                rs.getInt("annee"),
                rs.getString("tel"),
                rs.getInt("id_compte"),
                rs.getString("login"),
                rs.getString("mot_de_passe"),
                rs.getString("email"),
                lireDate(rs, "date_creation"),
                rs.getBoolean("actif")
        );
    }

    private LocalDate lireDate(ResultSet rs,
                               String colonne) throws SQLException {

        Date date = rs.getDate(colonne);
        return date == null ? null : date.toLocalDate();
    }
}
