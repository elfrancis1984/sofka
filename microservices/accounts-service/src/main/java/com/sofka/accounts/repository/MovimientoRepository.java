package com.sofka.accounts.repository;

import com.sofka.accounts.domain.Movimiento;
import com.sofka.accounts.domain.Cuenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
    List<Movimiento> findByCuentaOrderByFechaDescIdDesc(Cuenta cuenta);

    @Query("select m from Movimiento m where m.cuenta = :cuenta and m.fecha between :desde and :hasta order by m.fecha asc, m.id asc")
    List<Movimiento> findByCuentaInRange(Cuenta cuenta, java.time.OffsetDateTime desde, java.time.OffsetDateTime hasta);
}
