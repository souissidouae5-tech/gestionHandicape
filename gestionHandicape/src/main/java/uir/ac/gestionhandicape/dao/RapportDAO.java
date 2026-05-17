package uir.ac.gestionhandicape.dao;

import uir.ac.gestionhandicape.database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RapportDAO {

    private final Connection connection;

    public RapportDAO() {
        connection = DBConnection.getInstance().getConnection();
    }

    public boolean ajouterRapport(String titre,
                                  String format,
                                  String cheminFichier,
                                  int idCompte) {

        String sql =
                "INSERT INTO rapport " +
                        "(titre, format, chemin_fichier, id_compte) " +
                        "VALUES (?, ?, ?, ?)";

        try {
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, titre);
            ps.setString(2, format);
            ps.setString(3, cheminFichier);
            ps.setInt(4, idCompte);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String> listerRapports() {

        String sql =
                "SELECT titre, format, chemin_fichier FROM rapport ORDER BY date_creation DESC";

        List<String> rapports = new ArrayList<>();

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {
                rapports.add(
                        rs.getString("titre") + " (" +
                                rs.getString("format") + ") - " +
                                rs.getString("chemin_fichier")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return rapports;
    }

    public boolean supprimerRapport(int idRapport) {

        String sql =
                "DELETE FROM rapport WHERE id_rapport = ?";

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setInt(1, idRapport);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
