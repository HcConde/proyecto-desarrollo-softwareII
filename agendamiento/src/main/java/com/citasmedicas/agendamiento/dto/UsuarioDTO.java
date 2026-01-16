package com.citasmedicas.agendamiento.dto;

import com.citasmedicas.agendamiento.entity.Usuario;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class UsuarioDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 100)
        private String nombre;

        @NotBlank(message = "El apellido es obligatorio")
        @Size(min = 2, max = 100)
        private String apellido;

        @NotBlank(message = "El correo es obligatorio")
        @Email
        private String correo;

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6)
        private String password;

        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(regexp = "^[0-9]{10}$")
        private String telefono;

        @Size(max = 200)
        private String direccion;

        @NotBlank(message = "El rol es obligatorio")
        private String rol;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        @Size(min = 2, max = 100)
        private String nombre;

        @Size(min = 2, max = 100)
        private String apellido;

        @Email
        private String correo;

        @Pattern(regexp = "^[0-9]{10}$")
        private String telefono;

        @Size(max = 200)
        private String direccion;

        private String password;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer id;
        private String nombre;
        private String apellido;
        private String correo;
        private String telefono;
        private String direccion;
        private String rol;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private String nombreCompleto;
        private PacienteDTO.Response paciente;
        private MedicoDTO.Response medico;

        public static Response fromEntity(Usuario usuario) {
            ResponseBuilder builder = Response.builder()
                    .id(usuario.getIdUsuario())
                    .nombre(usuario.getNombre())
                    .apellido(usuario.getApellido())
                    .correo(usuario.getCorreo())
                    .telefono(usuario.getTelefono())
                    .direccion(usuario.getDireccion())
                    .rol(usuario.getRol().name())
                    .createdAt(usuario.getCreatedAt())
                    .updatedAt(usuario.getUpdatedAt())
                    .nombreCompleto(usuario.getNombreCompleto());

            if (usuario.getPaciente() != null) {
                builder.paciente(PacienteDTO.Response.fromEntity(usuario.getPaciente()));
            }

            if (usuario.getMedico() != null) {
                builder.medico(MedicoDTO.Response.fromEntity(usuario.getMedico()));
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
        private String nombreCompleto;
        private String correo;
        private String rol;

        public static BasicInfo fromEntity(Usuario usuario) {
            return BasicInfo.builder()
                    .id(usuario.getIdUsuario())
                    .nombreCompleto(usuario.getNombreCompleto())
                    .correo(usuario.getCorreo())
                    .rol(usuario.getRol().name())
                    .build();
        }
    }
}