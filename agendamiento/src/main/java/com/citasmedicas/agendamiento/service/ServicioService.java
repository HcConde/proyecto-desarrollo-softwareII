package com.citasmedicas.agendamiento.service;

import com.citasmedicas.agendamiento.entity.Servicio;
import com.citasmedicas.agendamiento.repository.ServicioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ServicioService {

    private final ServicioRepository servicioRepository;

    // ===== CRUD BÁSICO =====
    @Transactional
    public Servicio crearServicio(Servicio servicio) {
        return servicioRepository.save(servicio);
    }

    public List<Servicio> obtenerTodos() {
        return servicioRepository.findAll();
    }

    public List<Servicio> obtenerDisponibles() {
        return servicioRepository.findByDisponibleTrue();
    }

    public Optional<Servicio> obtenerPorId(Integer id) {
        return servicioRepository.findById(id);
    }

    // CORREGIDO: Devuelve Servicio, no Optional<Servicio>
    @Transactional
    public Servicio actualizarServicio(Integer id, Servicio detallesServicio) {
        Servicio servicioExistente = servicioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado con ID: " + id));

        if (detallesServicio.getNombre() != null) {
            servicioExistente.setNombre(detallesServicio.getNombre());
        }
        if (detallesServicio.getDescripcion() != null) {
            servicioExistente.setDescripcion(detallesServicio.getDescripcion());
        }
        if (detallesServicio.getPrecio() != null) {
            servicioExistente.setPrecio(detallesServicio.getPrecio());
        }
        if (detallesServicio.getDuracionMinutos() != null) {
            servicioExistente.setDuracionMinutos(detallesServicio.getDuracionMinutos());
        }
        if (detallesServicio.getDisponible() != null) {
            servicioExistente.setDisponible(detallesServicio.getDisponible());
        }
        if (detallesServicio.getCategoria() != null) {
            servicioExistente.setCategoria(detallesServicio.getCategoria());
        }

        return servicioRepository.save(servicioExistente);
    }

    @Transactional
    public void eliminarServicio(Integer id) {
        if (!servicioRepository.existsById(id)) {
            throw new RuntimeException("Servicio no encontrado con ID: " + id);
        }
        servicioRepository.deleteById(id);
    }

    // ===== MÉTODOS ESPECÍFICOS =====
    public List<Servicio> obtenerPorCategoria(String categoria) {
        return servicioRepository.findByCategoria(categoria);
    }

    public List<Servicio> buscarPorNombre(String nombre) {
        return servicioRepository.findByNombreContainingIgnoreCase(nombre);
    }

    public List<Servicio> obtenerPorRangoPrecio(BigDecimal precioMin, BigDecimal precioMax) {
        return servicioRepository.findByPrecioBetween(precioMin, precioMax);
    }

    public List<Servicio> obtenerPorDuracion(Integer duracionMinutos) {
        return servicioRepository.findByDuracionMinutos(duracionMinutos);
    }

    public List<String> obtenerCategoriasUnicas() {
        return servicioRepository.findCategoriasUnicas();
    }

    public List<Servicio> obtenerRecientes() {
        return servicioRepository.findServiciosRecientes();
    }

    // ===== CAMBIAR DISPONIBILIDAD =====
    @Transactional
    public Servicio cambiarDisponibilidad(Integer id, boolean disponible) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado con ID: " + id));

        servicio.setDisponible(disponible);
        return servicioRepository.save(servicio);
    }
}