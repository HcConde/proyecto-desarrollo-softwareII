package com.citasmedicas.agendamiento.repository;

import com.citasmedicas.agendamiento.entity.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface ServicioRepository extends JpaRepository<Servicio, Integer> {
    List<Servicio> findByCategoria(String categoria);
    List<Servicio> findByDisponibleTrue();
    List<Servicio> findByPrecioBetween(BigDecimal precioMin, BigDecimal precioMax);
    List<Servicio> findByNombreContainingIgnoreCase(String nombre);
    List<Servicio> findByDuracionMinutos(Integer duracionMinutos);

    @Query("SELECT DISTINCT s.categoria FROM Servicio s WHERE s.categoria IS NOT NULL ORDER BY s.categoria")
    List<String> findCategoriasUnicas();

    @Query("SELECT s FROM Servicio s ORDER BY s.createdAt DESC LIMIT 10")
    List<Servicio> findServiciosRecientes();
}