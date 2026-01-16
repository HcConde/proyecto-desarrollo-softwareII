package com.citasmedicas.agendamiento.service;

import com.citasmedicas.agendamiento.dto.AuthDTO;
import com.citasmedicas.agendamiento.entity.Usuario;
import com.citasmedicas.agendamiento.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioService usuarioService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthDTO.AuthResponse login(AuthDTO.LoginRequest request) {
        try {
            // 1. Autenticar
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getCorreo(),
                            request.getPassword()
                    )
            );

            // 2. Obtener usuario
            Usuario usuario = (Usuario) authentication.getPrincipal();

            // 3. Generar token
            String token = jwtService.generateToken(usuario);

            // 4. Retornar respuesta
            return AuthDTO.AuthResponse.fromTokenAndUsuario(token, usuario);

        } catch (Exception e) {
            throw new RuntimeException("Error en login: " + e.getMessage());
        }
    }

    public AuthDTO.AuthResponse registerPaciente(AuthDTO.RegisterRequest request) {
        try {
            // 1. Registrar usuario como paciente
            Usuario usuario = usuarioService.registrarUsuario(request);

            // 2. Generar token
            String token = jwtService.generateToken(usuario);

            // 3. Retornar respuesta
            return AuthDTO.AuthResponse.fromTokenAndUsuario(token, usuario);

        } catch (Exception e) {
            throw new RuntimeException("Error en registro de paciente: " + e.getMessage());
        }
    }

    public AuthDTO.AuthResponse registerMedico(AuthDTO.RegisterRequest request) {
        try {
            // 1. Registrar usuario como médico
            Usuario usuario = usuarioService.registrarMedico(request);

            // 2. Generar token
            String token = jwtService.generateToken(usuario);

            // 3. Retornar respuesta
            return AuthDTO.AuthResponse.fromTokenAndUsuario(token, usuario);

        } catch (Exception e) {
            throw new RuntimeException("Error en registro de médico: " + e.getMessage());
        }
    }
}