package biuro_podrozy.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import biuro_podrozy.utils.DBconnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class WybierzKlientaController {

    @FXML private TableView<Klient> klientTable;
    @FXML private TableColumn<Klient, Integer> idColumn;
    @FXML private TableColumn<Klient, String> imieColumn;
    @FXML private TableColumn<Klient, String> nazwiskoColumn;
    @FXML private TableColumn<Klient, String> telefonColumn;
    @FXML private Button wybierzButton;

    private DodajEdytujRezerwacjeController parentController;
    private final ObservableList<Klient> klienci = FXCollections.observableArrayList();

    public void setParentController(DodajEdytujRezerwacjeController controller) {
        this.parentController = controller;
    }

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("klientId"));
        imieColumn.setCellValueFactory(new PropertyValueFactory<>("imie"));
        nazwiskoColumn.setCellValueFactory(new PropertyValueFactory<>("nazwisko"));
        telefonColumn.setCellValueFactory(new PropertyValueFactory<>("telefon"));
        klientTable.setItems(klienci);
        loadKlienci();
    }

    private void loadKlienci() {
        try (Connection conn = DBconnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT uzytkownik_id, imie, nazwisko, telefon FROM uzytkownicy")) {

            klienci.clear();
            while (rs.next()) {
                Klient k = new Klient(
                        rs.getInt("uzytkownik_id"),
                        rs.getString("imie"),
                        rs.getString("nazwisko"),
                        rs.getString("telefon")
                );
                klienci.add(k);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void wybierzKlienta() {
        Klient wybrany = klientTable.getSelectionModel().getSelectedItem();
        if (wybrany != null && parentController != null) {
            parentController.ustawWybranegoKlienta(wybrany);
            Stage stage = (Stage) wybierzButton.getScene().getWindow();
            stage.close();
        }
    }

    public static class Klient {
        private final int klientId;
        private final String imie;
        private final String nazwisko;
        private final String telefon;

        public Klient(int klientId, String imie, String nazwisko, String telefon) {
            this.klientId = klientId;
            this.imie = imie;
            this.nazwisko = nazwisko;
            this.telefon = telefon;
        }

        public int getKlientId() { return klientId; }
        public String getImie() { return imie; }
        public String getNazwisko() { return nazwisko; }
        public String getTelefon() { return telefon; }
    }
}