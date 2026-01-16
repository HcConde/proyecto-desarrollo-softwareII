package com.citasmedicas.agendamiento.controller;

import com.citasmedicas.agendamiento.dto.DashboardDTO;
import com.citasmedicas.agendamiento.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Estadísticas y métricas del sistema")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {

    private final UsuarioService usuarioService;
    private final PacienteService pacienteService;
    private final MedicoService medicoService;
    private final CitaService citaService;
    private final PagoService pagoService;
    private final ServicioService servicioService;

    @Operation(summary = "Obtener estadísticas generales")
    @GetMapping("/estadisticas")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<DashboardDTO> getEstadisticas() {
        DashboardDTO dashboard = DashboardDTO.builder()
                .totalUsuarios((long) usuarioService.obtenerTodos().size())
                .totalPacientes((long) pacienteService.obtenerTodos().size())
                .totalMedicos((long) medicoService.obtenerTodos().size())
                .totalCitasHoy(citaService.contarCitasHoy())
                .totalCitasPendientes(citaService.contarCitasPendientes())
                .totalCitasEstaSemana((long) citaService.obtenerCitasEstaSemana().size())
                .totalRecaudado(pagoService.obtenerTotalRecaudado())
                .build();

        return ResponseEntity.ok(dashboard);
    }

    @Operation(summary = "Obtener métricas para cards")
    @GetMapping("/metricas")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<DashboardDTO.MetricCard>> getMetricas() {
        List<DashboardDTO.MetricCard> metricas = List.of(
                crearMetrica("Total Usuarios", (long) usuarioService.obtenerTodos().size(), "users", "blue"),
                crearMetrica("Pacientes Activos", (long) pacienteService.obtenerTodos().size(), "user-check", "green"),
                crearMetrica("Médicos", (long) medicoService.obtenerTodos().size(), "stethoscope", "purple"),
                crearMetrica("Citas Hoy", citaService.contarCitasHoy(), "calendar", "orange"),
                crearMetrica("Ingresos Totales",
                        pagoService.obtenerTotalRecaudado() != null ?
                                pagoService.obtenerTotalRecaudado().longValue() : 0L,
                        "dollar-sign", "teal"),
                crearMetrica("Citas Pendientes", citaService.contarCitasPendientes(), "clock", "yellow")
        );

        return ResponseEntity.ok(metricas);
    }

    @Operation(summary = "Obtener citas por estado")
    @GetMapping("/citas-por-estado")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Map<String, Long>> getCitasPorEstado() {
        Map<String, Long> citasPorEstado = new HashMap<>();

        for (com.citasmedicas.agendamiento.entity.Cita.Estado estado :
                com.citasmedicas.agendamiento.entity.Cita.Estado.values()) {
            citasPorEstado.put(estado.name(), citaService.contarCitasPorEstado(estado));
        }

        return ResponseEntity.ok(citasPorEstado);
    }

    @Operation(summary = "Obtener usuarios por rol")
    @GetMapping("/usuarios-por-rol")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Map<String, Long>> getUsuariosPorRol() {
        Map<String, Long> usuariosPorRol = new HashMap<>();

        for (com.citasmedicas.agendamiento.entity.Usuario.Rol rol :
                com.citasmedicas.agendamiento.entity.Usuario.Rol.values()) {
            usuariosPorRol.put(rol.name(), usuarioService.contarPorRol(rol));
        }

        return ResponseEntity.ok(usuariosPorRol);
    }

    @Operation(summary = "Obtener ingresos por método de pago")
    @GetMapping("/ingresos-por-metodo")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Map<String, BigDecimal>> getIngresosPorMetodo() {
        Map<String, BigDecimal> ingresos = new HashMap<>();
        List<Object[]> resultados = pagoService.obtenerTotalPorMetodoPago();

        if (resultados != null) {
            for (Object[] obj : resultados) {
                if (obj.length >= 2) {
                    String metodo = obj[0] != null ? obj[0].toString() : "DESCONOCIDO";
                    BigDecimal monto = obj[1] instanceof BigDecimal ? (BigDecimal) obj[1] : BigDecimal.ZERO;
                    ingresos.put(metodo, monto);
                }
            }
        }

        return ResponseEntity.ok(ingresos);
    }

    @Operation(summary = "Obtener citas recientes")
    @GetMapping("/citas-recientes")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<com.citasmedicas.agendamiento.dto.CitaDTO.BasicInfo>> getCitasRecientes() {
        List<com.citasmedicas.agendamiento.dto.CitaDTO.BasicInfo> citas =
                citaService.obtenerTodas().stream()
                        .sorted((c1, c2) -> c2.getCreatedAt().compareTo(c1.getCreatedAt()))
                        .limit(10)
                        .map(com.citasmedicas.agendamiento.dto.CitaDTO.BasicInfo::fromEntity)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(citas);
    }

    @Operation(summary = "Obtener pagos recientes")
    @GetMapping("/pagos-recientes")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<com.citasmedicas.agendamiento.dto.PagoDTO.BasicInfo>> getPagosRecientes() {
        List<com.citasmedicas.agendamiento.dto.PagoDTO.BasicInfo> pagos =
                pagoService.obtenerTodos().stream()
                        .sorted((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()))
                        .limit(10)
                        .map(com.citasmedicas.agendamiento.dto.PagoDTO.BasicInfo::fromEntity)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(pagos);
    }

    @Operation(summary = "Obtener especialidades disponibles")
    @GetMapping("/especialidades")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PACIENTE')")
    public ResponseEntity<List<DashboardDTO.EspecialidadDTO>> getEspecialidades() {
        List<String> especialidades = medicoService.obtenerEspecialidadesUnicas();
        List<DashboardDTO.EspecialidadDTO> resultado =
                especialidades.stream()
                        .map(especialidad -> {
                            long cantidad = medicoService.obtenerPorEspecialidad(especialidad).size();
                            return DashboardDTO.EspecialidadDTO.fromString(especialidad, cantidad);
                        })
                        .collect(Collectors.toList());

        return ResponseEntity.ok(resultado);
    }

    @Operation(summary = "Obtener datos para gráficos")
    @GetMapping("/graficos")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<DashboardDTO.ChartData> getDatosGraficos(@RequestParam String tipo) {
        DashboardDTO.ChartData chartData = new DashboardDTO.ChartData();

        if ("citas".equals(tipo)) {
            chartData.setLabels(List.of("PENDIENTE", "CONFIRMADA", "COMPLETADA", "CANCELADA"));
            chartData.setValores(List.of(
                    citaService.contarCitasPorEstado(com.citasmedicas.agendamiento.entity.Cita.Estado.PENDIENTE),
                    citaService.contarCitasPorEstado(com.citasmedicas.agendamiento.entity.Cita.Estado.CONFIRMADA),
                    citaService.contarCitasPorEstado(com.citasmedicas.agendamiento.entity.Cita.Estado.COMPLETADA),
                    citaService.contarCitasPorEstado(com.citasmedicas.agendamiento.entity.Cita.Estado.CANCELADA)
            ));
            chartData.setTipo("pie");
            chartData.setTitulo("Distribución de Citas");
        } else if ("usuarios".equals(tipo)) {
            chartData.setLabels(List.of("PACIENTE", "MEDICO", "ADMINISTRADOR"));
            chartData.setValores(List.of(
                    usuarioService.contarPorRol(com.citasmedicas.agendamiento.entity.Usuario.Rol.PACIENTE),
                    usuarioService.contarPorRol(com.citasmedicas.agendamiento.entity.Usuario.Rol.MEDICO),
                    usuarioService.contarPorRol(com.citasmedicas.agendamiento.entity.Usuario.Rol.ADMINISTRADOR)
            ));
            chartData.setTipo("bar");
            chartData.setTitulo("Distribución de Usuarios");
        }

        return ResponseEntity.ok(chartData);
    }

    private DashboardDTO.MetricCard crearMetrica(String titulo, Long valor, String icono, String color) {
        return DashboardDTO.MetricCard.builder()
                .titulo(titulo)
                .valor(valor)
                .icono(icono)
                .color(color)
                .crecimiento(0.0)
                .build();
    }
}