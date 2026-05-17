package uir.ac.gestionhandicape.dao;

import uir.ac.gestionhandicape.database.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import uir.ac.gestionhandicape.model.EtudiantHandicape;
import uir.ac.gestionhandicape.model.Reclamation;
import uir.ac.gestionhandicape.model.StatutReclamation;

public class ReclamationDAO {

    private final Connection connection;

    public ReclamationDAO() {
        connection = DBConnection.getInstance().getConnection();
    }

    public boolean ajouterReclamation(String objet,
                                      String contenu,
                                      int idCompte) {

        String sql =
                "INSERT INTO reclamation " +
                        "(objet, contenu, id_compte) " +
                        "VALUES (?, ?, ?)";

        try {
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, objet);
            ps.setString(2, contenu);
            ps.setInt(3, idCompte);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Reclamation> listerReclamations() {

        String sql =
                "SELECT r.*, e.cne, e.nom, e.prenom, e.type_handicape, e.filliere, e.annee, e.tel, c.login, c.mot_de_passe, c.email, c.date_creation AS date_creation_compte, c.actif " +
                        "FROM reclamation r " +
                        "LEFT JOIN etudiant_handicape e ON r.id_compte = e.id_compte " +
                        "LEFT JOIN compte c ON r.id_compte = c.id_compte " +
                        "ORDER BY r.date_creation DESC";

        List<Reclamation> reclamations = new ArrayList<>();

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {
                reclamations.add(mapperReclamation(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return reclamations;
    }

    public List<Reclamation> listerReclamationsParCompte(int idCompte) {

        String sql =
                "SELECT r.*, e.cne, e.nom, e.prenom, e.type_handicape, e.filliere, e.annee, e.tel, c.login, c.mot_de_passe, c.email, c.date_creation AS date_creation_compte, c.actif " +
                        "FROM reclamation r " +
                        "LEFT JOIN etudiant_handicape e ON r.id_compte = e.id_compte " +
                        "LEFT JOIN compte c ON r.id_compte = c.id_compte " +
                        "WHERE r.id_compte = ? " +
                        "ORDER BY r.date_creation DESC";

        List<Reclamation> reclamations = new ArrayList<>();

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setInt(1, idCompte);

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {
                reclamations.add(mapperReclamation(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return reclamations;
    }

    public boolean modifierReclamation(int idReclamation,
                                       String objet,
                                       String contenu) {

        String sql =
                "UPDATE reclamation SET objet = ?, contenu = ? WHERE id_reclamation = ?";

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setString(1, objet);
            ps.setString(2, contenu);
            ps.setInt(3, idReclamation);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean modifierStatut(int idReclamation,
                                  String statut,
                                  String reponseAdministrative) {

        String sql =
                "UPDATE reclamation SET statut = ? WHERE id_reclamation = ?";

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setString(1, statut);
            ps.setInt(2, idReclamation);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean supprimerReclamation(int idReclamation) {

        String sql =
                "DELETE FROM reclamation WHERE id_reclamation = ?";

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setInt(1, idReclamation);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Reclamation mapperReclamation(ResultSet rs) throws SQLException {

        EtudiantHandicape etudiant =
                new EtudiantHandicape(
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
                        lireDate(rs, "date_creation_compte"),
                        rs.getBoolean("actif")
                );

        Reclamation reclamation =
                new Reclamation(
                        rs.getInt("id_reclamation"),
                        rs.getString("objet"),
                        rs.getString("contenu"),
                        etudiant
                );

        reclamation.setStatut(lireStatutReclamation(rs.getString("statut")));
        reclamation.setDateCreation(lireDate(rs, "date_creation"));

        return reclamation;
    }

    private LocalDate lireDate(ResultSet rs,
                               String colonne) throws SQLException {

        Date date = rs.getDate(colonne);
        return date == null ? null : date.toLocalDate();
    }

    private StatutReclamation lireStatutReclamation(String valeur) {
        try {
            return StatutReclamation.valueOf(valeur);
        } catch (Exception e) {
            return StatutReclamation.NOUVELLE;
        }
    }
}
