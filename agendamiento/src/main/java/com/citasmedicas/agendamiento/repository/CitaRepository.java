package com.citasmedicas.agendamiento.repository;

import com.citasmedicas.agendamiento.entity.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Integer> {
    List<Cita> findByPacienteIdPaciente(Integer idPaciente);
    List<Cita> findByPacienteIdPacienteAndEstado(Integer idPaciente, Cita.Estado estado);
    List<Cita> findByMedicoIdMedico(Integer idMedico);
    List<Cita> findByMedicoIdMedicoAndEstado(Integer idMedico, Cita.Estado estado);
    List<Cita> findByEstado(Cita.Estado estado);
    long countByEstado(Cita.Estado estado);

    @Query("SELECT c FROM Cita c WHERE c.paciente.idPaciente = :idPaciente AND c.fechaHora > CURRENT_TIMESTAMP")
    List<Cita> findCitasFuturasByPaciente(@Param("idPaciente") Integer idPaciente);

    @Query("SELECT c FROM Cita c WHERE c.medico.idMedico = :idMedico AND DATE(c.fechaHora) = :fecha")
    List<Cita> findByMedicoAndFecha(@Param("idMedico") Integer idMedico, @Param("fecha") LocalDate fecha);

    @Query("SELECT c.fechaHora FROM Cita c WHERE c.medico.idMedico = :idMedico AND DATE(c.fechaHora) = :fecha AND c.estado NOT IN ('CANCELADA', 'NO_ASISTIO')")
    List<LocalDateTime> findHorariosOcupadosByMedicoAndFecha(@Param("idMedico") Integer idMedico, @Param("fecha") LocalDate fecha);

    @Query("SELECT c FROM Cita c WHERE c.fechaHora BETWEEN :inicio AND :fin ORDER BY c.fechaHora")
    List<Cita> findCitasEntreFechas(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("SELECT c FROM Cita c WHERE DATE(c.fechaHora) = CURRENT_DATE")
    List<Cita> findCitasHoy();

    @Query("SELECT c FROM Cita c WHERE c.fechaHora BETWEEN CURRENT_DATE AND CURRENT_DATE + 7 DAY")
    List<Cita> findCitasEstaSemana();

    @Query("SELECT COUNT(c) FROM Cita c WHERE DATE(c.fechaHora) = CURRENT_DATE")
    long countCitasHoy();

    @Query("SELECT COUNT(c) FROM Cita c WHERE c.estado = 'PENDIENTE'")
    long countCitasPendientes();

    @Query("SELECT COUNT(c) > 0 FROM Cita c WHERE " +
            "c.medico.idMedico = :idMedico AND " +
            "c.fechaHora = :fechaHora AND " +
            "c.estado NOT IN ('CANCELADA', 'NO_ASISTIO')")
    boolean existsCitaEnHorario(@Param("idMedico") Integer idMedico, @Param("fechaHora") LocalDateTime fechaHora);
}