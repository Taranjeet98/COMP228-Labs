package lotto;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    public static final String DB_URL = "jdbc:mysql://localhost:3306/lotto_db";
    public static final String DB_USER = "root";
    public static final String DB_PASS = "Matharu@1998";

    public static Connection getDBConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }
}