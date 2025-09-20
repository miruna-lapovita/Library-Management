package Service;

import Domain.Book;
import Domain.Librarian;
import Domain.Loan;
import Domain.Subscriber;
import Repository.*;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Service {
    private final RepoBookSQL bookRepo;
    private final RepoLoanSQL loanRepo;
    private final RepoSubscriberSQL subscriberRepo;
    private final RepoLibrarianSQL librarianRepo;
    private final DataBaseService dbService;
    private Librarian currentLibrarian;

    public Service(RepoBookSQL bookRepo, RepoLoanSQL loanRepo, RepoSubscriberSQL subscriberRepo, RepoLibrarianSQL librarianRepo, DataBaseService dbService) {
        this.bookRepo = bookRepo;
        this.loanRepo = loanRepo;
        this.subscriberRepo = subscriberRepo;
        this.librarianRepo = librarianRepo;
        this.dbService = dbService;
    }

    // === BOOK METHODS ===

    public List<Book> getAllBooks() {
        return bookRepo.getAllEntities();
    }

    public void addBook(Book book) throws Exception {
        try {
            bookRepo.addEntity(book);
        } catch (Exception e) {
            throw new Exception("Eroare la adăugarea cărții în serviciu: " + e.getMessage());
        }
    }

    public void deleteBook(int bookCode) throws Exception {
        try {
            // First check if book is currently borrowed
            if (isBookBorrowed(bookCode)) {
                throw new Exception("Cartea este împrumutată și nu poate fi ștearsă!");
            }

            bookRepo.removeEntity(bookCode);
        } catch (Exception e) {
            throw new Exception("Eroare la ștergerea cărții: " + e.getMessage());
        }
    }

    private boolean isBookBorrowed(int bookCode) throws SQLException {
        // Check if there are any active loans for this book
        String sql = "SELECT COUNT(*) FROM loan WHERE book_code = ? AND date IS NULL";
        try (Connection conn = dbService.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookCode);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    public void updateBook(int bookCode, Book updatedBook) throws Exception {
        try {
            bookRepo.updateEntity(bookCode, updatedBook);
        } catch (Exception e) {
            throw new Exception("Eroare la actualizarea cărții: " + e.getMessage());
        }
    }



//    public void updateBook(Book updatedBook) throws Exception {
//        Book existingBook = bookRepo.findById(updatedBook.getId());
//        if (existingBook == null) {
//            throw new IllegalArgumentException("Book with ID " + updatedBook.getId() + " does not exist.");
//        }
//        bookRepo.updateEntity(existingBook.getId(), updatedBook);
//    }


    // === LOAN METHODS ===
    public Loan registerLoan(String subscriberName, Book book) throws Exception {
        // 1. Găsește abonatul după nume
        Subscriber subscriber = subscriberRepo.findByName(subscriberName);
        if (subscriber == null) {
            throw new Exception("Abonatul nu a fost găsit: " + subscriberName);
        }

        // 2. Verifică disponibilitatea cărții
        if (!"available".equalsIgnoreCase(book.getStatus())) {
            throw new Exception("Cartea \"" + book.getTitle() + "\" nu este disponibilă");
        }

        try {
            // 3. Generează ID pentru noul împrumut
            int newLoanId = getNextLoanId();

            // 4. Generează cod împrumut unic
            int loanCode = generateLoanCode();

            // 5. Creează obiectul Loan
            Loan loan = new Loan(
                    newLoanId,           // ID generat manual
                    loanCode,            // Cod unic împrumut
                    new Date(System.currentTimeMillis()), // Data curentă
                    book,
                    subscriber
            );

            // 6. Adaugă împrumutul în baza de date
            loanRepo.addEntity(loan);

            // 7. Actualizează starea cărții
            book.setStatus("unavailable");
            bookRepo.updateEntity(book.getCode(), book);

            System.out.println("Împrumut creat - ID: " + newLoanId + ", Cod: " + loanCode);
            return loan;
        } catch (SQLException e) {
            throw new Exception("Eroare la crearea împrumutului: " + e.getMessage());
        }
    }

    private int getNextLoanId() throws SQLException {
        String sql = "SELECT MAX(id) FROM loan";

        try (Connection conn = dbService.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            return rs.next() ? rs.getInt(1) + 1 : 1; // Returnează ultimul ID + 1 sau 1 dacă tabela e goală
        }
    }

    private int generateLoanCode() {
        // Generate unique code with date + random part
        SimpleDateFormat sdf = new SimpleDateFormat("yyMMdd");
        String datePart = sdf.format(new java.util.Date());
        int randomPart = new Random().nextInt(900) + 100; // 1000-9999
        return Integer.parseInt(datePart + randomPart);
    }
//    public Loan registerLoan(String subscriberName, Book book) throws Exception {
//        // 1. Verifică dacă cartea este disponibilă
//        if (!"available".equalsIgnoreCase(book.getStatus())) {
//            throw new Exception("Cartea nu este disponibilă pentru împrumut");
//        }
//
//        // 2. Actualizează starea cărții în baza de date
//        book.setStatus("unavailable");
//        bookRepo.updateEntity(book.getCode(), book); // Acest apel salvează în baza de date

//        // 3. Creează împrumutul
//        Subscriber subscriber = subscriberRepo.findByName(subscriberName);
//        if (subscriber == null) {
//            throw new Exception("Abonatul nu a fost găsit");
//        }
//
//        Loan loan = new Loan(
//                generateLoanCode(),
//                new Date(System.currentTimeMillis()),
//                book,
//                subscriber
//        );
//
//        return loanRepo.addEntity(loan);
//    }

//    public Loan registerLoan(String subscriberName, Book book) throws Exception {
//        String status = book.getStatus().toLowerCase();
//        if (!status.equals("available") && !status.equals("disponibil")) {
//            throw new Exception("Cartea nu este disponibilă pentru împrumut. Status actual: " + book.getStatus());
//        }
//
//        Subscriber subscriber = subscriberRepo.findByName(subscriberName);
//        if (subscriber == null) {
//            throw new Exception("Abonatul nu a fost găsit");
//        }
//
//        try {
//            // IMPORTANT: Obține mai întâi cartea din repository pentru a ne asigura că avem cea mai nouă versiune
//            Book bookFromDB = bookRepo.findBookByCode(book.getCode());
//            if (bookFromDB == null) {
//                throw new Exception("Cartea cu codul " + book.getCode() + " nu a fost găsită în baza de date.");
//            }
//
//            // Modifică statusul pe obiectul obținut din baza de date
//            bookFromDB.setStatus("unavailable");
//
//            // Actualizează cartea în baza de date
//            bookRepo.updateEntity(bookFromDB.getCode(), bookFromDB);
//
//            // Apoi înregistrăm împrumutul
//            Loan loan = new Loan(
//                    0,
//                    loanRepo.generateLoanCode(),
//                    new Date(System.currentTimeMillis()),
//                    bookFromDB, // Folosește cartea actualizată din DB
//                    subscriber
//            );
//
//            loanRepo.addEntity(loan);
//
//            return loan;
//        } catch (SQLException e) {
//            throw new Exception("Eroare la înregistrarea împrumutului: " + e.getMessage());
//        }
//    }
//    public Loan registerLoan(String subscriberName, Book book) throws Exception {
//        String status = book.getStatus().toLowerCase();
//        if (!status.equals("available") && !status.equals("disponibil")) {
//            throw new Exception("Cartea nu este disponibilă pentru împrumut. Status actual: " + book.getStatus());
//        }
//
//        Subscriber subscriber = subscriberRepo.findByName(subscriberName);
//        if (subscriber == null) {
//            throw new Exception("Abonatul nu a fost găsit");
//        }
//
//        try {
//            // Actualizăm mai întâi statusul cărții în baza de date
//            book.setStatus("unavailable");
//            bookRepo.updateEntity(book.getId(), book);
//
//            // Apoi înregistrăm împrumutul
//            Loan loan = new Loan(
//                    0,
//                    loanRepo.generateLoanCode(),
//                    new Date(System.currentTimeMillis()),
//                    book,
//                    subscriber
//            );
//
//            loanRepo.addEntity(loan);
//
//            return loan;
//        } catch (SQLException e) {
//            throw new Exception("Eroare la înregistrarea împrumutului: " + e.getMessage());
//        }
//    }

//    public Loan registerLoan(String subscriberName, Book book) throws Exception {
//        String status = book.getStatus().toLowerCase();
//        if (!status.equals("available") && !status.equals("disponibil")) {
//            throw new Exception("Cartea nu este disponibilă pentru împrumut. Status actual: " + book.getStatus());
//        }
//
//        Subscriber subscriber = subscriberRepo.findByName(subscriberName);
//        if (subscriber == null) {
//            throw new Exception("Abonatul nu a fost găsit");
//        }
//
//        try {
//            Loan loan = new Loan(
//                    0,
//                    loanRepo.generateLoanCode(),
//                    new Date(System.currentTimeMillis()),
//                    book,
//                    subscriber
//            );
//
//            loanRepo.addEntity(loan);
//
//            book.setStatus("unavailable");
//            bookRepo.updateEntity(book.getId(), book);
//
//            return loan;
//        } catch (SQLException e) {
//            throw new Exception("Eroare la înregistrarea împrumutului: " + e.getMessage());
//        }
//    }

//de pastrat just in case
//
//    public void registerLoan(String subscriberName, Book book) throws Exception {
//        // 1. Găsește abonatul după nume
//        Subscriber subscriber = subscriberRepo.findByName(subscriberName);
//        if (subscriber == null) {
//            throw new Exception("Subscriber not found: " + subscriberName);
//        }
//
//        // 2. Verifică dacă cartea este disponibilă
//        if (!"available".equalsIgnoreCase(book.getStatus())) {
//            throw new Exception("Cartea \"" + book.getTitle() + "\" nu este disponibilă pentru împrumut.");
//        }
//
//        // 3. Creează un cod unic pentru împrumut (poate incrementare sau generare random)
//        int loanCode = generateLoanCode(); // trebuie să implementezi această metodă sau să gestionezi codul
//
//        // 4. Creează obiectul Loan
//        // Convertim LocalDate.now() în java.sql.Date pentru constructorul Loan
//        Date today = Date.valueOf(LocalDate.now());
//        Loan loan = new Loan(0, loanCode, today, book, subscriber);
//        // 0 pentru id dacă repo îl generează automat
//
//        // 5. Adaugă împrumutul în repo
//        loanRepo.addEntity(loan);
//
//        // 6. Modifică statusul cărții în "unavailable"
//        book.setStatus("unavailable");
//        bookRepo.updateEntity(book.getCode(), book);
//
//        System.out.println("Cartea \"" + book.getTitle() + "\" a fost împrumutată de " + subscriberName);
//    }





    public List<Book> getBorrowedBooksBySubscriber(String subscriberName) {
        return loanRepo.getBooksLoanedBy(subscriberName);
    }

    public List<Loan> getLoansBySubscriber(Subscriber currentSubscriber) {
        return loanRepo.findLoansBySubscriber(currentSubscriber);
    }

//    public Loan findActiveLoanForBook(Book book) {
//        String sql = "SELECT * FROM loan WHERE book_code = ? AND date IS NULL";
//
//        try (Connection conn = dbService.getConnection();
//             PreparedStatement stmt = conn.prepareStatement(sql)) {
//
//            stmt.setInt(1, book.getCode());
//            ResultSet rs = stmt.executeQuery();
//
//            if (rs.next()) {
//                return new Loan(
//                        rs.getInt("id"),
//                        rs.getInt("code"),
//                        rs.getDate("loan_date"),
//                        book,
//                        subscriberRepo.findSubscriberByCode(rs.getInt("subscriber_code"))
//                );
//            }
//
//        } catch (SQLException e) {
//            System.err.println("Error finding active loan: " + e.getMessage());
//        }
//
//        return null;
//    }

    public Loan findActiveLoanForBook(Book book) {
        String sql = "SELECT * FROM loan WHERE book_code = ? AND date IS NULL";

        try (Connection conn = dbService.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, book.getCode());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // Găsim abonatul asociat împrumutului
                    Subscriber subscriber = subscriberRepo.findSubscriberByCode(rs.getInt("subscriber_code"));

                    return new Loan(
                            rs.getInt("id"),
                            rs.getInt("code"),
                            rs.getDate("date"),
                            book,
                            subscriber
                    );
                }
            }

            // Dacă nu s-a găsit nicio înregistrare, verificăm dacă există tabela și câmpurile
            try (ResultSet tables = conn.getMetaData().getTables(
                    null, null, "loan", new String[] {"TABLE"})) {

                if (!tables.next()) {
                    System.err.println("ATENȚIE: Tabela 'loan' nu există în baza de date!");
                } else {
                    // Verificăm structura tabelei
                    try (ResultSet columns = conn.getMetaData().getColumns(null, null, "loan", null)) {
                        System.out.println("Structura tabelei 'loan':");
                        while (columns.next()) {
                            System.out.println("  - " + columns.getString("COLUMN_NAME"));
                        }
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Eroare la căutarea împrumutului activ: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }


    public void closeLoan(Loan loan) throws Exception {
        try (Connection conn = dbService.getConnection()) {
            String sql = "UPDATE loan SET date = ? WHERE code = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setDate(1, new Date(System.currentTimeMillis()));
                stmt.setInt(2, loan.getCode());

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new Exception("No loan found with code: " + loan.getCode());
                }
            }
        } catch (SQLException e) {
            throw new Exception("Failed to close loan: " + e.getMessage(), e);
        }
    }


    // === SUBSCRIBER METHODS ===

    public void registerSubscriber(String cnpStr, String name, String address, String phoneStr, String password) throws Exception {
        try {
            int cnp = Integer.parseInt(cnpStr);
            int phone = Integer.parseInt(phoneStr);
            int id = subscriberRepo.getAllEntities().size() + 1;
            int code = 2000 + id;

            Subscriber subscriber = new Subscriber(id, code, cnp, name, address, phone, password);
            subscriberRepo.addEntity(subscriber);
        } catch (NumberFormatException e) {
            throw new Exception("CNP și Telefon trebuie să fie numere!", e);
        }
    }

    public Subscriber authenticateSubscriber(String name, String password) {
        return subscriberRepo.getAllEntities().stream()
                .filter(s -> s.getName().equalsIgnoreCase(name) && s.getPassword().equals(password))
                .findFirst()
                .orElse(null);
    }

    public boolean checkUserExists(String name, String cnp) throws Exception {
        try {
            return subscriberRepo.checkUserExists(name, cnp);
        } catch (SQLException e) {
            throw new Exception("Eroare la verificarea utilizatorului", e);
        }
    }

    // === LIBRARIAN METHODS ===

    public Librarian authenticateLibrarian(String name, String password) {
        Librarian authenticatedLibrarian = librarianRepo.getAllEntities().stream()
                .filter(l -> l.getName().equalsIgnoreCase(name) && l.getPassword().equals(password))
                .findFirst()
                .orElse(null);

        if (authenticatedLibrarian != null) {
            this.currentLibrarian = authenticatedLibrarian;
        }

        return authenticatedLibrarian;
    }

    public void addLibrarian(Librarian librarian) throws Exception {
        librarianRepo.addEntity(librarian);
    }

    public Librarian getCurrentLibrarian() {
        return currentLibrarian != null ? currentLibrarian : getDefaultLibrarian();
    }

    public Librarian getDefaultLibrarian() {
        return new Librarian(1, 1000, "Default Librarian", 123456789, "secret");
    }

    public void logout() {
        this.currentLibrarian = null;
    }
}
