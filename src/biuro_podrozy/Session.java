package biuro_podrozy;

public class Session {
    private static Session instance;
    private final int userId;
    private final String email;
    private final String rola;

    private Session(int userId, String email, String rola) {
        this.userId = userId;
        this.email = email;
        this.rola = rola;
    }

    public static void start(int userId, String email, String rola) {
        instance = new Session(userId, email, rola);
    }

    public static Session get() {
        return instance;
    }

    public int getUserId() { return userId; }
    public String getEmail() { return email; }
    public String getRola() { return rola; }
}