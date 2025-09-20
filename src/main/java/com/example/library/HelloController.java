package com.example.library;

import Domain.*;
import Repository.*;
import Service.Service;
import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


import java.sql.Date;
import java.util.List;
import java.util.Optional;

public class HelloController {
    private Service libraryService ;
    private Subscriber currentSubscriber;

    public void setCurrentSubscriber(Subscriber subscriber) {
        this.currentSubscriber = subscriber;
    }

    public void initializeService() {
        try {
            DataBaseService dbService = new DataBaseService();
            RepoBookSQL bookRepo = new RepoBookSQL();
            RepoSubscriberSQL subscriberRepo = new RepoSubscriberSQL(dbService);
            RepoLoanSQL loanRepo = new RepoLoanSQL(bookRepo, subscriberRepo, dbService);
            RepoLibrarianSQL librarianRepo = new RepoLibrarianSQL(dbService);

            libraryService = new Service(bookRepo, loanRepo, subscriberRepo, librarianRepo, dbService);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Eroare la inițializarea serviciilor: " + e.getMessage());
        }
    }

    // ------------------------- UI COMPONENTS -------------------------
    @FXML private TableView<Book> tableView;
    @FXML private TableColumn<Book, Integer> codeColumn;
    @FXML private TableColumn<Book, String> titleColumn;
    @FXML private TableColumn<Book, String> authorColumn;
    @FXML private TableColumn<Book, String> statusColumn;

    @FXML private TableView<Loan> borrowedBooksTable;
    @FXML private TableColumn<Loan, Integer> loanCodeColumn;
    @FXML private TableColumn<Loan, String> bookTitleColumn;
    @FXML private TableColumn<Loan, String> loanDateColumn;

    @FXML private TableView<Book> tableBooks;
    @FXML private TableView<Return> tableReturnedBooks;

    @FXML private TextField loginNameField;
    @FXML private PasswordField loginPasswordField;
    @FXML private Label loginErrorLabel;

    @FXML private VBox registerForm;
    @FXML private TextField cnpField;
    @FXML private TextField nameField;
    @FXML private TextField addressField;
    @FXML private TextField phoneField;
    @FXML private PasswordField passwordField;

    @FXML private VBox librarianLoginForm;
    @FXML private TextField librarianNameField;
    @FXML private PasswordField librarianPasswordField;
    @FXML private Label librarianErrorLabel;

    // ------------------------- BOOK OPERATIONS -------------------------

//    @FXML
//    private void handleBorrowBook(ActionEvent event) {
//        Book selectedBook = tableView.getSelectionModel().getSelectedItem();
//        if (selectedBook == null) {
//            showAlert("Selectează o carte pentru a o împrumuta.");
//            return;
//        }
//
//        if (!"available".equalsIgnoreCase(selectedBook.getStatus())) {
//            showAlert("Cartea nu este disponibilă pentru împrumut.");
//            return;
//        }
//
//        try {
//            // 1. Împrumută cartea
//            Loan loan = libraryService.registerLoan(currentSubscriber.getName(), selectedBook);
//
//            // 2. Actualizează statusul local al cărții ca să nu aștepți reîncărcare din BD (opțional)
//            selectedBook.setStatus("unavailable");
//
//            // 3. Reîncarcă lista de cărți cu date actualizate din baza de date
//            loadBooksIntoTable();
//
//            // 4. Reîncarcă lista cu cărțile împrumutate
//            loadBorrowedBooks();
//
//            showInfo("Cartea \"" + selectedBook.getTitle() + "\" a fost împrumutată cu succes!");
//        } catch (Exception e) {
//            showAlert("Eroare la împrumut: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }



