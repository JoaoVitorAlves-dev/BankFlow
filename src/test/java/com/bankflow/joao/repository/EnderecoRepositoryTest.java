package com.bankflow.joao.repository;

import com.bankflow.joao.domain.entity.Endereco;
import com.bankflow.joao.domain.entity.Usuario;
import com.bankflow.joao.domain.roles.Role;
import com.bankflow.joao.domain.roles.StatusUsuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Testcontainers
@DataJpaTest
public class EnderecoRepositoryTest {

    @Autowired
    EnderecoRepository enderecoRepository;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Container
    @ServiceConnection
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:17")
            .withDatabaseName("bankflow")
            .withUsername("joao")
            .withPassword("9899");

    @BeforeEach
    void criar() {
        Usuario usuario = new Usuario();
        usuario.setNome("joao vitor");
        usuario.setRole(Role.CLIENTE);
        usuario.setContas(null);
        usuario.setPassword("12345");
        usuario.setEmail("joao@gmail.com");
        usuario.setCpf("021.212.323-32");
        usuario.setStatus(StatusUsuario.ATIVO);
        usuarioRepository.save(usuario);

        Endereco e1 = new Endereco();
        e1.setEstado("São Paulo");
        e1.setCidade("São Paulo");
        e1.setCep("01001-020");
        e1.setRua("Rua das Palmeiras, 245");
        e1.setUsuario(usuario);
        enderecoRepository.save(e1);

        Endereco e2 = new Endereco();
        e2.setEstado("Paraná");
        e2.setCidade("Curitiba");
        e2.setCep("82540-120");
        e2.setRua("Avenida Brasil, 1280");
        e2.setUsuario(usuario);
        enderecoRepository.save(e2);

        Endereco e3 = new Endereco();
        e3.setEstado("Santa Catarina");
        e3.setCidade("Florianópolis");
        e3.setCep("88025-300");
        e3.setRua("Rua São José, 87");
        e3.setUsuario(usuario);
        enderecoRepository.save(e3);
    }

    @Test
    void findAllByUsuarioEmail() {
        Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
        Pageable pageable = PageRequest.of(0, 2);

        Page<Endereco> page = enderecoRepository.findAllByUsuarioEmail(auth.getName(), pageable);

        assertEquals(2, page.getContent().size());
        assertEquals(3, page.getTotalElements());
    }

}
