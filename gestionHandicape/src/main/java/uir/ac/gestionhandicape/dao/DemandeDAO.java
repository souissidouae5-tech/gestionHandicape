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
import uir.ac.gestionhandicape.model.Demande;
import uir.ac.gestionhandicape.model.EtudiantHandicape;
import uir.ac.gestionhandicape.model.StatutDemande;
import uir.ac.gestionhandicape.model.TypeDemande;

public class DemandeDAO {

    private final Connection connection;

    public DemandeDAO() {

        connection =
                DBConnection.getInstance().getConnection();
    }

    public boolean ajouterDemande(String titre,
                                  String description,
                                  String typeDemande,
                                  int idEtudiant) {

        String sql =
                "INSERT INTO demande " +
                        "(titre, description, type_demande, id_etudiant) " +
                        "VALUES (?, ?, ?, ?)";

        try {

            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setString(1, titre);
            ps.setString(2, description);
            ps.setString(3, typeDemande);
            ps.setInt(4, idEtudiant);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            e.printStackTrace();
            return false;
        }
    }

    public List<Demande> listerDemandes() {

        String sql =
                "SELECT d.*, e.cne, e.nom, e.prenom, e.type_handicape, e.filliere, e.annee, e.tel, c.login, c.mot_de_passe, c.email, c.date_creation AS date_creation_compte, c.actif " +
                        "FROM demande d " +
                        "LEFT JOIN etudiant_handicape e ON d.id_etudiant = e.id_compte " +
                        "LEFT JOIN compte c ON d.id_etudiant = c.id_compte " +
                        "ORDER BY d.date_creation DESC";

        List<Demande> demandes = new ArrayList<>();

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {
                demandes.add(mapperDemande(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return demandes;
    }

    public List<Demande> listerDemandesParEtudiant(int idEtudiant) {

        String sql =
                "SELECT d.*, e.cne, e.nom, e.prenom, e.type_handicape, e.filliere, e.annee, e.tel, c.login, c.mot_de_passe, c.email, c.date_creation AS date_creation_compte, c.actif " +
                        "FROM demande d " +
                        "LEFT JOIN etudiant_handicape e ON d.id_etudiant = e.id_compte " +
                        "LEFT JOIN compte c ON d.id_etudiant = c.id_compte " +
                        "WHERE d.id_etudiant = ? " +
                        "ORDER BY d.date_creation DESC";

        List<Demande> demandes = new ArrayList<>();

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setInt(1, idEtudiant);

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {
                demandes.add(mapperDemande(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return demandes;
    }

    public boolean modifierDemande(int idDemande,
                                   String titre,
                                   String description,
                                   String typeDemande,
                                   String priorite) {

        String sql =
                "UPDATE demande SET titre = ?, description = ?, type_demande = ?, priorite = ? WHERE id_demande = ?";

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setString(1, titre);
            ps.setString(2, description);
            ps.setString(3, typeDemande);
            ps.setString(4, priorite);
            ps.setInt(5, idDemande);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean modifierStatut(int idDemande,
                                  String statut) {

        String sql =
                "UPDATE demande SET statut = ? WHERE id_demande = ?";

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setString(1, statut);
            ps.setInt(2, idDemande);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean supprimerDemande(int idDemande) {

        String sql =
                "DELETE FROM demande WHERE id_demande = ?";

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setInt(1, idDemande);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Demande mapperDemande(ResultSet rs) throws SQLException {

        EtudiantHandicape etudiant =
                new EtudiantHandicape(
                        rs.getString("cne"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("type_handicape"),
                        rs.getString("filliere"),
                        rs.getInt("annee"),
                        rs.getString("tel"),
                        rs.getInt("id_etudiant"),
                        rs.getString("login"),
                        rs.getString("mot_de_passe"),
                        rs.getString("email"),
                        lireDate(rs, "date_creation_compte"),
                        rs.getBoolean("actif")
                );

        Demande demande =
                new Demande(
                        rs.getInt("id_demande"),
                        rs.getString("titre"),
                        rs.getString("description"),
                        lireTypeDemande(rs.getString("type_demande")),
                        rs.getString("priorite"),
                        etudiant
                );

        demande.setStatut(lireStatutDemande(rs.getString("statut")));
        demande.setDateCreation(lireDate(rs, "date_creation"));

        return demande;
    }

    private LocalDate lireDate(ResultSet rs,
                               String colonne) throws SQLException {

        Date date = rs.getDate(colonne);
        return date == null ? null : date.toLocalDate();
    }

    private TypeDemande lireTypeDemande(String valeur) {
        try {
            return TypeDemande.valueOf(valeur);
        } catch (Exception e) {
            return TypeDemande.AUTRE;
        }
    }

    private StatutDemande lireStatutDemande(String valeur) {
        try {
            return StatutDemande.valueOf(valeur);
        } catch (Exception e) {
            return StatutDemande.EN_ATTENTE;
        }
    }
}
