package com.citasmedicas.agendamiento.dto;

import com.citasmedicas.agendamiento.entity.Cita;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class CitaDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotNull(message = "El ID del paciente es obligatorio")
        private Integer pacienteId;

        @NotNull(message = "El ID del médico es obligatorio")
        private Integer medicoId;

        @NotNull(message = "La fecha y hora son obligatorias")
        @Future(message = "La cita debe ser programada para el futuro")
        private LocalDateTime fechaHora;

        @NotBlank(message = "El motivo es obligatorio")
        @Size(max = 200)
        private String motivo;

        private String sintomas;

        @Min(value = 15, message = "La duración mínima es 15 minutos")
        @Max(value = 180, message = "La duración máxima es 180 minutos")
        private Integer duracionMinutos = 30;

        private String notas;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        @Future(message = "La cita debe ser programada para el futuro")
        private LocalDateTime fechaHora;

        @Size(max = 200)
        private String motivo;

        private String sintomas;

        @Min(value = 15)
        @Max(value = 180)
        private Integer duracionMinutos;

        private String estado;
        private String notas;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer id;
        private PacienteDTO.BasicInfo paciente;
        private MedicoDTO.BasicInfo medico;
        private LocalDateTime fechaHora;
        private LocalDateTime fechaHoraFin;
        private String motivo;
        private String sintomas;
        private Integer duracionMinutos;
        private String estado;
        private String notas;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private Boolean esHoy;
        private Boolean esFutura;
        private Boolean puedeCancelar;
        private PagoDTO.BasicInfo pago;

        public static Response fromEntity(Cita cita) {
            ResponseBuilder builder = Response.builder()
                    .id(cita.getIdCita())
                    .paciente(PacienteDTO.BasicInfo.fromEntity(cita.getPaciente()))
                    .medico(MedicoDTO.BasicInfo.fromEntity(cita.getMedico()))
                    .fechaHora(cita.getFechaHora())
                    .fechaHoraFin(cita.getFechaHoraFin())
                    .motivo(cita.getMotivo())
                    .sintomas(cita.getSintomas())
                    .duracionMinutos(cita.getDuracionMinutos())
                    .estado(cita.getEstado().name())
                    .notas(cita.getNotas())
                    .createdAt(cita.getCreatedAt())
                    .updatedAt(cita.getUpdatedAt())
                    .esHoy(cita.getFechaHora().toLocalDate().equals(LocalDateTime.now().toLocalDate()))
                    .esFutura(cita.getFechaHora().isAfter(LocalDateTime.now()))
                    .puedeCancelar(cita.estaDisponibleParaCancelar());

            if (cita.getPago() != null) {
                builder.pago(PagoDTO.BasicInfo.fromEntity(cita.getPago()));
            }

            return builder.build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BasicInfo {
        private Integer id;
        private String nombrePaciente;
        private String nombreMedico;
        private LocalDateTime fechaHora;
        private String estado;
        private String motivo;

        public static BasicInfo fromEntity(Cita cita) {
            return BasicInfo.builder()
                    .id(cita.getIdCita())
                    .nombrePaciente(cita.getPaciente().getUsuario().getNombreCompleto())
                    .nombreMedico(cita.getMedico().getUsuario().getNombreCompleto())
                    .fechaHora(cita.getFechaHora())
                    .estado(cita.getEstado().name())
                    .motivo(cita.getMotivo())
                    .build();
        }
    }
}