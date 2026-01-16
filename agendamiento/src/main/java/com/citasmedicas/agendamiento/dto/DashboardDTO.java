package com.citasmedicas.agendamiento.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDTO {

    // Estadísticas generales
    private Long totalUsuarios;
    private Long totalPacientes;
    private Long totalMedicos;
    private Long totalCitasHoy;
    private Long totalCitasPendientes;
    private Long totalCitasEstaSemana;

    // Estadísticas financieras
    private BigDecimal totalRecaudado;
    private BigDecimal promedioPago;
    private Map<String, BigDecimal> ingresosPorMetodoPago;

    // Distribución por estado
    private Map<String, Long> citasPorEstado;
    private Map<String, Long> usuariosPorRol;

    // Listas recientes
    private List<CitaDTO.BasicInfo> citasRecientes;
    private List<PagoDTO.BasicInfo> pagosRecientes;
    private List<UsuarioDTO.BasicInfo> usuariosRecientes;

    // Métricas de crecimiento
    private Double crecimientoUsuarios;
    private Double crecimientoCitas;
    private Double crecimientoIngresos;

    // Disponibilidad
    private List<EspecialidadDTO> especialidadesDisponibles;
    private List<CategoriaDTO> categoriasServicios;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MetricCard {
        private String titulo;
        private Long valor;
        private String icono;
        private String color;
        private Double crecimiento;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChartData {
        private List<String> labels;
        private List<Long> valores;
        private String tipo; // bar, line, pie
        private String titulo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EspecialidadDTO {
        private String nombre;
        private Long cantidadMedicos;

        public static EspecialidadDTO fromString(String nombre, long cantidad) {
            return EspecialidadDTO.builder()
                    .nombre(nombre)
                    .cantidadMedicos(cantidad)
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoriaDTO {
        private String nombre;
        private Long cantidadServicios;
    }
}