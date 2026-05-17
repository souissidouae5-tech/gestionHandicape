package uir.ac.gestionhandicape.dao;

import uir.ac.gestionhandicape.database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ArchiveDAO {

    private final Connection connection;

    public ArchiveDAO() {
        connection = DBConnection.getInstance().getConnection();
    }

    public boolean ajouterArchive(String typeElement,
                                  int idElement,
                                  String contenuJson,
                                  int archivedBy,
                                  String motif) {

        String sql =
                "INSERT INTO archive " +
                        "(type_element, id_element, contenu_json, archived_by, motif) " +
                        "VALUES (?, ?, ?, ?, ?)";

        try {
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, typeElement);
            ps.setInt(2, idElement);
            ps.setString(3, contenuJson);
            ps.setInt(4, archivedBy);
            ps.setString(5, motif);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String> listerArchives() {

        String sql =
                "SELECT id_archive, type_element, id_element, motif, date_archivage FROM archive ORDER BY date_archivage DESC";

        List<String> archives = new ArrayList<>();

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {
                archives.add(
                        rs.getInt("id_archive") + " - " +
                                rs.getString("type_element") + " #" +
                                rs.getInt("id_element") + " - " +
                                rs.getString("motif")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return archives;
    }

    public List<ArchiveInfo> listerArchivesDetails() {

        String sql =
                "SELECT id_archive, type_element, id_element, motif, date_archivage FROM archive ORDER BY date_archivage DESC";

        List<ArchiveInfo> archives = new ArrayList<>();

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {
                archives.add(new ArchiveInfo(
                        rs.getInt("id_archive"),
                        rs.getString("type_element"),
                        rs.getInt("id_element"),
                        rs.getString("motif"),
                        String.valueOf(rs.getTimestamp("date_archivage"))
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return archives;
    }

    public boolean supprimerArchive(int idArchive) {

        String sql =
                "DELETE FROM archive WHERE id_archive = ?";

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setInt(1, idArchive);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static class ArchiveInfo {
        private final int id;
        private final String type;
        private final int idElement;
        private final String motif;
        private final String dateArchivage;

        public ArchiveInfo(int id, String type, int idElement, String motif, String dateArchivage) {
            this.id = id;
            this.type = type;
            this.idElement = idElement;
            this.motif = motif;
            this.dateArchivage = dateArchivage;
        }

        public int getId() {
            return id;
        }

        public String getType() {
            return type;
        }

        public int getIdElement() {
            return idElement;
        }

        public String getMotif() {
            return motif;
        }

        public String getDateArchivage() {
            return dateArchivage;
        }
    }
}
