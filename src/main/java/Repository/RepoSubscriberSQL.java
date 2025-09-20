package Repository;

import Domain.Subscriber;

import java.sql.*;
import java.util.Random;

public class RepoSubscriberSQL extends Repository<Subscriber> {
    private final DataBaseService dbService;
    private final Connection conn;
    private static final Random random = new Random();

    public RepoSubscriberSQL(DataBaseService dbService) throws SQLException {
        this.dbService = dbService;
        dbService.openConnection();
        this.conn = dbService.getConnection();

        createSchema();
        loadData();
        populateDatabase();
    }

    private void loadData() {
        String sql = "SELECT * FROM subscriber";
        try (PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                Subscriber subscriber = new Subscriber(
                        rs.getInt("id"),
                        rs.getInt("code"),
                        rs.getInt("cnp"),
                        rs.getString("name"),
                        rs.getString("adress"),
                        rs.getInt("phone"),
                        rs.getString("password")
                );
                entities.add(subscriber);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void createSchema() {
        String sql = "CREATE TABLE IF NOT EXISTS subscriber (" +
                "id INTEGER NOT NULL, " +
                "code INTEGER PRIMARY KEY, " +
                "cnp INTEGER NOT NULL, " +
                "name VARCHAR(100) NOT NULL, " +
                "adress VARCHAR(100) NOT NULL, " +
                "phone INTEGER NOT NULL, " +
                "password VARCHAR(100) NOT NULL)";
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            System.err.println("[ERROR] createSchema: " + e.getMessage());
        }
    }

    public void populateDatabase() throws SQLException {
        conn.setAutoCommit(false);

        String checkSql = "SELECT COUNT(*) FROM subscriber WHERE cnp = ?";
        String insertSql = "INSERT INTO subscriber (id, code, cnp, name, adress, phone, password) VALUES (?, ?, ?, ?, ?, ?, ?)";

        String[] names = {
                "Maria Ionescu", "Andrei Popa", "Elena Dumitru", "Vlad Georgescu", "Ioana Marinescu",
                "Cristina Pavel", "Mihai Stan", "Larisa Enache", "Florin Tudor", "Anca Nistor"
        };

        String[] addresses = {
                "Str. Lalelelor 5", "Bd. Unirii 23", "Str. Libertății 12", "Aleea Florilor 9", "Calea Victoriei 10",
                "Str. Stejarului 3", "Bd. Decebal 15", "Str. Rozelor 7", "Str. Independentei 21", "Str. Salcâmilor 2"
        };

        String[] passwords = {
                "passMaria", "passAndrei", "passElena", "passVlad", "passIoana",
                "passCristina", "passMihai", "passLarisa", "passFlorin", "passAnca"
        };

        try (
                PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                PreparedStatement insertStmt = conn.prepareStatement(insertSql)
        ) {
            for (int i = 0; i < 100; i++) {
                int id = i + 1;
                int code = 2000 + i;
                int cnp = 190000000 + i;
                String name = names[i % names.length];
                String address = addresses[i % addresses.length];
                int phone = 710000000 + i;
                String password = passwords[i % passwords.length];

                checkStmt.setInt(1, cnp);
                ResultSet rs = checkStmt.executeQuery();
                rs.next();
                int count = rs.getInt(1);
                rs.close();

                if (count == 0) {
                    insertStmt.setInt(1, id);
                    insertStmt.setInt(2, code);
                    insertStmt.setInt(3, cnp);
                    insertStmt.setString(4, name);
                    insertStmt.setString(5, address);
                    insertStmt.setInt(6, phone);
                    insertStmt.setString(7, password);

                    insertStmt.addBatch();
                }
            }

            insertStmt.executeBatch();
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public Subscriber findSubscriberByCode(int code) {
        String sql = "SELECT * FROM subscriber WHERE code = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Subscriber(
                            rs.getInt("id"),
                            code,
                            rs.getInt("cnp"),
                            rs.getString("name"),
                            rs.getString("adress"),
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

    public boolean checkUserExists(String name, String cnp) throws SQLException {
        String sql = "SELECT COUNT(*) FROM subscriber WHERE name = ? OR cnp = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, cnp);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    @Override
    public void addEntity(Subscriber subscriber) throws Exception {
        super.addEntity(subscriber);
        String sql = "INSERT INTO subscriber (id, code, cnp, name, adress, phone, password) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subscriber.getId());
            stmt.setInt(2, subscriber.getCode());
            stmt.setInt(3, subscriber.getCnp());
            stmt.setString(4, subscriber.getName());
            stmt.setString(5, subscriber.getAdress());
            stmt.setInt(6, subscriber.getPhone());
            stmt.setString(7, subscriber.getPassword());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new Exception("Eroare la salvarea în baza de date", e);
        }
    }

    public void close() {
        dbService.closeConnection();
    }

    public Subscriber findByName(String name) {
        String sql = "SELECT * FROM subscriber WHERE name = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Subscriber(
                            rs.getInt("id"),
                            rs.getInt("code"),
                            rs.getInt("cnp"),
                            name,
                            rs.getString("adress"),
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
}
