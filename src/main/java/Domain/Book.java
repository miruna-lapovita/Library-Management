package Domain;

public class Book extends Entity{
    public int code;
    public String title;
    public String author;
    public String status;

    public Book(int id, int code, String title, String author, String status) {
        super(id);
        this.code = code;
        this.title = title;
        this.author = author;
        this.status = status;
    }

    public int getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getStatus() {
        return status;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Book{" +
                "status='" + status + '\'' +
                ", code=" + code +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                '}';
    }
}
