package hr.algebra.controller;

import hr.algebra.dao.impl.BrendRepositoryImpl;
import hr.algebra.model.Brend;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.ResourceBundle;



public class BrendController implements Initializable {

    @FXML private TextField txtNaziv;
    @FXML private TextField txtZemlja;
    @FXML private TextField txtLogoPath;
    @FXML private TableView<Brend> tblBrendovi;
    @FXML private TableColumn<Brend, Integer> colId;
    @FXML private TableColumn<Brend, String> colNaziv;
    @FXML private TableColumn<Brend, String> colZemlja;
    @FXML private TableColumn<Brend, String> colLogoPath;
    @FXML private Label lblStatus;

    private final BrendRepositoryImpl brendRepo = new BrendRepositoryImpl();
    private ObservableList<Brend> brendovi;

    private final hr.algebra.utils.ActionLogger logger =
            hr.algebra.utils.ActionLogger.getInstance();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNaziv.setCellValueFactory(new PropertyValueFactory<>("naziv"));
        colZemlja.setCellValueFactory(new PropertyValueFactory<>("zemlja"));
        colLogoPath.setCellValueFactory(new PropertyValueFactory<>("logoPath"));

        tblBrendovi.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, selected) -> {
                    if (selected != null) {
                        txtNaziv.setText(selected.getNaziv());
                        txtZemlja.setText(selected.getZemlja());
                        txtLogoPath.setText(selected.getLogoPath());
                    }
                });

        osvjeziTableView();
    }

    @FXML
    public void handleDodaj() {
        if (txtNaziv.getText().trim().isEmpty()) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Naziv brenda je obavezan!");
            return;
        }
        Brend brend = new Brend(
                null,
                txtNaziv.getText().trim(),
                txtZemlja.getText().trim(),
                txtLogoPath.getText().trim()
        );
        brendRepo.save(brend);
        lblStatus.setStyle("-fx-text-fill: green;");
        lblStatus.setText("Brend dodan uspjesno!");

        logger.log("korisnik", "DODAJ_BREND", "Dodan brend: " + brend.getNaziv());

        handleOcisti();
        osvjeziTableView();
    }

    @FXML
    public void handleAzuriraj() {
        Brend selected = tblBrendovi.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Odaberite brend za azuriranje!");
            return;
        }
        selected.setNaziv(txtNaziv.getText().trim());
        selected.setZemlja(txtZemlja.getText().trim());
        selected.setLogoPath(txtLogoPath.getText().trim());
        brendRepo.update(selected);

        logger.log("korisnik", "AZURIRAJ_BREND", "Azuriran brend: " + selected.getNaziv());

        lblStatus.setStyle("-fx-text-fill: green;");
        lblStatus.setText("Brend azuriran uspjesno!");
        handleOcisti();
        osvjeziTableView();
    }

    @FXML
    public void handleObrisi() {
        Brend selected = tblBrendovi.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Odaberite brend za brisanje!");
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Potvrda brisanja");
        alert.setContentText("Zelite li obrisati brend: " + selected.getNaziv() + "?");
        alert.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                brendRepo.delete(selected.getId());

                logger.log("korisnik", "OBRISI_BREND", "Obrisan brend: " + selected.getNaziv());

                lblStatus.setStyle("-fx-text-fill: green;");
                lblStatus.setText("Brend obrisan!");
                handleOcisti();
                osvjeziTableView();
            }
        });
    }

    @FXML
    public void handleOcisti() {
        txtNaziv.clear();
        txtZemlja.clear();
        txtLogoPath.clear();
        tblBrendovi.getSelectionModel().clearSelection();
    }

    private void osvjeziTableView() {
        brendovi = FXCollections.observableArrayList(brendRepo.findAll());
        tblBrendovi.setItems(brendovi);
    }
}