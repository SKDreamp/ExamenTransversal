package com.fogoncito.examentransversal;

import com.fogoncito.examentransversal.controller.ControladorNoVigentes;
import com.fogoncito.examentransversal.controller.ControladorPrincipal;
import com.fogoncito.examentransversal.dao.PersistenciaException;
import com.fogoncito.examentransversal.repository.InsumoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // El repositorio se crea una sola vez (consulta la BD) y se comparte entre las dos vistas
        InsumoRepository repo;
        try {
            repo = new InsumoRepository();
        } catch (PersistenciaException e) {
            repo = null;
            new Alert(Alert.AlertType.ERROR, "No se pudo conectar con la base de datos:\n" + e.getMessage()).show();
        }

        FXMLLoader cargadorPrincipal = new FXMLLoader(App.class.getResource("Vista-Principal.fxml"));
        Parent vistaPrincipal = cargadorPrincipal.load();
        ControladorPrincipal principal = cargadorPrincipal.getController();

        FXMLLoader cargadorNoVigentes = new FXMLLoader(App.class.getResource("Vista-NoVigentes.fxml"));
        Parent vistaNoVigentes = cargadorNoVigentes.load();
        ControladorNoVigentes noVigentes = cargadorNoVigentes.getController();

        if (repo != null) {
            principal.setRepositorio(repo);
            noVigentes.setRepositorio(repo);
        }

        Tab tabPrincipal = new Tab("Insumos", vistaPrincipal);
        Tab tabNoVigentes = new Tab("No vigentes", vistaNoVigentes);
        tabPrincipal.setClosable(false);
        tabNoVigentes.setClosable(false);
        // Al cambiar de pestaña se recargan las tablas (dar de baja / reactivar mueve insumos entre ellas)
        tabPrincipal.setOnSelectionChanged(e -> { if (tabPrincipal.isSelected()) principal.refrescar(); });
        tabNoVigentes.setOnSelectionChanged(e -> { if (tabNoVigentes.isSelected()) noVigentes.refrescar(); });

        Scene scene = new Scene(new TabPane(tabPrincipal, tabNoVigentes));
        stage.setTitle("El Fogón Familiar — Control de insumos");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
