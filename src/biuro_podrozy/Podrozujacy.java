package biuro_podrozy;

public class Podrozujacy {
    private final String imie, nazwisko, email, telefon;
    private final int wiek;

    public Podrozujacy(String imie, String nazwisko, String email, String telefon, int wiek) {
        this.imie = imie;
        this.nazwisko = nazwisko;
        this.email = email;
        this.telefon = telefon;
        this.wiek = wiek;
    }

    public String getImie() { return imie; }
    public String getNazwisko() { return nazwisko; }
    public String getEmail() { return email; }
    public String getTelefon() { return telefon; }
    public int getWiek() { return wiek; }
}