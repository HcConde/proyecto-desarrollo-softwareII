package com.citasmedicas.agendamiento.dto;

import com.citasmedicas.agendamiento.entity.Paciente;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PacienteDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotNull(message = "La fecha de nacimiento es obligatoria")
        @Past(message = "La fecha de nacimiento debe ser en el pasado")
        private LocalDate fechaNacimiento;

        @NotBlank(message = "El género es obligatorio")
        private String genero;

        @Size(max = 5)
        private String tipoSangre;

        private String alergias;
        private String antecedentes;

        @NotNull(message = "El ID de usuario es obligatorio")
        private Integer usuarioId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        @Past(message = "La fecha de nacimiento debe ser en el pasado")
        private LocalDate fechaNacimiento;

        private String genero;
        private String tipoSangre;
        private String alergias;
        private String antecedentes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer id;
        private UsuarioDTO.BasicInfo usuario;
        private LocalDate fechaNacimiento;
        private Integer edad;
        private String genero;
        private String tipoSangre;
        private String alergias;
        private String antecedentes;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static Response fromEntity(Paciente paciente) {
            return Response.builder()
                    .id(paciente.getIdPaciente())
                    .usuario(UsuarioDTO.BasicInfo.fromEntity(paciente.getUsuario()))
                    .fechaNacimiento(paciente.getFechaNacimiento())
                    .edad(paciente.getEdad())
                    .genero(paciente.getGenero().name())
                    .tipoSangre(paciente.getTipoSangre())
                    .alergias(paciente.getAlergias())
                    .antecedentes(paciente.getAntecedentes())
                    .createdAt(paciente.getCreatedAt())
                    .updatedAt(paciente.getUpdatedAt())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BasicInfo {
        private Integer id;
        private String nombreCompleto;
        private String telefono;
        private Integer edad;
        private String genero;

        public static BasicInfo fromEntity(Paciente paciente) {
            return BasicInfo.builder()
                    .id(paciente.getIdPaciente())
                    .nombreCompleto(paciente.getUsuario().getNombreCompleto())
                    .telefono(paciente.getUsuario().getTelefono())
                    .edad(paciente.getEdad())
                    .genero(paciente.getGenero().name())
                    .build();
        }
    }
}