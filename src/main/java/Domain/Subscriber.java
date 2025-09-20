package Domain;

public class Subscriber extends Entity{
    private int code;
    private int cnp;
    private String Name;
    private String adress;
    private int phone;
    private String password;

    public Subscriber(int id, int code, int cnp, String name, String adress, int phone, String password) {
        super(id);
        this.code = code;
        this.cnp = cnp;
        Name = name;
        this.adress = adress;
        this.phone = phone;
        this.password = password;
    }

    public int getCode() {
        return code;
    }

    public int getCnp() {
        return cnp;
    }

    public String getName() {
        return Name;
    }

    public String getAdress() {
        return adress;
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

    public void setCnp(int cnp) {
        this.cnp = cnp;
    }

    public void setName(String name) {
        Name = name;
    }

    public void setAdress(String adress) {
        this.adress = adress;
    }

    public void setPhone(int phone) {
        this.phone = phone;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "Subscriber{" +
                "code=" + code +
                ", cnp=" + cnp +
                ", Name='" + Name + '\'' +
                ", adress='" + adress + '\'' +
                ", phone=" + phone +
                ", password='" + password + '\'' +
                '}';
    }
}
