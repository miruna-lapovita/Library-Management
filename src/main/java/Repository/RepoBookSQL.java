package Repository;

import Domain.Book;

import java.sql.*;
import java.util.ArrayList;

public class RepoBookSQL extends Repository<Book> {
    private final DataBaseService dbService;

    public RepoBookSQL() throws SQLException {
        dbService = new DataBaseService();
        dbService.openConnection();
        createSchema();
        loadData();
        populateDatabase();
    }

    private void createSchema() {
        try (Statement stmt = dbService.getConnection().createStatement()) {
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS book (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    code INTEGER UNIQUE NOT NULL,
                    title VARCHAR(100) NOT NULL,
                    author VARCHAR(100) NOT NULL,
                    status VARCHAR(100) NOT NULL
                )
            """);
            System.out.println("Table 'book' created or already exists.");
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la crearea tabelei 'book'", e);
        }
    }

    private void loadData() {
        try (PreparedStatement statement = dbService.getConnection().prepareStatement("SELECT * FROM book");
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                Book book = new Book(
                        rs.getInt("id"),
                        rs.getInt("code"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("status")
                );
                entities.add(book);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void populateDatabase() throws SQLException {
        try (Statement stmt = dbService.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM book")) {

            if (rs.next() && rs.getInt(1) > 0) {
                System.out.println("Table 'book' already contains data, skipping population.");
                return;
            }
        }

        String sql = "INSERT INTO book (code, title, author, status) VALUES (?, ?, ?, ?)";
        Connection conn = dbService.getConnection();
        conn.setAutoCommit(false);

        int[] codes = {1001, 1002, 1003, 1004, 1005, 1006, 1007, 1008, 1009, 1010};
        String[] titles = {"The Time Machine", "To Kill a Mockingbird", "1984", "Brave New World", "Moby Dick",
                "The Great Gatsby", "War and Peace", "Pride and Prejudice", "The Odyssey", "Hamlet"};
        String[] authors = {"H.G. Wells", "Harper Lee", "George Orwell", "Aldous Huxley", "Herman Melville",
                "F. Scott Fitzgerald", "Leo Tolstoy", "Jane Austen", "Homer", "William Shakespeare"};
        String[] statuses = {"available", "unavailable", "available", "available", "unavailable",
                "available", "available", "unavailable", "available", "unavailable"};

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < codes.length; i++) {
                ps.setInt(1, codes[i]);
                ps.setString(2, titles[i]);
                ps.setString(3, authors[i]);
                ps.setString(4, statuses[i]);
                ps.addBatch();
            }
            ps.executeBatch();
            conn.commit();
            System.out.println("Database populated with initial book data.");
        } catch (SQLException e) {
            conn.rollback();
            throw new SQLException("Eroare la popularea tabelei 'book'", e);
        } finally {
            conn.setAutoCommit(true);
        }
    }

    @Override
    public void addEntity(Book book) throws Exception {
        // Validări
        if (book.getCode() <= 0) {
            throw new Exception("Codul cărții trebuie să fie pozitiv!");
        }
        if (findBookByCode(book.getCode()) != null) {
            throw new Exception("Există deja o carte cu acest cod!");
        }

        String sql = "INSERT INTO book (code, title, author, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbService.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, book.getCode());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());
            ps.setString(4, book.getStatus());

            int affectedRows = ps.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Crearea cărții a eșuat, nu s-au afectat rânduri.");
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    book.setId(generatedKeys.getInt(1)); // Setează ID-ul generat
                } else {
                    throw new SQLException("Crearea cărții a eșuat, nu s-a obținut ID-ul.");
                }
            }

            entities.add(book);
        } catch (SQLException e) {
            throw new Exception("Eroare la adăugarea în baza de date: " + e.getMessage(), e);
        }
    }
    @Override
    public void removeEntity(int code) throws Exception {
        String sql = "DELETE FROM book WHERE code = ?";

        try (Connection conn = dbService.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, code);
            int affectedRows = ps.executeUpdate();

            if (affectedRows == 0) {
                throw new Exception("Nu există o carte cu codul specificat!");
            }

            // Remove from local cache
            entities.removeIf(book -> book.getCode() == code);

        } catch (SQLException e) {
            throw new Exception("Eroare la ștergerea din baza de date: " + e.getMessage());
        }
    }

    public Book findBookByCode(int code) {
        String sql = "SELECT * FROM book WHERE code = ?";
        try (PreparedStatement ps = dbService.getConnection().prepareStatement(sql)) {
            ps.setInt(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Book(
                            rs.getInt("id"),
                            code,
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("status")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void updateEntity(int code, Book bookToUpdate) throws Exception {
        String sql = "UPDATE book SET title = ?, author = ?, status = ? WHERE code = ?";

        try (Connection conn = dbService.getConnection()) {
            // Verify connection state
            if (conn.isClosed()) {
                dbService.openConnection();
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, bookToUpdate.getTitle());
                ps.setString(2, bookToUpdate.getAuthor());
                ps.setString(3, bookToUpdate.getStatus());
                ps.setInt(4, code);

                int rowsAffected = ps.executeUpdate();
                if (rowsAffected == 0) {
                    throw new Exception("Nu s-a găsit cartea cu codul: " + code);
                }

                // Update local collection
                for (int i = 0; i < entities.size(); i++) {
                    if (entities.get(i).getCode() == code) {
                        entities.set(i, bookToUpdate);
                        break;
                    }
                }
            }
        } catch (SQLException e) {
            throw new Exception("Eroare la actualizarea cărții în baza de date: " + e.getMessage(), e);
        }
    }

//    @Override
//    public void updateEntity(int code, Book bookToUpdate) throws Exception {
//        String updateSQL = "UPDATE book SET title = ?, author = ?, status = ? WHERE code = ?";
//
//        try (Connection conn = dbService.getConnection();
//             PreparedStatement updateStmt = conn.prepareStatement(updateSQL)) {
//
//            updateStmt.setString(1, bookToUpdate.getTitle());
//            updateStmt.setString(2, bookToUpdate.getAuthor());
//            updateStmt.setString(3, bookToUpdate.getStatus());
//            updateStmt.setInt(4, code);
//
//            int rowsAffected = updateStmt.executeUpdate();
//
//            if (rowsAffected == 0) {
//                throw new Exception("Entity not found with code: " + code);
//            }
//
//            // Update local collection
//            for (int i = 0; i < entities.size(); i++) {
//                if (entities.get(i).getCode() == code) {
//                    entities.set(i, bookToUpdate);
//                    break;
//                }
//            }
//        } catch (SQLException e) {
//            throw new Exception("Database error when updating book", e);
//        }
//    }
//@Override
//public void updateEntity(int code, Book bookToUpdate) throws Exception {
//    String sql = "UPDATE book SET title = ?, author = ?, status = ? WHERE code = ?";
//
//    try (Connection conn = dbService.getConnection()) {
//        // Verifică starea conexiunii
//        if (conn.isClosed()) {
//            dbService.openConnection(); // Redeschide conexiunea dacă e închisă
//        }
//
//        try (PreparedStatement ps = conn.prepareStatement(sql)) {
//            ps.setString(1, bookToUpdate.getTitle());
//            ps.setString(2, bookToUpdate.getAuthor());
//            ps.setString(3, bookToUpdate.getStatus());
//            ps.setInt(4, code);
//
//            int rowsAffected = ps.executeUpdate();
//            if (rowsAffected == 0) {
//                throw new Exception("Nu s-a găsit cartea cu codul: " + code);
//            }
//
//            // Actualizează și în lista locală
//            for (int i = 0; i < entities.size(); i++) {
//                if (entities.get(i).getCode() == code) {
//                    entities.set(i, bookToUpdate);
//                    break;
//                }
//            }
//        }
//    } catch (SQLException e) {
//        throw new Exception("Eroare la actualizarea cărții în baza de date: " + e.getMessage(), e);
//    }
//}

    //DE PASTRAT
//@Override
//public void updateEntity(int code, Book bookToUpdate) throws Exception {
//    String sql = "UPDATE book SET title = ?, author = ?, status = ? WHERE code = ?";
//
//    try (Connection conn = dbService.getConnection();
//         PreparedStatement ps = conn.prepareStatement(sql)) {
//
//        ps.setString(1, bookToUpdate.getTitle());
//        ps.setString(2, bookToUpdate.getAuthor());
//        ps.setString(3, bookToUpdate.getStatus());
//        ps.setInt(4, code);
//
//        int affectedRows = ps.executeUpdate();
//        if (affectedRows == 0) {
//            throw new Exception("Nu s-a găsit cartea cu codul: " + code);
//        }
//
//        // Actualizează și în lista locală
//        for (int i = 0; i < entities.size(); i++) {
//            if (entities.get(i).getCode() == code) {
//                entities.set(i, bookToUpdate);
//                break;
//            }
//        }
//    } catch (SQLException e) {
//        throw new Exception("Eroare la actualizarea cărții în baza de date", e);
//    }
//}
//    public void updateEntity(int code, Book bookToUpdate) throws Exception {
//        // First check if the book exists in the database
//        String selectSQL = "SELECT * FROM book WHERE code = ?";
//        try (Connection conn = dbService.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(selectSQL)) {
//
//            pstmt.setInt(1, code);
//            ResultSet rs = pstmt.executeQuery();
//
//            if (!rs.next()) {
//                throw new Exception("Entity not found with code: " + code);
//            }
//
//            // If we found the book in the database, proceed with update
//            String updateSQL = "UPDATE book SET title = ?, author = ?, status = ? WHERE code = ?";
//            try (PreparedStatement updateStmt = conn.prepareStatement(updateSQL)) {
//                updateStmt.setString(1, bookToUpdate.getTitle());
//                updateStmt.setString(2, bookToUpdate.getAuthor());
//                updateStmt.setString(3, bookToUpdate.getStatus());
//                updateStmt.setInt(4, code);  // <-- Use index 4 here (not 5)
//
//                updateStmt.executeUpdate();
//            }
//
//            // Also update the book in the local collection
//            for (int i = 0; i < entities.size(); i++) {
//                if (entities.get(i).getCode() == code) {
//                    entities.set(i, bookToUpdate);
//                    break;
//                }
//            }
//        } catch (SQLException e) {
//            throw new Exception("Database error when updating book: " + e.getMessage());
//        }
//    }

//    public void updateEntity(int code, Book bookToUpdate) throws Exception {
//        // First check if the book exists in the database
//        String selectSQL = "SELECT * FROM book WHERE code = ?";
//        try (Connection conn = dbService.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(selectSQL)) {
//
//            pstmt.setInt(1, code);
//            ResultSet rs = pstmt.executeQuery();
//
//            if (!rs.next()) {
//                throw new Exception("Entity not found with code: " + code);
//            }
//
//            // If we found the book in the database, proceed with update
//            String updateSQL = "UPDATE book SET title = ?, author = ?, status = ? WHERE code = ?";
//            try (PreparedStatement updateStmt = conn.prepareStatement(updateSQL)) {
//                updateStmt.setString(1, bookToUpdate.getTitle());
//                updateStmt.setString(2, bookToUpdate.getAuthor());
//                updateStmt.setString(3, bookToUpdate.getStatus());
//                // Set other fields as needed
//                updateStmt.setInt(5, code);
//
//                updateStmt.executeUpdate();
//            }
//
//            // Also update the book in the local collection
//            for (int i = 0; i < entities.size(); i++) {
//                if (entities.get(i).getCode() == code) {
//                    entities.set(i, bookToUpdate);
//                    break;
//                }
//            }
//        } catch (SQLException e) {
//            throw new Exception("Database error when updating book: " + e.getMessage());
//        }
//    }

//    @Override
//    public void updateEntity(int code, Book bookToUpdate) throws Exception {
//        super.updateEntity(code, bookToUpdate);
//        String sql = """
//            UPDATE book
//            SET title = ?, author = ?, status = ?
//            WHERE code = ?
//            """;
//        try (PreparedStatement ps = dbService.getConnection().prepareStatement(sql)) {
//            ps.setString(1, bookToUpdate.getTitle());
//            ps.setString(2, bookToUpdate.getAuthor());
//            ps.setString(3, bookToUpdate.getStatus());
//            ps.setInt(4, code);
//            ps.executeUpdate();
//        } catch (SQLException e) {
//            throw new Exception("Eroare la actualizarea în baza de date", e);
//        }
 //   }

//    public void updateEntity(int code, Book bookToUpdate) throws Exception {
//        // Verificăm mai întâi dacă entitatea există în colecția locală
//        Book existingBook = null;
//        for (Book book : entities) {
//            if (book.getCode() == code) {
//                existingBook = book;
//                break;
//            }
//        }
//
//        if (existingBook == null) {
//            throw new Exception("Entity not found with code: " + code);
//        }


    @Override
    public ArrayList<Book> getAllEntities() {
        entities.clear();
        loadData();
        return super.getAllEntities();
    }

    public void close() {
        dbService.closeConnection();
    }
}
