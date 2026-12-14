import java.io.Serializable;

public abstract class Person implements Payable, Serializable {
    protected String id;
    protected String name;
    protected String phone;
    protected int age;

    public Person(String id, String name, String phone, int age) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.age = age;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public abstract String getRole();
}