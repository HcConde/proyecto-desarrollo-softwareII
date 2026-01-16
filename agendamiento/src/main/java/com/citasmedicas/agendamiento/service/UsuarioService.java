package com.citasmedicas.agendamiento.service;

import com.citasmedicas.agendamiento.dto.AuthDTO;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.citasmedicas.agendamiento.entity.Usuario;
import com.citasmedicas.agendamiento.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    // ===== IMPLEMENTACIÓN DE UserDetailsService (CRÍTICO PARA LOGIN) =====
    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con correo: " + correo));
    }

    // ===== REGISTRO DE USUARIO =====
    @Transactional
    public Usuario registrarUsuario(AuthDTO.RegisterRequest request) {
        // Verificar si el correo ya existe
        if (usuarioRepository.existsByCorreo(request.getCorreo())) {
            throw new RuntimeException("El correo ya está registrado");
        }

        // Crear nuevo usuario como PACIENTE
        Usuario usuario = Usuario.builder()
                .nombre(request.getNombre())
                .apellido(request.getApellido())
                .correo(request.getCorreo())
                .password(passwordEncoder.encode(request.getPassword()))
                .telefono(request.getTelefono())
                .direccion(request.getDireccion())
                .rol(Usuario.Rol.PACIENTE) // Por defecto, paciente
                .build();

        return usuarioRepository.save(usuario);
    }

    public Usuario registrarMedico(AuthDTO.RegisterRequest request) {
        // Verificar si el correo ya existe
        if (usuarioRepository.existsByCorreo(request.getCorreo())) {
            throw new RuntimeException("El correo ya está registrado");
        }

        // Crear nuevo usuario como MÉDICO
        Usuario usuario = Usuario.builder()
                .nombre(request.getNombre())
                .apellido(request.getApellido())
                .correo(request.getCorreo())
                .password(passwordEncoder.encode(request.getPassword()))
                .telefono(request.getTelefono())
                .direccion(request.getDireccion())
                .rol(Usuario.Rol.MEDICO)
                .build();

        return usuarioRepository.save(usuario);
    }

    // ===== CRUD BÁSICO =====
    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> obtenerPorId(Integer id) {
        return usuarioRepository.findById(id);
    }

    public Optional<Usuario> obtenerPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo);
    }

    @Transactional
    public Usuario actualizarUsuario(Integer id, Usuario detallesUsuario) {
        return usuarioRepository.findById(id)
                .map(usuarioExistente -> {
                    // Actualizar campos básicos
                    usuarioExistente.setNombre(detallesUsuario.getNombre());
                    usuarioExistente.setApellido(detallesUsuario.getApellido());
                    usuarioExistente.setTelefono(detallesUsuario.getTelefono());
                    usuarioExistente.setDireccion(detallesUsuario.getDireccion());

                    // Actualizar contraseña si se proporciona
                    if (detallesUsuario.getPassword() != null && !detallesUsuario.getPassword().trim().isEmpty()) {
                        usuarioExistente.setPassword(passwordEncoder.encode(detallesUsuario.getPassword()));
                    }

                    return usuarioRepository.save(usuarioExistente);
                })
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));
    }

    @Transactional
    public void eliminarUsuario(Integer id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("Usuario no encontrado con ID: " + id);
        }
        usuarioRepository.deleteById(id);
    }

    // ===== MÉTODOS ESPECÍFICOS =====
    public boolean existePorCorreo(String correo) {
        return usuarioRepository.existsByCorreo(correo);
    }

    public List<Usuario> obtenerPorRol(Usuario.Rol rol) {
        return usuarioRepository.findByRol(rol);
    }

    public long contarPorRol(Usuario.Rol rol) {
        return usuarioRepository.countByRol(rol);
    }

    public List<Object[]> obtenerEstadisticasPorRol() {
        return usuarioRepository.countUsuariosPorRol();
    }

    public List<Usuario> buscarPorNombre(String nombre) {
        return usuarioRepository.findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(nombre, nombre);
    }

    // ===== MÉTODOS DE VALIDACIÓN =====
    public boolean validarCredenciales(String correo, String password) {
        return usuarioRepository.findByCorreo(correo)
                .map(usuario -> passwordEncoder.matches(password, usuario.getPassword()))
                .orElse(false);
    }
}