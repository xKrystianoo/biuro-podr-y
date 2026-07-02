package biuro_podrozy.controllers;
import biuro_podrozy.*;
import biuro_podrozy.utils.DBconnection;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PotwierdzPodrozujaceController {

    @FXML private Klient klient;
    @FXML private Oferta oferta;
    @FXML private Uzytkownik uzytkownik;
    @FXML private Label tytulLabel;
    @FXML private TextField imieField;
    @FXML private TextField nazwiskoField;
    @FXML private TextField emailField;
    @FXML private TextField telefonField;
    @FXML private TextField wiekField;
    @FXML private Button dalejButton;
    @FXML private Button potwierdzButton;

    private String tytulOferty;
    private int liczbaOsob;
    private int index = 1;

    private final List<Podrozujacy> podrozujacyList = new ArrayList<>();

    public void initData(String tytulOferty, int liczbaOsob, Oferta oferta, Uzytkownik uzytkownik) {
        this.tytulOferty = tytulOferty;
        this.liczbaOsob = liczbaOsob;
        this.oferta = oferta;
        this.uzytkownik = uzytkownik;

        tytulLabel.setText("Podróżujący " + index + "/" + liczbaOsob);

        if (liczbaOsob == 1) {
            dalejButton.setVisible(false);
            potwierdzButton.setVisible(true);
        } else {
            dalejButton.setVisible(true);
            potwierdzButton.setVisible(false);
        }
    }

    @FXML
    private void handleDalej() {
        if (!zapiszAktualnegoPodrozujacego()) return;
        index++;
        tytulLabel.setText("Podróżujący " + index + "/" + liczbaOsob);
        wyczyscPola();

        if (index == liczbaOsob) {
            dalejButton.setVisible(false);
            potwierdzButton.setVisible(true);
        }
    }

    @FXML
    private void handlePotwierdz() {
        if (!zapiszAktualnegoPodrozujacego()) return;
        zapiszRezerwacje(oferta, uzytkownik);
        String podrozujacy = getPodrozujacy();
        Alert potwierdzenie = new Alert(Alert.AlertType.INFORMATION);
        potwierdzenie.setTitle("Potwierdzenie");
        potwierdzenie.setHeaderText("Dane podróżujących zapisane!");
        potwierdzenie.setContentText("Liczba osób: " + podrozujacyList.size() + "\n" + podrozujacy);
        potwierdzenie.showAndWait();
        ((Stage) imieField.getScene().getWindow()).close();
    }

    private boolean zapiszAktualnegoPodrozujacego() {
        String imie = imieField.getText();
        String nazwisko = nazwiskoField.getText();
        String email = emailField.getText();
        String tel = telefonField.getText();
        String wiekText = wiekField.getText();

        if (imie.isEmpty() || nazwisko.isEmpty() || email.isEmpty() || tel.isEmpty() || wiekText.isEmpty()) {
            pokazBlad("Wszystkie pola są wymagane.");
            return false;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            pokazBlad("Nieprawidłowy adres e-mail.");
            return false;
        }

        if (!tel.matches("^\\d{9}$")) {
            pokazBlad("Numer telefonu musi składać się dokładnie z 9 cyfr (bez prefiksów typu +48 lub 0048).");
            return false;
        }

        int wiek;
        try {
            wiek = Integer.parseInt(wiekText);
        } catch (NumberFormatException e) {
            pokazBlad("Wiek musi być liczbą.");
            return false;
        }

        podrozujacyList.add(new Podrozujacy(imie, nazwisko, email, tel, wiek));
        return true;
    }

    private void pokazBlad(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void wyczyscPola() {
        imieField.clear();
        nazwiskoField.clear();
        emailField.clear();
        telefonField.clear();
        wiekField.clear();
    }

    public String getPodrozujacy() {
        StringBuilder jsonArray = new StringBuilder("[");

        for (int i = 0; i < podrozujacyList.size(); i++) {
            Podrozujacy podrozujacy = podrozujacyList.get(i);


            jsonArray.append("{")
                    .append("\"id\": \"").append(i+1).append("\", ")
                    .append("\"imie\": \"").append(podrozujacy.getImie()).append("\", ")
                    .append("\"nazwisko\": \"").append(podrozujacy.getNazwisko()).append("\", ")
                    .append("\"email\": \"").append(podrozujacy.getEmail()).append("\", ")
                    .append("\"telefon\": \"").append(podrozujacy.getTelefon()).append("\", ")
                    .append("\"wiek\": ").append(podrozujacy.getWiek())
                    .append("}");

            if (i < podrozujacyList.size() - 1) {
                jsonArray.append(", ");
            }
        }

        jsonArray.append("]");
        return jsonArray.toString();
    }

    public void zapiszRezerwacje(Oferta oferta, Uzytkownik uzytkownik) {
        System.out.println(getPodrozujacy());
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "UPDATE rezerwacje SET data_rezerwacji = ?, numer_rezerwacji = ?, osoby_podrozujace = ?, status = ? WHERE oferta_id = ? AND uzytkownik_id = ? AND status = 'oczekiwanie'");) {

            stmt.setDate(1, Date.valueOf(LocalDate.now()));
            stmt.setString(2, generujNumerRezerwacji());
            stmt.setObject(3, getPodrozujacy(), java.sql.Types.OTHER);
            stmt.setString(4, "zarezerwowana");
            stmt.setInt(5, oferta.getOfertaId());
            stmt.setInt(6, uzytkownik.getUzytkownik_id());
            stmt.executeUpdate();
            System.out.println("Rezerwacja zapisana!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public String generujNumerRezerwacji() {
        return "RES-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }
}