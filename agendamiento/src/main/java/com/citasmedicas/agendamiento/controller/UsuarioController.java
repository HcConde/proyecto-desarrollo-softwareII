package com.citasmedicas.agendamiento.controller;

import com.citasmedicas.agendamiento.dto.UsuarioDTO;
import com.citasmedicas.agendamiento.entity.Usuario;
import com.citasmedicas.agendamiento.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Gestión de usuarios del sistema")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @Operation(summary = "Obtener todos los usuarios", description = "Solo para administradores")
    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<UsuarioDTO.Response>> getAllUsuarios() {
        List<UsuarioDTO.Response> usuarios = usuarioService.obtenerTodos()
                .stream()
                .map(UsuarioDTO.Response::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(usuarios);
    }

    @Operation(summary = "Obtener usuario por ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') or @securityService.isOwner(#id)")
    public ResponseEntity<UsuarioDTO.Response> getUsuarioById(@PathVariable Integer id) {
        return usuarioService.obtenerPorId(id)
                .map(UsuarioDTO.Response::fromEntity)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Obtener usuario actual (perfil)")
    @GetMapping("/me")
    public ResponseEntity<UsuarioDTO.Response> getCurrentUser() {
        // Obtener el usuario actual del contexto de seguridad
        // Esto necesita implementación en SecurityService
        // Por ahora, devolveremos un ejemplo
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @Operation(summary = "Actualizar usuario")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') or @securityService.isOwner(#id)")
    public ResponseEntity<UsuarioDTO.Response> updateUsuario(
            @PathVariable Integer id,
            @Valid @RequestBody UsuarioDTO.UpdateRequest request) {

        try {
            // Convertir DTO a entidad
            Usuario usuario = Usuario.builder()
                    .nombre(request.getNombre())
                    .apellido(request.getApellido())
                    .correo(request.getCorreo())
                    .telefono(request.getTelefono())
                    .direccion(request.getDireccion())
                    .password(request.getPassword()) // Se encriptará en el servicio
                    .build();

            Usuario usuarioActualizado = usuarioService.actualizarUsuario(id, usuario);
            return ResponseEntity.ok(UsuarioDTO.Response.fromEntity(usuarioActualizado));

        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Eliminar usuario", description = "Solo para administradores")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> deleteUsuario(@PathVariable Integer id) {
        try {
            usuarioService.eliminarUsuario(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Buscar usuarios por nombre")
    @GetMapping("/buscar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<UsuarioDTO.BasicInfo>> searchUsuarios(@RequestParam String nombre) {
        // Este método necesita implementación en UsuarioService
        // Por ahora, retornamos lista vacía
        return ResponseEntity.ok(List.of());
    }
}