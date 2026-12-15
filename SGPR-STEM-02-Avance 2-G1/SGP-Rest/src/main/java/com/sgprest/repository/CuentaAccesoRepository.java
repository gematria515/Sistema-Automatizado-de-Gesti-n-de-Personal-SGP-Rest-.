
package com.sgprest.repository;

import com.sgprest.domain.CuentaAcceso;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CuentaAccesoRepository 
        extends JpaRepository<CuentaAcceso, Long> {

    public Optional<CuentaAcceso> findByUsernameAndActivoTrue(String username);

}
