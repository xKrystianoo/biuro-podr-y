package biuro_podrozy.controllers;
import biuro_podrozy.utils.Alerty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import biuro_podrozy.utils.DBconnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RegisterController {
    
    @FXML private PasswordField passwordField;
    @FXML private TextField imieField;
    @FXML private TextField nazwiskoField;
    @FXML private DatePicker data_urodzeniaField;
    @FXML private TextField telefonField;
    @FXML private TextField emailField;

    @FXML
    private void initialize() {
        LocalDate maxDate = LocalDate.now().minusYears(18);
        LocalDate minDate = LocalDate.now().minusYears(115);
        data_urodzeniaField.setOnShowing(event -> {
            LocalDate currentViewDate = data_urodzeniaField.getValue() != null ? data_urodzeniaField.getValue() : minDate;
            if (currentViewDate.isBefore(maxDate)) {
                data_urodzeniaField.setValue(maxDate);
            } else if (currentViewDate.isAfter(minDate)) {
                data_urodzeniaField.setValue(minDate);
            }
        });
        data_urodzeniaField.setDayCellFactory(param -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date.isBefore(minDate) || date.isAfter(maxDate)) {
                    setDisable(true);
                }
            }
        });
    }

    @FXML
    private void handleRegister() {
        List<String> errors = new ArrayList<>();
        String email = emailField.getText();
        String haslo = passwordField.getText();
        String imie = imieField.getText();
        String nazwisko = nazwiskoField.getText();
        LocalDate data_urodzenia = data_urodzeniaField.getValue();
        String telefon = telefonField.getText();

        if(!WeryfikacjaRegisterController.checkName(imie)) {
            errors.add("Użyto niepoprawnych znaków w imieniu (dozwolone: A-Ż)");
        }

        if(!WeryfikacjaRegisterController.checkLastName(nazwisko)) {
            errors.add("Użyto niepoprawnych znaków w nazwisku (dozwolone: A-Ż)");
        }

        if(!WeryfikacjaRegisterController.checkEmail(email)) {
            errors.add("Niepoprawny email");
        }

        if (!WeryfikacjaRegisterController.checkPassword(haslo)) {
            errors.add("Hasło: min. 8 znaków, litery, cyfra i znak specjalny.");
        }

        if(!WeryfikacjaRegisterController.checkTelefon(telefon)) {
            errors.add("Niepoprawny numer telefonu");
        }

        if (!errors.isEmpty()) {
            Alerty.showAlert(String.join("\n", errors), Alert.AlertType.ERROR);
            return;
        }

        try (Connection conn = DBconnection.getConnection()) {
            String checkSql = "SELECT COUNT(*) FROM uzytkownicy WHERE email = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, email);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            int count = rs.getInt(1);

            if (count > 0) {
                Alerty.showAlert("Ten email jest już zarejestrowany!", Alert.AlertType.ERROR);
                return;
            }

            String sql = "INSERT INTO Uzytkownicy (haslo, rola, imie, nazwisko, data_urodzenia, telefon, email) VALUES (?, 'klient', ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(6, email);
            stmt.setString(1, haslo);
            stmt.setString(2, imie);
            stmt.setString(3, nazwisko);
            stmt.setDate(4, java.sql.Date.valueOf(data_urodzenia));
            stmt.setString(5, telefon);
            stmt.executeUpdate();
            Alerty.showAlert("Zarejestrowano pomyślnie", Alert.AlertType.INFORMATION);

        } catch (Exception e) {
            Alerty.showAlert("Błąd rejestracji: " + e.getMessage(), javafx.scene.control.Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }
}