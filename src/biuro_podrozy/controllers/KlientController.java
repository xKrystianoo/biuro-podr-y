package biuro_podrozy.controllers;

import biuro_podrozy.Klient;
import biuro_podrozy.utils.DBconnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class KlientController {

    @FXML private TableView<Klient> klientTable;
    @FXML private TableColumn<Klient, Integer> idColumn;
    @FXML private TableColumn<Klient, String> imieColumn;
    @FXML private TableColumn<Klient, String> nazwiskoColumn;
    @FXML private TableColumn<Klient, String> emailColumn;
    @FXML private TableColumn<Klient, String> telefonColumn;
    @FXML private TextField emailFilterField;
    private final ObservableList<Klient> klientList = FXCollections.observableArrayList();
    private final FilteredList<Klient> filteredList = new FilteredList<>(klientList, p -> true);

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("klient_id"));
        imieColumn.setCellValueFactory(new PropertyValueFactory<>("imie"));
        nazwiskoColumn.setCellValueFactory(new PropertyValueFactory<>("nazwisko"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        telefonColumn.setCellValueFactory(new PropertyValueFactory<>("telefon"));

        klientTable.setItems(filteredList);

        loadKlienciFromDatabase();
    }

    @FXML
    private void handleEmailFilter() {
        String filterText = emailFilterField.getText();
        if (filterText == null || filterText.isEmpty()) {
            filteredList.setPredicate(p -> true);
        } else {
            String lower = filterText.toLowerCase();
            filteredList.setPredicate(klient ->
                    (klient.getEmail() != null && klient.getEmail().toLowerCase().contains(lower)) ||
                            (klient.getImie() != null && klient.getImie().toLowerCase().contains(lower)) ||
                            (klient.getNazwisko() != null && klient.getNazwisko().toLowerCase().contains(lower)) ||
                            (klient.getTelefon() != null && klient.getTelefon().toLowerCase().contains(lower))
            );
        }
    }

    @FXML
    private void handleClearFilter() {
        emailFilterField.clear();
        filteredList.setPredicate(p -> true);
    }

    private void loadKlienciFromDatabase() {
        try (Connection conn = DBconnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT uzytkownik_id, imie, nazwisko, email, telefon FROM uzytkownicy WHERE rola = 'klient'")) {

            klientList.clear();

            while (rs.next()) {
                Klient k = new Klient(
                        rs.getInt("uzytkownik_id"),
                        rs.getString("imie"),
                        rs.getString("nazwisko"),
                        rs.getString("email"),
                        rs.getString("telefon")
                );
                klientList.add(k);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void edytujKlienta() {
        Klient wybrany = klientTable.getSelectionModel().getSelectedItem();

        if (wybrany != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/EdytujKlientaView.fxml"));
                Parent root = loader.load();

                EdytujKlientaController controller = loader.getController();
                controller.initData(wybrany, this);

                Stage stage = new Stage();
                stage.setTitle("Edytuj klienta");
                stage.setScene(new Scene(root));
                stage.showAndWait();
            } catch (Exception e) {
                e.printStackTrace();
                showError("Nie udało się otworzyć formularza edycji klienta.");
            }
        }
    }

    @FXML
    private void usunKlienta() {
        Klient wybrany = klientTable.getSelectionModel().getSelectedItem();

        if (wybrany != null) {
            try (Connection conn = DBconnection.getConnection()) {
                String checkSql = "SELECT COUNT(*) FROM rezerwacje WHERE uzytkownik_id = ?";
                var checkStmt = conn.prepareStatement(checkSql);
                checkStmt.setInt(1, wybrany.getKlient_id());
                var rs = checkStmt.executeQuery();
                rs.next();
                int iloscRezerwacji = rs.getInt(1);

                if (iloscRezerwacji > 0) {
                    showError("Nie można usunąć klienta, ponieważ ma przypisane rezerwacje.");
                    return;
                }
                String sql = "DELETE FROM uzytkownicy WHERE uzytkownik_id = ?";
                var stmt = conn.prepareStatement(sql);
                stmt.setInt(1, wybrany.getKlient_id());
                stmt.executeUpdate();
                klientList.remove(wybrany);
            } catch (Exception e) {
                e.printStackTrace();
                showError("Wystąpił błąd podczas usuwania klienta.");
            }
        }
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}