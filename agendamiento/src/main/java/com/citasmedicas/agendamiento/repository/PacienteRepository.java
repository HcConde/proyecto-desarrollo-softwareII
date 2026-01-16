package com.citasmedicas.agendamiento.repository;

import com.citasmedicas.agendamiento.entity.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface PacienteRepository extends JpaRepository<Paciente, Integer> {
    Optional<Paciente> findByUsuarioIdUsuario(Integer idUsuario);
    List<Paciente> findByGenero(Paciente.Genero genero);
    long countByGenero(Paciente.Genero genero);
    List<Paciente> findByAlergiasContainingIgnoreCase(String alergia);
    List<Paciente> findByTipoSangre(String tipoSangre);

    @Query("SELECT p FROM Paciente p JOIN p.usuario u WHERE " +
            "LOWER(u.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')) OR " +
            "LOWER(u.apellido) LIKE LOWER(CONCAT('%', :nombre, '%'))")
    List<Paciente> buscarPorNombre(@Param("nombre") String nombre);

    @Query("SELECT p FROM Paciente p WHERE YEAR(CURRENT_DATE) - YEAR(p.fechaNacimiento) >= :edad")
    List<Paciente> findPacientesMayoresDe(@Param("edad") int edad);
}