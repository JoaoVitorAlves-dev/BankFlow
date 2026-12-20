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
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@DataJpaTest
public class FaturaRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer("postgres:17")
            .withDatabaseName("bankflow")
            .withUsername("joao")
            .withPassword("9899");

    @Autowired
    FaturaRepository faturaRepository;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    GerenteRepository gerenteRepository;

    @Autowired
    AgenciaRepository agenciaRepository;

    @Autowired
    ContaRepository contaRepository;

    @Autowired
    CartaoRepository cartaoRepository;

    @BeforeEach
    void criarFaturas() {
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

        Usuario usuarioGerenteFalso = new Usuario();
        usuarioGerenteFalso.setNome("João Vitor Alves");
        usuarioGerenteFalso.setStatus(StatusUsuario.ATIVO);
        usuarioGerenteFalso.setCpf("021.400.323-43");
        usuarioGerenteFalso.setEmail("gerentefalso@gmail.com");
        usuarioGerenteFalso.setPassword("akskdasidc");
        usuarioGerenteFalso.setRole(Role.GERENTE);
        usuarioRepository.save(usuarioGerenteFalso);

        Agencia agencia = new Agencia();
        agencia.setNome("Banco do Brasil");
        agencia.setCidade("Armacao Dos Buzios");
        agencia.setCodigo("88618-4");
        agencia.setEstado("RJ");
        agenciaRepository.save(agencia);

        Agencia agenciaFalsa = new Agencia();
        agenciaFalsa.setNome("Banco do Vorcaro");
        agenciaFalsa.setCidade("GOLPE VORCARO");
        agenciaFalsa.setCodigo("81618-1");
        agenciaFalsa.setEstado("RJ");
        agenciaRepository.save(agenciaFalsa);

        Gerente gerente = new Gerente();
        gerente.setAtivo(true);
        gerente.setAgencia(agencia);
        gerente.setMatricula("291839723");
        gerente.setUsuario(usuarioGerente);
        gerenteRepository.save(gerente);

        Gerente gerenteFalso = new Gerente();
        gerenteFalso.setAtivo(true);
        gerenteFalso.setAgencia(agenciaFalsa);
        gerenteFalso.setMatricula("3232434");
        gerenteFalso.setUsuario(usuarioGerenteFalso);
        gerenteRepository.save(gerenteFalso);

        Conta conta = new Conta();
        conta.setCriadaEm(Instant.now());
        conta.setLimite(new BigDecimal("3000.00"));
        conta.setNumero("39293");
        conta.setTipo(TipoConta.POUPANCA);
        conta.setAgencia(agencia);
        conta.setSaldo(new BigDecimal("2000.00"));
        conta.setStatus(StatusConta.ATIVA);
        conta.setUsuario(usuario);
        contaRepository.save(conta);

        Cartao cartao = new Cartao();
        cartao.setValidade(YearMonth.of(2030, 5));
        cartao.setAtivo(true);
        cartao.setBandeira(Bandeira.ELO);
        cartao.setLimite(new BigDecimal("5993.00"));
        cartao.setUltimos4("3848");
        cartao.setConta(conta);
        cartaoRepository.save(cartao);

        Fatura f1 = new Fatura();
        f1.setCartao(cartao);
        f1.setStatus(StatusFatura.ABERTA);
        f1.setValorTotal(new BigDecimal("2000.00"));
        f1.setMesRef(YearMonth.of(2029, 5));
        f1.setVencimento(LocalDate.now().plusMonths(10));
        faturaRepository.save(f1);

        Fatura f2 = new Fatura();
        f2.setCartao(cartao);
        f2.setStatus(StatusFatura.FECHADA);
        f2.setValorTotal(new BigDecimal("1000.00"));
        f2.setMesRef(YearMonth.of(2029, 5));
        f2.setVencimento(LocalDate.now().plusMonths(10));
        faturaRepository.save(f2);

        Fatura f3 = new Fatura();
        f3.setCartao(cartao);
        f3.setStatus(StatusFatura.ATRASADA);
        f3.setValorTotal(new BigDecimal("100.00"));
        f3.setMesRef(YearMonth.of(2029, 5));
        f3.setVencimento(LocalDate.now().plusMonths(10));
        faturaRepository.save(f3);
    }

    @Test
    void findAllByCartaoContaUsuarioEmail() {
        Pageable pageable = PageRequest.of(0, 2);

        Page<Fatura> page = faturaRepository.findAllByCartaoContaUsuarioEmail("joao@gmail.com", pageable);

        assertTrue(page.hasNext());
        assertEquals(2, page.getContent().size());
        assertEquals(3, page.getTotalElements());
    }

    @Test
    void findAllByCartaoContaUsuarioEmailFalse() {
        Pageable pageable = PageRequest.of(0, 2);

        Page<Fatura> page = faturaRepository.findAllByCartaoContaUsuarioEmail("joaovitor@gmail.com", pageable);

        assertFalse(page.hasNext());
        assertEquals(0, page.getContent().size());
        assertEquals(0, page.getTotalElements());
    }

    @Test
    void findAllByCartaoContaAgenciaId() {
        Pageable pageable = PageRequest.of(0, 2);
        Gerente gerente = gerenteRepository.findByUsuarioEmail("gerentejoao@gmail.com")
                .orElseThrow();

        Page<Fatura> page = faturaRepository.findAllByCartaoContaAgenciaId(gerente.getAgencia().getId(), pageable);

        assertTrue(page.hasNext());
        assertEquals(2, page.getContent().size());
        assertEquals(3, page.getTotalElements());
    }

    @Test
    void findAllByCartaoContaAgenciaIdFalse() {
        Pageable pageable = PageRequest.of(0, 2);
        Gerente gerente = gerenteRepository.findByUsuarioEmail("gerentefalso@gmail.com")
                .orElseThrow();

        Page<Fatura> page = faturaRepository.findAllByCartaoContaAgenciaId(gerente.getAgencia().getId(), pageable);

        assertFalse(page.hasNext());
        assertEquals(0, page.getContent().size());
        assertEquals(0, page.getTotalElements());
    }

}
