package Repository;

import Domain.Book;
import Domain.Librarian;
import Domain.Return;
import Domain.Subscriber;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RepoReturnSQL extends Repository<Return> {
    private final RepoBookSQL bookRepository;
    private final RepoSubscriberSQL subscriberRepository;
    private final RepoLibrarianSQL librarianRepository;
    private final DataBaseService dbService;
    private static final Random random = new Random();

    public RepoReturnSQL(
            RepoBookSQL bookRepository,
            RepoSubscriberSQL subscriberRepository,
            RepoLibrarianSQL librarianRepository,
            DataBaseService dbService
    ) throws SQLException {
        this.bookRepository = bookRepository;
        this.subscriberRepository = subscriberRepository;
        this.librarianRepository = librarianRepository;
        this.dbService = dbService;

        dbService.openConnection();
        enableForeignKeys();
        createTable();
        loadData();
    }

    private void enableForeignKeys() {
        try (Statement stmt = dbService.getConnection().createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            System.err.println("Could not enable foreign keys: " + e.getMessage());
        }
    }

    private void createTable() {
        String sql = """
            CREATE TABLE IF NOT EXISTS returns (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                code INTEGER UNIQUE NOT NULL,
                date DATE NOT NULL,
                book_code INTEGER NOT NULL,
                subscriber_code INTEGER NOT NULL,
                librarian_code INTEGER NOT NULL,
                FOREIGN KEY (book_code) REFERENCES book(code),
                FOREIGN KEY (subscriber_code) REFERENCES subscriber(code),
                FOREIGN KEY (librarian_code) REFERENCES librarian(code)
            )""";

        try (Statement stmt = dbService.getConnection().createStatement()) {
            stmt.execute(sql);
            System.out.println("Tabela 'returns' a fost creată/verificată.");
        } catch (SQLException e) {
            System.err.println("Eroare la crearea tabelului 'returns': " + e.getMessage());
        }
    }

    private void loadData() {
        String sql = "SELECT * FROM returns";
        try (PreparedStatement stmt = dbService.getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int code = rs.getInt("code");
                Date date = rs.getDate("date");
                Book book = bookRepository.findBookByCode(rs.getInt("book_code"));
                Subscriber subscriber = subscriberRepository.findSubscriberByCode(rs.getInt("subscriber_code"));
                Librarian librarian = librarianRepository.findLibrarianByCode(rs.getInt("librarian_code"));

                if (book != null && subscriber != null && librarian != null) {
                    Return ret = new Return(id, code, date, book, subscriber, librarian);
                    entities.add(ret);
                }
            }

            System.out.println("Returnări încărcate: " + entities.size());
        } catch (SQLException e) {
            System.err.println("Eroare la încărcarea returnărilor: " + e.getMessage());
        }
    }

    @Override
    public void addEntity(Return returnEntity) throws Exception {
        String sql = """
            INSERT INTO returns (code, date, book_code, subscriber_code, librarian_code)
            VALUES (?, ?, ?, ?, ?)""";

        try (PreparedStatement stmt = dbService.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (returnEntity.getCode() == 0) {
                returnEntity.setCode(generateUniqueReturnCode());
            }

            stmt.setInt(1, returnEntity.getCode());
            stmt.setDate(2, returnEntity.getDate());
            stmt.setInt(3, returnEntity.getBook().getCode());
            stmt.setInt(4, returnEntity.getSubscriber().getCode());
            stmt.setInt(5, returnEntity.getLibrarian().getCode());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    returnEntity.setId(rs.getInt(1));
                }
            }

            super.addEntity(returnEntity);
        } catch (SQLException e) {
            throw new Exception("Eroare la adăugarea returnării: " + e.getMessage(), e);
        }
    }

    public int generateUniqueReturnCode() throws SQLException {
        int maxTries = 100;
        while (maxTries-- > 0) {
            int code = 100000 + random.nextInt(900000);
            if (!returnCodeExists(code)) {
                return code;
            }
        }
        throw new SQLException("Nu s-a putut genera un cod unic pentru return.");
    }

    private boolean returnCodeExists(int code) {
        String sql = "SELECT 1 FROM returns WHERE code = ?";
        try (PreparedStatement stmt = dbService.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, code);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Eroare la verificarea codului de return: " + e.getMessage());
            return true;
        }
    }

    public List<Return> getReturnsForSubscriber(Subscriber subscriber) {
        List<Return> results = new ArrayList<>();
        String sql = "SELECT * FROM returns WHERE subscriber_code = ?";

        try (PreparedStatement stmt = dbService.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, subscriber.getCode());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    int code = rs.getInt("code");
                    Date date = rs.getDate("date");
                    Book book = bookRepository.findBookByCode(rs.getInt("book_code"));
                    Librarian librarian = librarianRepository.findLibrarianByCode(rs.getInt("librarian_code"));

                    Return ret = new Return(id, code, date, book, subscriber, librarian);
                    results.add(ret);
                }
            }
        } catch (SQLException e) {
            System.err.println("Eroare la obținerea returnărilor: " + e.getMessage());
        }
        return results;
    }
}