    @FXML
    private void handleBorrowBook(ActionEvent event) {
        Book selectedBook = tableView.getSelectionModel().getSelectedItem();
        if (selectedBook == null) {
            showAlert("Selectează o carte pentru a o împrumuta.");
            return;
        }

        if (!"available".equalsIgnoreCase(selectedBook.getStatus())) {
            showAlert("Cartea nu este disponibilă pentru împrumut.");
            return;
        }

        try {
            // 1. Împrumută cartea - această operație ar trebui să actualizeze și statusul în baza de date
            Loan loan = libraryService.registerLoan(currentSubscriber.getName(), selectedBook);
            //Loan loan = libraryService.registerLoan(currentSubscriber.getName(), selectedBook);
            //libraryService.registerLoan(currentSubscriber.getName(), selectedBook);
            // 2. Reîncarcă complet lista de cărți din baza de date
            //loadBooksIntoTable();

            // 3. Reîncarcă lista cu cărțile împrumutate
            //loadBorrowedBooks();

            // 2. Actualizează vizual fără a reîncărca întreaga listă
            selectedBook.setStatus("unavailable");
            tableView.refresh();

            // 3. Adaugă împrumutul în tabelul de împrumuturi
            ObservableList<Loan> currentLoans = borrowedBooksTable.getItems();
            if (currentLoans == null) {
                currentLoans = FXCollections.observableArrayList();
                borrowedBooksTable.setItems(currentLoans);
            }
            currentLoans.add(loan);

            showInfo("Cartea \"" + selectedBook.getTitle() + "\" a fost împrumutată cu succes!");
        } catch (Exception e) {
            showAlert("Eroare la împrumut: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void loadBooksIntoTable() {
        if (tableView == null || libraryService == null) {
            System.err.println("TableView or libraryService not initialized");
            return;
        }

        try {
            // Obține cărțile proaspete din serviciu
            List<Book> books = libraryService.getAllBooks();
            System.out.println("[DEBUG] Număr cărți găsite: " + books.size()); // Mesaj de debug

            // Creează o listă observabilă
            ObservableList<Book> observableBooks = FXCollections.observableArrayList(books);

            // Configurează coloanele dacă nu sunt deja configurate
            if (codeColumn.getCellValueFactory() == null) {
                codeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
                titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
                authorColumn.setCellValueFactory(new PropertyValueFactory<>("author"));
                statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
                System.out.println("[DEBUG] Coloane configurate"); // Mesaj de debug
            }

            // Setează elementele în TableView
            tableView.setItems(observableBooks);

            // Forțează reîmprospătarea tabelului
            tableView.refresh();
            System.out.println("[DEBUG] Tabel reîmprospătat"); // Mesaj de debug

        } catch (Exception e) {
            System.err.println("Eroare la încărcarea cărților:");
            e.printStackTrace();
            showAlert("Eroare la încărcarea cărților: " + e.getMessage());
        }
    }

//    public void loadBooksIntoTable() {
//        if (tableView == null || libraryService == null) return;
//
//        try {
//            List<Book> books = libraryService.getAllBooks();
//            ObservableList<Book> observableBooks = FXCollections.observableArrayList(books);
//            tableView.setItems(observableBooks);
//
//            if (codeColumn.getCellValueFactory() == null) {
//                codeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
//                titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
//                authorColumn.setCellValueFactory(new PropertyValueFactory<>("author"));
//                statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
//            }
//
//            tableView.refresh();
//        } catch (Exception e) {
//            showAlert("Eroare la încărcarea cărților: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }


//    public void loadBooksIntoTable() {
//        if (tableView != null && libraryService != null) {
//            ObservableList<Book> books = FXCollections.observableArrayList(libraryService.getAllBooks());
//            tableView.setItems(books);
//
//            codeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
//            titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
//            authorColumn.setCellValueFactory(new PropertyValueFactory<>("author"));
//            statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
//        }
//    }
//    public void loadBooksIntoTable() {
//        if (tableView != null && libraryService != null) {
//            // Obținem datele proaspete din baza de date
//            ObservableList<Book> books = FXCollections.observableArrayList(libraryService.getAllBooks());
//            tableView.setItems(books);
//
//            // Configurăm coloanele dacă nu sunt deja configurate
//            if (codeColumn.getCellValueFactory() == null) {
//                codeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
//                titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
//                authorColumn.setCellValueFactory(new PropertyValueFactory<>("author"));
//                statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
//            }
//
//            // Forțăm un refresh al tabelului pentru a reflecta schimbările
//            tableView.refresh();
//        }
//    }




//    @FXML
//    private void handleBorrowBook(ActionEvent event) {
//        Book selectedBook = tableView.getSelectionModel().getSelectedItem();
//        if (selectedBook == null) {
//            showAlert("Selectează o carte pentru a o împrumuta.");
//            return;
//        }
//
//        try {
//            libraryService.registerLoan(currentSubscriber.getName(), selectedBook);
//            loadBorrowedBooks();
//            tableView.refresh();
//            showInfo("Cartea \"" + selectedBook.getTitle() + "\" a fost împrumutată.");
//        } catch (Exception e) {
//            showAlert("Eroare la împrumut: " + e.getMessage());
//        }
//    }
//@FXML
//private void handleBorrowBook(ActionEvent event) {
//    Book selectedBook = tableView.getSelectionModel().getSelectedItem();
//    if (selectedBook == null) {
//        showAlert("Selectează o carte pentru a o împrumuta.");
//        return;
//    }
//
//    try {
//        // 1. Împrumută cartea
//        libraryService.registerLoan(currentSubscriber.getName(), selectedBook);
//
//        // 2. Reîncarcă listele de cărți pentru abonat și bibliotecar
//        loadBorrowedBooks();   // listează cărțile împrumutate de abonat
//        loadLibrarianBooks();  // reîncarcă cărțile bibliotecarului, ca să vadă status actualizat
//
//        // 3. Refresh la tabel pentru a vedea modificările
//        tableView.refresh();
//
//        showInfo("Cartea \"" + selectedBook.getTitle() + "\" a fost împrumutată.");
//    } catch (Exception e) {
//        showAlert("Eroare la împrumut: " + e.getMessage());
//    }
//}
//@FXML
//private void handleBorrowBook(ActionEvent event) {
//    Book selectedBook = tableView.getSelectionModel().getSelectedItem();
//    if (selectedBook == null) {
//        showAlert("Selectează o carte pentru a o împrumuta.");
//        return;
//    }
//
//    try {
//        // 1. Împrumută cartea
//        Loan loan = libraryService.registerLoan(currentSubscriber.getName(), selectedBook);
//
//        // 2. Reîncarcă toate listele de cărți pentru a reflecta schimbările
//        loadBooksIntoTable();   // Reîncarcă listele de cărți pentru abonat
//        loadBorrowedBooks();    // Reîncarcă listele cu cărțile împrumutate
//
//        showInfo("Cartea \"" + selectedBook.getTitle() + "\" a fost împrumutată cu succes!");
//    } catch (Exception e) {
//        showAlert("Eroare la împrumut: " + e.getMessage());
//        e.printStackTrace(); // Adăugat pentru debugging
//    }
//}
//
//
//    // ------------------------- LOAN OPERATIONS -------------------------
    public void loadBorrowedBooks() {
        if (currentSubscriber == null || libraryService == null) return;

        try {
            borrowedBooksTable.getColumns().clear();

            TableColumn<Loan, Integer> loanCodeCol = new TableColumn<>("Cod Împrumut");
            loanCodeCol.setCellValueFactory(new PropertyValueFactory<>("code"));

            TableColumn<Loan, String> bookTitleCol = new TableColumn<>("Titlu Carte");
            bookTitleCol.setCellValueFactory(cellData ->
                    new SimpleStringProperty(cellData.getValue().getBook().getTitle()));

            TableColumn<Loan, String> loanDateCol = new TableColumn<>("Data Împrumut");
            loanDateCol.setCellValueFactory(cellData ->
                    new SimpleStringProperty(cellData.getValue().getDate().toString()));

            borrowedBooksTable.getColumns().addAll(loanCodeCol, bookTitleCol, loanDateCol);

            List<Loan> loans = libraryService.getLoansBySubscriber(currentSubscriber);
            borrowedBooksTable.setItems(FXCollections.observableArrayList(loans));
        } catch (Exception e) {
            showAlert("Eroare la încărcarea împrumuturilor: " + e.getMessage());
        }
    }



    // ------------------------- SUBSCRIBER OPERATIONS -------------------------
    @FXML
    private void handleLogin(ActionEvent event) {
        if (libraryService == null) initializeService();

        Subscriber subscriber = libraryService.authenticateSubscriber(
                loginNameField.getText(),
                loginPasswordField.getText()
        );

        if (subscriber != null) {
            try {
                switchToAbonat(event, subscriber);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            loginErrorLabel.setText("Nume sau parolă incorectă!");
        }
    }

    @FXML
    private void handleRegister() {
        try {
            if (!validateRegisterFields()) return;

            libraryService.registerSubscriber(
                    cnpField.getText(),
                    nameField.getText(),
                    addressField.getText(),
                    phoneField.getText(),
                    passwordField.getText()
            );

            clearRegisterFields();
            showSuccessMessage("Înregistrare reușită. Te poți autentifica acum.");
            registerForm.setVisible(false);
        } catch (Exception e) {
            showAlert("Eroare la înregistrare: " + e.getMessage());
        }
    }

    private boolean validateRegisterFields() {
        if (cnpField.getText().isEmpty() || nameField.getText().isEmpty() ||
                addressField.getText().isEmpty() || phoneField.getText().isEmpty() ||
                passwordField.getText().isEmpty()) {
            showAlert("Toate câmpurile sunt obligatorii!");
            return false;
        }

        if (cnpField.getText().length() > 10) {
            showAlert("CNP-ul trebuie să aibă maximum 10 cifre!");
            return false;
        }

        if (!nameField.getText().matches("[a-zA-ZăâîșțĂÂÎȘȚ ]+")) {
            showAlert("Numele poate conține doar litere și spații!");
            return false;
        }

        try {
            if (libraryService.checkUserExists(nameField.getText(), cnpField.getText())) {
                showAlert("Deja ești înregistrat, autentifică-te.");
                return false;
            }
        } catch (Exception e) {
            showAlert("Eroare la verificarea utilizatorului: " + e.getMessage());
            return false;
        }

        return true;
    }

    // ------------------------- LIBRARIAN OPERATIONS -------------------------
    @FXML
    private void handleLibrarianLogin(ActionEvent event) {
        if (libraryService == null) initializeService();
        Librarian librarian = libraryService.authenticateLibrarian(
                librarianNameField.getText(),
                librarianPasswordField.getText()
        );

        if (librarian != null) {
            try {
                switchToBibliotecar(event);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            librarianErrorLabel.setText("Date incorecte!");
        }
    }

    private void loadLibrarianBooks() {
        try {
            tableBooks.getColumns().clear();

            TableColumn<Book, Integer> codeColumn = new TableColumn<>("ID");
            codeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));

            TableColumn<Book, String> titleColumn = new TableColumn<>("Titlu");
            titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));

            TableColumn<Book, String> authorColumn = new TableColumn<>("Autor");
            authorColumn.setCellValueFactory(new PropertyValueFactory<>("author"));

            TableColumn<Book, String> statusColumn = new TableColumn<>("Status");
            statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

            tableBooks.getColumns().addAll(codeColumn, titleColumn, authorColumn, statusColumn);

            ObservableList<Book> books = FXCollections.observableArrayList(libraryService.getAllBooks());
            tableBooks.setItems(books);
        } catch (Exception e) {
            showAlert("Eroare la încărcarea cărților: " + e.getMessage());
        }
    }

//    @FXML
//    private void handleReturnBook(ActionEvent event) {
//        Book selectedBook = tableBooks.getSelectionModel().getSelectedItem();
//        if (selectedBook == null) {
//            showAlert("Selectează o carte pentru returnare!");
//            return;
//        }
//
//        try {
//            Loan activeLoan = libraryService.findActiveLoanForBook(selectedBook);
//            if (activeLoan == null) {
//                showAlert("Nu există împrumut activ pentru această carte!");
//                return;
//            }
//
//            libraryService.closeLoan(activeLoan);
//            selectedBook.setStatus("available");
//            libraryService.updateBook(selectedBook);
//
//            loadLibrarianBooks();
//            showInfo("Cartea \"" + selectedBook.getTitle() + "\" a fost returnată cu succes!");
//        } catch (Exception e) {
//            showAlert("Eroare la returnare: " + e.getMessage());
//        }
//    }
//@FXML
//private void handleReturnBook(ActionEvent event) {
//    Book selectedBook = tableBooks.getSelectionModel().getSelectedItem();
//    if (selectedBook == null) {
//        showAlert("Selectează o carte pentru returnare!");
//        return;
//    }
//
//    try {
//        // 1. Găsește împrumutul activ pentru carte
//        Loan activeLoan = libraryService.findActiveLoanForBook(selectedBook);
//        if (activeLoan == null) {
//            showAlert("Nu există împrumut activ pentru această carte!");
//            return;
//        }
//
//        // 2. Marchează împrumutul ca returnat
//        libraryService.closeLoan(activeLoan);
//
//        // 3. Actualizează statusul cărții la "available"
//        selectedBook.setStatus("available");
//        libraryService.updateBook(selectedBook);
//
//        // 4. Reîncarcă lista bibliotecarului (și abonat dacă este cazul)
//        loadLibrarianBooks();
//
//        showInfo("Cartea \"" + selectedBook.getTitle() + "\" a fost returnată cu succes!");
//    } catch (Exception e) {
//        showAlert("Eroare la returnare: " + e.getMessage());
//    }
//}

