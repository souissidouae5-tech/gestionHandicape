package uir.ac.gestionhandicape.dao;

import uir.ac.gestionhandicape.database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    private final Connection connection;

    public NotificationDAO() {

        connection =
                DBConnection.getInstance().getConnection();
    }

    public boolean ajouterNotification(String titre,
                                       String message,
                                       int idCompte) {

        String sql =
                "INSERT INTO notification " +
                        "(titre, message, id_compte) " +
                        "VALUES (?, ?, ?)";

        try {

            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setString(1, titre);
            ps.setString(2, message);
            ps.setInt(3, idCompte);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            e.printStackTrace();
            return false;
        }
    }

    public boolean notifierAdminsCreationCompte(String nom,
                                                String prenom,
                                                String typeHandicap) {

        String selectAdmins =
                "SELECT DISTINCT id_compte FROM compte " +
                        "WHERE actif = TRUE AND (" +
                        "UPPER(role) IN ('ADMIN', 'ADMINISTRATEUR') " +
                        "OR LOWER(login) LIKE '%admin%' " +
                        "OR LOWER(email) LIKE '%admin%'" +
                        ")";

        String insertNotification =
                "INSERT INTO notification " +
                        "(titre, message, id_compte) " +
                        "VALUES (?, ?, ?)";

        String message =
                "Demande de création de compte étudiant\n" +
                        "Nom : " + nom + "\n" +
                        "Prénom : " + prenom + "\n" +
                        "Type de handicap : " + typeHandicap;

        try {
            PreparedStatement select =
                    connection.prepareStatement(selectAdmins);

            ResultSet rs =
                    select.executeQuery();

            int total = 0;
            while (rs.next()) {
                total += insererNotificationCreationCompte(insertNotification, message, rs.getInt("id_compte"));
            }

            if (total > 0) {
                return true;
            }

            return insererNotificationCreationCompte(insertNotification, message, 1) > 0;

        } catch (SQLException e) {
            return insererNotificationCreationCompte(insertNotification, message, 1) > 0;
        }
    }

    public List<String> listerDemandesCreationCompteAdmin() {

        String sql =
                "SELECT titre, message FROM notification " +
                        "WHERE titre = ? " +
                        "ORDER BY id_notification DESC";

        List<String> demandes = new ArrayList<>();

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setString(1, "Demande création compte étudiant");

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {
                demandes.add(rs.getString("message"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return demandes;
    }

    private int insererNotificationCreationCompte(String sql,
                                                  String message,
                                                  int idCompte) {
        try {
            PreparedStatement insert =
                    connection.prepareStatement(sql);

            insert.setString(1, "Demande création compte étudiant");
            insert.setString(2, message);
            insert.setInt(3, idCompte);

            return insert.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public List<String> listerNotifications(int idCompte) {

        String sql =
                "SELECT titre, message FROM notification WHERE id_compte = ? ORDER BY date_creation DESC";

        List<String> notifications = new ArrayList<>();

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setInt(1, idCompte);

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {
                notifications.add(rs.getString("titre") + " : " + rs.getString("message"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return notifications;
    }

    public boolean marquerCommeLue(int idNotification) {

        String sql =
                "UPDATE notification SET lu = TRUE WHERE id_notification = ?";

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setInt(1, idNotification);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean marquerToutesCommeLues(int idCompte) {

        String sql =
                "UPDATE notification SET lu = TRUE WHERE id_compte = ?";

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setInt(1, idCompte);

            return ps.executeUpdate() >= 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean supprimerNotification(int idNotification) {

        String sql =
                "DELETE FROM notification WHERE id_notification = ?";

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setInt(1, idNotification);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
