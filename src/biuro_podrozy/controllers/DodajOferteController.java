package biuro_podrozy.controllers;

import biuro_podrozy.utils.DBconnection;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;

public class DodajOferteController {

    @FXML private TextField tytulField, opisField, krajField, miastoField, cenaField, miejscaField;
    @FXML private DatePicker wyjazdPicker, powrotPicker;
    @FXML private CheckBox aktywnaCheck;

    @FXML
    private void dodajOferte() {
        try {
            if (tytulField.getText().isEmpty() || krajField.getText().isEmpty() || miastoField.getText().isEmpty()) {
                pokazBlad("Tytuł, kraj i miasto nie mogą być puste.");
                return;
            }

            if (wyjazdPicker.getValue() == null || powrotPicker.getValue() == null) {
                pokazBlad("Wybierz daty wyjazdu i powrotu.");
                return;
            }

            if (powrotPicker.getValue().isBefore(wyjazdPicker.getValue())) {
                pokazBlad("Data powrotu nie może być wcześniejsza niż data wyjazdu.");
                return;
            }

            int cena = Integer.parseInt(cenaField.getText());
            int miejsca = Integer.parseInt(miejscaField.getText());

            if (cena <= 0 || miejsca < 0) {
                pokazBlad("Cena musi być > 0, liczba miejsc >= 0.");
                return;
            }

            try (Connection conn = DBconnection.getConnection()) {
                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO oferty (tytul, opis, kraj, miasto, data_wyjazdu, data_powrotu, cena, liczba_miejsc, aktywna) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)"
                );

                stmt.setString(1, tytulField.getText());
                stmt.setString(2, opisField.getText());
                stmt.setString(3, krajField.getText());
                stmt.setString(4, miastoField.getText());
                stmt.setDate(5, java.sql.Date.valueOf(wyjazdPicker.getValue()));
                stmt.setDate(6, java.sql.Date.valueOf(powrotPicker.getValue()));
                stmt.setInt(7, cena);
                stmt.setInt(8, miejsca);
                stmt.setBoolean(9, aktywnaCheck.isSelected());
                stmt.executeUpdate();
            }

            ((Stage) tytulField.getScene().getWindow()).close();

        } catch (NumberFormatException e) {
            pokazBlad("Cena i liczba miejsc muszą być liczbami.");
        } catch (Exception e) {
            e.printStackTrace();
            pokazBlad("Wystąpił błąd podczas dodawania.");
        }
    }

    private void pokazBlad(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setHeaderText("Nieprawidłowe dane");
        alert.setContentText(msg);
        alert.showAndWait();
    }
}