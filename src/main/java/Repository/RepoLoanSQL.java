package Repository;

import Domain.Book;
import Domain.Loan;
import Domain.Subscriber;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RepoLoanSQL extends Repository<Loan> {
    private final RepoBookSQL bookRepository;
    private final RepoSubscriberSQL subscriberRepository;
    private final DataBaseService dbService;
    private static final Random random = new Random();

    public RepoLoanSQL(RepoBookSQL bookRepository, RepoSubscriberSQL subscriberRepository, DataBaseService dbService) throws SQLException {
        this.bookRepository = bookRepository;
        this.subscriberRepository = subscriberRepository;
        this.dbService = dbService;

        dbService.openConnection();
        createTable();
        loadData();
    }

    private void createTable() {
        try (Statement stmt = dbService.getConnection().createStatement()) {
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS loan (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    code INTEGER UNIQUE,
                    date DATE,
                    book_code INTEGER,
                    subscriber_code INTEGER,
                    FOREIGN KEY (book_code) REFERENCES book(code),
                    FOREIGN KEY (subscriber_code) REFERENCES subscriber(code)
                )
            """);
            System.out.println("Tabelul 'loan' a fost creat sau există deja.");
        } catch (SQLException e) {
            System.err.println("[ERROR] createTable (loan): " + e.getMessage());
        }
    }

    private void loadData() {
        String sql = "SELECT * FROM loan";
        try (PreparedStatement statement = dbService.getConnection().prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                int code = rs.getInt("code");
                Date date = rs.getDate("date");
                int bookCode = rs.getInt("book_code");
                int subscriberCode = rs.getInt("subscriber_code");

                Book book = findBookByCode(bookCode);
                Subscriber subscriber = findSubscriberByCode(subscriberCode);

                if (book != null && subscriber != null) {
                    Loan loan = new Loan(id, code, date, book, subscriber);
                    entities.add(loan);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private Subscriber findSubscriberByCode(int code) {
        String sql = "SELECT * FROM subscriber WHERE code = ?";
        try (PreparedStatement ps = dbService.getConnection().prepareStatement(sql)) {
            ps.setInt(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Subscriber(
                            rs.getInt("id"),
                            rs.getInt("code"),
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

    private Book findBookByCode(int code) {
        String sql = "SELECT * FROM book WHERE code = ?";
        try (PreparedStatement ps = dbService.getConnection().prepareStatement(sql)) {
            ps.setInt(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Book(
                            rs.getInt("id"),
                            rs.getInt("code"),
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
    public void addEntity(Loan entity) throws Exception {
        String sql = "INSERT INTO loan (code, date, book_code, subscriber_code) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = dbService.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (entity.getCode() == 0) {
                entity.setCode(generateLoanCode());
            }

            statement.setInt(1, entity.getCode());
            statement.setDate(2, entity.getDate());
            statement.setInt(3, entity.getBook().getCode());
            statement.setInt(4, entity.getSubscriber().getCode());

            statement.executeUpdate();

            try (ResultSet rs = statement.getGeneratedKeys()) {
                if (rs.next()) {
                    entity.setId(rs.getInt(1));
                }
            }

            super.addEntity(entity);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Book> getBooksLoanedBy(String subscriberName) {
        List<Book> result = new ArrayList<>();
        String sql = """
            SELECT b.id, b.code, b.title, b.author, b.status
            FROM loan l
            JOIN book b ON l.book_code = b.code
            JOIN subscriber s ON l.subscriber_code = s.code
            WHERE s.name = ?
        """;

        try (PreparedStatement ps = dbService.getConnection().prepareStatement(sql)) {
            ps.setString(1, subscriberName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Book(
                            rs.getInt("id"),
                            rs.getInt("code"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("status")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public List<Loan> findLoansBySubscriber(Subscriber currentSubscriber) {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT * FROM loan WHERE subscriber_code = ?";

        try (PreparedStatement ps = dbService.getConnection().prepareStatement(sql)) {
            ps.setInt(1, currentSubscriber.getCode());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    int code = rs.getInt("code");
                    Date date = rs.getDate("date");
                    int bookCode = rs.getInt("book_code");

                    Book book = findBookByCode(bookCode);
                    if (book != null) {
                        loans.add(new Loan(id, code, date, book, currentSubscriber));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return loans;
    }

    public int generateLoanCode() {
        int code;
        do {
            code = 100000 + random.nextInt(900000); // 6-digit code
        } while (codeExistsInDatabase(code));
        return code;
    }

    private boolean codeExistsInDatabase(int code) {
        String sql = "SELECT 1 FROM loan WHERE code = ?";
        try (PreparedStatement ps = dbService.getConnection().prepareStatement(sql)) {
            ps.setInt(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return true;
        }
    }
}
