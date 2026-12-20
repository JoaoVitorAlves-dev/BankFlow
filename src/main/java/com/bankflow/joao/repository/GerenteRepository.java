package com.bankflow.joao.repository;

import com.bankflow.joao.domain.entity.Gerente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GerenteRepository extends JpaRepository<Gerente, Long> {

    Boolean existsByUsuarioEmail(String email);

    Optional<Gerente> findByUsuarioEmail(String email);

}
