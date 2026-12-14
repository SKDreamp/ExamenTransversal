package com.fogoncito.examentransversal.controller;

import com.fogoncito.examentransversal.dao.PersistenciaException;
import com.fogoncito.examentransversal.model.*;
import com.fogoncito.examentransversal.repository.InsumoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;

public class ControladorPrincipal {
    private InsumoRepository repo;
    private Insumo insumoEnEdicion; // null = modo registro
    private Insumo insumoEnReposicion; // null = formulario normal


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

    // ---- Reposición de stock (Llamar al distribuidor)
    @FXML private VBox boxFormulario;
    @FXML private VBox boxReposicion;
    @FXML private Button btnLlamarDistribuidor;
    @FXML private TextField txtRepSku;
    @FXML private TextField txtRepNombre;
    @FXML private TextField txtRepStockActual;
    @FXML private TextField txtRepCantidad;
    @FXML private Label lblRepResultante;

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
        // Valor calculado: depende del subtipo
        colCostoVenta.setCellValueFactory(c -> new SimpleStringProperty(UtilVista.dinero(c.getValue().calcularPrecioVenta())));

        // El botón del distribuidor solo se activa con un insumo seleccionado
        btnLlamarDistribuidor.disableProperty().bind(
                tabla.getSelectionModel().selectedItemProperty().isNull());
        // Si se elige otro insumo mientras se repone, se vuelve al formulario normal
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, antes, ahora) -> {
            if (insumoEnReposicion != null && ahora != insumoEnReposicion) {
                cerrarReposicion();
            }
        });
        txtRepCantidad.textProperty().addListener((obs, a, n) -> actualizarResultante());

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


    // ================= Llamar al distribuidor (reposición de stock) =================

    @FXML
    private void onLlamarDistribuidor() {
        if (!hayRepositorio()) {
            return;
        }
        Insumo sel = seleccionado();
        if (sel == null) {
            return;
        }
        limpiarFormulario(); // descarta una edición en curso
        insumoEnReposicion = sel;
        txtRepSku.setText(sel.getCodigoSKU());
        txtRepNombre.setText(sel.getNombre());
        txtRepStockActual.setText(String.valueOf(sel.getStock()));
        txtRepCantidad.clear();
        lblRepResultante.setText(String.valueOf(sel.getStock()));
        mostrar(boxFormulario, false);
        mostrar(boxReposicion, true);
        btnLlamarDistribuidor.disableProperty().unbind();
        btnLlamarDistribuidor.setDisable(true);
        txtRepCantidad.requestFocus();
        UtilVista.mensajeOk(lblMensaje, "Llamando al distribuidor por " + sel.getCodigoSKU() + " - " + sel.getNombre() + ".");
    }

    @FXML
    private void onConfirmarReposicion() {
        Insumo insumo = insumoEnReposicion;
        if (insumo == null || !hayRepositorio()) {
            return;
        }
        int stockAnterior = insumo.getStock();
        try {
            int cantidad = leerEntero(txtRepCantidad, "La cantidad a añadir debe ser un número entero.");
            if (cantidad <= 0) {
                throw new IllegalArgumentException("La cantidad a añadir debe ser mayor a 0.");
            }
            if ((long) stockAnterior + cantidad > Integer.MAX_VALUE) {
                throw new IllegalArgumentException("La cantidad es demasiado grande.");
            }
            Distribuidor distribuidor = new Distribuidor("", "Distribuidor " + insumo.getTipo());
            distribuidor.agregarInsumo(insumo);
            if (!distribuidor.reponerStock(insumo.getCodigoSKU(), cantidad)) {
                throw new IllegalArgumentException("No se pudo reponer el stock.");
            }
            try {
                repo.actualizar_stock(insumo, List.of(insumo)); // guarda el stock y recalcula el estado
            } catch (PersistenciaException e) {
                insumo.setStock(stockAnterior); // si falla la BD, se revierte el cambio en memoria
                throw e;
            }
            String sku = insumo.getCodigoSKU();
            int nuevo = insumo.getStock();
            cerrarReposicion();
            refrescar();
            UtilVista.mensajeOk(lblMensaje, "Stock de " + sku + " repuesto: " + stockAnterior + " → " + nuevo + ".");
        } catch (IllegalArgumentException | PersistenciaException e) {
            UtilVista.mensajeError(lblMensaje, e.getMessage());
        }
    }

    @FXML
    private void onCancelarReposicion() {
        cerrarReposicion();
        lblMensaje.setText("Reposición cancelada.");
    }

    /** Vuelve al formulario normal y reactiva el botón según la selección de la tabla. */
    private void cerrarReposicion() {
        insumoEnReposicion = null;
        txtRepCantidad.clear();
        mostrar(boxReposicion, false);
        mostrar(boxFormulario, true);
        btnLlamarDistribuidor.disableProperty().bind(
                tabla.getSelectionModel().selectedItemProperty().isNull());
    }

    private void actualizarResultante() {
        if (insumoEnReposicion == null) {
            return;
        }
        try {
            int cantidad = Integer.parseInt(txtRepCantidad.getText().trim());
            lblRepResultante.setText(cantidad > 0
                    ? String.valueOf((long) insumoEnReposicion.getStock() + cantidad)
                    : String.valueOf(insumoEnReposicion.getStock()));
        } catch (NumberFormatException e) {
            lblRepResultante.setText(String.valueOf(insumoEnReposicion.getStock()));
        }
    }

    // ================= Registrar / guardar edición =================

    private void registrarNuevo() throws PersistenciaException {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Seleccione el tipo de insumo.");
        }
        String nombre = leerNombre();
        double costo = leerDecimal(txtCosto, "El costo debe ser un número mayor a 0.");
        int stock = leerEntero(txtStock, "El stock debe ser un número entero.");
        if (stock <= 0) {
            throw new IllegalArgumentException("Al registrar, el stock debe ser mayor a 0 (el insumo parte como Disponible).");
        }
        String zona = leerSeleccion(cbZona, "Seleccione la zona de almacenamiento.");
        double peso = leerDecimal(txtPesoKg, "El peso (kg) debe ser un número mayor a 0.");

        // El SKU se arma recién cuando el resto de los datos ya es válido
        String sku = generarSku(nombre);
        Insumo nuevo;
        if (Perecible.TIPO.equals(tipo)) {
            String marca = leerTexto(txtMarca, "La marca no puede estar vacía.");
            LocalDate[] fechas = leerFechas();
            nuevo = new Perecible(sku, nombre, costo, stock, zona, peso, marca,
                    fechas[0].toString(), fechas[1].toString());
        } else if (NoPerecible.TIPO.equals(tipo)) {
            String unidad = leerSeleccion(cbUnidadMedida, "Seleccione la unidad de medida.");
            int pesoNeto = leerPesoNeto();
            nuevo = new NoPerecible(sku, nombre, costo, stock, zona, peso,
                    chkPrimeraMarcaNP.isSelected(), unidad, pesoNeto);
        } else {
            String formato = leerSeleccion(cbFormatoEnvase, "Seleccione el formato del envase.");
            nuevo = new Bebestible(sku, nombre, costo, stock, zona, peso,
                    chkPrimeraMarcaBeb.isSelected(), chkGasificado.isSelected(), formato);
        }

        ReglasInsumo.validarCantidad(repo, tipo);
        ReglasInsumo.validarPeso(repo, tipo, peso, null);

        repo.guardar(nuevo);
        limpiarFormulario();
        refrescar();
        UtilVista.mensajeOk(lblMensaje, "Insumo " + sku + " registrado correctamente.");
    }

    private void guardarEdicion() throws PersistenciaException {
        Insumo insumo = insumoEnEdicion;

        String nombre = leerNombre();
        double costo = leerDecimal(txtCosto, "El costo debe ser un número mayor a 0.");
        int stock = leerEntero(txtStock, "El stock debe ser un número entero.");
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser menor que 0.");
        }
        String zona = leerSeleccion(cbZona, "Seleccione la zona de almacenamiento.");
        double peso = leerDecimal(txtPesoKg, "El peso (kg) debe ser un número mayor a 0.");

        // Se leen y validan los datos propios del subtipo antes de tocar el objeto
        if (insumo instanceof Perecible p) {
            String marca = leerTexto(txtMarca, "La marca no puede estar vacía.");
            LocalDate[] fechas = leerFechas();
            ReglasInsumo.validarPeso(repo, insumo.getTipo(), peso, insumo);
            aplicarComunes(insumo, nombre, costo, stock, zona, peso);
            p.setMarca(marca);
            p.setFechaElaboracion(fechas[0].toString());
            p.setFechaCaducidad(fechas[1].toString());
        } else if (insumo instanceof NoPerecible n) {
            String unidad = leerSeleccion(cbUnidadMedida, "Seleccione la unidad de medida.");
            int pesoNeto = leerPesoNeto();
            ReglasInsumo.validarPeso(repo, insumo.getTipo(), peso, insumo);
            aplicarComunes(insumo, nombre, costo, stock, zona, peso);
            n.setUnidadMedida(unidad);
            n.setPesoNetoGramos(pesoNeto);
            n.setPrimeraMarca(chkPrimeraMarcaNP.isSelected());
        } else if (insumo instanceof Bebestible b) {
            String formato = leerSeleccion(cbFormatoEnvase, "Seleccione el formato del envase.");
            ReglasInsumo.validarPeso(repo, insumo.getTipo(), peso, insumo);
            aplicarComunes(insumo, nombre, costo, stock, zona, peso);
            b.setFormatoEnvase(formato);
            b.setGasificado(chkGasificado.isSelected());
            b.setPrimeraMarca(chkPrimeraMarcaBeb.isSelected());
        }

        repo.actualizar(insumo); // el DAO recalcula el estado según el stock
        String sku = insumo.getCodigoSKU();
        limpiarFormulario();
        refrescar();
        UtilVista.mensajeOk(lblMensaje, "Insumo " + sku + " actualizado correctamente.");
    }
    private void aplicarComunes(Insumo i, String nombre, double costo, int stock, String zona, double peso) {
        i.setNombre(nombre);
        i.setCosto(costo);
        i.setStock(stock);
        i.setZonaAlmacenamiento(zona);
        i.setPesoKg(peso);
    }

    
    private String generarSku(String nombre) {
        String inicial = nombre.substring(0, 1).toUpperCase();
        int mayor = 0;
        for (Insumo i : repo.obtenerTodos()) {
            String sku = i.getCodigoSKU();
            int guion = sku.lastIndexOf('-');
            if (guion >= 0) {
                try {
                    mayor = Math.max(mayor, Integer.parseInt(sku.substring(guion + 1)));
                } catch (NumberFormatException ignorado) {
                    // un SKU con otro formato no cuenta para el correlativo
                }
            }
        }
        return String.format("%s-%02d", inicial, mayor + 1);
    }

    // ================= Lectura y validación de campos =================

    private String leerNombre() {
        String nombre = leerTexto(txtNombre, "El nombre no puede estar vacío.");
        if (!Character.isLetter(nombre.charAt(0))) {
            throw new IllegalArgumentException("El nombre debe comenzar con una letra (se usa para el código SKU).");
        }
        if (nombre.length() > 80) {
            throw new IllegalArgumentException("El nombre no puede superar los 80 caracteres.");
        }
        return nombre;
    }

    private String leerTexto(TextField campo, String mensaje) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(mensaje);
        }
        return texto;
    }

    private double leerDecimal(TextField campo, String mensaje) {
        try {
            double valor = Double.parseDouble(campo.getText().trim().replace(',', '.'));
            if (Double.isNaN(valor) || Double.isInfinite(valor) || valor <= 0) {
                throw new IllegalArgumentException(mensaje);
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private int leerEntero(TextField campo, String mensaje) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private int leerPesoNeto() {
        int gramos = leerEntero(txtPesoNetoGramos, "El peso neto (g) debe ser un número entero.");
        if (gramos <= 0 || gramos > 75000) {
            throw new IllegalArgumentException("El peso neto debe ser mayor a 0 y como máximo 75.000 g.");
        }
        return gramos;
    }

    private String leerSeleccion(ComboBox<String> combo, String mensaje) {
        if (combo.getValue() == null) {
            throw new IllegalArgumentException(mensaje);
        }
        return combo.getValue();
    }
    /** Devuelve {elaboración, caducidad}; la caducidad debe ser posterior a la elaboración. */
    private LocalDate[] leerFechas() {
        LocalDate elaboracion = dpFechaElaboracion.getValue();
        LocalDate caducidad = dpFechaCaducidad.getValue();
        if (elaboracion == null) {
            throw new IllegalArgumentException("Seleccione la fecha de elaboración.");
        }
        if (caducidad == null) {
            throw new IllegalArgumentException("Seleccione la fecha de caducidad.");
        }
        if (!caducidad.isAfter(elaboracion)) {
            throw new IllegalArgumentException("La fecha de caducidad debe ser posterior a la fecha de elaboración.");
        }
        return new LocalDate[]{elaboracion, caducidad};
    }

    private LocalDate aFecha(String texto) {
        try {
            return LocalDate.parse(texto);
        } catch (RuntimeException e) {
            return null;
        }
    }

    // ================= Auxiliares de la vista =================

    private void limpiarFormulario() {
        insumoEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.clear();
        txtNombre.clear();
        txtCosto.clear();
        txtStock.clear();
        cbZona.setValue(null);
        txtPesoKg.clear();
        txtMarca.clear();
        dpFechaElaboracion.setValue(null);
        dpFechaCaducidad.setValue(null);
        chkPrimeraMarcaNP.setSelected(false);
        cbUnidadMedida.setValue(null);
        txtPesoNetoGramos.clear();
        chkPrimeraMarcaBeb.setSelected(false);
        chkGasificado.setSelected(false);
        cbFormatoEnvase.setValue(null);
        btnRegistrar.setText("Registrar");
        mostrarSeccion(null);
    }

    private void mostrarSeccion(String tipo) {
        mostrar(boxPerecible, Perecible.TIPO.equals(tipo));
        mostrar(boxNoPerecible, NoPerecible.TIPO.equals(tipo));
        mostrar(boxBebestible, Bebestible.TIPO.equals(tipo));
    }

    private void mostrar(VBox caja, boolean visible) {
        caja.setVisible(visible);
        caja.setManaged(visible);
    }

    private Insumo seleccionado() {
        Insumo sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            UtilVista.mensajeError(lblMensaje, "Seleccione un insumo de la tabla.");
        }
        return sel;
    }

    private boolean hayRepositorio() {
        if (repo == null) {
            UtilVista.mensajeError(lblMensaje, "No hay conexión con la base de datos.");
            return false;
        }
        return true;
    }
}
