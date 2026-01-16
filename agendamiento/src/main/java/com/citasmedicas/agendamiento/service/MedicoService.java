package com.citasmedicas.agendamiento.service;

import com.citasmedicas.agendamiento.entity.Medico;
import com.citasmedicas.agendamiento.entity.Usuario;
import com.citasmedicas.agendamiento.repository.MedicoRepository;
import com.citasmedicas.agendamiento.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MedicoService {

    private final MedicoRepository medicoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public Medico crearMedico(Medico medico, Integer usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + usuarioId));

        if (medicoRepository.findByUsuarioIdUsuario(usuarioId).isPresent()) {
            throw new RuntimeException("El usuario ya está registrado como médico");
        }

        if (medico.getNumeroLicencia() != null &&
                medicoRepository.existsByNumeroLicencia(medico.getNumeroLicencia())) {
            throw new RuntimeException("El número de licencia ya está registrado");
        }

        medico.setUsuario(usuario);
        return medicoRepository.save(medico);
    }

    public List<Medico> obtenerTodos() {
        return medicoRepository.findAll();
    }

    public Optional<Medico> obtenerPorId(Integer id) {
        return medicoRepository.findById(id);
    }

    public Optional<Medico> obtenerPorUsuarioId(Integer usuarioId) {
        return medicoRepository.findByUsuarioIdUsuario(usuarioId);
    }

    public List<Medico> obtenerPorEspecialidad(String especialidad) {
        return medicoRepository.findByEspecialidad(especialidad);
    }

    public List<Medico> obtenerMedicosDisponibles() {
        return medicoRepository.findAll();
    }

    public List<String> obtenerEspecialidadesUnicas() {
        return medicoRepository.findEspecialidadesUnicas();
    }

    public List<Medico> buscarPorNombre(String nombre) {
        return medicoRepository.buscarPorNombre(nombre);
    }

    public List<Medico> buscarPorEspecialidadYNombre(String especialidad, String nombre) {
        List<Medico> medicos = medicoRepository.findByEspecialidad(especialidad);
        return medicos.stream()
                .filter(m -> m.getNombreCompleto().toLowerCase().contains(nombre.toLowerCase()))
                .toList();
    }

    @Transactional
    public Optional<Medico> actualizarMedico(Integer id, Medico detallesMedico) {
        return medicoRepository.findById(id)
                .map(medicoExistente -> {
                    if (detallesMedico.getEspecialidad() != null) {
                        medicoExistente.setEspecialidad(detallesMedico.getEspecialidad());
                    }
                    if (detallesMedico.getNumeroLicencia() != null) {
                        medicoExistente.setNumeroLicencia(detallesMedico.getNumeroLicencia());
                    }
                    if (detallesMedico.getHorarioTrabajo() != null) {
                        medicoExistente.setHorarioTrabajo(detallesMedico.getHorarioTrabajo());
                    }
                    if (detallesMedico.getConsultorio() != null) {
                        medicoExistente.setConsultorio(detallesMedico.getConsultorio());
                    }
                    if (detallesMedico.getBiografia() != null) {
                        medicoExistente.setBiografia(detallesMedico.getBiografia());
                    }
                    return medicoRepository.save(medicoExistente);
                });
    }

    @Transactional
    public void eliminarMedico(Integer id) {
        if (!medicoRepository.existsById(id)) {
            throw new RuntimeException("Médico no encontrado con ID: " + id);
        }
        medicoRepository.deleteById(id);
    }

    public boolean existePorNumeroLicencia(String licencia) {
        return medicoRepository.existsByNumeroLicencia(licencia);
    }
}