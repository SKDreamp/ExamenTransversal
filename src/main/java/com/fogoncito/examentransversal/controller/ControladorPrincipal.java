package com.fogoncito.examentransversal.controller;

import com.fogoncito.examentransversal.model.Bebestible;
import com.fogoncito.examentransversal.model.Insumo;
import com.fogoncito.examentransversal.model.NoPerecible;
import com.fogoncito.examentransversal.model.Perecible;
import com.fogoncito.examentransversal.repository.InsumoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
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
    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Perecible.TIPO, NoPerecible.TIPO, Bebestible.TIPO));
        cbZona.setItems(FXCollections.observableArrayList("Bodega", "Refrigerador", "Congelador"));
        cbUnidadMedida.setItems(FXCollections.observableArrayList("Unidad", "Bolsa", "Caja", "Saco"));
        cbFormatoEnvase.setItems(FXCollections.observableArrayList("Plástico", "Lata", "Vidrio"));

        // Según el tipo elegido se muestra solo su sección de datos
        cbTipo.valueProperty().addListener((obs, anterior, tipo) -> mostrarSeccion(tipo));

        colSku.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoSKU()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colStock.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getStock())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colZona.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getZonaAlmacenamiento()));
        colPesoKg.setCellValueFactory(c -> new SimpleStringProperty(UtilVista.kilos(c.getValue().getPesoKg())));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(UtilVista.dinero(c.getValue().getCosto())));
        // Valor calculado (C2): depende del subtipo
        colCostoVenta.setCellValueFactory(c -> new SimpleStringProperty(UtilVista.dinero(c.getValue().calcularPrecioVenta())));

        limpiarFormulario();
    }
    /** Recarga la tabla con los insumos vigentes. */
    public void refrescar() {
        if (repo == null) {
            return;
        }
        tabla.setItems(FXCollections.observableArrayList(repo.obtenerVigentes()));
    }
}
