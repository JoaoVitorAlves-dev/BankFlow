package com.bankflow.joao.repository;

import com.bankflow.joao.domain.entity.*;
import com.bankflow.joao.domain.roles.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Testcontainers
@DataJpaTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BoletoRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:17")
            .withDatabaseName("bankflow")
            .withUsername("joao")
            .withPassword("1234");

    @Autowired
    BoletoRepository boletoRepository;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    AgenciaRepository agenciaRepository;

    @Autowired
    ContaRepository contaRepository;

    @Autowired
    GerenteRepository gerenteRepository;

    @BeforeEach
    void criarContas() {
        Usuario cliente = new Usuario();
        cliente.setNome("João Vitor de Jesus Alves");
        cliente.setStatus(StatusUsuario.ATIVO);
        cliente.setCpf("021.434.565-43");
        cliente.setEmail("joao@gmail.com");
        cliente.setPassword("jijdaiAJDSN92");
        cliente.setRole(Role.CLIENTE);
        cliente = usuarioRepository.save(cliente);

        Usuario usuarioGerente = new Usuario();
        usuarioGerente.setNome("João Vitor Alves");
        usuarioGerente.setStatus(StatusUsuario.ATIVO);
        usuarioGerente.setCpf("021.422.323-43");
        usuarioGerente.setEmail("joao_vitor_jesus_alves@gmail.com");
        usuarioGerente.setPassword("akskdasidc");
        usuarioGerente.setRole(Role.GERENTE);
        usuarioGerente = usuarioRepository.save(usuarioGerente);

        Agencia agencia = new Agencia();
        agencia.setNome("Banco do Brasil");
        agencia.setCidade("Armacao Dos Buzios");
        agencia.setCodigo("88618-1");
        agencia.setEstado("RJ");
        agencia = agenciaRepository.save(agencia);

        Gerente gerente = new Gerente();
        gerente.setAtivo(true);
        gerente.setAgencia(agencia);
        gerente.setMatricula("291839723");
        gerente.setUsuario(usuarioGerente);
        gerenteRepository.save(gerente);

        Conta conta = new Conta();
        conta.setUsuario(cliente);
        conta.setStatus(StatusConta.ATIVA);
        conta.setSaldo(new BigDecimal("21000.00"));
        conta.setAgencia(agencia);
        conta.setTipo(TipoConta.POUPANCA);
        conta.setNumero("02321");
        conta.setLimite(new BigDecimal("200000.00"));
        conta.setCriadaEm(Instant.now());
        contaRepository.save(conta);

        for (int i = 1; i <= 3; i++) {
            Boleto b = new Boleto();
            b.setCodigoBarras(String.format("%044d", i));
            b.setStatus(StatusBoleto.EMITIDO);
            b.setConta(conta);
            b.setVencimento(LocalDate.of(2029, 5, 3));
            b.setValor(new BigDecimal("200.00"));
            boletoRepository.save(b);
        }
    }

    @Test
    void findAllByContaUsuarioEmail() {
        Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
        Pageable pageable = PageRequest.of(0, 2);

        Page<Boleto> page = boletoRepository.findAllByContaUsuarioEmail(auth.getName(), pageable);

        assertEquals(2, page.getContent().size());
        assertEquals(3, page.getTotalElements());
    }

    @Test
    void findAllByContaAgenciaId() {
        Pageable pageable = PageRequest.of(0, 2);

        Gerente gerente = gerenteRepository.findByUsuarioEmail("joao_vitor_jesus_alves@gmail.com")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gerente não encontrado."));

        Page<Boleto> page = boletoRepository.findAllByContaAgenciaId(gerente.getAgencia().getId(), pageable);

        assertEquals(2, page.getContent().size());
        assertEquals(3, page.getTotalElements());
    }

}
