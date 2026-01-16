package com.citasmedicas.agendamiento.service;

import com.citasmedicas.agendamiento.entity.Cita;
import com.citasmedicas.agendamiento.entity.Paciente;
import com.citasmedicas.agendamiento.entity.Usuario;
import com.citasmedicas.agendamiento.repository.CitaRepository;
import com.citasmedicas.agendamiento.repository.PacienteRepository;
import com.citasmedicas.agendamiento.repository.PagoRepository;
import com.citasmedicas.agendamiento.repository.UsuarioRepository;
import com.citasmedicas.agendamiento.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SecurityService {

    private final UsuarioRepository usuarioRepository;
    private final PacienteRepository pacienteRepository;
    private final CitaRepository citaRepository;
    private final PagoRepository pagoRepository;
    private final JwtService jwtService;

    public boolean isOwner(Integer userId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = auth.getName();

        return usuarioRepository.findByCorreo(currentUsername)
                .map(usuario -> usuario.getIdUsuario().equals(userId))
                .orElse(false);
    }

    public boolean isPacienteOwner(Integer pacienteId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = auth.getName();

        return usuarioRepository.findByCorreo(currentUsername)
                .flatMap(usuario -> pacienteRepository.findByUsuarioIdUsuario(usuario.getIdUsuario()))
                .map(paciente -> paciente.getIdPaciente().equals(pacienteId))
                .orElse(false);
    }

    public boolean isUserOwner(Integer userId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = auth.getName();

        return usuarioRepository.findByCorreo(currentUsername)
                .map(usuario -> usuario.getIdUsuario().equals(userId))
                .orElse(false);
    }

    public boolean isCitaOwner(Integer citaId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = auth.getName();

        return usuarioRepository.findByCorreo(currentUsername)
                .flatMap(usuario -> pacienteRepository.findByUsuarioIdUsuario(usuario.getIdUsuario()))
                .flatMap(paciente -> citaRepository.findById(citaId)
                        .filter(cita -> cita.getPaciente().getIdPaciente().equals(paciente.getIdPaciente())))
                .isPresent();
    }

    public boolean isMedicoOwner(Integer medicoId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = auth.getName();

        return usuarioRepository.findByCorreo(currentUsername)
                .flatMap(usuario -> usuario.getMedico() != null ?
                        java.util.Optional.of(usuario.getMedico()) : java.util.Optional.empty())
                .map(medico -> medico.getIdMedico().equals(medicoId))
                .orElse(false);
    }

    public boolean isPagoOwner(Integer pagoId) {
        // Implementar lógica similar
        return false;
    }

    public boolean isCitaPagoOwner(Integer citaId) {
        // Implementar lógica similar
        return false;
    }
}