package com.citasmedicas.agendamiento.service;

import com.citasmedicas.agendamiento.entity.Paciente;
import com.citasmedicas.agendamiento.entity.Usuario;
import com.citasmedicas.agendamiento.repository.PacienteRepository;
import com.citasmedicas.agendamiento.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public Paciente crearPaciente(Paciente paciente, Integer usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + usuarioId));

        if (pacienteRepository.findByUsuarioIdUsuario(usuarioId).isPresent()) {
            throw new RuntimeException("El usuario ya está registrado como paciente");
        }

        paciente.setUsuario(usuario);
        return pacienteRepository.save(paciente);
    }

    public List<Paciente> obtenerTodos() {
        return pacienteRepository.findAll();
    }

    public Optional<Paciente> obtenerPorId(Integer id) {
        return pacienteRepository.findById(id);
    }

    public Optional<Paciente> obtenerPorUsuarioId(Integer usuarioId) {
        return pacienteRepository.findByUsuarioIdUsuario(usuarioId);
    }

    @Transactional
    public Optional<Paciente> actualizarPaciente(Integer id, Paciente detallesPaciente) {
        return pacienteRepository.findById(id)
                .map(pacienteExistente -> {
                    if (detallesPaciente.getFechaNacimiento() != null) {
                        pacienteExistente.setFechaNacimiento(detallesPaciente.getFechaNacimiento());
                    }
                    if (detallesPaciente.getGenero() != null) {
                        pacienteExistente.setGenero(detallesPaciente.getGenero());
                    }
                    if (detallesPaciente.getTipoSangre() != null) {
                        pacienteExistente.setTipoSangre(detallesPaciente.getTipoSangre());
                    }
                    if (detallesPaciente.getAlergias() != null) {
                        pacienteExistente.setAlergias(detallesPaciente.getAlergias());
                    }
                    if (detallesPaciente.getAntecedentes() != null) {
                        pacienteExistente.setAntecedentes(detallesPaciente.getAntecedentes());
                    }
                    return pacienteRepository.save(pacienteExistente);
                });
    }

    @Transactional
    public void eliminarPaciente(Integer id) {
        if (!pacienteRepository.existsById(id)) {
            throw new RuntimeException("Paciente no encontrado con ID: " + id);
        }
        pacienteRepository.deleteById(id);
    }

    public List<Paciente> buscarPorNombre(String nombre) {
        return pacienteRepository.buscarPorNombre(nombre);
    }

    public List<Paciente> obtenerPorGenero(Paciente.Genero genero) {
        return pacienteRepository.findByGenero(genero);
    }

    public long contarPorGenero(Paciente.Genero genero) {
        return pacienteRepository.countByGenero(genero);
    }

    public List<Paciente> obtenerMayoresDe(int edad) {
        return pacienteRepository.findPacientesMayoresDe(edad);
    }
}