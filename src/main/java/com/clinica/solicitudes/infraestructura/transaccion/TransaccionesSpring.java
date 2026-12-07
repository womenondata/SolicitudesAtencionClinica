package com.clinica.solicitudes.infraestructura.transaccion;

import com.clinica.solicitudes.aplicacion.puerto.salida.Transacciones;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

/** Implementa la unidad de trabajo con la transaccion de Spring; la capa de aplicacion no conoce Spring. */
public class TransaccionesSpring implements Transacciones {

    private final TransactionTemplate plantilla;

    public TransaccionesSpring(TransactionTemplate plantilla) {
        this.plantilla = plantilla;
    }

    @Override
    public <T> T ejecutar(Supplier<T> trabajo) {
        return plantilla.execute(estado -> trabajo.get());
    }
}
