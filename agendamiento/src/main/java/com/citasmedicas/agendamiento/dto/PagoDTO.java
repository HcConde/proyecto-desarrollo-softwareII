package com.citasmedicas.agendamiento.dto;

import com.citasmedicas.agendamiento.entity.Pago;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PagoDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotNull(message = "El ID de la cita es obligatorio")
        private Integer citaId;

        @NotNull(message = "El monto es obligatorio")
        @DecimalMin(value = "0.0", inclusive = false, message = "El monto debe ser mayor a 0")
        @Digits(integer = 10, fraction = 2, message = "Formato de monto inválido")
        private BigDecimal monto;

        @NotBlank(message = "El método de pago es obligatorio")
        private String metodoPago;

        private String referenciaPago;
        private String comprobanteUrl;
    }

    // AÑADE ESTA CLASE - FALTANTE
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProcesarRequest {
        @NotBlank(message = "La referencia de pago es obligatoria")
        private String referenciaPago;

        private String comprobanteUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        @DecimalMin(value = "0.0", inclusive = false)
        @Digits(integer = 10, fraction = 2)
        private BigDecimal monto;

        private String metodoPago;
        private String estado;
        private String referenciaPago;
        private String comprobanteUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer id;
        private CitaDTO.BasicInfo cita;
        private BigDecimal monto;
        private String metodoPago;
        private String estado;
        private LocalDateTime fechaPago;
        private String referenciaPago;
        private String comprobanteUrl;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private Boolean esPagado;

        public static Response fromEntity(Pago pago) {
            return Response.builder()
                    .id(pago.getIdPago())
                    .cita(CitaDTO.BasicInfo.fromEntity(pago.getCita()))
                    .monto(pago.getMonto())
                    .metodoPago(pago.getMetodoPago().name())
                    .estado(pago.getEstado().name())
                    .fechaPago(pago.getFechaPago())
                    .referenciaPago(pago.getReferenciaPago())
                    .comprobanteUrl(pago.getComprobanteUrl())
                    .createdAt(pago.getCreatedAt())
                    .updatedAt(pago.getUpdatedAt())
                    .esPagado(pago.esPagado())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BasicInfo {
        private Integer id;
        private BigDecimal monto;
        private String metodoPago;
        private String estado;
        private LocalDateTime fechaPago;

        public static BasicInfo fromEntity(Pago pago) {
            return BasicInfo.builder()
                    .id(pago.getIdPago())
                    .monto(pago.getMonto())
                    .metodoPago(pago.getMetodoPago().name())
                    .estado(pago.getEstado().name())
                    .fechaPago(pago.getFechaPago())
                    .build();
        }
    }
}