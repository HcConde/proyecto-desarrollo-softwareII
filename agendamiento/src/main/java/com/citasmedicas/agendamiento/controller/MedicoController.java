package com.citasmedicas.agendamiento.controller;

import com.citasmedicas.agendamiento.dto.MedicoDTO;
import com.citasmedicas.agendamiento.service.MedicoService;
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
@RequestMapping("/api/medicos")
@RequiredArgsConstructor
@Tag(name = "Médicos", description = "Gestión de médicos")
@SecurityRequirement(name = "bearerAuth")
public class MedicoController {

    private final MedicoService medicoService;

    @Operation(summary = "Crear médico", description = "Crea un nuevo médico asociado a un usuario")
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> createMedico(@Valid @RequestBody MedicoDTO.CreateRequest request) {
        try {
            com.citasmedicas.agendamiento.entity.Medico nuevoMedico =
                    medicoService.crearMedico(
                            com.citasmedicas.agendamiento.entity.Medico.builder()
                                    .especialidad(request.getEspecialidad())
                                    .numeroLicencia(request.getNumeroLicencia())
                                    .horarioTrabajo(request.getHorarioTrabajo())
                                    .consultorio(request.getConsultorio())
                                    .biografia(request.getBiografia())
                                    .build(),
                            request.getUsuarioId());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(MedicoDTO.Response.fromEntity(nuevoMedico));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErrorResponse("Error al crear médico", e.getMessage()));
        }
    }

    @Operation(summary = "Obtener todos los médicos")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO', 'PACIENTE')")
    public ResponseEntity<List<MedicoDTO.Response>> getAllMedicos() {
        List<MedicoDTO.Response> medicos = medicoService.obtenerTodos()
                .stream()
                .map(MedicoDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(medicos);
    }

    @Operation(summary = "Obtener médicos disponibles")
    @GetMapping("/disponibles")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PACIENTE')")
    public ResponseEntity<List<MedicoDTO.Response>> getMedicosDisponibles() {
        List<MedicoDTO.Response> medicos = medicoService.obtenerMedicosDisponibles()
                .stream()
                .map(MedicoDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(medicos);
    }

    @Operation(summary = "Obtener médico por ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO', 'PACIENTE')")
    public ResponseEntity<MedicoDTO.Response> getMedicoById(@PathVariable Integer id) {
        return medicoService.obtenerPorId(id)
                .map(MedicoDTO.Response::fromEntity)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Obtener médico por ID de usuario")
    @GetMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MEDICO') or @securityService.isUserOwner(#usuarioId)")
    public ResponseEntity<MedicoDTO.Response> getMedicoByUsuarioId(@PathVariable Integer usuarioId) {
        return medicoService.obtenerPorUsuarioId(usuarioId)
                .map(MedicoDTO.Response::fromEntity)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar médico")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') or @securityService.isMedicoOwner(#id)")
    public ResponseEntity<MedicoDTO.Response> updateMedico(
            @PathVariable Integer id,
            @Valid @RequestBody MedicoDTO.UpdateRequest request) {

        com.citasmedicas.agendamiento.entity.Medico medico =
                com.citasmedicas.agendamiento.entity.Medico.builder()
                        .especialidad(request.getEspecialidad())
                        .numeroLicencia(request.getNumeroLicencia())
                        .horarioTrabajo(request.getHorarioTrabajo())
                        .consultorio(request.getConsultorio())
                        .biografia(request.getBiografia())
                        .build();

        return medicoService.actualizarMedico(id, medico)
                .map(MedicoDTO.Response::fromEntity)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar médico", description = "Solo para administradores")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> deleteMedico(@PathVariable Integer id) {
        try {
            medicoService.eliminarMedico(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Obtener médicos por especialidad")
    @GetMapping("/especialidad/{especialidad}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PACIENTE')")
    public ResponseEntity<List<MedicoDTO.Response>> getMedicosByEspecialidad(@PathVariable String especialidad) {
        List<MedicoDTO.Response> medicos = medicoService.obtenerPorEspecialidad(especialidad)
                .stream()
                .map(MedicoDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(medicos);
    }

    @Operation(summary = "Buscar médicos por nombre")
    @GetMapping("/buscar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PACIENTE')")
    public ResponseEntity<List<MedicoDTO.BasicInfo>> searchMedicos(@RequestParam String nombre) {
        List<MedicoDTO.BasicInfo> medicos = medicoService.buscarPorNombre(nombre)
                .stream()
                .map(MedicoDTO.BasicInfo::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(medicos);
    }

    @Operation(summary = "Obtener especialidades únicas")
    @GetMapping("/especialidades")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PACIENTE')")
    public ResponseEntity<List<String>> getEspecialidades() {
        List<String> especialidades = medicoService.obtenerEspecialidadesUnicas();
        return ResponseEntity.ok(especialidades);
    }

    @Operation(summary = "Buscar por especialidad y nombre")
    @GetMapping("/buscar-avanzado")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PACIENTE')")
    public ResponseEntity<List<MedicoDTO.Response>> searchAvanzado(
            @RequestParam String especialidad,
            @RequestParam String nombre) {

        List<MedicoDTO.Response> medicos = medicoService.buscarPorEspecialidadYNombre(especialidad, nombre)
                .stream()
                .map(MedicoDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(medicos);
    }

    @Operation(summary = "Verificar disponibilidad de licencia")
    @GetMapping("/verificar-licencia/{licencia}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Boolean> verificarLicencia(@PathVariable String licencia) {
        boolean existe = medicoService.existePorNumeroLicencia(licencia);
        return ResponseEntity.ok(existe);
    }

    // ===== CLASE INTERNA ErrorResponse =====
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
}