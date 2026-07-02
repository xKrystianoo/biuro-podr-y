package biuro_podrozy.controllers;

import biuro_podrozy.utils.DBconnection;
import biuro_podrozy.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.sql.*;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    private void handleLogin() {
        String email = emailField.getText();
        String haslo = passwordField.getText();

        try (Connection conn = DBconnection.getConnection()) {
            String sql = "SELECT * FROM Uzytkownicy WHERE email = ? AND haslo = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            stmt.setString(2, haslo);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("uzytkownik_id");
                String rola = rs.getString("rola");
                Session.start(userId, email, rola);
                openMainView(rola);
            } else {
                errorLabel.setText("Nieprawidłowy email lub hasło.");
            }

        } catch (Exception e) {
            errorLabel.setText("Błąd połączenia z bazą.");
            e.printStackTrace();
        }
    }

    private void openMainView(String role) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/MainView.fxml"));
            Parent root = loader.load();

            MainViewController controller = loader.getController();
            controller.setUserRole(role);

            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("System Biura Podróży");
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/RegisterView.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Rejestracja");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}