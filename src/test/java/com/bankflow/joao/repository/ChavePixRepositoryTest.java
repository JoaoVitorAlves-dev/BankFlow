package com.bankflow.joao.repository;

import com.bankflow.joao.domain.entity.*;
import com.bankflow.joao.domain.roles.*;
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

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@DataJpaTest
public class ChavePixRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer("postgres:17")
            .withDatabaseName("bankflow")
            .withUsername("joao")
            .withPassword("9899");

    @Autowired
    ChavePixRepository chavePixRepository;

    @Autowired
    ContaRepository contaRepository;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    AgenciaRepository agenciaRepository;

    @Autowired
    GerenteRepository gerenteRepository;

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

        Usuario usuarioGerente = new Usuario();
        usuarioGerente.setNome("João Vitor Alves");
        usuarioGerente.setStatus(StatusUsuario.ATIVO);
        usuarioGerente.setCpf("021.422.323-43");
        usuarioGerente.setEmail("gerentejoao@gmail.com");
        usuarioGerente.setPassword("akskdasidc");
        usuarioGerente.setRole(Role.GERENTE);
        usuarioRepository.save(usuarioGerente);

        Usuario usuarioGerente2 = new Usuario();
        usuarioGerente2.setNome("João Vitor Alves");
        usuarioGerente2.setStatus(StatusUsuario.ATIVO);
        usuarioGerente2.setCpf("021.323.323-43");
        usuarioGerente2.setEmail("gerentejoaovitor@gmail.com");
        usuarioGerente2.setPassword("akskdasidc");
        usuarioGerente2.setRole(Role.GERENTE);
        usuarioRepository.save(usuarioGerente2);

        Agencia agencia = new Agencia();
        agencia.setNome("Banco do Inter");
        agencia.setCidade("Armacao");
        agencia.setCodigo("88212-1");
        agencia.setEstado("SP");
        agenciaRepository.save(agencia);

        Agencia agencia2 = new Agencia();
        agencia2.setNome("Banco do Brasil");
        agencia2.setCidade("Armacao Dos Buzios");
        agencia2.setCodigo("88618-1");
        agencia2.setEstado("RJ");
        agenciaRepository.save(agencia2);

        Gerente gerente = new Gerente();
        gerente.setAtivo(true);
        gerente.setAgencia(agencia);
        gerente.setMatricula("291839723");
        gerente.setUsuario(usuarioGerente);
        gerenteRepository.save(gerente);

        Gerente gerente2 = new Gerente();
        gerente2.setAtivo(true);
        gerente2.setAgencia(agencia2);
        gerente2.setMatricula("38283828");
        gerente2.setUsuario(usuarioGerente2);
        gerenteRepository.save(gerente2);

        Conta conta = new Conta();
        conta.setCriadaEm(Instant.now());
        conta.setLimite(new BigDecimal("3999.00"));
        conta.setNumero("929310332");
        conta.setTipo(TipoConta.CORRENTE);
        conta.setAgencia(agencia);
        conta.setSaldo(new BigDecimal("291993"));
        conta.setStatus(StatusConta.ATIVA);
        conta.setUsuario(usuario);
        contaRepository.save(conta);

        ChavePix c1 = new ChavePix();
        c1.setAtiva(true);
        c1.setValor("2999");
        c1.setTipo(TipoChave.EMAIL);
        c1.setConta(conta);
        c1.setCriadaEm(Instant.now());
        chavePixRepository.save(c1);

        ChavePix c2 = new ChavePix();
        c2.setAtiva(true);
        c2.setValor("300");
        c2.setTipo(TipoChave.ALEATORIA);
        c2.setConta(conta);
        c2.setCriadaEm(Instant.now());
        chavePixRepository.save(c2);

        ChavePix c3 = new ChavePix();
        c3.setAtiva(true);
        c3.setValor("100");
        c3.setTipo(TipoChave.CPF);
        c3.setConta(conta);
        c3.setCriadaEm(Instant.now());
        chavePixRepository.save(c3);
    }

    @Test
    void findAllByContaUsuarioEmail() {
        Pageable pageable = PageRequest.of(0, 2);
        Page<ChavePix> pages = chavePixRepository.findAllByContaUsuarioEmail("joao@gmail.com", pageable);

        assertNotNull(pages);
        assertTrue(pages.hasNext());
        assertEquals(2, pages.getContent().size());
        assertEquals(3, pages.getTotalElements());
    }

    @Test
    void findAllByContaUsuarioFalse() {
        Pageable pageable = PageRequest.of(0, 2);
        Page<ChavePix> pages = chavePixRepository.findAllByContaUsuarioEmail("joaovitor@gmail.com", pageable);

        assertNotNull(pages);
        assertFalse(pages.hasNext());
        assertEquals(0, pages.getContent().size());
        assertEquals(0, pages.getTotalElements());
    }

    @Test
    void findAllByContaAgenciaId() {
        Gerente gerente = gerenteRepository.findByUsuarioEmail("gerentejoao@gmail.com")
                .orElseThrow();

        Pageable pageable = PageRequest.of(0, 2);

        Page<ChavePix> pages = chavePixRepository.findAllByContaAgenciaId(gerente.getAgencia().getId(), pageable);

        assertNotNull(pages);
        assertTrue(pages.hasNext());
        assertEquals(2, pages.getContent().size());
        assertEquals(3, pages.getTotalElements());
    }

    @Test
    void findAllByContaAgenciaIdFalse() {
        Gerente gerente = gerenteRepository.findByUsuarioEmail("gerentejoaovitor@gmail.com")
                .orElseThrow();

        Pageable pageable = PageRequest.of(0, 2);

        Page<ChavePix> pages = chavePixRepository.findAllByContaAgenciaId(gerente.getAgencia().getId(), pageable);

        assertFalse(pages.hasNext());
        assertEquals(0, pages.getContent().size());
        assertEquals(0, pages.getTotalElements());
    }

}
