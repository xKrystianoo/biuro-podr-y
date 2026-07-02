package biuro_podrozy;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Oferta {
    private int id;
    private String tytul,opis, kraj, miasto;
    private LocalDate data_wyjazdu, data_powrotu;
    private int cena;
    private int liczba_miejsc;
    private List<String> travelers;

    public Oferta(int id, String tytul, String opis, String kraj, String miasto, LocalDate data_wyjazdu, LocalDate data_powrotu, int cena, int liczba_miejsc) {
        this.id = id;
        this.tytul = tytul;
        this.opis = opis;
        this.kraj = kraj;
        this.miasto = miasto;
        this.data_wyjazdu = data_wyjazdu;
        this.data_powrotu = data_powrotu;
        this.cena = cena;
        this.liczba_miejsc = liczba_miejsc;
        this.travelers = new ArrayList<>();
    }

    public void addTraveler(String travelerJson) {
        travelers.add(travelerJson);
    }

    public String getTravelersAsJson() {
        return "[" + String.join(", ", travelers) + "]";
    }

    public String getTytul() { return tytul; }
    public String getOpis() { return opis; }
    public String getKraj() { return kraj; }
    public String getMiasto() { return miasto; }
    public LocalDate getData_wyjazdu() { return data_wyjazdu; }
    public LocalDate getData_powrotu() { return data_powrotu; }
    public int getCena() { return cena; }
    public int getLiczba_miejsc() { return liczba_miejsc; }
    public int getOfertaId() { return id; }
    public List<String> getTravelers() { return travelers; }
}