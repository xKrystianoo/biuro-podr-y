package biuro_podrozy.controllers;

import biuro_podrozy.utils.DBconnection;
import biuro_podrozy.Oferta;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class EdytujOferteController {

    @FXML private TextField idField, tytulField, opisField, krajField, miastoField, cenaField, miejscaField;
    @FXML private DatePicker wyjazdPicker, powrotPicker;
    @FXML private CheckBox aktywnaCheck;

    private Oferta oferta;
    private OfertaController parentController;

    public void initData(Oferta oferta, OfertaController parentController) {
        this.oferta = oferta;
        this.parentController = parentController;

        idField.setText(String.valueOf(oferta.getOfertaId()));
        tytulField.setText(oferta.getTytul());
        opisField.setText(oferta.getOpis());
        krajField.setText(oferta.getKraj());
        miastoField.setText(oferta.getMiasto());
        cenaField.setText(String.valueOf(oferta.getCena()));
        miejscaField.setText(String.valueOf(oferta.getLiczba_miejsc()));
        wyjazdPicker.setValue(oferta.getData_wyjazdu());
        powrotPicker.setValue(oferta.getData_powrotu());
        aktywnaCheck.setSelected(true);
    }

    @FXML
    private void zapiszZmiany() {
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
                        "UPDATE oferty SET tytul = ?, opis = ?, kraj = ?, miasto = ?, data_wyjazdu = ?, data_powrotu = ?, cena = ?, liczba_miejsc = ?, aktywna = ? WHERE oferta_id = ?"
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
                stmt.setInt(10, oferta.getOfertaId());

                stmt.executeUpdate();
            }
            parentController.odswiezTabele();
            ((Stage) tytulField.getScene().getWindow()).close();

        } catch (NumberFormatException e) {
            pokazBlad("Cena i liczba miejsc muszą być liczbami.");
        } catch (Exception e) {
            e.printStackTrace();
            pokazBlad("Wystąpił błąd podczas zapisu.");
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
