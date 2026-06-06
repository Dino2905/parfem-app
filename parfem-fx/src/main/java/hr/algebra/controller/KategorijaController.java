package hr.algebra.controller;

import hr.algebra.dao.impl.KategorijaRepositoryImpl;
import hr.algebra.model.Kategorija;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.ResourceBundle;

public class KategorijaController implements Initializable {

    @FXML private TextField txtNaziv;
    @FXML private TableView<Kategorija> tblKategorije;
    @FXML private TableColumn<Kategorija, Integer> colId;
    @FXML private TableColumn<Kategorija, String> colNaziv;
    @FXML private Label lblStatus;

    private final KategorijaRepositoryImpl kategorijaRepo =
            new KategorijaRepositoryImpl();
    private ObservableList<Kategorija> kategorije;

    private final hr.algebra.utils.ActionLogger logger =
            hr.algebra.utils.ActionLogger.getInstance();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNaziv.setCellValueFactory(new PropertyValueFactory<>("naziv"));

        tblKategorije.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, selected) -> {
                    if (selected != null) {
                        txtNaziv.setText(selected.getNaziv());
                    }
                });

        osvjeziTableView();
    }

    @FXML
    public void handleDodaj() {
        if (txtNaziv.getText().trim().isEmpty()) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Naziv kategorije je obavezan!");
            return;
        }
        Kategorija kategorija = new Kategorija(null, txtNaziv.getText().trim());
        kategorijaRepo.save(kategorija);

        logger.log("korisnik", "DODAJ_KATEGORIJU", "Dodana kategorija: " + kategorija.getNaziv());

        lblStatus.setStyle("-fx-text-fill: green;");
        lblStatus.setText("Kategorija dodana uspjesno!");
        handleOcisti();
        osvjeziTableView();
    }

    @FXML
    public void handleAzuriraj() {
        Kategorija selected = tblKategorije.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Odaberite kategoriju za azuriranje!");
            return;
        }
        selected.setNaziv(txtNaziv.getText().trim());
        kategorijaRepo.update(selected);

        logger.log("korisnik", "AZURIRAJ_KATEGORIJU", "Azurirana kategorija: " + selected.getNaziv());

        lblStatus.setStyle("-fx-text-fill: green;");
        lblStatus.setText("Kategorija azurirana uspjesno!");
        handleOcisti();
        osvjeziTableView();
    }

    @FXML
    public void handleObrisi() {
        Kategorija selected = tblKategorije.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Odaberite kategoriju za brisanje!");
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Potvrda brisanja");
        alert.setContentText("Zelite li obrisati kategoriju: " +
                selected.getNaziv() + "?");
        alert.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                kategorijaRepo.delete(selected.getId());

                logger.log("korisnik", "OBRISI_KATEGORIJU", "Obrisana kategorija: " + selected.getNaziv());

                lblStatus.setStyle("-fx-text-fill: green;");
                lblStatus.setText("Kategorija obrisana!");
                handleOcisti();
                osvjeziTableView();
            }
        });
    }

    @FXML
    public void handleOcisti() {
        txtNaziv.clear();
        tblKategorije.getSelectionModel().clearSelection();
    }

    private void osvjeziTableView() {
        kategorije = FXCollections.observableArrayList(kategorijaRepo.findAll());
        tblKategorije.setItems(kategorije);
    }
}