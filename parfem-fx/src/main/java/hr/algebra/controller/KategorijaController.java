package hr.algebra.controller;

import hr.algebra.dao.impl.KategorijaRepositoryImpl;
import hr.algebra.model.Kategorija;
import hr.algebra.model.enums.Uloga;
import hr.algebra.utils.ActionLogger;
import hr.algebra.utils.SceneManager;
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
    @FXML private Button btnDodaj;
    @FXML private Button btnAzuriraj;
    @FXML private Button btnObrisi;
    @FXML private Button btnOcisti;

    private final KategorijaRepositoryImpl kategorijaRepo =
            new KategorijaRepositoryImpl();
    private final ActionLogger logger = ActionLogger.getInstance();
    private ObservableList<Kategorija> kategorije;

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

        postaviPravaKorisnika();
        osvjeziTableView();
    }

    private void postaviPravaKorisnika() {
        var korisnik = SceneManager.getInstance().getTrenutniKorisnik();
        if (korisnik != null && korisnik.getUloga() == Uloga.KORISNIK) {
            btnDodaj.setVisible(false);
            btnDodaj.setManaged(false);
            btnAzuriraj.setVisible(false);
            btnAzuriraj.setManaged(false);
            btnObrisi.setVisible(false);
            btnObrisi.setManaged(false);
            btnOcisti.setVisible(false);
            btnOcisti.setManaged(false);
            txtNaziv.setEditable(false);
        }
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
        logger.log("korisnik", "DODAJ_KATEGORIJU",
                "Dodana kategorija: " + kategorija.getNaziv());
        lblStatus.setStyle("-fx-text-fill: green;");
        lblStatus.setText("Kategorija dodana uspjesno!");
        handleOcisti();
        osvjeziTablicuDirektno();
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
        logger.log("korisnik", "AZURIRAJ_KATEGORIJU",
                "Azurirana kategorija: " + selected.getNaziv());
        lblStatus.setStyle("-fx-text-fill: green;");
        lblStatus.setText("Kategorija azurirana uspjesno!");
        handleOcisti();
        osvjeziTablicuDirektno();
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
                logger.log("korisnik", "OBRISI_KATEGORIJU",
                        "Obrisana kategorija: " + selected.getNaziv());
                lblStatus.setStyle("-fx-text-fill: green;");
                lblStatus.setText("Kategorija obrisana!");
                handleOcisti();
                osvjeziTablicuDirektno();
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

    private void osvjeziTablicuDirektno() {
        kategorije = FXCollections.observableArrayList(kategorijaRepo.findAll());
        tblKategorije.setItems(null);
        tblKategorije.setItems(kategorije);
        tblKategorije.refresh();
    }
}