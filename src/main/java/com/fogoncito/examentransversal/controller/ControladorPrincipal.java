package com.fogoncito.examentransversal.controller;

import com.fogoncito.examentransversal.dao.PersistenciaException;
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
    // ================= Acciones De los Botones =================

    @FXML
    private void onRegistrar() {
        if (!hayRepositorio()) {
            return;
        }
        try {
            if (insumoEnEdicion == null) {
                registrarNuevo();
            } else {
                guardarEdicion();
            }
        } catch (IllegalArgumentException | PersistenciaException e) {
            UtilVista.mensajeError(lblMensaje, e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        boolean estabaEditando = insumoEnEdicion != null;
        limpiarFormulario();
        lblMensaje.setText(estabaEditando ? "Edición cancelada." : "");
    }

    @FXML
    private void onEditar() {
        Insumo sel = seleccionado();
        if (sel == null) {
            return;
        }
        limpiarFormulario();
        insumoEnEdicion = sel;

        cbTipo.setValue(sel.getTipo());
        cbTipo.setDisable(true); // el tipo no se cambia al editar
        txtCodigo.setText(sel.getCodigoSKU()); // el SKU no es editable
        txtNombre.setText(sel.getNombre());
        txtCosto.setText(UtilVista.numero(sel.getCosto()));
        txtStock.setText(String.valueOf(sel.getStock()));
        cbZona.setValue(sel.getZonaAlmacenamiento());
        txtPesoKg.setText(UtilVista.numero(sel.getPesoKg()));

        if (sel instanceof Perecible p) {
            txtMarca.setText(p.getMarca());
            dpFechaElaboracion.setValue(aFecha(p.getFechaElaboracion()));
            dpFechaCaducidad.setValue(aFecha(p.getFechaCaducidad()));
        } else if (sel instanceof NoPerecible n) {
            chkPrimeraMarcaNP.setSelected(n.esPrimeraMarca());
            cbUnidadMedida.setValue(n.getUnidadMedida());
            txtPesoNetoGramos.setText(String.valueOf(n.getPesoNetoGramos()));
        } else if (sel instanceof Bebestible b) {
            chkPrimeraMarcaBeb.setSelected(b.esPrimeraMarca());
            chkGasificado.setSelected(b.isGasificado());
            cbFormatoEnvase.setValue(b.getFormatoEnvase());
        }

        btnRegistrar.setText("Guardar cambios");
        UtilVista.mensajeOk(lblMensaje, "Editando el insumo " + sel.getCodigoSKU() + ".");
    }

    @FXML
    private void onDarDeBaja() {
        Insumo sel = seleccionado();
        if (sel == null) {
            return;
        }
        if (!UtilVista.confirmar("¿Dar de baja el insumo " + sel.getCodigoSKU() + " - " + sel.getNombre()
                + "?\nPasará a la lista de No Vigentes.")) {
            return;
        }
        try {
            repo.darDeBaja(sel.getCodigoSKU());
            if (insumoEnEdicion == sel) {
                limpiarFormulario();
            }
            refrescar();
            UtilVista.mensajeOk(lblMensaje, "El insumo " + sel.getCodigoSKU() + " pasó a No Vigente.");
        } catch (PersistenciaException e) {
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
                + sel.getNombre() + "?")) {
            return;
        }
        try {
            repo.eliminar(sel.getCodigoSKU());
            if (insumoEnEdicion == sel) {
                limpiarFormulario();
            }
            refrescar();
            UtilVista.mensajeOk(lblMensaje, "Insumo " + sel.getCodigoSKU() + " eliminado.");
        } catch (PersistenciaException e) {
            UtilVista.mensajeError(lblMensaje, e.getMessage());
        }
    }
}
