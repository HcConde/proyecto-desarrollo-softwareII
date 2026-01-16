package com.citasmedicas.agendamiento.controller;

import com.citasmedicas.agendamiento.dto.PagoDTO;
import com.citasmedicas.agendamiento.service.PagoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
@Tag(name = "Pagos", description = "Gestión de pagos")
@SecurityRequirement(name = "bearerAuth")
public class PagoController {

    private final PagoService pagoService;

    @Operation(summary = "Crear nuevo pago")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PACIENTE')")
    public ResponseEntity<?> createPago(@Valid @RequestBody PagoDTO.CreateRequest request) {
        try {
            // Convertir método de pago
            com.citasmedicas.agendamiento.entity.Pago.MetodoPago metodoPagoEnum;
            try {
                metodoPagoEnum = com.citasmedicas.agendamiento.entity.Pago.MetodoPago.valueOf(
                        request.getMetodoPago().toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Método de pago inválido", request.getMetodoPago()));
            }

            com.citasmedicas.agendamiento.entity.Pago pago =
                    com.citasmedicas.agendamiento.entity.Pago.builder()
                            .monto(request.getMonto())
                            .metodoPago(metodoPagoEnum)
                            .referenciaPago(request.getReferenciaPago())
                            .comprobanteUrl(request.getComprobanteUrl())
                            .build();

            com.citasmedicas.agendamiento.entity.Pago nuevoPago =
                    pagoService.crearPago(pago, request.getCitaId());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(PagoDTO.Response.fromEntity(nuevoPago));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Error al crear pago", e.getMessage()));
        }
    }

    @Operation(summary = "Procesar pago")
    @PostMapping("/{id}/procesar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PACIENTE')")
    public ResponseEntity<?> procesarPago(
            @PathVariable Integer id,
            @Valid @RequestBody PagoDTO.ProcesarRequest request) {

        try {
            com.citasmedicas.agendamiento.entity.Pago pago =
                    pagoService.procesarPago(id, request.getReferenciaPago(), request.getComprobanteUrl());
            return ResponseEntity.ok(PagoDTO.Response.fromEntity(pago));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Error al procesar pago", e.getMessage()));
        }
    }

    @Operation(summary = "Obtener todos los pagos")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO')")
    public ResponseEntity<List<PagoDTO.Response>> getAllPagos() {
        List<PagoDTO.Response> pagos = pagoService.obtenerTodos()
                .stream()
                .map(PagoDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(pagos);
    }

    @Operation(summary = "Obtener pago por ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO') or @securityService.isPagoOwner(#id)")
    public ResponseEntity<?> getPagoById(@PathVariable Integer id) {
        try {
            com.citasmedicas.agendamiento.entity.Pago pago =
                    pagoService.obtenerPorId(id)
                            .orElseThrow(() -> new RuntimeException("Pago no encontrado con ID: " + id));
            return ResponseEntity.ok(PagoDTO.Response.fromEntity(pago));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Pago no encontrado", e.getMessage()));
        }
    }

    @Operation(summary = "Obtener pago por ID de cita")
    @GetMapping("/cita/{citaId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO') or @securityService.isCitaPagoOwner(#citaId)")
    public ResponseEntity<?> getPagoByCitaId(@PathVariable Integer citaId) {
        try {
            com.citasmedicas.agendamiento.entity.Pago pago =
                    pagoService.obtenerPorCitaId(citaId)
                            .orElseThrow(() -> new RuntimeException("Pago no encontrado para cita ID: " + citaId));
            return ResponseEntity.ok(PagoDTO.Response.fromEntity(pago));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Pago no encontrado", e.getMessage()));
        }
    }

    @Operation(summary = "Obtener pagos por estado")
    @GetMapping("/estado/{estado}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO')")
    public ResponseEntity<List<PagoDTO.Response>> getPagosByEstado(@PathVariable String estado) {
        try {
            com.citasmedicas.agendamiento.entity.Pago.Estado estadoEnum =
                    com.citasmedicas.agendamiento.entity.Pago.Estado.valueOf(estado.toUpperCase());

            List<PagoDTO.Response> pagos = pagoService.obtenerPorEstado(estadoEnum)
                    .stream()
                    .map(PagoDTO.Response::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(pagos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "Obtener pagos por método de pago")
    @GetMapping("/metodo/{metodo}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<PagoDTO.Response>> getPagosByMetodo(@PathVariable String metodo) {
        try {
            com.citasmedicas.agendamiento.entity.Pago.MetodoPago metodoEnum =
                    com.citasmedicas.agendamiento.entity.Pago.MetodoPago.valueOf(metodo.toUpperCase());

            List<PagoDTO.Response> pagos = pagoService.obtenerPorMetodoPago(metodoEnum)
                    .stream()
                    .map(PagoDTO.Response::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(pagos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "Obtener pagos por paciente")
    @GetMapping("/paciente/{pacienteId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO') or @securityService.isPacienteOwner(#pacienteId)")
    public ResponseEntity<List<PagoDTO.Response>> getPagosByPaciente(@PathVariable Integer pacienteId) {
        List<PagoDTO.Response> pagos = pagoService.obtenerPorPacienteId(pacienteId)
                .stream()
                .map(PagoDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(pagos);
    }

    @Operation(summary = "Obtener pagos por médico")
    @GetMapping("/medico/{medicoId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO')")
    public ResponseEntity<List<PagoDTO.Response>> getPagosByMedico(@PathVariable Integer medicoId) {
        List<PagoDTO.Response> pagos = pagoService.obtenerPorMedicoId(medicoId)
                .stream()
                .map(PagoDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(pagos);
    }

    @Operation(summary = "Actualizar pago")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> updatePago(
            @PathVariable Integer id,
            @Valid @RequestBody PagoDTO.UpdateRequest request) {

        try {
            // Crear objeto Pago con los datos de la request
            com.citasmedicas.agendamiento.entity.Pago pago =
                    com.citasmedicas.agendamiento.entity.Pago.builder()
                            .monto(request.getMonto())
                            .referenciaPago(request.getReferenciaPago())
                            .comprobanteUrl(request.getComprobanteUrl())
                            .build();

            // Establecer método de pago si se proporciona
            if (request.getMetodoPago() != null) {
                try {
                    pago.setMetodoPago(com.citasmedicas.agendamiento.entity.Pago.MetodoPago.valueOf(
                            request.getMetodoPago().toUpperCase()));
                } catch (IllegalArgumentException e) {
                    return ResponseEntity.badRequest()
                            .body(new ErrorResponse("Método de pago inválido", request.getMetodoPago()));
                }
            }

            // Establecer estado si se proporciona
            if (request.getEstado() != null) {
                try {
                    pago.setEstado(com.citasmedicas.agendamiento.entity.Pago.Estado.valueOf(
                            request.getEstado().toUpperCase()));
                } catch (IllegalArgumentException e) {
                    return ResponseEntity.badRequest()
                            .body(new ErrorResponse("Estado inválido", request.getEstado()));
                }
            }

            // Actualizar el pago (devuelve Pago, no Optional<Pago>)
            com.citasmedicas.agendamiento.entity.Pago pagoActualizado =
                    pagoService.actualizarPago(id, pago);

            return ResponseEntity.ok(PagoDTO.Response.fromEntity(pagoActualizado));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Error al actualizar pago", e.getMessage()));
        }
    }

    @Operation(summary = "Eliminar pago")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> deletePago(@PathVariable Integer id) {
        try {
            pagoService.eliminarPago(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Obtener estadísticas de pagos")
    @GetMapping("/estadisticas")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> getEstadisticas() {
        try {
            BigDecimal totalRecaudado = pagoService.obtenerTotalRecaudado();
            List<Object[]> totalPorMetodo = pagoService.obtenerTotalPorMetodoPago();

            Map<String, Object> response = new HashMap<>();
            response.put("totalRecaudado", totalRecaudado != null ? totalRecaudado : BigDecimal.ZERO);
            response.put("totalPorMetodoPago", totalPorMetodo);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error al obtener estadísticas", e.getMessage()));
        }
    }

    @Operation(summary = "Obtener pagos entre fechas")
    @GetMapping("/filtro")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<PagoDTO.Response>> getPagosEntreFechas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {

        List<PagoDTO.Response> pagos = pagoService.obtenerPagosEntreFechas(inicio, fin)
                .stream()
                .map(PagoDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(pagos);
    }

    @Operation(summary = "Verificar si existe pago para cita")
    @GetMapping("/verificar-cita/{citaId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO', 'PACIENTE')")
    public ResponseEntity<Boolean> verificarPagoCita(@PathVariable Integer citaId) {
        boolean existe = pagoService.existePagoParaCita(citaId);
        return ResponseEntity.ok(existe);
    }

    // ===== CLASE INTERNA ErrorResponse CORREGIDA =====
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorResponse {
        private String error;
        private String message;
        private long timestamp = System.currentTimeMillis();

        public ErrorResponse(String error, String message) {
            this.error = error;
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }
    }
}