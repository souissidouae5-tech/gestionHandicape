package uir.ac.gestionhandicape.dao;

import uir.ac.gestionhandicape.database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PieceJointeReclamationDAO {

    private final Connection connection;

    public PieceJointeReclamationDAO() {
        connection = DBConnection.getInstance().getConnection();
    }

    public boolean ajouterPieceJointe(String nomFichier,
                                      String typeMime,
                                      long taille,
                                      String cheminFichier,
                                      int idReclamation) {

        String sql =
                "INSERT INTO piece_jointe_reclamation " +
                        "(nom_fichier, type_mime, taille, chemin_fichier, id_reclamation) " +
                        "VALUES (?, ?, ?, ?, ?)";

        try {
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, nomFichier);
            ps.setString(2, typeMime);
            ps.setLong(3, taille);
            ps.setString(4, cheminFichier);
            ps.setInt(5, idReclamation);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String> listerPiecesParReclamation(int idReclamation) {

        String sql =
                "SELECT nom_fichier, chemin_fichier FROM piece_jointe_reclamation WHERE id_reclamation = ?";

        List<String> pieces = new ArrayList<>();

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setInt(1, idReclamation);

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {
                pieces.add(rs.getString("nom_fichier") + " - " + rs.getString("chemin_fichier"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return pieces;
    }

    public boolean supprimerPieceJointe(int idPiece) {

        String sql =
                "DELETE FROM piece_jointe_reclamation WHERE id_piece = ?";

        try {
            PreparedStatement ps =
                    connection.prepareStatement(sql);

            ps.setInt(1, idPiece);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
