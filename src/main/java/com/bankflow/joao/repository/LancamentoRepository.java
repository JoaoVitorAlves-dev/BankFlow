package com.bankflow.joao.repository;

import com.bankflow.joao.domain.entity.Lancamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LancamentoRepository extends JpaRepository<Lancamento, Long> {

    Page<Lancamento> findAllByContaUsuarioEmail(String email, Pageable pageable);

    Page<Lancamento> findAllByContaAgenciaId(Long id, Pageable pageable);

}
