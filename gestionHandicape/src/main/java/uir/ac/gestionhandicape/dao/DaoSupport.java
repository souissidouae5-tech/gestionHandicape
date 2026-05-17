package uir.ac.gestionhandicape.dao;

import uir.ac.gestionhandicape.database.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;

abstract class DaoSupport {

    protected Connection getConnection() throws SQLException {
        Connection connection = DBConnection.getInstance().getConnection();
        if (connection == null) {
            throw new SQLException("Connexion à la base de données indisponible.");
        }
        return connection;
    }
}
