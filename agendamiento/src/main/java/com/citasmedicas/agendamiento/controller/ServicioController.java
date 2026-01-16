package com.citasmedicas.agendamiento.controller;

import com.citasmedicas.agendamiento.dto.ServicioDTO;
import com.citasmedicas.agendamiento.service.ServicioService;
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

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/servicios")
@RequiredArgsConstructor
@Tag(name = "Servicios", description = "Gestión de servicios médicos")
@SecurityRequirement(name = "bearerAuth")
public class ServicioController {

    private final ServicioService servicioService;

    @Operation(summary = "Crear nuevo servicio")
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> createServicio(@Valid @RequestBody ServicioDTO.CreateRequest request) {
        try {
            // Convertir DTO a entidad
            com.citasmedicas.agendamiento.entity.Servicio servicio =
                    com.citasmedicas.agendamiento.entity.Servicio.builder()
                            .nombre(request.getNombre())
                            .descripcion(request.getDescripcion())
                            .precio(request.getPrecio())
                            .duracionMinutos(request.getDuracionMinutos())
                            .disponible(request.getDisponible())
                            .categoria(request.getCategoria())
                            .build();

            com.citasmedicas.agendamiento.entity.Servicio nuevoServicio =
                    servicioService.crearServicio(servicio);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ServicioDTO.Response.fromEntity(nuevoServicio));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Error al crear servicio", e.getMessage()));
        }
    }

    @Operation(summary = "Obtener todos los servicios")
    @GetMapping
    public ResponseEntity<List<ServicioDTO.Response>> getAllServicios() {
        List<ServicioDTO.Response> servicios = servicioService.obtenerTodos()
                .stream()
                .map(ServicioDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(servicios);
    }

    @Operation(summary = "Obtener servicios disponibles")
    @GetMapping("/disponibles")
    public ResponseEntity<List<ServicioDTO.Response>> getServiciosDisponibles() {
        List<ServicioDTO.Response> servicios = servicioService.obtenerDisponibles()
                .stream()
                .map(ServicioDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(servicios);
    }

    @Operation(summary = "Obtener servicio por ID")
    @GetMapping("/{id}")
    public ResponseEntity<?> getServicioById(@PathVariable Integer id) {
        try {
            com.citasmedicas.agendamiento.entity.Servicio servicio =
                    servicioService.obtenerPorId(id)
                            .orElseThrow(() -> new RuntimeException("Servicio no encontrado con ID: " + id));
            return ResponseEntity.ok(ServicioDTO.Response.fromEntity(servicio));
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Servicio no encontrado");
            error.put("message", e.getMessage());
            error.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @Operation(summary = "Actualizar servicio")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> updateServicio(
            @PathVariable Integer id,
            @Valid @RequestBody ServicioDTO.UpdateRequest request) {

        try {
            // Convertir DTO a entidad
            com.citasmedicas.agendamiento.entity.Servicio servicio =
                    com.citasmedicas.agendamiento.entity.Servicio.builder()
                            .nombre(request.getNombre())
                            .descripcion(request.getDescripcion())
                            .precio(request.getPrecio())
                            .duracionMinutos(request.getDuracionMinutos())
                            .disponible(request.getDisponible())
                            .categoria(request.getCategoria())
                            .build();

            // Actualizar servicio (devuelve Servicio directamente, no Optional)
            com.citasmedicas.agendamiento.entity.Servicio servicioActualizado =
                    servicioService.actualizarServicio(id, servicio);

            return ResponseEntity.ok(ServicioDTO.Response.fromEntity(servicioActualizado));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Error al actualizar servicio", e.getMessage()));
        }
    }

    @Operation(summary = "Eliminar servicio")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> deleteServicio(@PathVariable Integer id) {
        try {
            servicioService.eliminarServicio(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Cambiar disponibilidad de servicio")
    @PatchMapping("/{id}/disponibilidad")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> cambiarDisponibilidad(
            @PathVariable Integer id,
            @RequestParam Boolean disponible) {

        try {
            com.citasmedicas.agendamiento.entity.Servicio servicio =
                    servicioService.cambiarDisponibilidad(id, disponible);
            return ResponseEntity.ok(ServicioDTO.Response.fromEntity(servicio));
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Error al cambiar disponibilidad");
            error.put("message", e.getMessage());
            error.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @Operation(summary = "Obtener servicios por categoría")
    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<List<ServicioDTO.Response>> getServiciosByCategoria(@PathVariable String categoria) {
        List<ServicioDTO.Response> servicios = servicioService.obtenerPorCategoria(categoria)
                .stream()
                .map(ServicioDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(servicios);
    }

    @Operation(summary = "Buscar servicios por nombre")
    @GetMapping("/buscar")
    public ResponseEntity<List<ServicioDTO.BasicInfo>> searchServicios(@RequestParam String nombre) {
        List<ServicioDTO.BasicInfo> servicios = servicioService.buscarPorNombre(nombre)
                .stream()
                .map(ServicioDTO.BasicInfo::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(servicios);
    }

    @Operation(summary = "Obtener servicios por rango de precio")
    @GetMapping("/precio")
    public ResponseEntity<List<ServicioDTO.Response>> getServiciosByPrecio(
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max) {

        List<ServicioDTO.Response> servicios = servicioService.obtenerPorRangoPrecio(min, max)
                .stream()
                .map(ServicioDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(servicios);
    }

    @Operation(summary = "Obtener servicios por duración")
    @GetMapping("/duracion/{duracion}")
    public ResponseEntity<List<ServicioDTO.Response>> getServiciosByDuracion(@PathVariable Integer duracion) {
        List<ServicioDTO.Response> servicios = servicioService.obtenerPorDuracion(duracion)
                .stream()
                .map(ServicioDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(servicios);
    }

    @Operation(summary = "Obtener categorías únicas")
    @GetMapping("/categorias")
    public ResponseEntity<List<String>> getCategorias() {
        List<String> categorias = servicioService.obtenerCategoriasUnicas();
        return ResponseEntity.ok(categorias);
    }

    @Operation(summary = "Obtener servicios recientes")
    @GetMapping("/recientes")
    public ResponseEntity<List<ServicioDTO.Response>> getServiciosRecientes() {
        List<ServicioDTO.Response> servicios = servicioService.obtenerRecientes()
                .stream()
                .map(ServicioDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(servicios);
    }

    // ===== CLASE INTERNA ErrorResponse CORREGIDA =====
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorResponse {
        private String error;
        private String message;
        private long timestamp = System.currentTimeMillis();

        // Constructor con dos parámetros (FALTABA)
        public ErrorResponse(String error, String message) {
            this.error = error;
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }
    }
}