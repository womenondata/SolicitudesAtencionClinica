package com.clinica.solicitudes.aplicacion.dobles;

import com.clinica.solicitudes.aplicacion.puerto.salida.Transacciones;

import java.util.function.Supplier;

/** Ejecuta el trabajo directamente y cuenta cuantas unidades de trabajo se abrieron. */
public class TransaccionesFalsas implements Transacciones {

    public int ejecutadas;

    @Override
    public <T> T ejecutar(Supplier<T> trabajo) {
        ejecutadas++;
        return trabajo.get();
    }
}
