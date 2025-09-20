package Repository;

import org.sqlite.SQLiteDataSource;

import java.sql.Connection;
import java.sql.SQLException;

//public class DataBaseService {
//    private static final String JDBC_URL = "jdbc:sqlite:src/main/resources/librarydatabase.db";
//    private Connection conn;
//
//    public void openConnection() {
//        try {
//            if (conn == null || conn.isClosed()) {
//                SQLiteDataSource ds = new SQLiteDataSource();
//                ds.setUrl(JDBC_URL);
//                conn = ds.getConnection();
//                System.out.println("Database connection opened.");
//            }
//        } catch (SQLException e) {
//            throw new RuntimeException("Eroare la deschiderea conexiunii către baza de date", e);
//        }
//    }
//
//    public void closeConnection() {
//        try {
//            if (conn != null && !conn.isClosed()) {
//                conn.close();
//                System.out.println("Database connection closed.");
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//    }
//
//    public Connection getConnection() {
//        return conn;
//    }
//}
//

public class DataBaseService {
    private static final String JDBC_URL = "jdbc:sqlite:src/main/resources/librarydatabase.db";
    private Connection conn;
    private boolean isConnectionOpen = false;

    public synchronized void openConnection() throws SQLException {
        if (conn == null || conn.isClosed()) {
            SQLiteDataSource ds = new SQLiteDataSource();
            ds.setUrl(JDBC_URL);
            conn = ds.getConnection();
            isConnectionOpen = true;
            System.out.println("Database connection opened.");
        }
    }

    public synchronized Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed()) {
            openConnection();
        }
        return conn;
    }

    public synchronized void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                isConnectionOpen = false;
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }

    public synchronized boolean isConnectionOpen() {
        return isConnectionOpen;
    }
}
