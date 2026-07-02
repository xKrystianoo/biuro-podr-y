package biuro_podrozy.controllers;

import biuro_podrozy.Oferta;
import biuro_podrozy.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import java.io.IOException;

public class MainViewController {

    @FXML private StackPane contentArea;
    @FXML private Button klienciButton;
    @FXML private Button ofertyButton;
    @FXML private Button rezerwacjeButton;
    @FXML private Button mojeRezerwacjeButton;

    @FXML
    private void initialize() {
        String rola = Session.get().getRola();
        if ("admin".equalsIgnoreCase(Session.get().getRola())) {
            klienciButton.setVisible(true);
            ofertyButton.setVisible(true);
            mojeRezerwacjeButton.setVisible(false);
        }

        if ("klient".equalsIgnoreCase(Session.get().getRola())) {
            klienciButton.setVisible(false);
            ofertyButton.setVisible(true);
            rezerwacjeButton.setVisible(false);
            mojeRezerwacjeButton.setVisible(true);
        }
    }

    @FXML
    private void handleMojeRezerwacje() {
        loadView("/views/MojeRezerwacjeView.fxml");
    }

    private String userRole;

    public void setUserRole(String role) {
        this.userRole = role;
        adjustAccess();
    }

    private void adjustAccess() {
        if (!"admin".equals(userRole)) {
            klienciButton.setDisable(true);
            rezerwacjeButton.setDisable(true);
        }
    }

    @FXML
    private void handleKlienci(ActionEvent event) {
        loadView("/views/KlientView.fxml");
    }

    @FXML
    private void handleOferty(ActionEvent event) {
        loadView("/views/OfertaView.fxml");
    }

    @FXML
    private void handleRezerwacje(ActionEvent event) {
        loadView("/views/RezerwacjaView.fxml");
    }

    @FXML
    private void handleExit(ActionEvent event) {
        System.exit(0);
    }

    private void loadView(String fxmlPath) {
        try {
            Node view = FXMLLoader.load(getClass().getResource(fxmlPath));
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            Session.start(0, null, null);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/LoginView.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Logowanie");
            stage.show();
            Session.start(0, null, null);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}