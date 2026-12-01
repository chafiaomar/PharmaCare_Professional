package ma.pharmacie;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DB {
    private static final String URL = System.getenv().getOrDefault(
        "PHARMA_DB_URL",
        "jdbc:mysql://localhost:3306/gestion_pharmacie?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
    );
    private static final String USER = System.getenv().getOrDefault("PHARMA_DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("PHARMA_DB_PASSWORD", "Omar@2006");

    private DB() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

}
