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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@DataJpaTest
public class TransacaoRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:17")
            .withDatabaseName("bankflow")
            .withUsername("joao")
            .withPassword("9899");

    @Autowired
    TransacaoRepository transacaoRepository;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    ContaRepository contaRepository;

    @Autowired
    AgenciaRepository agenciaRepository;

    @Autowired
    GerenteRepository gerenteRepository;

    @BeforeEach
    void criarTransacoes() {
        Usuario uo = new Usuario();
        uo.setNome("joao vitor");
        uo.setRole(Role.CLIENTE);
        uo.setContas(null);
        uo.setPassword("12345");
        uo.setEmail("joao@gmail.com");
        uo.setCpf("021.212.323-32");
        uo.setStatus(StatusUsuario.ATIVO);
        usuarioRepository.save(uo);

        Usuario ud = new Usuario();
        ud.setNome("joao alves");
        ud.setRole(Role.CLIENTE);
        ud.setContas(null);
        ud.setPassword("12345");
        ud.setEmail("joaoalves@gmail.com");
        ud.setCpf("021.323.122-32");
        ud.setStatus(StatusUsuario.ATIVO);
        usuarioRepository.save(ud);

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

        Conta destino = new Conta();
        destino.setUsuario(ud);
        destino.setStatus(StatusConta.ATIVA);
        destino.setSaldo(new BigDecimal("3000.00"));
        destino.setAgencia(agencia);
        destino.setTipo(TipoConta.POUPANCA);
        destino.setNumero("3232");
        destino.setLimite(new BigDecimal("3000.00"));
        destino.setCriadaEm(Instant.now());
        contaRepository.save(destino);

        Conta origem = new Conta();
        origem.setUsuario(uo);
        origem.setStatus(StatusConta.ATIVA);
        origem.setSaldo(new BigDecimal("3000.00"));
        origem.setAgencia(agencia);
        origem.setTipo(TipoConta.POUPANCA);
        origem.setNumero("3232");
        origem.setLimite(new BigDecimal("3000.00"));
        origem.setCriadaEm(Instant.now());
        contaRepository.save(origem);

        Transacao t1 = new Transacao();
        t1.setStatus(StatusTransacao.PENDENTE);
        t1.setValor(new BigDecimal("300.00"));
        t1.setTipo(TipoTransacao.PIX);
        t1.setOrigem(origem);
        t1.setChaveDestino("39705205477438012915");
        t1.setIdempotencykey(UUID.randomUUID().toString());
        t1.setDestino(origem);
        t1.setCriadaEm(Instant.now());
        transacaoRepository.save(t1);

        Transacao t2 = new Transacao();
        t2.setStatus(StatusTransacao.CONCLUIDA);
        t2.setValor(new BigDecimal("5000.00"));
        t2.setTipo(TipoTransacao.PIX);
        t2.setOrigem(origem);
        t2.setChaveDestino("14503510788960630799");
        t2.setIdempotencykey(UUID.randomUUID().toString());
        t2.setDestino(origem);
        t2.setCriadaEm(Instant.now());
        transacaoRepository.save(t2);

        Transacao t3 = new Transacao();
        t3.setStatus(StatusTransacao.ESTORNADA);
        t3.setValor(new BigDecimal("2000.00"));
        t3.setTipo(TipoTransacao.PIX);
        t3.setOrigem(origem);
        t3.setChaveDestino("62094290171577057299");
        t3.setIdempotencykey(UUID.randomUUID().toString());
        t3.setDestino(origem);
        t3.setCriadaEm(Instant.now());
        transacaoRepository.save(t3);
    }

    @Test
    void findAllByOrigemUsuarioEmail() {
        Pageable pageable = PageRequest.of(0, 2);
        Page<Transacao> page = transacaoRepository.findAllByOrigemUsuarioEmail("joao@gmail.com", pageable);

        assertTrue(page.hasNext());
        assertEquals(2, page.getContent().size());
        assertEquals(3, page.getTotalElements());
    }

    @Test
    void findAllByOrigemUsuarioEmailFalse() {
        Pageable pageable = PageRequest.of(0, 2);
        Page<Transacao> page = transacaoRepository.findAllByOrigemUsuarioEmail("joaovitoralves@gmail.com", pageable);

        assertFalse(page.hasNext());
        assertEquals(0, page.getContent().size());
        assertEquals(0, page.getTotalElements());
    }

    @Test
    void findAllByOrigemAgenciaId() {
        Gerente gerente = gerenteRepository.findByUsuarioEmail("gerentejoao@gmail.com").orElseThrow();
        Pageable pageable = PageRequest.of(0, 2);

        Page<Transacao> page = transacaoRepository.findAllByOrigemAgenciaId(gerente.getAgencia().getId(), pageable);

        assertTrue(page.hasNext());
        assertEquals(2, page.getContent().size());
        assertEquals(3, page.getTotalElements());
    }

    @Test
    void findAllByOrigemAgenciaIdFalse() {
        Gerente gerente = gerenteRepository.findByUsuarioEmail("gerentejoaovitor@gmail.com").orElseThrow();
        Pageable pageable = PageRequest.of(0, 2);

        Page<Transacao> page = transacaoRepository.findAllByOrigemAgenciaId(gerente.getAgencia().getId(), pageable);

        assertFalse(page.hasNext());
        assertEquals(0, page.getContent().size());
        assertEquals(0, page.getTotalElements());
    }

}
