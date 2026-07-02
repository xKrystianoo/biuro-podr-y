package biuro_podrozy.controllers;

import biuro_podrozy.Klient;
import biuro_podrozy.utils.DBconnection;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class EdytujKlientaController {

    @FXML private TextField imieField;
    @FXML private TextField nazwiskoField;
    @FXML private TextField emailField;
    @FXML private TextField telefonField;

    private Klient klient;
    private KlientController parent;

    public void initData(Klient klient, KlientController parent) {
        this.klient = klient;
        this.parent = parent;

        imieField.setText(klient.getImie());
        nazwiskoField.setText(klient.getNazwisko());
        emailField.setText(klient.getEmail());
        telefonField.setText(klient.getTelefon());
    }

    @FXML
    private void zapiszZmiany() {
        String imie = imieField.getText().trim();
        String nazwisko = nazwiskoField.getText().trim();
        String email = emailField.getText().trim();
        String telefon = telefonField.getText().trim();

        if (imie.isEmpty() || nazwisko.isEmpty() || email.isEmpty() || telefon.isEmpty()) {
            showError("Wszystkie pola muszą być wypełnione.");
            return;
        }

        if (!imie.matches("[A-Za-zĄąĆćĘęŁłŃńÓóŚśŹźŻż]+")) {
            showError("Imię może zawierać tylko litery.");
            return;
        }

        if (!nazwisko.matches("[A-Za-zĄąĆćĘęŁłŃńÓóŚśŹźŻż]+")) {
            showError("Nazwisko może zawierać tylko litery.");
            return;
        }

        if (!email.matches("^[\\w-.]+@[\\w-]+\\.[a-z]{2,4}$")) {
            showError("Wprowadź poprawny adres e-mail.");
            return;
        }

        if (!telefon.matches("\\d{6,15}")) {
            showError("Telefon może zawierać tylko cyfry (6–15 znaków).");
            return;
        }

        try (Connection conn = DBconnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                    "UPDATE uzytkownicy SET imie = ?, nazwisko = ?, email = ?, telefon = ? WHERE uzytkownik_id = ?"
            );
            stmt.setString(1, imie);
            stmt.setString(2, nazwisko);
            stmt.setString(3, email);
            stmt.setString(4, telefon);
            stmt.setInt(5, klient.getKlient_id());
            stmt.executeUpdate();
            klient.setImie(imie);
            klient.setNazwisko(nazwisko);
            klient.setEmail(email);
            klient.setTelefon(telefon);
            parent.initialize();
            ((Stage) imieField.getScene().getWindow()).close();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Wystąpił błąd podczas zapisu zmian.");
        }
    }
    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}