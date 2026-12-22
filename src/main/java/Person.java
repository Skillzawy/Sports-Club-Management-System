public abstract class Person {
    protected int personId;
    protected String name;
    protected String email;

    public Person(int personId, String name, String email) {
        this.personId = personId;
        this.name = name;
        this.email = email;
    }

    public int getPersonId() { return personId; }

    public String getName() { return name; }

    public String getEmail() { return email; }

    public void setName(String name) { this.name = name; }

    public void setEmail(String email) { this.email = email; }

    public abstract void displayInfo();
}

