package biuro_podrozy.utils;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class Alerty {
    public static void showAlert(String message, AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle("Validation Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
