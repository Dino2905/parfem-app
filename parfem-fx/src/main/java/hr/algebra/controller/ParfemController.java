package hr.algebra.controller;

import hr.algebra.dao.impl.*;
import hr.algebra.model.*;
import hr.algebra.model.enums.Koncentracija;
import hr.algebra.model.enums.Uloga;
import hr.algebra.utils.ActionLogger;
import hr.algebra.utils.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.TransferMode;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class ParfemController implements Initializable {

    @FXML private TextField txtNaziv;
    @FXML private TextField txtGodina;
    @FXML private ComboBox<Koncentracija> cmbKoncentracija;
    @FXML private TextField txtTrajnost;
    @FXML private ComboBox<Brend> cmbBrend;
    @FXML private ComboBox<Parfumer> cmbParfumer;
    @FXML private ComboBox<Kategorija> cmbKategorija;
    @FXML private TextField txtFotoPath;
    @FXML private TableView<Parfem> tblParfemi;
    @FXML private TableColumn<Parfem, Integer> colId;
    @FXML private TableColumn<Parfem, String> colNaziv;
    @FXML private TableColumn<Parfem, Integer> colGodina;
    @FXML private TableColumn<Parfem, String> colKoncentracija;
    @FXML private TableColumn<Parfem, Integer> colTrajnost;
    @FXML private TableColumn<Parfem, String> colBrend;
    @FXML private TableColumn<Parfem, String> colKategorija;
    @FXML private ListView<MirisNota> lstNoteParfema;
    @FXML private ListView<MirisNota> lstSveNote;
    @FXML private Label lblStatus;
    @FXML private TextField txtPretraga;
    @FXML private Button btnDodaj;
    @FXML private Button btnAzuriraj;
    @FXML private Button btnObrisi;
    @FXML private Button btnOcisti;
    @FXML private Button btnUkloniNotu;

    private final ParfemRepositoryImpl parfemRepo = new ParfemRepositoryImpl();
    private final BrendRepositoryImpl brendRepo = new BrendRepositoryImpl();
    private final ParfumerRepositoryImpl parfumerRepo = new ParfumerRepositoryImpl();
    private final KategorijaRepositoryImpl kategorijaRepo = new KategorijaRepositoryImpl();
    private final MirisNotaRepositoryImpl notaRepo = new MirisNotaRepositoryImpl();
    private final ActionLogger logger = ActionLogger.getInstance();

    private ObservableList<Parfem> parfemi;
    private List<Parfem> sviParfemi;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        postaviKolumne();
        napuniComboBoxeve();
        postaviOdabirParfema();
        postaviDragAndDrop();
        postaviPravaKorisnika();
        ucitajPodatkeUThreadu();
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
            btnUkloniNotu.setVisible(false);
            btnUkloniNotu.setManaged(false);
            txtNaziv.setEditable(false);
            txtGodina.setEditable(false);
            txtTrajnost.setEditable(false);
            txtFotoPath.setEditable(false);
            cmbKoncentracija.setDisable(true);
            cmbBrend.setDisable(true);
            cmbParfumer.setDisable(true);
            cmbKategorija.setDisable(true);
            lstSveNote.setDisable(true);
            lstNoteParfema.setMouseTransparent(true);
            lstSveNote.setOnDragDetected(null);
            lstNoteParfema.setOnDragOver(null);
            lstNoteParfema.setOnDragDropped(null);
        }
    }

    private void postaviKolumne() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNaziv.setCellValueFactory(new PropertyValueFactory<>("naziv"));
        colGodina.setCellValueFactory(new PropertyValueFactory<>("godinaLansiranja"));
        colKoncentracija.setCellValueFactory(new PropertyValueFactory<>("koncentracija"));
        colTrajnost.setCellValueFactory(new PropertyValueFactory<>("trajnostSati"));

        colBrend.setCellValueFactory(data -> {
            Brend b = data.getValue().getBrend();
            return new javafx.beans.property.SimpleStringProperty(
                    b != null ? b.getNaziv() : ""
            );
        });

        colKategorija.setCellValueFactory(data -> {
            Kategorija k = data.getValue().getKategorija();
            return new javafx.beans.property.SimpleStringProperty(
                    k != null ? k.getNaziv() : ""
            );
        });
    }

    private void napuniComboBoxeve() {
        cmbKoncentracija.setItems(FXCollections.observableArrayList(
                Koncentracija.values()
        ));
        cmbBrend.setItems(FXCollections.observableArrayList(
                brendRepo.findAll()
        ));
        cmbParfumer.setItems(FXCollections.observableArrayList(
                parfumerRepo.findAll()
        ));
        cmbKategorija.setItems(FXCollections.observableArrayList(
                kategorijaRepo.findAll()
        ));
        lstSveNote.setItems(FXCollections.observableArrayList(
                notaRepo.findAll()
        ));
    }

    private void postaviOdabirParfema() {
        tblParfemi.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, selected) -> {
                    if (selected != null) {
                        txtNaziv.setText(selected.getNaziv());
                        txtGodina.setText(selected.getGodinaLansiranja() != null ?
                                String.valueOf(selected.getGodinaLansiranja()) : "");
                        cmbKoncentracija.setValue(selected.getKoncentracija());
                        txtTrajnost.setText(selected.getTrajnostSati() != null ?
                                String.valueOf(selected.getTrajnostSati()) : "");
                        cmbBrend.setValue(selected.getBrend());
                        cmbParfumer.setValue(selected.getParfumer());
                        cmbKategorija.setValue(selected.getKategorija());
                        txtFotoPath.setText(selected.getFotografijaPath());
                        lstNoteParfema.setItems(FXCollections.observableArrayList(
                                selected.getNote()
                        ));
                    }
                });
    }

    private void postaviDragAndDrop() {
        lstSveNote.setOnDragDetected(event -> {
            MirisNota selected = lstSveNote.getSelectionModel().getSelectedItem();
            if (selected != null) {
                javafx.scene.input.Dragboard db = lstSveNote.startDragAndDrop(
                        TransferMode.COPY
                );
                javafx.scene.input.ClipboardContent content =
                        new javafx.scene.input.ClipboardContent();
                content.putString(String.valueOf(selected.getId()));
                db.setContent(content);
                event.consume();
            }
        });

        lstNoteParfema.setOnDragOver(event -> {
            if (event.getGestureSource() == lstSveNote &&
                    event.getDragboard().hasString()) {
                event.acceptTransferModes(TransferMode.COPY);
            }
            event.consume();
        });

        lstNoteParfema.setOnDragDropped(event -> {
            Parfem selectedParfem = tblParfemi.getSelectionModel().getSelectedItem();
            if (selectedParfem == null) {
                lblStatus.setStyle("-fx-text-fill: red;");
                lblStatus.setText("Odaberite parfem prije dodavanja note!");
                event.consume();
                return;
            }
            String notaIdStr = event.getDragboard().getString();
            Integer notaId = Integer.parseInt(notaIdStr);
            parfemRepo.dodajNotuParfemu(selectedParfem.getId(), notaId);
            logger.log("korisnik", "DRAG_DROP_NOTA",
                    "Dodana nota ID: " + notaId + " parfemu ID: " + selectedParfem.getId());
            lblStatus.setStyle("-fx-text-fill: green;");
            lblStatus.setText("Mirisna nota dodana parfemu!");
            osvjeziTablicuDirektno();
            parfemRepo.findById(selectedParfem.getId()).ifPresent(p ->
                    lstNoteParfema.setItems(FXCollections.observableArrayList(p.getNote()))
            );
            event.setDropCompleted(true);
            event.consume();
        });
    }

    @FXML
    public void handleDodaj() {
        if (txtNaziv.getText().trim().isEmpty() ||
                cmbKoncentracija.getValue() == null) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Naziv i koncentracija su obavezni!");
            return;
        }
        Parfem parfem = new Parfem(
                null,
                txtNaziv.getText().trim(),
                txtGodina.getText().isEmpty() ? null : Integer.parseInt(txtGodina.getText()),
                cmbKoncentracija.getValue(),
                txtTrajnost.getText().isEmpty() ? null : Integer.parseInt(txtTrajnost.getText()),
                txtFotoPath.getText().trim(),
                cmbBrend.getValue(),
                cmbParfumer.getValue(),
                cmbKategorija.getValue()
        );
        parfemRepo.save(parfem);
        logger.log("korisnik", "DODAJ_PARFEM", "Dodan parfem: " + parfem.getNaziv());
        lblStatus.setStyle("-fx-text-fill: green;");
        lblStatus.setText("Parfem dodan uspjesno!");
        handleOcisti();
        osvjeziTablicuDirektno();
    }

    @FXML
    public void handleOdaberiSliku() {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Odaberi sliku parfema");
        fileChooser.getExtensionFilters().addAll(
                new javafx.stage.FileChooser.ExtensionFilter(
                        "Slike", "*.jpg", "*.jpeg", "*.png", "*.webp"
                )
        );

        javafx.stage.Stage stage =
                (javafx.stage.Stage) lblStatus.getScene().getWindow();
        java.io.File odabranaSlika = fileChooser.showOpenDialog(stage);

        if (odabranaSlika != null) {
            try {
                java.nio.file.Path destinacija = java.nio.file.Paths.get(
                        "parfem-fx/src/main/resources/assets/images/" +
                                odabranaSlika.getName()
                );
                java.nio.file.Files.copy(
                        odabranaSlika.toPath(),
                        destinacija,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING
                );
                txtFotoPath.setText(
                        "assets/images/" + odabranaSlika.getName()
                );
                lblStatus.setStyle("-fx-text-fill: green;");
                lblStatus.setText("Slika odabrana: " + odabranaSlika.getName());
            } catch (Exception e) {
                lblStatus.setStyle("-fx-text-fill: red;");
                lblStatus.setText("Greska pri kopiranju slike: " + e.getMessage());
            }
        }
    }

    @FXML
    public void handleAzuriraj() {
        Parfem selected = tblParfemi.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Odaberite parfem za azuriranje!");
            return;
        }
        selected.setNaziv(txtNaziv.getText().trim());
        selected.setGodinaLansiranja(
                txtGodina.getText().isEmpty() ? null : Integer.parseInt(txtGodina.getText())
        );
        selected.setKoncentracija(cmbKoncentracija.getValue());
        selected.setTrajnostSati(
                txtTrajnost.getText().isEmpty() ? null : Integer.parseInt(txtTrajnost.getText())
        );
        selected.setFotografijaPath(txtFotoPath.getText().trim());
        selected.setBrend(cmbBrend.getValue());
        selected.setParfumer(cmbParfumer.getValue());
        selected.setKategorija(cmbKategorija.getValue());
        parfemRepo.update(selected);
        logger.log("korisnik", "AZURIRAJ_PARFEM", "Azuriran parfem: " + selected.getNaziv());
        lblStatus.setStyle("-fx-text-fill: green;");
        lblStatus.setText("Parfem azuriran uspjesno!");
        handleOcisti();
        osvjeziTablicuDirektno();
    }

    @FXML
    public void handleObrisi() {
        Parfem selected = tblParfemi.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Odaberite parfem za brisanje!");
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Potvrda brisanja");
        alert.setContentText("Zelite li obrisati parfem: " + selected.getNaziv() + "?");
        alert.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {

                if (selected.getFotografijaPath() != null &&
                        !selected.getFotografijaPath().isEmpty()) {
                    java.io.File slika = new java.io.File(
                            "parfem-fx/src/main/resources/" + selected.getFotografijaPath()
                    );
                    if (slika.exists()) {
                        slika.delete();
                    }
                }

                parfemRepo.delete(selected.getId());
                logger.log("korisnik", "OBRISI_PARFEM",
                        "Obrisan parfem: " + selected.getNaziv());
                lblStatus.setStyle("-fx-text-fill: green;");
                lblStatus.setText("Parfem obrisan!");
                handleOcisti();
                osvjeziTablicuDirektno();
            }
        });
    }

    @FXML
    public void handleUkloniNotu() {
        Parfem selectedParfem = tblParfemi.getSelectionModel().getSelectedItem();
        MirisNota selectedNota = lstNoteParfema.getSelectionModel().getSelectedItem();
        if (selectedParfem == null || selectedNota == null) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Odaberite parfem i notu za uklanjanje!");
            return;
        }
        parfemRepo.ukloniNotuParfemu(selectedParfem.getId(), selectedNota.getId());
        lblStatus.setStyle("-fx-text-fill: green;");
        lblStatus.setText("Nota uklonjena s parfema!");
        parfemRepo.findById(selectedParfem.getId()).ifPresent(p ->
                lstNoteParfema.setItems(FXCollections.observableArrayList(p.getNote()))
        );
    }

    @FXML
    public void handleXmlExport() {
        List<Parfem> sviParfemiExport = parfemRepo.findAll();
        if (sviParfemiExport.isEmpty()) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Nema parfema za export!");
            return;
        }

        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Spremi XML export");
        fileChooser.setInitialFileName("parfemi_export.xml");
        fileChooser.getExtensionFilters().add(
                new javafx.stage.FileChooser.ExtensionFilter("XML datoteke", "*.xml")
        );

        javafx.stage.Stage stage = (javafx.stage.Stage) lblStatus.getScene().getWindow();
        java.io.File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            hr.algebra.utils.XmlExportUtil.exportParfemi(
                    sviParfemiExport, file.getAbsolutePath()
            );
            logger.log("korisnik", "XML_EXPORT",
                    "Exportirani parfemi u: " + file.getAbsolutePath());
            lblStatus.setStyle("-fx-text-fill: green;");
            lblStatus.setText("XML export uspjesan: " + file.getAbsolutePath());
        }
    }

    @FXML
    public void handlePretraga() {
        String upit = txtPretraga.getText().trim().toLowerCase();
        if (upit.isEmpty()) {
            osvjeziTablicuDirektno();
            return;
        }

        List<Parfem> filtrirani = sviParfemi.stream()
                .filter(p -> p.getNaziv().toLowerCase().contains(upit) ||
                        (p.getBrend() != null &&
                                p.getBrend().getNaziv().toLowerCase().contains(upit)) ||
                        (p.getKategorija() != null &&
                                p.getKategorija().getNaziv().toLowerCase().contains(upit)) ||
                        (p.getKoncentracija() != null &&
                                p.getKoncentracija().name().toLowerCase().contains(upit))
                )
                .sorted()
                .toList();

        tblParfemi.setItems(FXCollections.observableArrayList(filtrirani));
        lblStatus.setStyle("-fx-text-fill: green;");
        lblStatus.setText("Pronadeno: " + filtrirani.size() + " parfema");
    }

    @FXML
    public void handlePrikaziSve() {
        txtPretraga.clear();
        osvjeziTablicuDirektno();
    }

    @FXML
    public void handleOcisti() {
        txtNaziv.clear();
        txtGodina.clear();
        cmbKoncentracija.setValue(null);
        txtTrajnost.clear();
        cmbBrend.setValue(null);
        cmbParfumer.setValue(null);
        cmbKategorija.setValue(null);
        txtFotoPath.clear();
        lstNoteParfema.getItems().clear();
        tblParfemi.getSelectionModel().clearSelection();
    }

    private void osvjeziTablicuDirektno() {
        sviParfemi = parfemRepo.findAll();
        parfemi = FXCollections.observableArrayList(sviParfemi);
        tblParfemi.setItems(null);
        tblParfemi.setItems(parfemi);
        tblParfemi.refresh();
    }

    private void ucitajPodatkeUThreadu() {
        lblStatus.setStyle("-fx-text-fill: orange;");
        lblStatus.setText("Ucitavanje podataka...");

        javafx.concurrent.Task<List<Parfem>> task =
                new javafx.concurrent.Task<>() {
                    @Override
                    protected List<Parfem> call() {
                        return parfemRepo.findAll();
                    }
                };

        task.setOnSucceeded(event -> {
            sviParfemi = task.getValue();
            parfemi = FXCollections.observableArrayList(sviParfemi);
            tblParfemi.setItems(parfemi);
            lblStatus.setStyle("-fx-text-fill: green;");
            lblStatus.setText("Podaci ucitani: " + sviParfemi.size() + " parfema");
        });

        task.setOnFailed(event -> {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Greska pri ucitavanju podataka!");
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }
}