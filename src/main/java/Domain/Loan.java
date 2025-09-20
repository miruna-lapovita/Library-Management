package Domain;

import java.sql.Date;

public class Loan extends Entity{
    private int code;
    private Date date;
    private Book book;
    private Subscriber subscriber;

    public Loan(int id, int code, Date date, Book book, Subscriber subscriber) {
        super(id);
        this.code = code;
        this.date = date;
        this.book = book;
        this.subscriber = subscriber;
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

    @Override
    public String toString() {
        return "Loan{" +
                "code=" + code +
                ", date=" + date +
                ", book=" + book +
                ", subscriber=" + subscriber +
                '}';
    }
}
