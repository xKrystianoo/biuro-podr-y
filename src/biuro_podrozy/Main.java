package biuro_podrozy;

import biuro_podrozy.utils.DBconnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.SQLException;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/views/LoginView.fxml"));
            primaryStage.setTitle("Logowanie");
            primaryStage.setScene(new Scene(root));
            primaryStage.show();
        } catch (Exception e) {
            System.err.println("Błąd ładowania widoku logowania:");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        testDatabaseConnection();
        launch(args);
    }

    private static void testDatabaseConnection() {
        try (Connection conn = DBconnection.getConnection()) {
            if (conn != null) {
                System.out.println("Połączenie z bazą danych zostało nawiązane!");
            } else {
                System.out.println("Brak połączenia z bazą danych.");
            }
        } catch (SQLException e) {
            System.err.println("Błąd połączenia z bazą danych: " + e.getMessage());
        }
    }
}