    @FXML
    private void handleReturnBook(ActionEvent event) {
        Book selectedBook = tableBooks.getSelectionModel().getSelectedItem();
        if (selectedBook == null) {
            showAlert("Selectează o carte pentru returnare!");
            return;
        }
        int bookCode = selectedBook.getCode();

        try {
            System.out.println("Căutare împrumut pentru cartea: " + selectedBook.getTitle() + " (cod: " + selectedBook.getCode() + ")");

            // Verifică dacă statusul cărții este "unavailable"
            if (!"unavailable".equalsIgnoreCase(selectedBook.getStatus())) {
                showAlert("Cartea nu este împrumutată momentan! Status actual: " + selectedBook.getStatus());
                return;
            }

            // 1. Găsește împrumutul activ pentru carte
            Loan activeLoan = libraryService.findActiveLoanForBook(selectedBook);

            if (activeLoan == null) {
                // Încearcă o abordare alternativă - actualizează doar statusul cărții
                System.out.println("Nu s-a găsit împrumut activ. Se actualizează doar statusul cărții.");
                selectedBook.setStatus("available");
                libraryService.updateBook(bookCode,selectedBook);

                // Reîncarcă lista de cărți
                loadLibrarianBooks();

                showInfo("Statusul cărții \"" + selectedBook.getTitle() + "\" a fost actualizat la 'available'.");
                return;
            }

            // 2. Marchează împrumutul ca returnat
            System.out.println("Împrumut găsit, se închide împrumutul...");
            libraryService.closeLoan(activeLoan);

            // 3. Actualizează statusul cărții la "available"
            selectedBook.setStatus("available");
            libraryService.updateBook(bookCode, selectedBook);

            // 4. Reîncarcă lista bibliotecarului
            loadLibrarianBooks();

            showInfo("Cartea \"" + selectedBook.getTitle() + "\" a fost returnată cu succes!");
        } catch (Exception e) {
            showAlert("Eroare la returnare: " + e.getMessage());
            e.printStackTrace(); // Pentru debugging
        }
    }


