package com.clinica.solicitudes.infraestructura.rest;

import com.clinica.solicitudes.aplicacion.puerto.entrada.RecursoNoEncontradoException;
import com.clinica.solicitudes.dominio.ReglaNegocioException;
import com.clinica.solicitudes.dominio.SinMedicoDisponibleException;
import com.clinica.solicitudes.dominio.TransicionInvalidaException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.Map;

/**
 * Traduce errores a HTTP con cuerpo RFC 9457 (ProblemDetail):
 * 400 forma invalida, 404 no existe, 409 estado o recurso en conflicto, 422 regla de negocio.
 * No devuelve los valores enviados: pueden traer datos del paciente.
 */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ProblemDetail> formaInvalida(MethodArgumentNotValidException e) {
        List<Map<String, String>> errores = e.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of("campo", error.getField(), "mensaje", String.valueOf(error.getDefaultMessage())))
                .toList();
        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Solicitud invalida",
                "La solicitud tiene campos invalidos");
        problema.setProperty("errores", errores);
        return ResponseEntity.badRequest().body(problema);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<ProblemDetail> ilegible(Exception e) {
        return responder(problema(HttpStatus.BAD_REQUEST, "Solicitud invalida",
                "El cuerpo o los parametros no tienen el formato esperado"));
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    ResponseEntity<ProblemDetail> noEncontrado(RecursoNoEncontradoException e) {
        return responder(problema(HttpStatus.NOT_FOUND, "Recurso no encontrado", e.getMessage()));
    }

    @ExceptionHandler({TransicionInvalidaException.class, SinMedicoDisponibleException.class})
    ResponseEntity<ProblemDetail> conflicto(ReglaNegocioException e) {
        return responder(problema(HttpStatus.CONFLICT, "Operacion no permitida en el estado actual", e.getMessage()));
    }

    @ExceptionHandler({OptimisticLockingFailureException.class, PessimisticLockingFailureException.class})
    ResponseEntity<ProblemDetail> concurrencia(RuntimeException e) {
        return responder(problema(HttpStatus.CONFLICT, "Modificacion concurrente",
                "El recurso fue modificado por otra operacion. Consulte su estado y reintente."));
    }

    @ExceptionHandler(ReglaNegocioException.class)
    ResponseEntity<ProblemDetail> reglaDeNegocio(ReglaNegocioException e) {
        return responder(problema(HttpStatus.UNPROCESSABLE_ENTITY, "Regla de negocio incumplida", e.getMessage()));
    }

    private static ProblemDetail problema(HttpStatus estado, String titulo, String detalle) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, detalle);
        problema.setTitle(titulo);
        return problema;
    }

    private static ResponseEntity<ProblemDetail> responder(ProblemDetail problema) {
        return ResponseEntity.status(problema.getStatus()).body(problema);
    }
}
