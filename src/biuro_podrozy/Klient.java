package biuro_podrozy;

public class Klient {
    private int uzytkownik_id;
    private String imie;
    private String nazwisko;
    private String email;
    private String telefon;

    public Klient(int uzytkownik_id, String imie, String nazwisko, String email, String telefon) {
        this.uzytkownik_id = uzytkownik_id;
        this.imie = imie;
        this.nazwisko = nazwisko;
        this.email = email;
        this.telefon = telefon;
    }

    public int getKlient_id() { return uzytkownik_id; }
    public String getImie() { return imie; }
    public String getNazwisko() { return nazwisko; }
    public String getEmail() { return email; }
    public String getTelefon() { return telefon; }

    public void setImie(String imie) {
        this.imie = imie;
    }

    public void setNazwisko(String nazwisko) {
        this.nazwisko = nazwisko;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }
}