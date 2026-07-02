package biuro_podrozy.controllers;

import biuro_podrozy.utils.DBconnection;
import biuro_podrozy.Rezerwacja;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.UUID;

public class DodajEdytujRezerwacjeController {
    @FXML private TextField liczbaOsobField;
    @FXML private ComboBox<String> comboBoxOferty;
    @FXML private Label labelKlient;
    @FXML private Button zapiszButton;
    private Rezerwacja edytowanaRezerwacja;
    private RezerwacjaController parent;

    public void initData(Rezerwacja rezerwacja, RezerwacjaController parentController) {
        this.edytowanaRezerwacja = rezerwacja;
        this.parent = parentController;

        try (Connection conn = DBconnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement("SELECT oferta_id, tytul FROM oferty");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                comboBoxOferty.getItems().add(rs.getInt("oferta_id") + " - " + rs.getString("tytul"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (rezerwacja != null) {
            comboBoxOferty.setValue(rezerwacja.getOfertaId() + " - " + znajdzTytulOferty(rezerwacja.getOfertaId()));
            liczbaOsobField.setText(String.valueOf(rezerwacja.getLiczbaOsob()));
        }
    }

    private String znajdzTytulOferty(int ofertaId) {
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT tytul FROM oferty WHERE oferta_id = ?")) {
            stmt.setInt(1, ofertaId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("tytul");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    private int wybranyKlientId = -1;

    public void ustawWybranegoKlienta(WybierzKlientaController.Klient klient) {
        wybranyKlientId = klient.getKlientId();
        labelKlient.setText(klient.getImie() + " " + klient.getNazwisko() + " (" + klient.getTelefon() + ")");
    }

    @FXML
    private void wybierzKlienta() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/WybierzKlientaView.fxml"));
            Parent root = loader.load();

            WybierzKlientaController controller = loader.getController();
            controller.setParentController(this);

            Stage stage = new Stage();
            stage.setTitle("Wybierz klienta");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Nie udało się otworzyć okna wyboru klienta.");
        }
    }


    public void zapiszRezerwacje() {
        try (Connection conn = DBconnection.getConnection()) {
            String wybranaOferta = comboBoxOferty.getValue();
            int ofertaId = Integer.parseInt(wybranaOferta.split(" - ")[0]);
            if (wybranyKlientId == -1) {
                showError("Nie wybrano klienta!");
                return;
            }
            int uzytkownikId = wybranyKlientId;
            int liczbaOsob;
            try {
                liczbaOsob = Integer.parseInt(liczbaOsobField.getText());
                if (liczbaOsob <= 0) {
                    showError("Liczba osób musi być większa niż 0.");
                    return;
                }
            } catch (NumberFormatException e) {
                showError("Wprowadź poprawną liczbę osób.");
                return;
            }
            String numerRezerwacji = generujNumerRezerwacji();
            LocalDate data = LocalDate.now();

            int dostepneMiejsca = getDostepneMiejsca(ofertaId);

            if (edytowanaRezerwacja == null) {
                if (liczbaOsob > dostepneMiejsca) {
                    showError("Za dużo osób! Dostępnych miejsc: " + dostepneMiejsca);
                    return;
                }

                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO rezerwacje (oferta_id, uzytkownik_id, data_rezerwacji, status, liczba_osob, numer_rezerwacji) " +
                                "VALUES (?, ?, ?, ?, ?, ?)"
                );
                stmt.setInt(1, ofertaId);
                stmt.setInt(2, uzytkownikId);
                stmt.setObject(3, data);
                stmt.setString(4, "zarezerwowana");
                stmt.setInt(5, liczbaOsob);
                stmt.setString(6, numerRezerwacji);
                stmt.executeUpdate();

                PreparedStatement updateMiejsca = conn.prepareStatement(
                        "UPDATE oferty SET liczba_miejsc = liczba_miejsc - ? WHERE oferta_id = ?"
                );
                updateMiejsca.setInt(1, liczbaOsob);
                updateMiejsca.setInt(2, ofertaId);
                updateMiejsca.executeUpdate();

            } else {
                int poprzedniaLiczba = edytowanaRezerwacja.getLiczbaOsob();
                int zmianaMiejsc = liczbaOsob - poprzedniaLiczba;

                if (zmianaMiejsc > 0 && zmianaMiejsc > dostepneMiejsca) {
                    showError("Za dużo osób! Dostępnych miejsc: " + dostepneMiejsca);
                    return;
                }

                PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE rezerwacje SET oferta_id = ?, uzytkownik_id = ?, liczba_osob = ?, numer_rezerwacji = ? WHERE rezerwacja_id = ?"
                );
                stmt.setInt(1, ofertaId);
                stmt.setInt(2, uzytkownikId);
                stmt.setInt(3, liczbaOsob);
                stmt.setString(4, numerRezerwacji);
                stmt.setInt(5, edytowanaRezerwacja.getRezerwacjaId());
                stmt.executeUpdate();

                PreparedStatement updateMiejsca = conn.prepareStatement(
                        "UPDATE oferty SET liczba_miejsc = liczba_miejsc - ? WHERE oferta_id = ?"
                );
                updateMiejsca.setInt(1, zmianaMiejsc);
                updateMiejsca.setInt(2, ofertaId);
                updateMiejsca.executeUpdate();
            }

            parent.odswiez();
            ((Stage) zapiszButton.getScene().getWindow()).close();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Wystąpił błąd przy zapisie rezerwacji.");
        }
    }

    private int getDostepneMiejsca(int ofertaId) throws Exception {
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT liczba_miejsc FROM oferty WHERE oferta_id = ?")) {
            stmt.setInt(1, ofertaId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("liczba_miejsc");
            }
        }
        return 0;
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private String generujNumerRezerwacji() {
        return "RES-" + UUID.randomUUID().toString().substring(0, 8);
    }
}