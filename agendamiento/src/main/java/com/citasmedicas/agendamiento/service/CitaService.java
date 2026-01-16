package com.citasmedicas.agendamiento.service;

import com.citasmedicas.agendamiento.entity.Cita;
import com.citasmedicas.agendamiento.entity.Medico;
import com.citasmedicas.agendamiento.entity.Paciente;
import com.citasmedicas.agendamiento.repository.CitaRepository;
import com.citasmedicas.agendamiento.repository.MedicoRepository;
import com.citasmedicas.agendamiento.repository.PacienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CitaService {

    private final CitaRepository citaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;

    // ===== CREAR CITA (CON VALIDACIONES) =====
    @Transactional
    public Cita crearCita(Cita cita, Integer pacienteId, Integer medicoId) {
        // Validar que paciente existe
        Paciente paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new RuntimeException("Paciente no encontrado con ID: " + pacienteId));

        // Validar que médico existe
        Medico medico = medicoRepository.findById(medicoId)
                .orElseThrow(() -> new RuntimeException("Médico no encontrado con ID: " + medicoId));

        // Validar disponibilidad del médico
        if (citaRepository.existsCitaEnHorario(medicoId, cita.getFechaHora())) {
            throw new RuntimeException("El médico ya tiene una cita programada en ese horario");
        }

        // Validar que la cita no sea en el pasado
        if (cita.getFechaHora().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("No se pueden crear citas en el pasado");
        }

        // Validar horario laboral (ejemplo básico)
        if (!esHorarioLaboralValido(cita.getFechaHora(), medico.getHorarioTrabajo())) {
            throw new RuntimeException("El horario seleccionado no está dentro del horario laboral del médico");
        }

        // Configurar la cita
        cita.setPaciente(paciente);
        cita.setMedico(medico);
        cita.setEstado(Cita.Estado.PENDIENTE);

        return citaRepository.save(cita);
    }

    // ===== OBTENER CITAS =====
    public List<Cita> obtenerTodas() {
        return citaRepository.findAll();
    }

    public Optional<Cita> obtenerPorId(Integer id) {
        return citaRepository.findById(id);
    }

    public List<Cita> obtenerPorPaciente(Integer pacienteId) {
        return citaRepository.findByPacienteIdPaciente(pacienteId);
    }

    public List<Cita> obtenerPorMedico(Integer medicoId) {
        return citaRepository.findByMedicoIdMedico(medicoId);
    }

    public List<Cita> obtenerPorEstado(Cita.Estado estado) {
        return citaRepository.findByEstado(estado);
    }

    public List<Cita> obtenerCitasHoy() {
        return citaRepository.findCitasHoy();
    }

    public List<Cita> obtenerCitasEstaSemana() {
        return citaRepository.findCitasEstaSemana();
    }

    public List<Cita> obtenerCitasFuturasPorPaciente(Integer pacienteId) {
        return citaRepository.findCitasFuturasByPaciente(pacienteId);
    }

    public List<Cita> obtenerCitasPorMedicoYFecha(Integer medicoId, LocalDate fecha) {
        return citaRepository.findByMedicoAndFecha(medicoId, fecha);
    }

    public List<LocalDateTime> obtenerHorariosOcupados(Integer medicoId, LocalDate fecha) {
        return citaRepository.findHorariosOcupadosByMedicoAndFecha(medicoId, fecha);
    }

    // ===== ACTUALIZAR CITA =====
    @Transactional
    public Cita actualizarCita(Integer id, Cita detallesCita) {
        return citaRepository.findById(id)
                .map(citaExistente -> {
                    if (detallesCita.getFechaHora() != null) {
                        citaExistente.setFechaHora(detallesCita.getFechaHora());
                    }
                    if (detallesCita.getMotivo() != null) {
                        citaExistente.setMotivo(detallesCita.getMotivo());
                    }
                    if (detallesCita.getSintomas() != null) {
                        citaExistente.setSintomas(detallesCita.getSintomas());
                    }
                    if (detallesCita.getDuracionMinutos() != null) {
                        citaExistente.setDuracionMinutos(detallesCita.getDuracionMinutos());
                    }
                    if (detallesCita.getEstado() != null) {
                        citaExistente.setEstado(detallesCita.getEstado());
                    }
                    if (detallesCita.getNotas() != null) {
                        citaExistente.setNotas(detallesCita.getNotas());
                    }

                    return citaRepository.save(citaExistente);
                })
                .orElseThrow(() -> new RuntimeException("Cita no encontrada con ID: " + id));
    }

    // ===== CAMBIAR ESTADO =====
    @Transactional
    public Cita confirmarCita(Integer id) {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada con ID: " + id));

        if (cita.getEstado() == Cita.Estado.PENDIENTE) {
            cita.setEstado(Cita.Estado.CONFIRMADA);
            return citaRepository.save(cita);
        }

        throw new RuntimeException("Solo se pueden confirmar citas pendientes");
    }

    @Transactional
    public Cita cancelarCita(Integer id) {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada con ID: " + id));

        if (cita.estaDisponibleParaCancelar()) {
            cita.setEstado(Cita.Estado.CANCELADA);
            return citaRepository.save(cita);
        }

        throw new RuntimeException("No se puede cancelar la cita en su estado actual");
    }

    @Transactional
    public Cita completarCita(Integer id) {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada con ID: " + id));

        if (cita.getEstado() == Cita.Estado.CONFIRMADA) {
            cita.setEstado(Cita.Estado.COMPLETADA);
            return citaRepository.save(cita);
        }

        throw new RuntimeException("Solo se pueden completar citas confirmadas");
    }

    // ===== ELIMINAR CITA =====
    @Transactional
    public void eliminarCita(Integer id) {
        if (!citaRepository.existsById(id)) {
            throw new RuntimeException("Cita no encontrada con ID: " + id);
        }
        citaRepository.deleteById(id);
    }

    // ===== ESTADÍSTICAS =====
    public long contarCitasHoy() {
        return citaRepository.countCitasHoy();
    }

    public long contarCitasPendientes() {
        return citaRepository.countCitasPendientes();
    }

    public long contarCitasPorEstado(Cita.Estado estado) {
        return citaRepository.countByEstado(estado);
    }

    // ===== VALIDACIONES DE NEGOCIO =====
    private boolean esHorarioLaboralValido(LocalDateTime fechaHora, String horarioTrabajo) {
        // Implementación básica - puedes mejorar según tu lógica
        int hora = fechaHora.getHour();
        return hora >= 8 && hora <= 18; // 8 AM - 6 PM
    }

    public boolean verificarDisponibilidad(Integer medicoId, LocalDateTime fechaHora) {
        return !citaRepository.existsCitaEnHorario(medicoId, fechaHora);
    }
}