package Repository;

import Domain.Librarian;

import java.sql.*;

public class RepoLibrarianSQL extends Repository<Librarian> {
    private final DataBaseService dbService;
    private final Connection conn;

    public RepoLibrarianSQL(DataBaseService dbService) throws SQLException {
        this.dbService = dbService;
        dbService.openConnection();
        this.conn = dbService.getConnection();

        createSchema();
        loadData();
        populateDatabase();
    }

    private void loadData() {
        try (PreparedStatement statement = conn.prepareStatement("SELECT * FROM librarian");
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                Librarian librarian = new Librarian(
                        rs.getInt("id"),
                        rs.getInt("code"),
                        rs.getString("name"),
                        rs.getInt("phone"),
                        rs.getString("password")
                );
                entities.add(librarian);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void createSchema() {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS librarian (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "code INTEGER UNIQUE NOT NULL, " +
                    "name VARCHAR(100) NOT NULL, " +
                    "phone INTEGER NOT NULL, " +
                    "password VARCHAR(100) NOT NULL)");
            System.out.println("Table 'librarian' created or already exists.");
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create table", e);
        }
    }

    public void populateDatabase() throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM librarian")) {
            if (rs.next() && rs.getInt(1) > 0) {
                System.out.println("Table already contains data, skipping population.");
                return;
            }
        }

        conn.setAutoCommit(false);
        String sql = "INSERT INTO librarian (code, name, phone, password) VALUES (?, ?, ?, ?)";

        int[] codes = {1001, 1002, 1003, 1004, 1005, 1006, 1007, 1008, 1009, 1010};
        String[] names = {
                "Alice Popescu", "Bogdan Ionescu", "Clara Marinescu", "Daniela Tudor",
                "Emil Georgescu", "Felicia Stan", "George Dima", "Horia Enache",
                "Ioana Nistor", "Julia Andrei"
        };
        int[] phones = {
                712345001, 712345002, 712345003, 712345004, 712345005,
                712345006, 712345007, 712345008, 712345009, 712345010
        };
        String[] passwords = {
                "passAlice", "passBogdan", "passClara", "passDaniela", "passEmil",
                "passFelicia", "passGeorge", "passHoria", "passIoana", "passJulia"
        };

        try (PreparedStatement preparedStatement = conn.prepareStatement(sql)) {
            for (int i = 0; i < codes.length; i++) {
                preparedStatement.setInt(1, codes[i]);
                preparedStatement.setString(2, names[i]);
                preparedStatement.setInt(3, phones[i]);
                preparedStatement.setString(4, passwords[i]);
                preparedStatement.addBatch();
            }

            preparedStatement.executeBatch();
            conn.commit();
            System.out.println("Database populated successfully with " + codes.length + " librarians.");
        } catch (SQLException e) {
            conn.rollback();
            throw new SQLException("Error populating database: " + e.getMessage(), e);
        } finally {
            conn.setAutoCommit(true);
        }
    }

    @Override
    public void addEntity(Librarian librarian) throws Exception {
        super.addEntity(librarian);
        try (PreparedStatement statement = conn.prepareStatement(
                "INSERT INTO librarian (code, name, phone, password) VALUES (?, ?, ?, ?)")) {
            statement.setInt(1, librarian.getCode());
            statement.setString(2, librarian.getName());
            statement.setInt(3, librarian.getPhone());
            statement.setString(4, librarian.getPassword());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new Exception("Error saving to database", e);
        }
    }

    public void close() {
        dbService.closeConnection();
    }

    public Librarian findLibrarianByCode(int code) {
        String sql = "SELECT * FROM librarian WHERE code = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Librarian(
                            rs.getInt("id"),
                            code,
                            rs.getString("name"),
                            rs.getInt("phone"),
                            rs.getString("password")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Librarian findLibrarianByName(String name) {
        String sql = "SELECT * FROM librarian WHERE name = ?";
        try (PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, name);
            ResultSet rs = statement.executeQuery();

            if (rs.next()) {
                return new Librarian(
                        rs.getInt("id"),
                        rs.getInt("code"),
                        rs.getString("name"),
                        rs.getInt("phone"),
                        rs.getString("password")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}

