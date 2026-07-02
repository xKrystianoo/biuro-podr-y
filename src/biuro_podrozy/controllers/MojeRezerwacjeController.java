package biuro_podrozy.controllers;

import biuro_podrozy.utils.DBconnection;
import biuro_podrozy.Oferta;
import biuro_podrozy.Session;
import biuro_podrozy.Uzytkownik;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

import javafx.collections.*;

public class MojeRezerwacjeController {

    @FXML private TableView<RezerwacjaView> rezerwacjeTable;
    @FXML private TableColumn<RezerwacjaView, String> ofertaColumn;
    @FXML private TableColumn<RezerwacjaView, String> dataColumn;
    @FXML private TableColumn<RezerwacjaView, String> statusColumn;
    @FXML private TableColumn<RezerwacjaView, Integer> osobyColumn;
    @FXML private TableColumn<RezerwacjaView, String> numerColumn;
    @FXML private Button potwierdzButton;
    private Oferta oferta;

    private ObservableList<RezerwacjaView> list = FXCollections.observableArrayList();

    FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/PotwierdzPodrozujaceView.fxml"));

    @FXML
    private void initialize() {
        ofertaColumn.setCellValueFactory(new PropertyValueFactory<>("tytul"));
        dataColumn.setCellValueFactory(new PropertyValueFactory<>("data"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        osobyColumn.setCellValueFactory(new PropertyValueFactory<>("liczbaOsob"));
        numerColumn.setCellValueFactory(new PropertyValueFactory<>("numer_rezerwacji"));
        loadData();
    }

    private void loadData() {
        list.clear();
        try (Connection conn = DBconnection.getConnection()) {
            String sql = """
                SELECT r.rezerwacja_id, o.tytul, r.data_rezerwacji, r.status, r.liczba_osob, r.numer_rezerwacji
                FROM rezerwacje r
                JOIN oferty o ON r.oferta_id = o.oferta_id
                WHERE r.uzytkownik_id = ? AND r.status != 'anulowana' 
            """;
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, Session.get().getUserId());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(new RezerwacjaView(
                        rs.getInt("rezerwacja_id"),
                        rs.getString("tytul"),
                        rs.getDate("data_rezerwacji").toString(),
                        rs.getString("status"),
                        rs.getInt("liczba_osob"),
                        rs.getString("numer_rezerwacji")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        rezerwacjeTable.setItems(list);
    }

    private Oferta znajdzOfertePoTytule(String tytul) {
        try (Connection conn = DBconnection.getConnection()) {
            String sql = "SELECT * FROM oferty WHERE tytul = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, tytul);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Oferta(
                        rs.getInt("oferta_id"),
                        rs.getString("tytul"),
                        rs.getString("opis"),
                        rs.getString("kraj"),
                        rs.getString("miasto"),
                        rs.getDate("data_wyjazdu").toLocalDate(),
                        rs.getDate("data_powrotu").toLocalDate(),
                        rs.getInt("cena"),
                        rs.getInt("liczba_miejsc")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    @FXML
    private void handlePotwierdz() {
        RezerwacjaView selected = rezerwacjeTable.getSelectionModel().getSelectedItem();

        if (selected == null || !"oczekiwanie".equalsIgnoreCase(selected.getStatus())) {
            new Alert(Alert.AlertType.INFORMATION, "Wybierz rezerwację o statusie 'oczekiwanie'.").show();
            return;
        }

        Oferta oferta = znajdzOfertePoTytule(selected.getTytul());
        if (oferta == null) {
            new Alert(Alert.AlertType.ERROR, "Nie znaleziono oferty o tytule: " + selected.getTytul()).show();
            return;
        }

        Uzytkownik uzytkownik = new Uzytkownik(
                Session.get().getUserId(),
                Session.get().getEmail(),
                "",
                Session.get().getRola()
        );
        int osoby = selected.getLiczbaOsob();

        for (int i = 1; i <= osoby; i++) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/PotwierdzPodrozujaceView.fxml"));
                Parent root = loader.load();
                PotwierdzPodrozujaceController controller = loader.getController();
                controller.initData(selected.getTytul(), selected.getLiczbaOsob(), oferta, uzytkownik);
                Stage stage = new Stage();
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setTitle("Podróżujący " + i);
                stage.setScene(new Scene(root));
                stage.showAndWait();
                osoby--;

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        loadData();
    }

    @FXML
    private void handleAnulujRezerwacje() {
        RezerwacjaView selected = rezerwacjeTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Błąd");
            alert.setHeaderText(null);
            alert.setContentText("Wybierz rezerwację do anulowania.");
            alert.showAndWait();
            return;
        }

        if ("anulowana".equalsIgnoreCase(selected.getStatus())) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Rezerwacja anulowana");
            alert.setHeaderText(null);
            alert.setContentText("Ta rezerwacja została już anulowana.");
            alert.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Potwierdzenie");
        confirm.setHeaderText("Czy na pewno chcesz anulować tę rezerwację?");
        confirm.setContentText("Oferta: " + selected.getTytul());

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }

        try (Connection conn = DBconnection.getConnection()) {
            conn.setAutoCommit(false);

            String updateRezerwacja = """
                UPDATE rezerwacje 
                SET status = 'anulowana' 
                WHERE rezerwacja_id = ?
            """;
            try (PreparedStatement stmt = conn.prepareStatement(updateRezerwacja)) {
                stmt.setInt(1, selected.getRezerwacjaId());
                stmt.executeUpdate();
            }

            String updateMiejsca = """
                UPDATE oferty 
                SET liczba_miejsc = liczba_miejsc + ? 
                WHERE tytul = ?
            """;
            try (PreparedStatement stmt = conn.prepareStatement(updateMiejsca)) {
                stmt.setInt(1, selected.getLiczbaOsob());
                stmt.setString(2, selected.getTytul());
                stmt.executeUpdate();
            }

            conn.commit();
            loadData();

            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Sukces");
            info.setHeaderText(null);
            info.setContentText("Rezerwacja została anulowana.");
            info.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static class RezerwacjaView {
        private final int rezerwacjaId;
        private final String tytul, data, status;
        private final int liczbaOsob;
        private final String numer_rezerwacji;

        public RezerwacjaView(int rezerwacjaId, String tytul, String data, String status, Integer liczbaOsob, String numer_rezerwacji) {
            this.rezerwacjaId = rezerwacjaId;
            this.tytul = tytul;
            this.data = data;
            this.status = status;
            this.liczbaOsob = liczbaOsob;
            this.numer_rezerwacji = numer_rezerwacji;
        }

        public int getRezerwacjaId() {
            return rezerwacjaId;
        }

        public String getTytul() {
            return tytul;
        }

        public String getData() {
            return data;
        }

        public String getStatus() {
            return status;
        }

        public int getLiczbaOsob() {
            return liczbaOsob;
        }

        public String getNumer_rezerwacji() {
            return numer_rezerwacji;
        }
    }
}