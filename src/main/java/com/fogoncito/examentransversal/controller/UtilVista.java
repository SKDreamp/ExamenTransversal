package com.fogoncito.examentransversal.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utilidades chicas que comparten los controladores de las vistas
 * (formato de números, mensajes de la pantalla y confirmaciones).
 */
public final class UtilVista {

    private static final Locale CHILE = Locale.of("es", "CL");
    private static final NumberFormat PESOS = NumberFormat.getCurrencyInstance(CHILE);

    private UtilVista() {
    }

    /** 7500.0 -> "$7.500" */
    public static String dinero(double monto) {
        return PESOS.format(monto);
    }

    /** 2.5 -> "2,50" */
    public static String kilos(double kg) {
        return String.format(CHILE, "%.2f", kg);
    }

    /** 2500.0 -> "2500" y 1.5 -> "1.5" (para mostrar un número en un TextField). */
    public static String numero(double valor) {
        if (valor == Math.rint(valor)) {
            return String.valueOf((long) valor);
        }
        return String.valueOf(valor);
    }

    public static void mensajeOk(Label lbl, String texto) {
        lbl.setStyle("-fx-text-fill: #2e7d32;");
        lbl.setText(texto);
    }

    public static void mensajeError(Label lbl, String texto) {
        lbl.setStyle("-fx-text-fill: #c62828;");
        lbl.setText(texto);
    }

    public static boolean confirmar(String texto) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, texto, ButtonType.YES, ButtonType.NO);
        alerta.setHeaderText(null);
        return alerta.showAndWait().filter(boton -> boton == ButtonType.YES).isPresent();
    }
}
