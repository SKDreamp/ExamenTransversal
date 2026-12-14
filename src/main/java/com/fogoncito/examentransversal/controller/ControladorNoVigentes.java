package com.fogoncito.examentransversal.controller;

import com.fogoncito.examentransversal.model.Insumo;
import com.fogoncito.examentransversal.repository.InsumoRepository;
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
}
