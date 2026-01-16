package com.citasmedicas.agendamiento.controller;

import com.citasmedicas.agendamiento.dto.CitaDTO;
import com.citasmedicas.agendamiento.entity.Cita;
import com.citasmedicas.agendamiento.service.CitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/citas")
@RequiredArgsConstructor
@Tag(name = "Citas", description = "Gestión de citas médicas")
@SecurityRequirement(name = "bearerAuth")
public class CitaController {

    private final CitaService citaService;

    @Operation(summary = "Crear nueva cita")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PACIENTE')")
    public ResponseEntity<?> createCita(@Valid @RequestBody CitaDTO.CreateRequest request) {
        try {
            // Convertir DTO a entidad
            Cita cita = Cita.builder()
                    .fechaHora(request.getFechaHora())
                    .motivo(request.getMotivo())
                    .sintomas(request.getSintomas())
                    .duracionMinutos(request.getDuracionMinutos())
                    .notas(request.getNotas())
                    .build();

            // Necesitas implementar este método en CitaService
            Cita nuevaCita = citaService.crearCita(cita, request.getPacienteId(), request.getMedicoId());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(CitaDTO.Response.fromEntity(nuevaCita));
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Error al crear cita");
            error.put("message", e.getMessage());
            error.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @Operation(summary = "Obtener todas las citas")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO')")
    public ResponseEntity<List<CitaDTO.Response>> getAllCitas() {
        List<CitaDTO.Response> citas = citaService.obtenerTodas()
                .stream()
                .map(CitaDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(citas);
    }

    @Operation(summary = "Obtener cita por ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO') or @securityService.isCitaOwner(#id)")
    public ResponseEntity<CitaDTO.Response> getCitaById(@PathVariable Integer id) {
        return citaService.obtenerPorId(id)
                .map(CitaDTO.Response::fromEntity)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Obtener citas por paciente")
    @GetMapping("/paciente/{pacienteId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO') or @securityService.isPacienteOwner(#pacienteId)")
    public ResponseEntity<List<CitaDTO.Response>> getCitasByPaciente(@PathVariable Integer pacienteId) {
        List<CitaDTO.Response> citas = citaService.obtenerPorPaciente(pacienteId)
                .stream()
                .map(CitaDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(citas);
    }

    @Operation(summary = "Obtener citas por médico")
    @GetMapping("/medico/{medicoId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO')")
    public ResponseEntity<List<CitaDTO.Response>> getCitasByMedico(@PathVariable Integer medicoId) {
        List<CitaDTO.Response> citas = citaService.obtenerPorMedico(medicoId)
                .stream()
                .map(CitaDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(citas);
    }

    @Operation(summary = "Obtener citas de hoy")
    @GetMapping("/hoy")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO')")
    public ResponseEntity<List<CitaDTO.Response>> getCitasHoy() {
        List<CitaDTO.Response> citas = citaService.obtenerCitasHoy()
                .stream()
                .map(CitaDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(citas);
    }

    @Operation(summary = "Actualizar cita")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') or @securityService.isCitaOwner(#id)")
    public ResponseEntity<?> updateCita(
            @PathVariable Integer id,
            @Valid @RequestBody CitaDTO.UpdateRequest request) {

        try {
            // Convertir DTO a entidad
            Cita cita = Cita.builder()
                    .fechaHora(request.getFechaHora())
                    .motivo(request.getMotivo())
                    .sintomas(request.getSintomas())
                    .duracionMinutos(request.getDuracionMinutos())
                    .notas(request.getNotas())
                    .build();

            if (request.getEstado() != null) {
                try {
                    cita.setEstado(Cita.Estado.valueOf(request.getEstado().toUpperCase()));
                } catch (IllegalArgumentException e) {
                    Map<String, Object> error = new HashMap<>();
                    error.put("error", "Estado inválido");
                    error.put("message", request.getEstado());
                    error.put("timestamp", System.currentTimeMillis());
                    return ResponseEntity.badRequest().body(error);
                }
            }

            Cita citaActualizada = citaService.actualizarCita(id, cita);
            return ResponseEntity.ok(CitaDTO.Response.fromEntity(citaActualizada));

        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Error al actualizar cita");
            error.put("message", e.getMessage());
            error.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @Operation(summary = "Cancelar cita")
    @PatchMapping("/{id}/cancelar")
    @PreAuthorize("hasRole('ADMINISTRADOR') or @securityService.isCitaOwner(#id)")
    public ResponseEntity<CitaDTO.Response> cancelarCita(@PathVariable Integer id) {
        try {
            Cita cita = citaService.cancelarCita(id);
            return ResponseEntity.ok(CitaDTO.Response.fromEntity(cita));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "Eliminar cita")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> deleteCita(@PathVariable Integer id) {
        try {
            citaService.eliminarCita(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Obtener citas por fecha")
    @GetMapping("/fecha/{fecha}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO')")
    public ResponseEntity<List<CitaDTO.Response>> getCitasByFecha(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {

        // Este método necesita implementación en CitaService
        // Por ahora, retornamos lista vacía
        return ResponseEntity.ok(List.of());
    }
}