package com.fogoncito.examentransversal.controller;

import com.fogoncito.examentransversal.model.Bebestible;
import com.fogoncito.examentransversal.model.Insumo;
import com.fogoncito.examentransversal.model.NoPerecible;
import com.fogoncito.examentransversal.model.Perecible;
import com.fogoncito.examentransversal.repository.InsumoRepository;

import java.util.List;

/**
 * En este proyecto el distribuidor se asocia por tipo de insumo.
 * por eso los límites se calculan sobre los insumos vigentes del mismo tipo.
 * Cada metodo lanza IllegalArgumentException indicando qué límite falló.
 */
public final class ReglasInsumo {

    public static final int MAX_INSUMOS_POR_DISTRIBUIDOR = 150;
    public static final double MAX_PESO_KG_POR_DISTRIBUIDOR = 75.0;
    private static final String AGOTADO = "Agotado";

    private ReglasInsumo() {
    }

    public static int capacidadMaxima(String tipo) {
        if (Perecible.TIPO.equals(tipo)) {
            return 100;
        }
        if (NoPerecible.TIPO.equals(tipo)) {
            return 80;
        }
        if (Bebestible.TIPO.equals(tipo)) {
            return 120;
        }
        throw new IllegalArgumentException("Tipo de insumo desconocido: " + tipo);
    }


    public static void validarCantidad(InsumoRepository repo, String tipo) {
        List<Insumo> delTipo = vigentesDelTipo(repo, tipo, null);

        if (delTipo.size() >= MAX_INSUMOS_POR_DISTRIBUIDOR) {
            throw new IllegalArgumentException("Registro rechazado: el distribuidor ya tiene el máximo de "
                    + MAX_INSUMOS_POR_DISTRIBUIDOR + " insumos asociados.");
        }

        long sinAgotados = delTipo.stream().filter(i -> !AGOTADO.equals(i.getEstado())).count();
        int maximo = capacidadMaxima(tipo);
        if (sinAgotados >= maximo) {
            throw new IllegalArgumentException("Registro rechazado: se alcanzó la capacidad máxima de "
                    + maximo + " insumos " + tipo + " (sin contar los Agotados).");
        }
    }

    // la suma de pesoKg de los insumos del distribuidor no puede pasar de 75 kg.
    public static void validarPeso(InsumoRepository repo, String tipo, double pesoNuevoKg, Insumo excluir) {
        double actual = vigentesDelTipo(repo, tipo, excluir).stream().mapToDouble(Insumo::getPesoKg).sum();
        if (actual + pesoNuevoKg > MAX_PESO_KG_POR_DISTRIBUIDOR + 1e-9) {
            throw new IllegalArgumentException("Registro rechazado: se superaría el tope de "
                    + (int) MAX_PESO_KG_POR_DISTRIBUIDOR + " kg por distribuidor (peso actual: "
                    + UtilVista.kilos(actual) + " kg).");
        }
    }

    private static List<Insumo> vigentesDelTipo(InsumoRepository repo, String tipo, Insumo excluir) {
        return repo.obtenerVigentes().stream()
                .filter(i -> i.getTipo().equals(tipo) && i != excluir)
                .toList();
    }
}
