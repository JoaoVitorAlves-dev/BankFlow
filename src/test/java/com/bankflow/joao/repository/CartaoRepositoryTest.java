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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Testcontainers
@DataJpaTest
public class CartaoRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:17")
            .withDatabaseName("bankflow")
            .withUsername("joao")
            .withPassword("9899");

    @Autowired
    CartaoRepository cartaoRepository;

    @Autowired
    ContaRepository contaRepository;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    AgenciaRepository agenciaRepository;

    @Autowired
    GerenteRepository gerenteRepository;

    @BeforeEach
    void criarCartaos() {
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

        Agencia agencia = new Agencia();
        agencia.setNome("Banco do Brasil");
        agencia.setCidade("Armacao Dos Buzios");
        agencia.setCodigo("88618-1");
        agencia.setEstado("RJ");
        agenciaRepository.save(agencia);

        Gerente gerente = new Gerente();
        gerente.setAtivo(true);
        gerente.setAgencia(agencia);
        gerente.setMatricula("291839723");
        gerente.setUsuario(usuarioGerente);
        gerenteRepository.save(gerente);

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

        Cartao c1 = new Cartao();
        c1.setValidade(YearMonth.of(2030, 5));
        c1.setAtivo(true);
        c1.setBandeira(Bandeira.ELO);
        c1.setLimite(new BigDecimal("5993.00"));
        c1.setUltimos4("3848");
        c1.setConta(conta);
        cartaoRepository.save(c1);

        Cartao c2 = new Cartao();
        c2.setValidade(YearMonth.of(2035, 5));
        c2.setAtivo(true);
        c2.setBandeira(Bandeira.MASTERCARD);
        c2.setLimite(new BigDecimal("5943.00"));
        c2.setUltimos4("3823");
        c2.setConta(conta);
        cartaoRepository.save(c2);

        Cartao c3 = new Cartao();
        c3.setValidade(YearMonth.of(2031, 9));
        c3.setAtivo(true);
        c3.setBandeira(Bandeira.VISA);
        c3.setLimite(new BigDecimal("7000.00"));
        c3.setUltimos4("1203");
        c3.setConta(conta);
        cartaoRepository.save(c3);
    }

    @Test
    void findAllByContaUsuarioEmail() {
        Pageable pageable = PageRequest.of(0, 2);
        Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());

        Page<Cartao> page = cartaoRepository.findAllByContaUsuarioEmail(auth.getName(), pageable);

        assertEquals(2, page.getContent().size());
        assertEquals(3, page.getTotalElements());
    }

    @Test
    void findAllByContaAgenciaId() {
        Gerente gerente = gerenteRepository.findByUsuarioEmail("gerentejoao@gmail.com")
                .orElseThrow();

        Pageable pageable = PageRequest.of(0, 2);

        Page<Cartao> page = cartaoRepository.findAllByContaAgenciaId(gerente.getAgencia().getId(), pageable);

        assertEquals(2, page.getContent().size());
        assertEquals(3, page.getTotalElements());
    }

}
