package biuro_podrozy;

import java.time.LocalDate;

public class Rezerwacja {
    private int rezerwacjaId;
    private int ofertaId;
    private int uzytkownikId;
    private LocalDate dataRezerwacji;
    private String status;
    private int liczbaOsob;
    private String numerRezerwacji;

    // DODANE POLA:
    private String tytulOferty;
    private String imie;
    private String nazwisko;
    private String telefon;

    public Rezerwacja(int rezerwacjaId, int ofertaId, int uzytkownikId, LocalDate dataRezerwacji,
                      String status, int liczbaOsob, String numerRezerwacji) {
        this.rezerwacjaId = rezerwacjaId;
        this.ofertaId = ofertaId;
        this.uzytkownikId = uzytkownikId;
        this.dataRezerwacji = dataRezerwacji;
        this.status = status;
        this.liczbaOsob = liczbaOsob;
        this.numerRezerwacji = numerRezerwacji;
    }

    // GETTERY PODSTAWOWE
    public int getRezerwacjaId() { return rezerwacjaId; }
    public int getOfertaId() { return ofertaId; }
    public int getUzytkownikId() { return uzytkownikId; }
    public LocalDate getDataRezerwacji() { return dataRezerwacji; }
    public String getStatus() { return status; }
    public int getLiczbaOsob() { return liczbaOsob; }
    public String getNumerRezerwacji() { return numerRezerwacji; }

    // NOWE GETTERY i SETTERY
    public String getTytulOferty() { return tytulOferty; }
    public void setTytulOferty(String tytulOferty) { this.tytulOferty = tytulOferty; }

    public String getImie() { return imie; }
    public void setImie(String imie) { this.imie = imie; }

    public String getNazwisko() { return nazwisko; }
    public void setNazwisko(String nazwisko) { this.nazwisko = nazwisko; }

    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }
}