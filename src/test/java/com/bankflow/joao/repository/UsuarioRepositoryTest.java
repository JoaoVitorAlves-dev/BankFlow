package com.bankflow.joao.repository;

import com.bankflow.joao.domain.Usuario;
import com.bankflow.joao.domain.roles.Role;
import com.bankflow.joao.domain.roles.StatusUsuario;
import com.bankflow.joao.dto.response.UsuarioResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@DataJpaTest
public class UsuarioRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:17")
            .withDatabaseName("bankflow")
            .withUsername("joao")
            .withPassword("9899");

    @Autowired
    UsuarioRepository usuarioRepository;

    private List<Long> ids;

    @BeforeEach
    void criarContas() {
        ids = new ArrayList<>();

        Usuario u1 = new Usuario();
        u1.setNome("joao vitor");
        u1.setRole(Role.CLIENTE);
        u1.setContas(null);
        u1.setPassword("12345");
        u1.setEmail("joao@gmail.com");
        u1.setCpf("021.212.323-32");
        u1.setStatus(StatusUsuario.ATIVO);
        usuarioRepository.save(u1);
        ids.add(u1.getId());

        Usuario u2 = new Usuario();
        u2.setNome("joao vitor");
        u2.setRole(Role.CLIENTE);
        u2.setContas(null);
        u2.setPassword("12345");
        u2.setEmail("joaoalves@gmail.com");
        u2.setCpf("392.212.323-32");
        u2.setStatus(StatusUsuario.ATIVO);
        usuarioRepository.save(u2);
        ids.add(u2.getId());

        Usuario u3 = new Usuario();
        u3.setNome("joao vitor");
        u3.setRole(Role.CLIENTE);
        u3.setContas(null);
        u3.setPassword("12345");
        u3.setEmail("joaoajesus@gmail.com");
        u3.setCpf("021.823.323-32");
        u3.setStatus(StatusUsuario.ATIVO);
        usuarioRepository.save(u3);
        ids.add(u3.getId());
    }

    @Test
    void existsByEmail() {
        assertTrue(usuarioRepository.existsByEmail("joao@gmail.com"));
    }

    @Test
    void existsByEmailFalse() {
        assertFalse(usuarioRepository.existsByEmail("joaovitor@gmail.com"));
    }

    @Test
    void findByEmail() {
        Optional<Usuario> byEmail = usuarioRepository.findByEmail("joao@gmail.com");

        assertNotNull(byEmail);
        assertEquals("021.212.323-32", byEmail.get().getCpf());
    }

    @Test
    void findByEmailFalse() {
        assertTrue(usuarioRepository.findByEmail("joaovitor@gmail.com").isEmpty());
    }

    @Test
    void findAllByIdIn() {
        Pageable pageable = PageRequest.of(0, 2);

        Page<Usuario> page = usuarioRepository.findAllByIdIn(ids, pageable);

        assertEquals(2, page.getContent().size());
        assertEquals(3, page.getTotalElements());
    }

    @Test
    void findAllByIdInFalse() {
        Pageable pageable = PageRequest.of(0, 2);

        List<Long> ids = new ArrayList<>();
        ids.add(99L);

        Page<Usuario> page = usuarioRepository.findAllByIdIn(ids, pageable);

        assertEquals(0, page.getContent().size());
        assertEquals(0, page.getTotalElements());
    }

}
