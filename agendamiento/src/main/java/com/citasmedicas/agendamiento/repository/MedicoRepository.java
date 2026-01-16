package com.citasmedicas.agendamiento.repository;

import com.citasmedicas.agendamiento.entity.Medico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface MedicoRepository extends JpaRepository<Medico, Integer> {
    Optional<Medico> findByUsuarioIdUsuario(Integer idUsuario);
    List<Medico> findByEspecialidad(String especialidad);
    Optional<Medico> findByNumeroLicencia(String numeroLicencia);
    boolean existsByNumeroLicencia(String numeroLicencia);

    @Query("SELECT DISTINCT m.especialidad FROM Medico m WHERE m.especialidad IS NOT NULL ORDER BY m.especialidad")
    List<String> findEspecialidadesUnicas();

    @Query("SELECT m FROM Medico m JOIN m.usuario u WHERE " +
            "LOWER(u.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')) OR " +
            "LOWER(u.apellido) LIKE LOWER(CONCAT('%', :nombre, '%'))")
    List<Medico> buscarPorNombre(@Param("nombre") String nombre);
}