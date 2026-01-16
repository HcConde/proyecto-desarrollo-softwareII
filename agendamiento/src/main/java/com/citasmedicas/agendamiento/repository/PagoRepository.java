package com.citasmedicas.agendamiento.repository;

import com.citasmedicas.agendamiento.entity.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PagoRepository extends JpaRepository<Pago, Integer> {
    Optional<Pago> findByCitaIdCita(Integer idCita);
    List<Pago> findByEstado(Pago.Estado estado);
    List<Pago> findByMetodoPago(Pago.MetodoPago metodoPago);

    @Query("SELECT p FROM Pago p JOIN p.cita c JOIN c.paciente pa WHERE pa.idPaciente = :idPaciente")
    List<Pago> findByPacienteId(@Param("idPaciente") Integer idPaciente);

    @Query("SELECT p FROM Pago p JOIN p.cita c JOIN c.medico m WHERE m.idMedico = :idMedico")
    List<Pago> findByMedicoId(@Param("idMedico") Integer idMedico);

    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM Pago p WHERE p.estado = 'COMPLETADO'")
    BigDecimal getTotalRecaudado();

    @Query("SELECT p.metodoPago, COALESCE(SUM(p.monto), 0) FROM Pago p WHERE p.estado = 'COMPLETADO' GROUP BY p.metodoPago")
    List<Object[]> getTotalPorMetodoPago();

    @Query("SELECT p FROM Pago p WHERE p.fechaPago BETWEEN :inicio AND :fin")
    List<Pago> findPagosEntreFechas(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);
}