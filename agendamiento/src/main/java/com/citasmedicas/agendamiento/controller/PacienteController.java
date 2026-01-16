package com.citasmedicas.agendamiento.controller;

import com.citasmedicas.agendamiento.dto.PacienteDTO;
import com.citasmedicas.agendamiento.service.PacienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/pacientes")
@RequiredArgsConstructor
@Tag(name = "Pacientes", description = "Gestión de pacientes")
@SecurityRequirement(name = "bearerAuth")
public class PacienteController {

    private final PacienteService pacienteService;

    @Operation(summary = "Crear paciente", description = "Crea un nuevo paciente asociado a un usuario")
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> createPaciente(@Valid @RequestBody PacienteDTO.CreateRequest request) {
        try {
            com.citasmedicas.agendamiento.entity.Paciente nuevoPaciente =
                    pacienteService.crearPaciente(
                            com.citasmedicas.agendamiento.entity.Paciente.builder()
                                    .fechaNacimiento(request.getFechaNacimiento())
                                    .genero(com.citasmedicas.agendamiento.entity.Paciente.Genero.valueOf(
                                            request.getGenero().toUpperCase()))
                                    .tipoSangre(request.getTipoSangre())
                                    .alergias(request.getAlergias())
                                    .antecedentes(request.getAntecedentes())
                                    .build(),
                            request.getUsuarioId());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(PacienteDTO.Response.fromEntity(nuevoPaciente));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Error de validación", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErrorResponse("Error en el registro", e.getMessage()));
        }
    }

    @Operation(summary = "Obtener todos los pacientes")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO')")
    public ResponseEntity<List<PacienteDTO.Response>> getAllPacientes() {
        List<PacienteDTO.Response> pacientes = pacienteService.obtenerTodos()
                .stream()
                .map(PacienteDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(pacientes);
    }

    @Operation(summary = "Obtener paciente por ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO') or @securityService.isPacienteOwner(#id)")
    public ResponseEntity<PacienteDTO.Response> getPacienteById(@PathVariable Integer id) {
        return pacienteService.obtenerPorId(id)
                .map(PacienteDTO.Response::fromEntity)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Obtener paciente por ID de usuario")
    @GetMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO') or @securityService.isUserOwner(#usuarioId)")
    public ResponseEntity<PacienteDTO.Response> getPacienteByUsuarioId(@PathVariable Integer usuarioId) {
        return pacienteService.obtenerPorUsuarioId(usuarioId)
                .map(PacienteDTO.Response::fromEntity)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar paciente")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') or @securityService.isPacienteOwner(#id)")
    public ResponseEntity<PacienteDTO.Response> updatePaciente(
            @PathVariable Integer id,
            @Valid @RequestBody PacienteDTO.UpdateRequest request) {

        try {
            com.citasmedicas.agendamiento.entity.Paciente paciente =
                    com.citasmedicas.agendamiento.entity.Paciente.builder()
                            .fechaNacimiento(request.getFechaNacimiento())
                            .genero(request.getGenero() != null ?
                                    com.citasmedicas.agendamiento.entity.Paciente.Genero.valueOf(
                                            request.getGenero().toUpperCase()) : null)
                            .tipoSangre(request.getTipoSangre())
                            .alergias(request.getAlergias())
                            .antecedentes(request.getAntecedentes())
                            .build();

            return pacienteService.actualizarPaciente(id, paciente)
                    .map(PacienteDTO.Response::fromEntity)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "Eliminar paciente", description = "Solo para administradores")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> deletePaciente(@PathVariable Integer id) {
        try {
            pacienteService.eliminarPaciente(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Buscar pacientes por nombre")
    @GetMapping("/buscar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO')")
    public ResponseEntity<List<PacienteDTO.BasicInfo>> searchPacientes(@RequestParam String nombre) {
        List<PacienteDTO.BasicInfo> pacientes = pacienteService.buscarPorNombre(nombre)
                .stream()
                .map(PacienteDTO.BasicInfo::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(pacientes);
    }

    @Operation(summary = "Obtener pacientes por género")
    @GetMapping("/genero/{genero}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO')")
    public ResponseEntity<List<PacienteDTO.Response>> getPacientesByGenero(@PathVariable String genero) {
        try {
            com.citasmedicas.agendamiento.entity.Paciente.Genero generoEnum =
                    com.citasmedicas.agendamiento.entity.Paciente.Genero.valueOf(genero.toUpperCase());

            List<PacienteDTO.Response> pacientes = pacienteService.obtenerPorGenero(generoEnum)
                    .stream()
                    .map(PacienteDTO.Response::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(pacientes);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "Obtener pacientes mayores de cierta edad")
    @GetMapping("/edad/mayores-de/{edad}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO')")
    public ResponseEntity<List<PacienteDTO.Response>> getPacientesMayoresDe(@PathVariable int edad) {
        List<PacienteDTO.Response> pacientes = pacienteService.obtenerMayoresDe(edad)
                .stream()
                .map(PacienteDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(pacientes);
    }

    @Operation(summary = "Obtener estadísticas de pacientes")
    @GetMapping("/estadisticas")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> getEstadisticas() {
        try {
            long totalMasculino = pacienteService.contarPorGenero(
                    com.citasmedicas.agendamiento.entity.Paciente.Genero.MASCULINO);
            long totalFemenino = pacienteService.contarPorGenero(
                    com.citasmedicas.agendamiento.entity.Paciente.Genero.FEMENINO);
            long totalOtro = pacienteService.contarPorGenero(
                    com.citasmedicas.agendamiento.entity.Paciente.Genero.OTRO);

            // Usar el constructor correcto
            EstadisticasResponse estadisticas = new EstadisticasResponse(
                    totalMasculino,
                    totalFemenino,
                    totalOtro
            );

            return ResponseEntity.ok(estadisticas);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error al obtener estadísticas", e.getMessage()));
        }
    }

    // ===== CLASE INTERNA ErrorResponse (CORREGIDA) =====
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorResponse {
        private String error;
        private String message;
        private long timestamp = System.currentTimeMillis();

        // Constructor con dos parámetros (el que estaba causando el error)
        public ErrorResponse(String error, String message) {
            this.error = error;
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }
    }

    // ===== CLASE INTERNA EstadisticasResponse (CORREGIDA) =====
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EstadisticasResponse {
        private long totalMasculino;
        private long totalFemenino;
        private long totalOtro;
        private long total;

        // Constructor con tres parámetros
        public EstadisticasResponse(long totalMasculino, long totalFemenino, long totalOtro) {
            this.totalMasculino = totalMasculino;
            this.totalFemenino = totalFemenino;
            this.totalOtro = totalOtro;
            this.total = totalMasculino + totalFemenino + totalOtro;
        }
    }
}