package biuro_podrozy.controllers;

import biuro_podrozy.utils.DBconnection;
import biuro_podrozy.Oferta;
import biuro_podrozy.Session;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;

public class OfertaController {
    @FXML private TableView<Oferta> tabelaOfert;
    @FXML private TableColumn<Oferta, String> kolumnaTytul;
    @FXML private TableColumn<Oferta, String> kolumnaOpis;
    @FXML private TableColumn<Oferta, String> kolumnaKraj;
    @FXML private TableColumn<Oferta, String> kolumnaMiasto;
    @FXML private TableColumn<Oferta, LocalDate> kolumnaWyjazd;
    @FXML private TableColumn<Oferta, LocalDate> kolumnaPowrot;
    @FXML private TableColumn<Oferta, Integer> kolumnaCena;
    @FXML private TableColumn<Oferta, Integer> kolumnaMiejsca;
    @FXML private Button przyciskRezerwuj;
    @FXML private Button przyciskEdytuj;
    @FXML private Button przyciskDodaj;
    @FXML private Button przyciskUsun;

    private ObservableList<Oferta> listaOfert = FXCollections.observableArrayList();

    FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/PlatnoscView.fxml"));

    @FXML
    private void initialize() {
        String rola = Session.get().getRola();
        if ("admin".equalsIgnoreCase(Session.get().getRola())) {
            przyciskDodaj.setVisible(true);
            przyciskUsun.setVisible(true);
        }

        if ("klient".equalsIgnoreCase(Session.get().getRola())) {
            przyciskDodaj.setVisible(false);
            przyciskUsun.setVisible(false);
        }

        kolumnaTytul.setCellValueFactory(new PropertyValueFactory<>("tytul"));
        kolumnaOpis.setCellValueFactory(new PropertyValueFactory<>("opis"));
        kolumnaKraj.setCellValueFactory(new PropertyValueFactory<>("kraj"));
        kolumnaMiasto.setCellValueFactory(new PropertyValueFactory<>("miasto"));
        kolumnaWyjazd.setCellValueFactory(new PropertyValueFactory<>("data_wyjazdu"));
        kolumnaPowrot.setCellValueFactory(new PropertyValueFactory<>("data_powrotu"));
        kolumnaCena.setCellValueFactory(new PropertyValueFactory<>("cena"));
        kolumnaMiejsca.setCellValueFactory(new PropertyValueFactory<>("liczba_miejsc"));
        zaladujDaneZBazy();
        if ("admin".equalsIgnoreCase(Session.get().getRola())) {
            przyciskRezerwuj.setVisible(false);
            przyciskEdytuj.setVisible(true);
        } else {
            przyciskRezerwuj.setVisible(true);
            przyciskEdytuj.setVisible(false);
        }
    }

    private void zaladujDaneZBazy() {
        listaOfert.clear();
        try (Connection conn = DBconnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM oferty WHERE liczba_miejsc > 0")) {

            while (rs.next()) {
                Oferta oferta = new Oferta(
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
                listaOfert.add(oferta);
            }
            tabelaOfert.setItems(listaOfert);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void zarezerwujOferte() {
        Oferta wybranaOferta = tabelaOfert.getSelectionModel().getSelectedItem();

        if (wybranaOferta == null) {
            pokazKomunikat("Wybierz ofertę do rezerwacji.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Rezerwacja");
        dialog.setHeaderText("Rezerwacja oferty: " + wybranaOferta.getTytul());
        dialog.setContentText("Podaj liczbę osób:");

        dialog.showAndWait().ifPresent(input -> {
            try {
                int liczbaOsob = Integer.parseInt(input);

                if (liczbaOsob <= 0) {
                    pokazKomunikat("Liczba osób musi być większa niż 0.");
                    return;
                }

                if (liczbaOsob > wybranaOferta.getLiczba_miejsc()) {
                    pokazKomunikat("Brak wystarczającej liczby miejsc.");
                    return;
                }

                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/PlatnoscView.fxml"));
                Parent root = loader.load();
                PlatnoscController controller = loader.getController();
                controller.initData(wybranaOferta, liczbaOsob);
                Stage stage = new Stage();
                stage.setTitle("Płatność");
                stage.setScene(new Scene(root));
                stage.show();

            } catch (NumberFormatException e) {
                pokazKomunikat("Nieprawidłowa liczba.");
            } catch (Exception e) {
                e.printStackTrace();
                pokazKomunikat("Wystąpił błąd podczas otwierania widoku płatności.");
            }
        });
    }

    @FXML
    private void edytujOferte() {
        Oferta wybranaOferta = tabelaOfert.getSelectionModel().getSelectedItem();

        if (wybranaOferta == null) {
            pokazKomunikat("Wybierz ofertę do edycji.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/EdytujOferteView.fxml"));
            Parent root = loader.load();

            EdytujOferteController controller = loader.getController();
            controller.initData(wybranaOferta, this);

            Stage stage = new Stage();
            stage.setTitle("Edycja Oferty");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            pokazKomunikat("Błąd podczas ładowania edytora.");
        }
    }

    @FXML
    private void otworzDodawanieOferty() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/DodajOferteView.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Dodaj ofertę");
            stage.setScene(new Scene(root));
            stage.showAndWait();
            odswiezTabele();

        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Nie można załadować widoku dodawania oferty.").showAndWait();
        }
    }

    @FXML
    private void usunOferte() {
        Oferta wybrana = tabelaOfert.getSelectionModel().getSelectedItem();
        if (wybrana == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Wybierz ofertę do usunięcia.", ButtonType.OK);
            alert.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Na pewno usunąć tę ofertę?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try (Connection conn = DBconnection.getConnection()) {
                    PreparedStatement stmt = conn.prepareStatement("DELETE FROM oferty WHERE oferta_id = ?");
                    stmt.setInt(1, wybrana.getOfertaId());
                    stmt.executeUpdate();
                    odswiezTabele();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void zapiszRezerwacje(Oferta oferta, int liczbaOsob, double calkowitaCena) {
        try (Connection conn = DBconnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO rezerwacje (oferta_id, osoby_podrozujace, liczba_osob, status, data_rezerwacji) " +
                            "VALUES (?, ?::jsonb, ?, 'zarezerwowana', CURRENT_DATE)"
            );
            stmt.setInt(1, oferta.getOfertaId());
            stmt.setString(2, oferta.getTravelersAsJson());
            stmt.setInt(3, liczbaOsob);
            stmt.executeUpdate();
            PreparedStatement update = conn.prepareStatement(
                    "UPDATE oferty SET liczba_miejsc = liczba_miejsc - ? WHERE oferta_id = ?"
            );
            update.setInt(1, liczbaOsob);
            update.setInt(2, oferta.getOfertaId());
            update.executeUpdate();

            pokazKomunikat("Rezerwacja zakończona sukcesem!");
            zaladujDaneZBazy();

        } catch (Exception e) {
            e.printStackTrace();
            pokazKomunikat("Błąd podczas zapisu rezerwacji.");
        }
    }

    public void odswiezTabele() {
        zaladujDaneZBazy();
    }

    private void pokazKomunikat(String wiadomosc) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, wiadomosc, ButtonType.OK);
        alert.setTitle("Message");
        alert.setHeaderText("Message");
        alert.showAndWait();
    }
}