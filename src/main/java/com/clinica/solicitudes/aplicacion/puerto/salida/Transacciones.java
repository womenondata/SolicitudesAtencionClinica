package com.clinica.solicitudes.aplicacion.puerto.salida;

import java.util.function.Supplier;

/** Unidad de trabajo: lo que se ejecute dentro se confirma o se revierte completo. */
public interface Transacciones {

    <T> T ejecutar(Supplier<T> trabajo);
}
