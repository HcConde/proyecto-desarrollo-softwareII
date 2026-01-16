package com.citasmedicas.agendamiento.dto;

import com.citasmedicas.agendamiento.entity.Servicio;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ServicioDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150)
        private String nombre;

        @NotBlank(message = "La descripción es obligatoria")
        private String descripcion;

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor a 0")
        @Digits(integer = 10, fraction = 2, message = "Formato de precio inválido")
        private BigDecimal precio;

        @Min(value = 15, message = "La duración mínima es 15 minutos")
        @Max(value = 180, message = "La duración máxima es 180 minutos")
        private Integer duracionMinutos = 30;

        private Boolean disponible = true;

        @Size(max = 50)
        private String categoria;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        @Size(max = 150)
        private String nombre;

        private String descripcion;

        @DecimalMin(value = "0.0", inclusive = false)
        @Digits(integer = 10, fraction = 2)
        private BigDecimal precio;

        @Min(value = 15)
        @Max(value = 180)
        private Integer duracionMinutos;

        private Boolean disponible;
        private String categoria;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer id;
        private String nombre;
        private String descripcion;
        private BigDecimal precio;
        private Integer duracionMinutos;
        private Boolean disponible;
        private String categoria;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static Response fromEntity(Servicio servicio) {
            return Response.builder()
                    .id(servicio.getIdServicio())
                    .nombre(servicio.getNombre())
                    .descripcion(servicio.getDescripcion())
                    .precio(servicio.getPrecio())
                    .duracionMinutos(servicio.getDuracionMinutos())
                    .disponible(servicio.getDisponible())
                    .categoria(servicio.getCategoria())
                    .createdAt(servicio.getCreatedAt())
                    .updatedAt(servicio.getUpdatedAt())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BasicInfo {
        private Integer id;
        private String nombre;
        private BigDecimal precio;
        private Integer duracionMinutos;
        private String categoria;

        public static BasicInfo fromEntity(Servicio servicio) {
            return BasicInfo.builder()
                    .id(servicio.getIdServicio())
                    .nombre(servicio.getNombre())
                    .precio(servicio.getPrecio())
                    .duracionMinutos(servicio.getDuracionMinutos())
                    .categoria(servicio.getCategoria())
                    .build();
        }
    }
}