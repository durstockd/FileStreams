import java.io.IOException;
import java.io.RandomAccessFile;
import java.io.Serializable;
import java.util.Objects;

public class Product implements Serializable {
public static final int NAME_LEN = 35;
    public static final int DESC_LEN = 75;
    public static final int ID_LEN = 6;
    public static final int RECORD_SIZE = (NAME_LEN + DESC_LEN + ID_LEN) * 2 + 8;

    private String name;
    private String description;
    private String id;
    private double cost;

    public Product(String name, String description, String id, double cost) {
        setName(name);
        setDescription(description);
        setId(id);
        setCost(cost);
    }

    public Product(String name, String id, double cost) {
        this(name, "", id, cost);
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getId() { return id; }
    public double getCost() { return cost; }

    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name required");
        this.name = name.trim();
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    public void setId(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id required");
        this.id = id.trim();
    }

    public void setCost(double cost) {
        if (cost < 0) throw new IllegalArgumentException("cost must be >= 0");
        this.cost = cost;
    }

    public String toCSV() {
        return String.join(",",
                escapeCsv(name),
                escapeCsv(description),
                escapeCsv(id),
                Double.toString(cost)
        );
    }

    public String toJSON() {
        return String.format(
                "{\"name\":\"%s\",\"description\":\"%s\",\"id\":\"%s\",\"cost\":%s}",
                jsonEscape(name), jsonEscape(description), jsonEscape(id), Double.toString(cost)
        );
    }

    public String toXML() {
        return "<Product>" +
                tag("name", name) +
                tag("description", description) +
                tag("id", id) +
                tag("cost", Double.toString(cost)) +
                "</Product>";
    }

    private static String tag(String n, String v) {
        return "<" + n + ">" + xmlEscape(v) + "</" + n + ">";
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

    private static String pad(String s, int len) {
        if (s == null) s = "";
        s = s.trim();
        if (s.length() > len) return s.substring(0, len);
        StringBuilder b = new StringBuilder(s);
        while (b.length() < len) b.append(' ');
        return b.toString();
    }

    private static String readFixedString(RandomAccessFile file, int len) throws IOException {
        char[] chars = new char[len];
        for (int i = 0; i < len; i++) {
            chars[i] = file.readChar();
        }
        return new String(chars).trim();
    }

    public void writeRandom(RandomAccessFile file) throws IOException {
        file.writeChars(pad(name, NAME_LEN));
        file.writeChars(pad(description, DESC_LEN));
        file.writeChars(pad(id, ID_LEN));
        file.writeDouble(cost);
    }

    public static Product readRandom(RandomAccessFile file) throws IOException {
        String name = readFixedString(file, NAME_LEN);
        String description = readFixedString(file, DESC_LEN);
        String id = readFixedString(file, ID_LEN);
        double cost = file.readDouble();
        return new Product(name, description, id, cost);
    }

    @Override public String toString() {
        return "Product{" + name + ", id=" + id + ", cost=" + cost + "}";
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product)) return false;
        Product product = (Product) o;
        return Objects.equals(id, product.id);
    }

    @Override public int hashCode() {
        return Objects.hash(id);
    }
}