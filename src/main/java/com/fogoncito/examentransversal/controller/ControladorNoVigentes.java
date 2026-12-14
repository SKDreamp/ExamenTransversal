package com.fogoncito.examentransversal.controller;

import com.fogoncito.examentransversal.dao.PersistenciaException;
import com.fogoncito.examentransversal.model.Insumo;
import com.fogoncito.examentransversal.repository.InsumoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Label;


 // Vista insumos No Vigentes permite reactivarlos o eliminarlos


public class ControladorNoVigentes {

    private InsumoRepository repo;

    @FXML
    private TableView<Insumo> tabla;
    @FXML private TableColumn<Insumo, String> colSku;
    @FXML private TableColumn<Insumo, String> colTipo;
    @FXML private TableColumn<Insumo, String> colNombre;
    @FXML private TableColumn<Insumo, String> colStock;
    @FXML private TableColumn<Insumo, String> colZona;
    @FXML private TableColumn<Insumo, String> colPesoKg;
    @FXML private TableColumn<Insumo, String> colCosto;
    @FXML private TableColumn<Insumo, String> colCostoVenta;

    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        colSku.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoSKU()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colStock.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getStock())));
        colZona.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getZonaAlmacenamiento()));
        colPesoKg.setCellValueFactory(c -> new SimpleStringProperty(UtilVista.kilos(c.getValue().getPesoKg())));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(UtilVista.dinero(c.getValue().getCosto())));
        colCostoVenta.setCellValueFactory(c -> new SimpleStringProperty(UtilVista.dinero(c.getValue().calcularPrecioVenta())));
    }

    public void setRepositorio(InsumoRepository repo) {
        this.repo = repo;
        refrescar();
    }
    //Recarga la tabla con los insumos no vigentes
    public void refrescar() {
        if (repo == null) {
            return;
        }
        tabla.setItems(FXCollections.observableArrayList(repo.obtenerNoVigentes()));
    }
    // Creacion de los botones

    @FXML
    private void onReactivar() {
        Insumo sel = seleccionado();
        if (sel == null) {
            return;
        }
        try {
            // Al volver a vigente nos fijamos en que cumpla con los mismos criterios que un nuevo insumo
            ReglasInsumo.validarPeso(repo, sel.getTipo(), sel.getPesoKg(), null);
            if (sel.getStock() > 0) {
                ReglasInsumo.validarCantidad(repo, sel.getTipo());
            }
            repo.reactivar(sel.getCodigoSKU()); // vuelve a (Disponible, Stock Bajo, Agotado)segun su stock
            refrescar();
            UtilVista.mensajeOk(lblMensaje, "El insumo " + sel.getCodigoSKU() + " volvió a estar vigente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            UtilVista.mensajeError(lblMensaje, e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Insumo sel = seleccionado();
        if (sel == null) {
            return;
        }
        if (!UtilVista.confirmar("¿Eliminar definitivamente el insumo " + sel.getCodigoSKU() + " - "
                + sel.getNombre() + "?\nEsta acción no se puede deshacer.")) {
            return;
        }
        try {
            repo.eliminar(sel.getCodigoSKU());
            refrescar();
            UtilVista.mensajeOk(lblMensaje, "Insumo " + sel.getCodigoSKU() + " eliminado.");
        } catch (PersistenciaException e) {
            UtilVista.mensajeError(lblMensaje, e.getMessage());
        }
    }

    private Insumo seleccionado() {
        if (repo == null) {
            UtilVista.mensajeError(lblMensaje, "No hay conexión con la base de datos.");
            return null;
        }
        Insumo sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            UtilVista.mensajeError(lblMensaje, "Seleccione un insumo de la tabla.");
        }
        return sel;
    }

}

