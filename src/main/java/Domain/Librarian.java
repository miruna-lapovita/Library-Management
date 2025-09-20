package Domain;

public class Librarian extends Entity{
    private int code;
    private String name;
    private int phone;
    private String password;

    public Librarian(int id, int code, String name, int phone, String password) {
        super(id);
        this.code = code;
        this.name = name;
        this.phone = phone;
        this.password = password;
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getPhone() {
        return phone;
    }

    public String getPassword() {
        return password;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(int phone) {
        this.phone = phone;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "Librarian{" +
                "code=" + code +
                ", name='" + name + '\'' +
                ", phone=" + phone +
                ", password='" + password + '\'' +
                '}';
    }
}
