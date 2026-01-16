package com.citasmedicas.agendamiento.service;

import com.citasmedicas.agendamiento.entity.Cita;
import com.citasmedicas.agendamiento.entity.Pago;
import com.citasmedicas.agendamiento.repository.CitaRepository;
import com.citasmedicas.agendamiento.repository.PagoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PagoService {

    private final PagoRepository pagoRepository;
    private final CitaRepository citaRepository;

    // ===== CREAR PAGO =====
    @Transactional
    public Pago crearPago(Pago pago, Integer citaId) {
        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada con ID: " + citaId));

        // Verificar que la cita no tenga ya un pago
        if (pagoRepository.findByCitaIdCita(citaId).isPresent()) {
            throw new RuntimeException("La cita ya tiene un pago registrado");
        }

        pago.setCita(cita);
        pago.setEstado(Pago.Estado.PENDIENTE);
        pago.setFechaPago(LocalDateTime.now());

        return pagoRepository.save(pago);
    }

    // ===== OBTENER PAGOS =====
    public List<Pago> obtenerTodos() {
        return pagoRepository.findAll();
    }

    public Optional<Pago> obtenerPorId(Integer id) {
        return pagoRepository.findById(id);
    }

    public Optional<Pago> obtenerPorCitaId(Integer citaId) {
        return pagoRepository.findByCitaIdCita(citaId);
    }

    public List<Pago> obtenerPorEstado(Pago.Estado estado) {
        return pagoRepository.findByEstado(estado);
    }

    public List<Pago> obtenerPorMetodoPago(Pago.MetodoPago metodoPago) {
        return pagoRepository.findByMetodoPago(metodoPago);
    }

    public List<Pago> obtenerPorPacienteId(Integer pacienteId) {
        return pagoRepository.findByPacienteId(pacienteId);
    }

    public List<Pago> obtenerPorMedicoId(Integer medicoId) {
        return pagoRepository.findByMedicoId(medicoId);
    }

    // ===== ACTUALIZAR PAGO (CORREGIDO) =====
    @Transactional
    public Pago actualizarPago(Integer id, Pago detallesPago) {
        Pago pagoExistente = pagoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con ID: " + id));

        if (detallesPago.getMonto() != null) {
            pagoExistente.setMonto(detallesPago.getMonto());
        }
        if (detallesPago.getMetodoPago() != null) {
            pagoExistente.setMetodoPago(detallesPago.getMetodoPago());
        }
        if (detallesPago.getEstado() != null) {
            pagoExistente.setEstado(detallesPago.getEstado());
        }
        if (detallesPago.getReferenciaPago() != null) {
            pagoExistente.setReferenciaPago(detallesPago.getReferenciaPago());
        }
        if (detallesPago.getComprobanteUrl() != null) {
            pagoExistente.setComprobanteUrl(detallesPago.getComprobanteUrl());
        }

        // Si se marca como completado, registrar fecha de pago
        if (detallesPago.getEstado() == Pago.Estado.COMPLETADO && pagoExistente.getFechaPago() == null) {
            pagoExistente.setFechaPago(LocalDateTime.now());
        }

        return pagoRepository.save(pagoExistente);
    }

    // ===== PROCESAR PAGO =====
    @Transactional
    public Pago procesarPago(Integer id, String referenciaPago, String comprobanteUrl) {
        Pago pago = pagoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con ID: " + id));

        pago.setEstado(Pago.Estado.COMPLETADO);
        pago.setFechaPago(LocalDateTime.now());
        pago.setReferenciaPago(referenciaPago);
        pago.setComprobanteUrl(comprobanteUrl);

        return pagoRepository.save(pago);
    }

    // ===== ELIMINAR PAGO =====
    @Transactional
    public void eliminarPago(Integer id) {
        if (!pagoRepository.existsById(id)) {
            throw new RuntimeException("Pago no encontrado con ID: " + id);
        }
        pagoRepository.deleteById(id);
    }

    // ===== ESTADÍSTICAS =====
    public BigDecimal obtenerTotalRecaudado() {
        return pagoRepository.getTotalRecaudado();
    }

    public List<Object[]> obtenerTotalPorMetodoPago() {
        return pagoRepository.getTotalPorMetodoPago();
    }

    public List<Pago> obtenerPagosEntreFechas(LocalDateTime inicio, LocalDateTime fin) {
        return pagoRepository.findPagosEntreFechas(inicio, fin);
    }

    // ===== VALIDACIONES =====
    public boolean existePagoParaCita(Integer citaId) {
        return pagoRepository.findByCitaIdCita(citaId).isPresent();
    }
}