import java.time.Year;
import java.util.Objects;

public class Person {
    private String firstName;
    private String lastName;
    private String id;
    private String title;
    private int yob;

    public Person(String firstName, String lastName, String id, String title, int yob) {
        setFirstName(firstName);
        setLastName(lastName);
        setId(id);
        setTitle(title);
        setYob(yob);
    }

    public Person(String firstName, String lastName, String id, int yob) {
        this(firstName, lastName, id, "", yob);
    }

    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getId() { return id; }
    public String getTitle() { return title; }
    public int getYob() { return yob; }

    public void setFirstName(String firstName) {
        if (firstName == null || firstName.isBlank()) throw new IllegalArgumentException("firstName required");
        this.firstName = firstName.trim();
    }

    public void setLastName(String lastName) {
        if (lastName == null || lastName.isBlank()) throw new IllegalArgumentException("lastName required");
        this.lastName = lastName.trim();
    }

    public void setId(String id) {
        if (id == null || !id.matches("\\d+")) throw new IllegalArgumentException("ID must be digits");
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title == null ? "" : title.trim();
    }

    public void setYob(int yob) {
        if (yob < 1940 || yob > 2010) throw new IllegalArgumentException("YOB must be 1940–2010");
        this.yob = yob;
    }

    public String fullName() { return firstName + " " + lastName; }

    public String formalName() {
        return (title == null || title.isBlank()) ? fullName() : title + " " + fullName();
    }

    public int getAge() { return getAge(Year.now().getValue()); }

    public int getAge(int year) {
        int age = year - yob;
        return Math.max(age, 0);
    }

    public String toCSV() {
        return String.join(",",
                escapeCsv(firstName),
                escapeCsv(lastName),
                escapeCsv(id),
                escapeCsv(title),
                Integer.toString(yob)
        );
    }

    public String toJSON() {
        return String.format(
                "{\"firstName\":\"%s\",\"lastName\":\"%s\",\"id\":\"%s\",\"title\":\"%s\",\"yob\":%d}",
                jsonEscape(firstName), jsonEscape(lastName), jsonEscape(id), jsonEscape(title), yob
        );
    }

    public String toXML() {
        return "<Person>" +
                tag("firstName", firstName) +
                tag("lastName", lastName) +
                tag("id", id) +
                tag("title", title) +
                tag("yob", Integer.toString(yob)) +
                "</Person>";
    }

    private static String tag(String name, String val) {
        return "<" + name + ">" + xmlEscape(val) + "</" + name + ">";
    }

    private static String escapeCsv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private static String jsonEscape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String xmlEscape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }

    @Override public String toString() {
        return "Person{" + formalName() + ", id=" + id + ", yob=" + yob + "}";
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Person)) return false;
        Person person = (Person) o;
        return Objects.equals(id, person.id);
    }

    @Override public int hashCode() { return Objects.hash(id); }
}
