package com.finanzas.repository;

import com.finanzas.model.Transaccion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransaccionRepository extends JpaRepository<Transaccion, Long> {

    List<Transaccion> findAllByOrderByFechaDescIdDesc();
}