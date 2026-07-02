package biuro_podrozy.controllers;

import biuro_podrozy.utils.DBconnection;
import biuro_podrozy.Oferta;
import biuro_podrozy.Session;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

public class PlatnoscController {

    public String generateReservationNumber() {
        return "RES-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    @FXML private Label kwotaLabel;
    @FXML private TextField kartaField;
    @FXML private TextField cvvField;
    @FXML private TextField dataField;
    @FXML private Label komunikatLabel;

    private Oferta oferta;
    private int liczbaOsob;

    public void initData(Oferta oferta, int liczbaOsob) {
        this.oferta = oferta;
        this.liczbaOsob = liczbaOsob;
        int kwota = oferta.getCena() * liczbaOsob;
        kwotaLabel.setText("Kwota do zapłaty: " + kwota + " PLN");
    }

    @FXML
    private void handleZaplac() {
        String numerKarty = kartaField.getText().replaceAll("\\s", "");
        String data = dataField.getText();
        String cvv = cvvField.getText();

        if (!numerKarty.matches("\\d{16}")) {
            komunikatLabel.setText("Numer karty musi mieć 16 cyfr.");
            return;
        }

        if (!data.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            komunikatLabel.setText("Niepoprawny format daty (MM/YY).");
            return;
        }

        int miesiac = Integer.parseInt(data.substring(0, 2));
        int rok = Integer.parseInt("20" + data.substring(3));
        YearMonth dataWaznosci = YearMonth.of(rok, miesiac);

        if (dataWaznosci.isBefore(YearMonth.now())) {
            komunikatLabel.setText("Karta jest przeterminowana.");
            return;
        }

        if (!cvv.matches("\\d{3}")) {
            komunikatLabel.setText("CVV musi mieć 3 cyfry.");
            return;
        }

        try (Connection conn = DBconnection.getConnection()) {
            String checkSql = "SELECT liczba_miejsc FROM oferty WHERE oferta_id = ? AND aktywna = TRUE";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, oferta.getOfertaId());
            ResultSet rs = checkStmt.executeQuery();

            if (!rs.next() || rs.getInt("liczba_miejsc") < liczbaOsob) {
                komunikatLabel.setText("Brak wystarczającej liczby miejsc.");
                return;
            }

            String conflictCheck = """
                SELECT COUNT(*) FROM rezerwacje r
                JOIN oferty o ON r.oferta_id = o.oferta_id
                WHERE r.uzytkownik_id = ?
                  AND r.status != 'anulowana'
                  AND (o.data_wyjazdu, o.data_powrotu) OVERLAPS (?, ?)
            """;
            PreparedStatement conflictStmt = conn.prepareStatement(conflictCheck);
            conflictStmt.setInt(1, Session.get().getUserId());
            conflictStmt.setDate(2, Date.valueOf(oferta.getData_wyjazdu()));
            conflictStmt.setDate(3, Date.valueOf(oferta.getData_powrotu()));

            ResultSet conflictRs = conflictStmt.executeQuery();
            if (conflictRs.next() && conflictRs.getInt(1) > 0) {
                komunikatLabel.setText("Masz już rezerwację w tym terminie.");
                return;
            }

            String insertRez = "INSERT INTO rezerwacje (oferta_id, data_rezerwacji, liczba_osob, status, uzytkownik_id, numer_rezerwacji) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement rezStmt = conn.prepareStatement(insertRez, Statement.RETURN_GENERATED_KEYS);
            rezStmt.setInt(1, oferta.getOfertaId());
            rezStmt.setDate(2, Date.valueOf(LocalDate.now()));
            rezStmt.setInt(3, liczbaOsob);
            String status = liczbaOsob > 1 ? "oczekiwanie" : "zarezerwowana";
            rezStmt.setString(4, status);
            rezStmt.setInt(5, Session.get().getUserId());
            String resNum = liczbaOsob > 1 ? "0" : generateReservationNumber();
            rezStmt.setString(6, resNum);
            rezStmt.executeUpdate();

            ResultSet genKeys = rezStmt.getGeneratedKeys();
            int rezerwacjaId = 0;
            if (genKeys.next()) {
                rezerwacjaId = genKeys.getInt(1);
            }

            String insertPlat = "INSERT INTO platnosci (rezerwacja_id, data_platnosci, kwota, metoda_platnosci, status) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement platStmt = conn.prepareStatement(insertPlat);
            platStmt.setInt(1, rezerwacjaId);
            platStmt.setDate(2, Date.valueOf(LocalDate.now()));
            platStmt.setInt(3, oferta.getCena() * liczbaOsob);
            platStmt.setString(4, "karta");
            platStmt.setString(5, "zaplacona");
            platStmt.executeUpdate();

            String updateOferta = "UPDATE oferty SET liczba_miejsc = liczba_miejsc - ?, aktywna = CASE WHEN liczba_miejsc - ? <= 0 THEN FALSE ELSE TRUE END WHERE oferta_id = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateOferta);
            updateStmt.setInt(1, liczbaOsob);
            updateStmt.setInt(2, liczbaOsob);
            updateStmt.setInt(3, oferta.getOfertaId());
            updateStmt.executeUpdate();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText("Płatność zakończona");
            alert.setContentText("Rezerwacja została dokonana.");
            alert.showAndWait();

            Stage stage = (Stage) kwotaLabel.getScene().getWindow();
            stage.close();

        } catch (Exception e) {
            komunikatLabel.setText("Błąd podczas przetwarzania płatności.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAnuluj() {
        Stage stage = (Stage) kwotaLabel.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void initialize() {
        kartaField.textProperty().addListener((obs, oldText, newText) -> {
            String digitsOnly = newText.replaceAll("\\D", "");
            StringBuilder formatted = new StringBuilder();

            for (int i = 0; i < digitsOnly.length(); i++) {
                if (i > 0 && i % 4 == 0) {
                    formatted.append(" ");
                }
                formatted.append(digitsOnly.charAt(i));
            }

            if (!newText.equals(formatted.toString())) {
                kartaField.setText(formatted.toString());
                kartaField.positionCaret(formatted.length());
            }
        });
    }
}