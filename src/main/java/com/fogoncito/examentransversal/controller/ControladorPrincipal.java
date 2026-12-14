package com.fogoncito.examentransversal.controller;

import com.fogoncito.examentransversal.model.Insumo;
import com.fogoncito.examentransversal.repository.InsumoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class ControladorPrincipal {
    private InsumoRepository repo;
    private Insumo insumoEnEdicion; // null = modo registro


    // ---- Datos generales
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCosto;
    @FXML private TextField txtStock;
    @FXML private ComboBox<String> cbZona;
    @FXML private TextField txtPesoKg;

    // ---- Perecible
    @FXML private VBox boxPerecible;
    @FXML private TextField txtMarca;
    @FXML private DatePicker dpFechaElaboracion;
    @FXML private DatePicker dpFechaCaducidad;

    // ---- NoPerecible
    @FXML private VBox boxNoPerecible;
    @FXML private CheckBox chkPrimeraMarcaNP;
    @FXML private ComboBox<String> cbUnidadMedida;
    @FXML private TextField txtPesoNetoGramos;

    // ---- Bebestible
    @FXML private VBox boxBebestible;
    @FXML private CheckBox chkPrimeraMarcaBeb;
    @FXML private CheckBox chkGasificado;
    @FXML private ComboBox<String> cbFormatoEnvase;

    @FXML private Button btnRegistrar;

    // ---- Tabla
    @FXML private TableView<Insumo> tabla;
    @FXML private TableColumn<Insumo, String> colSku;
    @FXML private TableColumn<Insumo, String> colTipo;
    @FXML private TableColumn<Insumo, String> colNombre;
    @FXML private TableColumn<Insumo, String> colStock;
    @FXML private TableColumn<Insumo, String> colEstado;
    @FXML private TableColumn<Insumo, String> colZona;
    @FXML private TableColumn<Insumo, String> colPesoKg;
    @FXML private TableColumn<Insumo, String> colCosto;
    @FXML private TableColumn<Insumo, String> colCostoVenta;

    @FXML private Label lblMensaje;

    // ================= Inicio =================

    /** Lo llama App después de cargar el FXML (el repositorio se comparte con la vista No Vigentes). */
    public void setRepositorio(InsumoRepository repo) {
        this.repo = repo;
        refrescar();
    }
}
