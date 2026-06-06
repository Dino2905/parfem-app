package hr.algebra.controller;

import hr.algebra.dao.impl.MirisNotaRepositoryImpl;
import hr.algebra.model.MirisNota;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.ResourceBundle;

public class NotaController implements Initializable {

    @FXML private TextField txtNaziv;
    @FXML private ComboBox<String> cmbTip;
    @FXML private TextField txtOpis;
    @FXML private TableView<MirisNota> tblNote;
    @FXML private TableColumn<MirisNota, Integer> colId;
    @FXML private TableColumn<MirisNota, String> colNaziv;
    @FXML private TableColumn<MirisNota, String> colTip;
    @FXML private TableColumn<MirisNota, String> colOpis;
    @FXML private Label lblStatus;

    private final hr.algebra.utils.ActionLogger logger =
            hr.algebra.utils.ActionLogger.getInstance();

    private final MirisNotaRepositoryImpl notaRepo =
            new MirisNotaRepositoryImpl();
    private ObservableList<MirisNota> note;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cmbTip.setItems(FXCollections.observableArrayList(
                "GORNJA", "SREDNJA", "BAZNA"
        ));

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNaziv.setCellValueFactory(new PropertyValueFactory<>("naziv"));
        colTip.setCellValueFactory(new PropertyValueFactory<>("tip"));
        colOpis.setCellValueFactory(new PropertyValueFactory<>("opis"));

        tblNote.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, selected) -> {
                    if (selected != null) {
                        txtNaziv.setText(selected.getNaziv());
                        cmbTip.setValue(selected.getTip());
                        txtOpis.setText(selected.getOpis());
                    }
                });

        osvjeziTableView();
    }

    @FXML
    public void handleDodaj() {
        if (txtNaziv.getText().trim().isEmpty() || cmbTip.getValue() == null) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Naziv i tip note su obavezni!");
            return;
        }
        MirisNota nota = new MirisNota(
                null,
                txtNaziv.getText().trim(),
                cmbTip.getValue(),
                txtOpis.getText().trim()
        );
        notaRepo.save(nota);

        logger.log("korisnik", "DODAJ_NOTU", "Dodana nota: " + nota.getNaziv());

        lblStatus.setStyle("-fx-text-fill: green;");
        lblStatus.setText("Mirisna nota dodana uspjesno!");
        handleOcisti();
        osvjeziTableView();
    }

    @FXML
    public void handleAzuriraj() {
        MirisNota selected = tblNote.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Odaberite notu za azuriranje!");
            return;
        }
        selected.setNaziv(txtNaziv.getText().trim());
        selected.setTip(cmbTip.getValue());
        selected.setOpis(txtOpis.getText().trim());
        notaRepo.update(selected);

        logger.log("korisnik", "AZURIRAJ_NOTU", "Azurirana nota: " + selected.getNaziv());

        lblStatus.setStyle("-fx-text-fill: green;");
        lblStatus.setText("Mirisna nota azurirana uspjesno!");
        handleOcisti();
        osvjeziTableView();
    }

    @FXML
    public void handleObrisi() {
        MirisNota selected = tblNote.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Odaberite notu za brisanje!");
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Potvrda brisanja");
        alert.setContentText("Zelite li obrisati notu: " +
                selected.getNaziv() + "?");
        alert.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                notaRepo.delete(selected.getId());

                logger.log("korisnik", "OBRISI_NOTU", "Obrisana nota: " + selected.getNaziv());

                lblStatus.setStyle("-fx-text-fill: green;");
                lblStatus.setText("Mirisna nota obrisana!");
                handleOcisti();
                osvjeziTableView();
            }
        });
    }

    @FXML
    public void handleOcisti() {
        txtNaziv.clear();
        cmbTip.setValue(null);
        txtOpis.clear();
        tblNote.getSelectionModel().clearSelection();
    }

    private void osvjeziTableView() {
        note = FXCollections.observableArrayList(notaRepo.findAll());
        tblNote.setItems(note);
    }
}