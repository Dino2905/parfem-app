package hr.algebra.controller;

import hr.algebra.dao.impl.ParfumerRepositoryImpl;
import hr.algebra.model.Parfumer;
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

public class ParfumerController implements Initializable {

    @FXML private TextField txtIme;
    @FXML private TextField txtPrezime;
    @FXML private TextField txtBiografija;
    @FXML private TextField txtFotografijaPath;
    @FXML private TableView<Parfumer> tblParfumeri;
    @FXML private TableColumn<Parfumer, Integer> colId;
    @FXML private TableColumn<Parfumer, String> colIme;
    @FXML private TableColumn<Parfumer, String> colPrezime;
    @FXML private TableColumn<Parfumer, String> colBiografija;
    @FXML private TableColumn<Parfumer, String> colFoto;
    @FXML private Label lblStatus;
    @FXML private Button btnDodaj;
    @FXML private Button btnAzuriraj;
    @FXML private Button btnObrisi;
    @FXML private Button btnOcisti;

    private final ParfumerRepositoryImpl parfumerRepo =
            new ParfumerRepositoryImpl();
    private final ActionLogger logger = ActionLogger.getInstance();
    private ObservableList<Parfumer> parfumeri;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colIme.setCellValueFactory(new PropertyValueFactory<>("ime"));
        colPrezime.setCellValueFactory(new PropertyValueFactory<>("prezime"));
        colBiografija.setCellValueFactory(new PropertyValueFactory<>("biografija"));
        colFoto.setCellValueFactory(new PropertyValueFactory<>("fotografijaPath"));

        tblParfumeri.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, selected) -> {
                    if (selected != null) {
                        txtIme.setText(selected.getIme());
                        txtPrezime.setText(selected.getPrezime());
                        txtBiografija.setText(selected.getBiografija());
                        txtFotografijaPath.setText(selected.getFotografijaPath());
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
            txtIme.setEditable(false);
            txtPrezime.setEditable(false);
            txtBiografija.setEditable(false);
            txtFotografijaPath.setEditable(false);
        }
    }

    @FXML
    public void handleDodaj() {
        if (txtIme.getText().trim().isEmpty() ||
                txtPrezime.getText().trim().isEmpty()) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Ime i prezime su obavezni!");
            return;
        }
        Parfumer parfumer = new Parfumer(
                null,
                txtIme.getText().trim(),
                txtPrezime.getText().trim(),
                txtBiografija.getText().trim(),
                txtFotografijaPath.getText().trim()
        );
        parfumerRepo.save(parfumer);
        logger.log("korisnik", "DODAJ_PARFUMERA",
                "Dodan parfumer: " + parfumer.toString());
        lblStatus.setStyle("-fx-text-fill: green;");
        lblStatus.setText("Parfumer dodan uspjesno!");
        handleOcisti();
        osvjeziTablicuDirektno();
    }

    @FXML
    public void handleAzuriraj() {
        Parfumer selected = tblParfumeri.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Odaberite parfumera za azuriranje!");
            return;
        }
        selected.setIme(txtIme.getText().trim());
        selected.setPrezime(txtPrezime.getText().trim());
        selected.setBiografija(txtBiografija.getText().trim());
        selected.setFotografijaPath(txtFotografijaPath.getText().trim());
        parfumerRepo.update(selected);
        logger.log("korisnik", "AZURIRAJ_PARFUMERA",
                "Azuriran parfumer: " + selected.toString());
        lblStatus.setStyle("-fx-text-fill: green;");
        lblStatus.setText("Parfumer azuriran uspjesno!");
        handleOcisti();
        osvjeziTablicuDirektno();
    }

    @FXML
    public void handleObrisi() {
        Parfumer selected = tblParfumeri.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Odaberite parfumera za brisanje!");
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Potvrda brisanja");
        alert.setContentText("Zelite li obrisati parfumera: " +
                selected.getIme() + " " + selected.getPrezime() + "?");
        alert.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                parfumerRepo.delete(selected.getId());
                logger.log("korisnik", "OBRISI_PARFUMERA",
                        "Obrisan parfumer: " + selected.toString());
                lblStatus.setStyle("-fx-text-fill: green;");
                lblStatus.setText("Parfumer obrisan!");
                handleOcisti();
                osvjeziTablicuDirektno();
            }
        });
    }

    @FXML
    public void handleOcisti() {
        txtIme.clear();
        txtPrezime.clear();
        txtBiografija.clear();
        txtFotografijaPath.clear();
        tblParfumeri.getSelectionModel().clearSelection();
    }

    private void osvjeziTableView() {
        parfumeri = FXCollections.observableArrayList(parfumerRepo.findAll());
        tblParfumeri.setItems(parfumeri);
    }

    private void osvjeziTablicuDirektno() {
        parfumeri = FXCollections.observableArrayList(parfumerRepo.findAll());
        tblParfumeri.setItems(null);
        tblParfumeri.setItems(parfumeri);
        tblParfumeri.refresh();
    }
}