package com.citasmedicas.agendamiento.dto;

import com.citasmedicas.agendamiento.entity.Medico;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class MedicoDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank(message = "La especialidad es obligatoria")
        @Size(max = 100)
        private String especialidad;

        @NotBlank(message = "El número de licencia es obligatorio")
        @Size(max = 50)
        private String numeroLicencia;

        @Size(max = 100)
        private String horarioTrabajo;

        @Size(max = 50)
        private String consultorio;

        private String biografia;

        @NotNull(message = "El ID de usuario es obligatorio")
        private Integer usuarioId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        @Size(max = 100)
        private String especialidad;

        @Size(max = 50)
        private String numeroLicencia;

        @Size(max = 100)
        private String horarioTrabajo;

        @Size(max = 50)
        private String consultorio;

        private String biografia;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer id;
        private UsuarioDTO.BasicInfo usuario;
        private String especialidad;
        private String numeroLicencia;
        private String horarioTrabajo;
        private String consultorio;
        private String biografia;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static Response fromEntity(Medico medico) {
            return Response.builder()
                    .id(medico.getIdMedico())
                    .usuario(UsuarioDTO.BasicInfo.fromEntity(medico.getUsuario()))
                    .especialidad(medico.getEspecialidad())
                    .numeroLicencia(medico.getNumeroLicencia())
                    .horarioTrabajo(medico.getHorarioTrabajo())
                    .consultorio(medico.getConsultorio())
                    .biografia(medico.getBiografia())
                    .createdAt(medico.getCreatedAt())
                    .updatedAt(medico.getUpdatedAt())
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
        private String especialidad;
        private String telefono;

        public static BasicInfo fromEntity(Medico medico) {
            return BasicInfo.builder()
                    .id(medico.getIdMedico())
                    .nombreCompleto(medico.getUsuario().getNombreCompleto())
                    .especialidad(medico.getEspecialidad())
                    .telefono(medico.getUsuario().getTelefono())
                    .build();
        }
    }
}