package com.bankflow.joao.repository;

import com.bankflow.joao.domain.Usuario;
import com.bankflow.joao.dto.response.UsuarioResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByEmail(String email);

    Optional<Usuario> findByEmail(String email);

    Page<UsuarioResponse> findAllByIdIn(List<Long> ids, Pageable pageable);
}