    // ------------------------- NAVIGATION -------------------------
    public void switchToAbonat(ActionEvent event, Subscriber subscriber) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("abonat.fxml"));
        Scene scene = new Scene(loader.load(), 600, 400);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());

        HelloController controller = loader.getController();
        controller.initializeService();
        controller.setCurrentSubscriber(subscriber);
        controller.loadBooksIntoTable();
        controller.loadBorrowedBooks();

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(scene);
        stage.centerOnScreen();
    }

    public void switchToBibliotecar(ActionEvent event) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("bibliotecar.fxml"));
        Scene scene = new Scene(loader.load(), 700, 500);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());

        HelloController controller = loader.getController();
        controller.initializeService();
        controller.loadLibrarianBooks();

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(scene);
        stage.centerOnScreen();
    }

    @FXML
    private void switchToLogin(ActionEvent event) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("login.fxml"));
        Scene scene = new Scene(loader.load(), 600, 400);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(scene);
    }

    // ------------------------- UTILITIES -------------------------
    private void clearRegisterFields() {
        cnpField.clear();
        nameField.clear();
        addressField.clear();
        phoneField.clear();
        passwordField.clear();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Eroare");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccessMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succes");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Informație");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleShowRegisterForm() {
        registerForm.setVisible(true);
    }

    @FXML
    private void handleAddBook(ActionEvent actionEvent) {
        try {
            // Creare dialog
            Dialog<Book> dialog = new Dialog<>();
            dialog.setTitle("Adăugare Carte Nouă");
            dialog.setHeaderText("Completează detaliile cărții");

            // Setare butoane
            ButtonType addButtonType = new ButtonType("Adaugă", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

            // Creare formular
            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 150, 10, 10));

            TextField codeField = new TextField();
            TextField titleField = new TextField();
            TextField authorField = new TextField();
            ComboBox<String> statusCombo = new ComboBox<>();
            statusCombo.getItems().addAll("available", "unavailable");
            statusCombo.setValue("available");

            grid.add(new Label("Cod*:"), 0, 0);
            grid.add(codeField, 1, 0);
            grid.add(new Label("Titlu*:"), 0, 1);
            grid.add(titleField, 1, 1);
            grid.add(new Label("Autor*:"), 0, 2);
            grid.add(authorField, 1, 2);
            grid.add(new Label("Status:"), 0, 3);
            grid.add(statusCombo, 1, 3);

            dialog.getDialogPane().setContent(grid);

            // Focus pe primul câmp
            Platform.runLater(codeField::requestFocus);

            // Validare prealabilă
            Node addButton = dialog.getDialogPane().lookupButton(addButtonType);
            addButton.setDisable(true);

            // Ascultă modificări pentru validare în timp real
            ChangeListener<String> changeListener = (observable, oldValue, newValue) -> {
                addButton.setDisable(
                        codeField.getText().trim().isEmpty() ||
                                titleField.getText().trim().isEmpty() ||
                                authorField.getText().trim().isEmpty()
                );
            };


            codeField.textProperty().addListener(changeListener);
            titleField.textProperty().addListener(changeListener);
            authorField.textProperty().addListener(changeListener);

            // Convertire rezultat
            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == addButtonType) {
                    try {
                        int code = Integer.parseInt(codeField.getText());
                        return new Book(
                                0, // ID temporar (va fi generat)
                                code,
                                titleField.getText().trim(),
                                authorField.getText().trim(),
                                statusCombo.getValue()
                        );
                    } catch (NumberFormatException e) {
                        showAlert("Cod invalid!");
                        return null;
                    }
                }
                return null;
            });

            // Procesare rezultat
            Optional<Book> result = dialog.showAndWait();
            result.ifPresent(book -> {
                try {
                    libraryService.addBook(book);
                    loadLibrarianBooks();
                    showInfo("Cartea '" + book.getTitle() + "' a fost adăugată cu succes!");
                } catch (Exception e) {
                    showAlert("Eroare la adăugare: " + e.getMessage());
                    e.printStackTrace();
                }
            });

        } catch (Exception e) {
            showAlert("Eroare neașteptată: " + e.getMessage());
            e.printStackTrace();
        }
    }





    @FXML
    private void handleDeleteBook(ActionEvent actionEvent) {
        Book selectedBook = tableBooks.getSelectionModel().getSelectedItem();
        if (selectedBook == null) {
            showAlert("Selectați o carte pentru ștergere!");
            return;
        }

        // Confirmation dialog
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmare ștergere");
        confirmation.setHeaderText("Ștergere carte");
        confirmation.setContentText("Sigur doriți să ștergeți cartea '" + selectedBook.getTitle() + "'?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                libraryService.deleteBook(selectedBook.getCode());
                loadLibrarianBooks();
                showInfo("Cartea a fost ștearsă cu succes!");
            } catch (Exception e) {
                showAlert("Eroare la ștergere: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleUpdateBook(ActionEvent actionEvent) {
        Book selectedBook = tableBooks.getSelectionModel().getSelectedItem();
        if (selectedBook == null) {
            showAlert("Selectați o carte pentru actualizare!");
            return;
        }

        try {
            // Create update dialog
            Dialog<Book> dialog = new Dialog<>();
            dialog.setTitle("Actualizare Carte");
            dialog.setHeaderText("Editați detaliile cărții");

            // Set up buttons
            ButtonType updateButton = new ButtonType("Actualizează", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(updateButton, ButtonType.CANCEL);

            // Create input fields with current values
            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 150, 10, 10));

            TextField codeField = new TextField(String.valueOf(selectedBook.getCode()));
            codeField.setDisable(true); // Code shouldn't be editable
            TextField titleField = new TextField(selectedBook.getTitle());
            TextField authorField = new TextField(selectedBook.getAuthor());
            ComboBox<String> statusCombo = new ComboBox<>();
            statusCombo.getItems().addAll("available", "unavailable");
            statusCombo.setValue(selectedBook.getStatus());

            grid.add(new Label("Cod:"), 0, 0);
            grid.add(codeField, 1, 0);
            grid.add(new Label("Titlu*:"), 0, 1);
            grid.add(titleField, 1, 1);
            grid.add(new Label("Autor*:"), 0, 2);
            grid.add(authorField, 1, 2);
            grid.add(new Label("Status:"), 0, 3);
            grid.add(statusCombo, 1, 3);

            dialog.getDialogPane().setContent(grid);

            // Request focus on title field by default
            Platform.runLater(titleField::requestFocus);

            // Enable/disable update button based on input
            Node updateButtonNode = dialog.getDialogPane().lookupButton(updateButton);
            updateButtonNode.setDisable(false); // Initially enabled since we have values

            // Convert the result to a Book object when update button is clicked
            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == updateButton) {
                    try {
                        // Validate inputs
                        if (titleField.getText().trim().isEmpty() || authorField.getText().trim().isEmpty()) {
                            throw new IllegalArgumentException("Titlul și autorul sunt obligatorii!");
                        }

                        return new Book(
                                selectedBook.getId(), // Keep the same ID
                                selectedBook.getCode(), // Keep the same code
                                titleField.getText().trim(),
                                authorField.getText().trim(),
                                statusCombo.getValue()
                        );
                    } catch (IllegalArgumentException e) {
                        showAlert(e.getMessage());
                        return null;
                    }
                }
                return null;
            });

            // Show the dialog and process the result
            Optional<Book> result = dialog.showAndWait();

            result.ifPresent(updatedBook -> {
                try {
                    libraryService.updateBook(selectedBook.getCode(), updatedBook);
                    loadLibrarianBooks();
                    showInfo("Cartea '" + updatedBook.getTitle() + "' a fost actualizată cu succes!");
                } catch (Exception e) {
                    showAlert("Eroare la actualizare: " + e.getMessage());
                    e.printStackTrace();
                }
            });

        } catch (Exception e) {
            showAlert("Eroare: " + e.getMessage());
            e.printStackTrace();
        }
    }
}