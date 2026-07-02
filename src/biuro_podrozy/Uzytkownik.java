package biuro_podrozy;

public class Uzytkownik {
    private int uzytkownik_id;
    private String login;
    private String haslo;
    private String rola;

    public Uzytkownik(int id, String login, String haslo, String rola) {
        this.uzytkownik_id = id;
        this.login = login;
        this.haslo = haslo;
        this.rola = rola;
    }

    public int getUzytkownik_id() { return uzytkownik_id; }
    public String getLogin() { return login; }
    public String getHaslo() { return haslo; }
    public String getRola() { return rola; }
}