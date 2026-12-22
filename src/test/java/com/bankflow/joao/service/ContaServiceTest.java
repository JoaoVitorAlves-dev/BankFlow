package com.bankflow.joao.service;

import com.bankflow.joao.domain.entity.Agencia;
import com.bankflow.joao.domain.entity.Conta;
import com.bankflow.joao.domain.entity.Gerente;
import com.bankflow.joao.domain.entity.Usuario;
import com.bankflow.joao.domain.roles.Role;
import com.bankflow.joao.domain.roles.StatusConta;
import com.bankflow.joao.domain.roles.StatusUsuario;
import com.bankflow.joao.domain.roles.TipoConta;
import com.bankflow.joao.dto.request.ContaRequest;
import com.bankflow.joao.dto.response.ContaResponse;
import com.bankflow.joao.mapper.ContaMapper;
import com.bankflow.joao.repository.AgenciaRepository;
import com.bankflow.joao.repository.ContaRepository;
import com.bankflow.joao.repository.GerenteRepository;
import com.bankflow.joao.repository.UsuarioRepository;
import com.bankflow.joao.service.conta.ContaService;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ContaServiceTest {

    @Mock
    ContaRepository contaRepository;

    @Mock
    UsuarioRepository usuarioRepository;

    @Mock
    AgenciaRepository agenciaRepository;

    @Mock
    GerenteRepository gerenteRepository;

    @InjectMocks
    ContaService contaService;

    @Nested
    class VisualizarClientesGerenteAgencia {

        @Test
        void visualizarClientesGerenteAgencia() {
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());
            Pageable pageable = PageRequest.of(0, 2);

            Usuario usuario = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "nicolemariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.GERENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");

            Gerente gerente = new Gerente(1L, usuario, agencia, "01", true);

            Usuario u1 = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Usuario u2 = new Usuario(2L, "Laura Cristiane das Neves", "149.109.094-43", "laura-dasneves91@ambiente.sp.gov.br", "AqNdQNlKRG", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Usuario u3 = new Usuario(3L, "Yago Manuel Pedro Henrique Carvalho", "689.857.008-04", "yago.manuel.carvalho@infouai.com", "htBkJLjJ4P", Role.CLIENTE, StatusUsuario.ATIVO, null);

            ContaResponse conta1 = new ContaResponse(u1.getId(), agencia.getId(), "0293", TipoConta.POUPANCA, new BigDecimal("2003.23"), new BigDecimal("5000.00"), StatusConta.ATIVA, 1L, Instant.now());
            ContaResponse conta2 = new ContaResponse(u2.getId(), agencia.getId(), "2393", TipoConta.CORRENTE, new BigDecimal("4387.54"), new BigDecimal("8000.00"), StatusConta.ATIVA, 1L, Instant.now());
            ContaResponse conta3 = new ContaResponse(u3.getId(), agencia.getId(), "5593", TipoConta.CORRENTE, new BigDecimal("5329.02"), new BigDecimal("12000.00"), StatusConta.ATIVA, 1L, Instant.now());

            Page<ContaResponse> page = new PageImpl<>(List.of(conta1, conta2, conta3), pageable, 3);

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(contaRepository.findAllByAgenciaId(gerente.getAgencia().getId(), pageable)).thenReturn(page);

            Page<ContaResponse> resultado = contaService.visualizarClientesGerenteAgencia(auth, pageable);

            assertEquals(3, resultado.getTotalElements());
            assertEquals(2, resultado.getTotalPages());
            assertEquals(0, resultado.getNumber());
            assertEquals(2, resultado.getSize());

            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(contaRepository).findAllByAgenciaId(gerente.getAgencia().getId(), pageable);
        }

        @Test
        void visualizarClientesGerenteAgenciaGerenteNaoEncontrado() {
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());
            Pageable pageable = PageRequest.of(0, 2);
            Usuario usuario = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "nicolemariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.GERENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");

            Gerente gerente = new Gerente(1L, usuario, agencia, "01", true);

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> contaService.visualizarClientesGerenteAgencia(auth, pageable));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(contaRepository, never()).findAllByAgenciaId(gerente.getAgencia().getId(), pageable);
        }
    }

    @Nested
    class VerConta {

        @Test
        void verConta() {
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Usuario u1 = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Conta conta = new Conta(1L, u1, agencia, "0293", TipoConta.POUPANCA, new BigDecimal("2003.23"), new BigDecimal("5000.00"), StatusConta.ATIVA, 1L, Instant.now());

            ContaResponse resposta = new ContaResponse(u1.getId(), agencia.getId(), "0293", TipoConta.POUPANCA, new BigDecimal("2003.23"), new BigDecimal("5000.00"), StatusConta.ATIVA, 1L, Instant.now());

            when(contaRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(conta));

            try (MockedStatic<ContaMapper> mocked = mockStatic(ContaMapper.class)) {
                mocked.when(() -> ContaMapper.toDTO(conta)).thenReturn(resposta);

                ContaResponse response = contaService.verConta(auth);

                mocked.verify(() -> ContaMapper.toDTO(conta));
                assertEquals(resposta, response);
                verify(contaRepository).findByUsuarioEmail(auth.getName());
            }
        }

        @Test
        void verContaNaoEncontrada() {
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());

            when(contaRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> contaService.verConta(auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(contaRepository).findByUsuarioEmail(auth.getName());
        }
    }

    @Nested
    class CriarGerentePermission {

        @Test
        void criarGerentePermission() {
            Usuario usuario = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "mariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());
            Usuario u = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "nicolemariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.GERENTE, StatusUsuario.ATIVO, null);
            Gerente gerente = new Gerente(1L, u, agencia, "01", true);
            ContaRequest req = new ContaRequest(usuario.getId(), agencia.getId(), "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), StatusConta.ATIVA, 1L);

            Conta entity = new Conta(
                    1L, usuario, agencia, "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"),
                    new BigDecimal("5000.00"), StatusConta.ATIVA, 1L, Instant.now()
            );

            ContaResponse resposta = new ContaResponse(entity.getUsuario().getId(), entity.getAgencia().getId(), entity.getNumero(),
                    entity.getTipo(), entity.getSaldo(), entity.getLimite(), entity.getStatus(), entity.getVersion(), entity.getCriadaEm());

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(usuarioRepository.findById(req.usuarioId())).thenReturn(Optional.of(usuario));
            when(contaRepository.save(entity)).thenReturn(entity);

            try (MockedStatic<ContaMapper> mocked = mockStatic(ContaMapper.class)) {
                mocked.when(() -> ContaMapper.toEntity(req, agencia, usuario)).thenReturn(entity);
                mocked.when(() -> ContaMapper.toDTO(entity)).thenReturn(resposta);

                ContaResponse response = contaService.criarGerentePermission(req, auth);

                assertEquals(resposta, response);
                mocked.verify(() -> ContaMapper.toEntity(req, agencia, usuario));
                mocked.verify(() -> ContaMapper.toDTO(entity));
                verify(gerenteRepository).findByUsuarioEmail(auth.getName());
                verify(usuarioRepository).findById(req.usuarioId());
                verify(contaRepository).save(entity);
            }
        }

        @Test
        void criarGerentePermissionGerenteNaoEncontrado() {
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolmariafigueiredo@aprimor.com", null, List.of());
            Usuario usuario = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "mariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            ContaRequest req = new ContaRequest(usuario.getId(), agencia.getId(), "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), StatusConta.ATIVA, 1L);

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> contaService.criarGerentePermission(req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(usuarioRepository, never()).findById(req.usuarioId());
            verify(contaRepository, never()).save(any(Conta.class));
        }

        @Test
        void criarGerentePermissionUsuarioNaoEncontrado() {
            Usuario usuario = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "mariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());
            Usuario u = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "nicolemariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.GERENTE, StatusUsuario.ATIVO, null);
            Gerente gerente = new Gerente(1L, u, agencia, "01", true);
            ContaRequest req = new ContaRequest(usuario.getId(), agencia.getId(), "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), StatusConta.ATIVA, 1L);

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(usuarioRepository.findById(req.usuarioId())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> contaService.criarGerentePermission(req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(usuarioRepository).findById(req.usuarioId());
            verify(contaRepository, never()).save(any(Conta.class));
        }

        @Test
        void criarGerentePermissionUsuarioDesativado() {
            Usuario usuario = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "mariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.CLIENTE, StatusUsuario.ENCERRADO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());
            Usuario u = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "nicolemariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.GERENTE, StatusUsuario.ATIVO, null);
            Gerente gerente = new Gerente(1L, u, agencia, "01", true);
            ContaRequest req = new ContaRequest(usuario.getId(), agencia.getId(), "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), StatusConta.ATIVA, 1L);

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(usuarioRepository.findById(req.usuarioId())).thenReturn(Optional.of(usuario));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> contaService.criarGerentePermission(req, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(usuarioRepository).findById(req.usuarioId());
            verify(contaRepository, never()).save(any(Conta.class));
        }

        @Test
        void criarGerentePermissionUsuarioNaoPossuiRoleCliente() {
            Usuario usuario = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "mariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.GERENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());
            Usuario u = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "nicolemariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.GERENTE, StatusUsuario.ATIVO, null);
            Gerente gerente = new Gerente(1L, u, agencia, "01", true);
            ContaRequest req = new ContaRequest(usuario.getId(), agencia.getId(), "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), StatusConta.ATIVA, 1L);

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(usuarioRepository.findById(req.usuarioId())).thenReturn(Optional.of(usuario));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> contaService.criarGerentePermission(req, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(usuarioRepository).findById(req.usuarioId());
            verify(contaRepository, never()).save(any(Conta.class));
        }
    }

    @Nested
    class atualizarGerentePermission {

        @Test
        void atualizarGerentePermission() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());
            ContaRequest req = new ContaRequest(1L, 1L, "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), StatusConta.ATIVA, 1L);
            Usuario usuario = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "igueiredo@aprimor.com", "t2Lo4ShbtD", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), new BigDecimal("5000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Usuario ug = new Usuario(2L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "nicolemariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.GERENTE, StatusUsuario.ATIVO, null);
            Gerente gerente = new Gerente(1L, ug, agencia, "01", true);

            ContaResponse resposta = new ContaResponse(conta.getUsuario().getId(), conta.getAgencia().getId(), conta.getNumero(), conta.getTipo(), conta.getSaldo(),
                    conta.getLimite(), conta.getStatus(), conta.getVersion(), conta.getCriadaEm());

            when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));
            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(contaRepository.save(conta)).thenReturn(conta);

            try (MockedStatic<ContaMapper> mocked = mockStatic(ContaMapper.class)) {
                mocked.when(() -> ContaMapper.toEntity(req, agencia, usuario)).thenReturn(conta);
                mocked.when(() -> ContaMapper.toDTO(conta)).thenReturn(resposta);

                ContaResponse response = contaService.atualizarGerentePermission(id, req, auth);

                assertEquals(resposta, response);
                verify(contaRepository).findById(1L);
                verify(gerenteRepository).findByUsuarioEmail(auth.getName());
                verify(contaRepository).save(conta);
            }
        }

        @Test
        void atualizarGerentePermissionContaNaoEncontrada() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());
            ContaRequest req = new ContaRequest(1L, 1L, "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), StatusConta.ATIVA, 1L);

            when(contaRepository.findById(1L)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> contaService.atualizarGerentePermission(id, req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());

            verify(contaRepository).findById(1L);
            verify(gerenteRepository, never()).findByUsuarioEmail(auth.getName());
            verify(contaRepository, never()).save(any(Conta.class));
        }

        @Test
        void atualizarGerentePermissionGerenteNaoEncontrado() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());
            ContaRequest req = new ContaRequest(1L, 1L, "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), StatusConta.ATIVA, 1L);
            Usuario usuario = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "igueiredo@aprimor.com", "t2Lo4ShbtD", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), new BigDecimal("5000.00"), StatusConta.ATIVA, 1L, Instant.now());

            when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));
            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> contaService.atualizarGerentePermission(id, req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());

            verify(contaRepository).findById(1L);
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(contaRepository, never()).save(any(Conta.class));
        }

        @Test
        void atualizarGerentePermissionAgenciasDiferentes() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());
            ContaRequest req = new ContaRequest(1L, 1L, "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), StatusConta.ATIVA, 1L);
            Usuario usuario = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "igueiredo@aprimor.com", "t2Lo4ShbtD", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Agencia a2 = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(2L, usuario, a2, "213", TipoConta.CORRENTE, new BigDecimal("2999.99"), new BigDecimal("5000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Usuario ug = new Usuario(2L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "nicolemariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.GERENTE, StatusUsuario.ATIVO, null);
            Gerente gerente = new Gerente(1L, ug, agencia, "01", true);

            when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));
            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> contaService.atualizarGerentePermission(id, req, auth));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());

            verify(contaRepository).findById(1L);
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(contaRepository, never()).save(any(Conta.class));
        }

        @Test
        void atualiarGerentePermissionContaNaoAtiva() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());
            ContaRequest req = new ContaRequest(1L, 1L, "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), StatusConta.BLOQUEADA, 1L);
            Usuario usuario = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "igueiredo@aprimor.com", "t2Lo4ShbtD", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), new BigDecimal("5000.00"), StatusConta.BLOQUEADA, 1L, Instant.now());
            Usuario ug = new Usuario(2L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "nicolemariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.GERENTE, StatusUsuario.ATIVO, null);
            Gerente gerente = new Gerente(1L, ug, agencia, "01", true);

            when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));
            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> contaService.atualizarGerentePermission(id, req, auth));

            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());

            verify(contaRepository).findById(1L);
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(contaRepository, never()).save(any(Conta.class));
        }

        @Test
        void atualiarGerentePermissionUsuarioInativo() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());
            ContaRequest req = new ContaRequest(1L, 1L, "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), StatusConta.ATIVA, 1L);
            Usuario usuario = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "igueiredo@aprimor.com", "t2Lo4ShbtD", Role.CLIENTE, StatusUsuario.BLOQUEADO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), new BigDecimal("5000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Usuario ug = new Usuario(2L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "nicolemariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.GERENTE, StatusUsuario.ENCERRADO, null);
            Gerente gerente = new Gerente(1L, ug, agencia, "01", true);

            when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));
            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> contaService.atualizarGerentePermission(id, req, auth));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());

            verify(contaRepository).findById(1L);
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(contaRepository, never()).save(any(Conta.class));
        }

        @Test
        void atualiarGerentePermissionGerenteInativo() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());
            ContaRequest req = new ContaRequest(1L, 1L, "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), StatusConta.ATIVA, 1L);
            Usuario usuario = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "igueiredo@aprimor.com", "t2Lo4ShbtD", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), new BigDecimal("5000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Usuario ug = new Usuario(2L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "nicolemariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.GERENTE, StatusUsuario.ATIVO, null);
            Gerente gerente = new Gerente(1L, ug, agencia, "01", false);

            when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));
            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> contaService.atualizarGerentePermission(id, req, auth));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());

            verify(contaRepository).findById(1L);
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(contaRepository, never()).save(any(Conta.class));
        }

        @Test
        void atualiarGerentePermissionUsuarioNaoPossuiRoleCliente() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());
            ContaRequest req = new ContaRequest(1L, 1L, "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), StatusConta.ATIVA, 1L);
            Usuario usuario = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "igueiredo@aprimor.com", "t2Lo4ShbtD", Role.ADMIN, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), new BigDecimal("5000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Usuario ug = new Usuario(2L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "nicolemariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.GERENTE, StatusUsuario.ATIVO, null);
            Gerente gerente = new Gerente(1L, ug, agencia, "01", true);

            when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));
            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> contaService.atualizarGerentePermission(id, req, auth));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());

            verify(contaRepository).findById(1L);
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(contaRepository, never()).save(any(Conta.class));
        }
    }

    @Nested
    class DeleteById {

        @Test
        void deleteById() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());
            Usuario usuario = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "igueiredo@aprimor.com", "t2Lo4ShbtD", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Usuario ug = new Usuario(2L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "nicolemariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.GERENTE, StatusUsuario.ATIVO, null);
            Gerente gerente = new Gerente(1L, ug, agencia, "01", true);
            Conta conta = new Conta(1L, usuario, agencia, "21332", TipoConta.CORRENTE, new BigDecimal("2999.99"), new BigDecimal("5000.00"), StatusConta.ATIVA, 1L, Instant.now());

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));

            contaService.deleteById(id, auth);

            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(contaRepository).findById(1L);
            verify(contaRepository).delete(conta);
        }

        @Test
        void deleteByIdGerenteNaoEncontrado() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> contaService.deleteById(id, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(contaRepository, never()).findById(1L);
            verify(contaRepository, never()).delete(any(Conta.class));
        }

    }

}
