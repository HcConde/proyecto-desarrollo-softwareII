package com.citasmedicas.agendamiento.dto;

import com.citasmedicas.agendamiento.entity.Usuario;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class AuthDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginRequest {
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Debe ser un correo válido")
        private String correo;

        @NotBlank(message = "La contraseña es obligatoria")
        private String password;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RegisterRequest {
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
        private String nombre;

        @NotBlank(message = "El apellido es obligatorio")
        @Size(min = 2, max = 100, message = "El apellido debe tener entre 2 y 100 caracteres")
        private String apellido;

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Debe ser un correo válido")
        private String correo;

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
        private String password;

        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(regexp = "^[0-9]{10}$", message = "El teléfono debe tener 10 dígitos")
        private String telefono;

        @Size(max = 200, message = "La dirección no puede exceder los 200 caracteres")
        private String direccion;

        private String rol;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AuthResponse {
        private String token;
        private String tipoToken = "Bearer";
        private UsuarioResponse usuario;
        private LocalDateTime expiracion;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class UsuarioResponse {
            private Integer id;
            private String nombre;
            private String apellido;
            private String correo;
            private String telefono;
            private String direccion;
            private String rol;
            private String nombreCompleto;

            public static UsuarioResponse fromEntity(Usuario usuario) {
                return UsuarioResponse.builder()
                        .id(usuario.getIdUsuario())
                        .nombre(usuario.getNombre())
                        .apellido(usuario.getApellido())
                        .correo(usuario.getCorreo())
                        .telefono(usuario.getTelefono())
                        .direccion(usuario.getDireccion())
                        .rol(usuario.getRol().name())
                        .nombreCompleto(usuario.getNombreCompleto())
                        .build();
            }
        }

        public static AuthResponse fromTokenAndUsuario(String token, Usuario usuario) {
            return AuthResponse.builder()
                    .token(token)
                    .usuario(UsuarioResponse.fromEntity(usuario))
                    .expiracion(LocalDateTime.now().plusHours(24))
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChangePasswordRequest {
        @NotBlank(message = "La contraseña actual es obligatoria")
        private String currentPassword;

        @NotBlank(message = "La nueva contraseña es obligatoria")
        @Size(min = 6, message = "La nueva contraseña debe tener al menos 6 caracteres")
        private String newPassword;

        @NotBlank(message = "La confirmación de contraseña es obligatoria")
        private String confirmPassword;
    }
}