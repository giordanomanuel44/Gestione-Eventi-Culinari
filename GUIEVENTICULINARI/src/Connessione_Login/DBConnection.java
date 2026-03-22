package Connessione_Login;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/eventiculinari";
    private static final String USER = "root";
    private static final String PASSWORD = "sGK512-liI+3Rt";

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.out.println("Errore di connessione al database!");
            e.printStackTrace();
            return null;
        }
    }
}
