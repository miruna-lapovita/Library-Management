package Domain;

import java.sql.Date;

public class Return extends Entity{
    private int code;
    private Date date;
    private Book book;
    private Subscriber subscriber;
    private Librarian librarian;

    public Return(int id, int code, Date date, Book book, Subscriber subscriber, Librarian librarian) {
        super(id);
        this.code = code;
        this.date = date;
        this.book = book;
        this.subscriber = subscriber;
        this.librarian = librarian;
    }

    public int getCode() {
        return code;
    }

    public Date getDate() {
        return date;
    }

    public Book getBook() {
        return book;
    }

    public Subscriber getSubscriber() {
        return subscriber;
    }

    public Librarian getLibrarian() {
        return librarian;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public void setSubscriber(Subscriber subscriber) {
        this.subscriber = subscriber;
    }

    public void setLibrarian(Librarian librarian) {
        this.librarian = librarian;
    }

    @Override
    public String toString() {
        return "Return{" +
                "code=" + code +
                ", date=" + date +
                ", book=" + book +
                ", subscriber=" + subscriber +
                ", librarian=" + librarian +
                '}';
    }
}
