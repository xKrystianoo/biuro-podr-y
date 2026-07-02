package biuro_podrozy.controllers;

import biuro_podrozy.utils.DBconnection;
import biuro_podrozy.Rezerwacja;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;

public class RezerwacjaController {

    @FXML private TableView<Rezerwacja> rezerwacjaTable;
    @FXML private TableColumn<Rezerwacja, Integer> idColumn;
    @FXML private TableColumn<Rezerwacja, String> tytulOfertyColumn;
    @FXML private TableColumn<Rezerwacja, String> imieColumn;
    @FXML private TableColumn<Rezerwacja, String> nazwiskoColumn;
    @FXML private TableColumn<Rezerwacja, String> telefonColumn;
    @FXML private TableColumn<Rezerwacja, LocalDate> dataColumn;
    @FXML private TableColumn<Rezerwacja, String> statusColumn;
    @FXML private TableColumn<Rezerwacja, Integer> liczbaColumn;
    @FXML private TableColumn<Rezerwacja, String> numerColumn;
    private boolean oknoRezerwacjiOtwarte = false;

    private final ObservableList<Rezerwacja> rezerwacje = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("rezerwacjaId"));
        tytulOfertyColumn.setCellValueFactory(new PropertyValueFactory<>("tytulOferty"));
        imieColumn.setCellValueFactory(new PropertyValueFactory<>("imie"));
        nazwiskoColumn.setCellValueFactory(new PropertyValueFactory<>("nazwisko"));
        telefonColumn.setCellValueFactory(new PropertyValueFactory<>("telefon"));
        dataColumn.setCellValueFactory(new PropertyValueFactory<>("dataRezerwacji"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        liczbaColumn.setCellValueFactory(new PropertyValueFactory<>("liczbaOsob"));
        numerColumn.setCellValueFactory(new PropertyValueFactory<>("numerRezerwacji"));
        rezerwacjaTable.setItems(rezerwacje);
        loadRezerwacje();
    }

    private void loadRezerwacje() {
        try (Connection conn = DBconnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT r.rezerwacja_id, r.oferta_id, r.uzytkownik_id, r.data_rezerwacji, " +
                             "       r.status, r.liczba_osob, r.numer_rezerwacji, " +
                             "       o.tytul, u.imie, u.nazwisko, u.telefon " +
                             "FROM rezerwacje r " +
                             "JOIN oferty o ON r.oferta_id = o.oferta_id " +
                             "JOIN uzytkownicy u ON r.uzytkownik_id = u.uzytkownik_id " +
                             "WHERE r.status IN ('zarezerwowana', 'oczekiwanie')"
             )) {

            rezerwacje.clear();

            while (rs.next()) {
                Rezerwacja r = new Rezerwacja(
                        rs.getInt("rezerwacja_id"),
                        rs.getInt("oferta_id"),
                        rs.getInt("uzytkownik_id"),
                        rs.getDate("data_rezerwacji").toLocalDate(),
                        rs.getString("status"),
                        rs.getInt("liczba_osob"),
                        rs.getString("numer_rezerwacji")
                );

                // Ustawiamy dane dodatkowe
                r.setTytulOferty(rs.getString("tytul"));
                r.setImie(rs.getString("imie"));
                r.setNazwisko(rs.getString("nazwisko"));
                r.setTelefon(rs.getString("telefon"));

                rezerwacje.add(r);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void dodajRezerwacje() {
        otworzFormularz(null);
    }

    @FXML
    private void edytujRezerwacje() {
        Rezerwacja wybrana = rezerwacjaTable.getSelectionModel().getSelectedItem();
        if (wybrana != null) {
            otworzFormularz(wybrana);
        }
    }

    @FXML
    private void usunRezerwacje() {
        if (oknoRezerwacjiOtwarte) {
            showError("Nie możesz usuwać rezerwacji, gdy edytujesz lub dodajesz inną.");
            return;
        }

        Rezerwacja wybrana = rezerwacjaTable.getSelectionModel().getSelectedItem();
        if (wybrana != null) {
            try (Connection conn = DBconnection.getConnection()) {
                conn.setAutoCommit(false);

                PreparedStatement deletePlatnosc = conn.prepareStatement(
                        "DELETE FROM platnosci WHERE rezerwacja_id = ?"
                );
                deletePlatnosc.setInt(1, wybrana.getRezerwacjaId());
                deletePlatnosc.executeUpdate();

                PreparedStatement updateMiejsca = conn.prepareStatement(
                        "UPDATE oferty SET liczba_miejsc = liczba_miejsc + ? WHERE oferta_id = ?"
                );
                updateMiejsca.setInt(1, wybrana.getLiczbaOsob());
                updateMiejsca.setInt(2, wybrana.getOfertaId());
                updateMiejsca.executeUpdate();

                PreparedStatement deleteRezerwacja = conn.prepareStatement(
                        "DELETE FROM rezerwacje WHERE rezerwacja_id = ?"
                );
                deleteRezerwacja.setInt(1, wybrana.getRezerwacjaId());
                deleteRezerwacja.executeUpdate();

                conn.commit();
                odswiez();

            } catch (Exception e) {
                e.printStackTrace();
                showError("Błąd podczas usuwania rezerwacji.");
            }
        }
    }

    private void otworzFormularz(Rezerwacja rezerwacja) {
        if (oknoRezerwacjiOtwarte) return;
        try {
            oknoRezerwacjiOtwarte = true;
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/DodajEdytujRezerwacjeView.fxml"));
            Parent root = loader.load();
            DodajEdytujRezerwacjeController controller = loader.getController();
            controller.initData(rezerwacja, this);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle(rezerwacja == null ? "Dodaj rezerwację" : "Edytuj rezerwację");
            stage.setOnHidden(e -> oknoRezerwacjiOtwarte = false);
            stage.showAndWait();
        } catch (Exception e) {
            oknoRezerwacjiOtwarte = false;
            e.printStackTrace();
        }
    }

    public void odswiez() {
        loadRezerwacje();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setHeaderText("Wystąpił problem");
        alert.setContentText(msg);
        alert.showAndWait();
    }
}