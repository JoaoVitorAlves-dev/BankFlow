package com.bankflow.joao.service;

import com.bankflow.joao.domain.entity.*;
import com.bankflow.joao.domain.roles.*;
import com.bankflow.joao.dto.request.ChavePixRequest;
import com.bankflow.joao.dto.response.ChavePixResponse;
import com.bankflow.joao.mapper.ChavePixMapper;
import com.bankflow.joao.repository.ChavePixRepository;
import com.bankflow.joao.repository.ContaRepository;
import com.bankflow.joao.repository.GerenteRepository;
import com.bankflow.joao.service.pagamento.ChavePixService;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ChavePixServiceTest {

    @Mock
    private ChavePixRepository chavePixRepository;

    @Mock
    private ContaRepository contaRepository;

    @Mock
    private GerenteRepository gerenteRepository;

    @InjectMocks
    private ChavePixService chavePixService;

    @Nested
    class Visualizar {

        @Test
        void visualizar() {
            Pageable pageable = PageRequest.of(0, 2);

            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");

            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());

            ChavePix c1 = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2990.00", true, Instant.now());
            ChavePix c2 = new ChavePix(2L, conta, TipoChave.CPF, "3220.00", true, Instant.now());
            ChavePix c3 = new ChavePix(3L, conta, TipoChave.EMAIL, "8990.00", true, Instant.now());

            Page<ChavePix> page = new PageImpl<>(List.of(c1, c2, c3), pageable, 3);

            when(chavePixRepository.findAll(pageable)).thenReturn(page);

            Page<ChavePixResponse> pages = chavePixService.visualizar(pageable);

            assertEquals(ChavePixMapper.toDTO(c1), pages.getContent().get(0));
            assertEquals(ChavePixMapper.toDTO(c2), pages.getContent().get(1));
            assertEquals(ChavePixMapper.toDTO(c3), pages.getContent().get(2));

            assertEquals(3, pages.getTotalElements());
            assertEquals(2, pages.getTotalPages());
            assertEquals(0, pages.getNumber());
            assertEquals(2, pages.getSize());
            verify(chavePixRepository).findAll(pageable);
        }
    }

    @Nested
    class Criar {

        @Test
        void criar() {
            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            ChavePixRequest req = new ChavePixRequest(1L, TipoChave.ALEATORIA, "2999.99");
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", true, Instant.now());
            ChavePixResponse resposta = new ChavePixResponse(entity.getConta().getId(), entity.getTipo(), entity.getValor(), entity.getAtiva(), entity.getCriadaEm());

            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));
            when(chavePixRepository.save(entity)).thenReturn(entity);

            try (MockedStatic<ChavePixMapper> mocked = mockStatic(ChavePixMapper.class)) {
                mocked.when(() -> ChavePixMapper.toEntity(req, conta)).thenReturn(entity);
                mocked.when(() -> ChavePixMapper.toDTO(entity)).thenReturn(resposta);

                ChavePixResponse response = chavePixService.criar(req);

                assertEquals(resposta, response);
                mocked.verify(() -> ChavePixMapper.toEntity(req, conta));
                mocked.verify(() -> ChavePixMapper.toDTO(entity));
                verify(contaRepository).findById(req.contaId());
                verify(chavePixRepository).save(entity);
            }
        }

        @Test
        void criarContaNaoEncontrada() {
            ChavePixRequest req = new ChavePixRequest(1L, TipoChave.ALEATORIA, "2999.99");
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.criar(req));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(contaRepository).findById(req.contaId());
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }

        @Test
        void criarUsuarioInativo() {
            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ENCERRADO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.BLOQUEADA, 1L, Instant.now());
            ChavePixRequest req = new ChavePixRequest(1L, TipoChave.ALEATORIA, "2999.99");

            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.criar(req));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(contaRepository).findById(req.contaId());
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }
    }

    @Nested
    class Atualizar {

        @Test
        void atualizar() {
            Long id = 1L;
            ChavePixRequest req = new ChavePixRequest(1L, TipoChave.ALEATORIA, "2999.99");

            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", true, Instant.now());
            ChavePixResponse resposta = new ChavePixResponse(entity.getConta().getId(), entity.getTipo(), entity.getValor(), entity.getAtiva(), entity.getCriadaEm());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));
            when(chavePixRepository.save(entity)).thenReturn(entity);

            try (MockedStatic<ChavePixMapper> mocked = mockStatic(ChavePixMapper.class)) {
                mocked.when(() -> ChavePixMapper.toDTO(entity)).thenReturn(resposta);

                ChavePixResponse response = chavePixService.atualizar(id, req);

                assertEquals(resposta, response);
                mocked.verify(() -> ChavePixMapper.toDTO(entity));
                verify(chavePixRepository).findById(id);
                verify(contaRepository).findById(req.contaId());
                verify(chavePixRepository).save(entity);
            }
        }

        @Test
        void atualiarChavePixNaoEncontrada() {
            Long id = 1L;
            ChavePixRequest req = new ChavePixRequest(1L, TipoChave.ALEATORIA, "2999.99");

            when(chavePixRepository.findById(id)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.atualizar(id, req));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(contaRepository, never()).findById(req.contaId());
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }

        @Test
        void atualizarContaNaoEncontrada() {
            Long id = 1L;
            ChavePixRequest req = new ChavePixRequest(1L, TipoChave.ALEATORIA, "2999.99");

            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", true, Instant.now());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.atualizar(id, req));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(contaRepository).findById(req.contaId());
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }

        @Test
        void atualizarDesativados() {
            Long id = 1L;
            ChavePixRequest req = new ChavePixRequest(1L, TipoChave.ALEATORIA, "2999.99");

            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ENCERRADO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.BLOQUEADA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", false, Instant.now());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.atualizar(id, req));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(contaRepository).findById(req.contaId());
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }
    }

    @Nested
    class Deletar {

        @Test
        void deletar() {
            Long id = 1L;
            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", false, Instant.now());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));

            chavePixService.deletarAuthenticado(id);

            ArgumentCaptor<ChavePix> captor = ArgumentCaptor.forClass(ChavePix.class);

            verify(chavePixRepository).delete(captor.capture());

            ChavePix value = captor.getValue();

            verify(chavePixRepository).findById(id);
            verify(chavePixRepository).delete(entity);
            assertEquals(usuario, value.getConta().getUsuario());
            assertEquals(agencia, value.getConta().getAgencia());
            assertEquals(conta, value.getConta());
        }

        @Test
        void deletarChavePixNaoEncontrada() {
            Long id = 99L;
            when(chavePixRepository.findById(id)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.deletarAuthenticado(id));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(chavePixRepository).findById(id);
            verify(chavePixRepository, never()).delete(any(ChavePix.class));
        }

        @Test
        void deletarFalse() {
            Long id = 1L;
            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", true, Instant.now());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.deletarAuthenticado(id));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(chavePixRepository).findById(id);
            verify(chavePixRepository, never()).delete(entity);
        }
    }

    @Nested
    class Desativar {

        @Test
        void desativar() {
            Long id = 1L;

            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", true, Instant.now());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));

            chavePixService.desativar(id);

            ArgumentCaptor<ChavePix> captor = ArgumentCaptor.forClass(ChavePix.class);

            verify(chavePixRepository).save(captor.capture());

            ChavePix value = captor.getValue();

            verify(chavePixRepository).findById(id);
            verify(chavePixRepository).save(entity);
            assertFalse(value.getAtiva());
            assertEquals(usuario, value.getConta().getUsuario());
            assertEquals(agencia, value.getConta().getAgencia());
            assertEquals(conta, value.getConta());
        }

        @Test
        void desativarChavePixNaoEncontrada() {
            Long id = 99L;
            when(chavePixRepository.findById(id)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.desativar(id));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(chavePixRepository).findById(id);
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }

        @Test
        void desativarChavePixJaDesativada() {
            Long id = 1L;

            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", false, Instant.now());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.desativar(id));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(chavePixRepository).findById(id);
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }
    }

    @Nested
    class VerChaveGerente {

        @Test
        void verChaveGerente() {
            Authentication auth = new UsernamePasswordAuthenticationToken("marliesterdasilva@nokia.com", null, List.of());
            Pageable pageable = PageRequest.of(0, 2);
            Usuario usuario = new Usuario(1L, "Marli Ester Tânia da Silva", "855.889.713-10", "marliesterdasilva@nokia.com", "PXb1Cr03cb", Role.GERENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "São Luís", "MA");
            Gerente gerente = new Gerente(1L, usuario, agencia, "919", true);

            Usuario ud = new Usuario(2L, "Marli Ester", "122.889.713-10", "marliester@nokia.com", "PXb1Cr03cb", Role.GERENTE, StatusUsuario.ATIVO, null);
            Conta conta = new Conta(1L, ud, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());

            ChavePix c1 = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2990.00", true, Instant.now());
            ChavePix c2 = new ChavePix(2L, conta, TipoChave.CPF, "3220.00", true, Instant.now());
            ChavePix c3 = new ChavePix(3L, conta, TipoChave.EMAIL, "8990.00", true, Instant.now());

            Page<ChavePix> pages = new PageImpl<>(List.of(c1, c2, c3), pageable, 3);

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(chavePixRepository.findAllByContaAgenciaId(gerente.getAgencia().getId(), pageable)).thenReturn(pages);

            Page<ChavePixResponse> page = chavePixService.verChaveGerente(auth, pageable);

            assertEquals(ChavePixMapper.toDTO(c1), page.getContent().get(0));
            assertEquals(ChavePixMapper.toDTO(c2), page.getContent().get(1));
            assertEquals(ChavePixMapper.toDTO(c3), page.getContent().get(2));

            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(chavePixRepository).findAllByContaAgenciaId(gerente.getAgencia().getId(), pageable);
            assertEquals(3, page.getTotalElements());
            assertEquals(2, page.getTotalPages());
            assertEquals(0, page.getNumber());
            assertEquals(2, page.getSize());
        }

        @Test
        void verChaveGerenteNaoEncontrado() {
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
            Pageable pageable = PageRequest.of(0, 2);

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.verChaveGerente(auth, pageable));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
        }
    }

    @Nested
    class VerPropriasChaves {

        @Test
        void verPropriasChaves() {
            Authentication auth = new UsernamePasswordAuthenticationToken("marliesterdasilva@nokia.com", null, List.of());
            Pageable pageable = PageRequest.of(0, 2);
            Usuario ud = new Usuario(2L, "Marli Ester", "122.889.713-10", "marliesterdasilva@nokia.com", "PXb1Cr03cb", Role.GERENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "São Luís", "MA");
            Conta conta = new Conta(1L, ud, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());

            ChavePix c1 = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2990.00", true, Instant.now());
            ChavePix c2 = new ChavePix(2L, conta, TipoChave.CPF, "3220.00", true, Instant.now());
            ChavePix c3 = new ChavePix(3L, conta, TipoChave.EMAIL, "8990.00", true, Instant.now());

            Page<ChavePix> page = new PageImpl<>(List.of(c1, c2, c3), pageable, 3);

            when(chavePixRepository.findAllByContaUsuarioEmail(auth.getName(), pageable)).thenReturn(page);

            Page<ChavePixResponse> pages = chavePixService.verPropriasChaves(auth, pageable);

            assertEquals(ChavePixMapper.toDTO(c1), pages.getContent().get(0));
            assertEquals(ChavePixMapper.toDTO(c2), pages.getContent().get(1));
            assertEquals(ChavePixMapper.toDTO(c3), pages.getContent().get(2));

            verify(chavePixRepository).findAllByContaUsuarioEmail(auth.getName(), pageable);
            assertEquals(3, pages.getTotalElements());
            assertEquals(2, pages.getTotalPages());
            assertEquals(0, pages.getNumber());
            assertEquals(2, pages.getSize());
        }
    }

    @Nested
    class CriarPropriaChave {

        @Test
        void criarPropriaChave() {
            Authentication auth = new UsernamePasswordAuthenticationToken("marliesterdasilva@nokia.com", null, List.of());
            ChavePixRequest req = new ChavePixRequest(1L, TipoChave.ALEATORIA, "2999.99");

            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", true, Instant.now());
            ChavePixResponse resposta = new ChavePixResponse(entity.getConta().getId(), entity.getTipo(), entity.getValor(), entity.getAtiva(), entity.getCriadaEm());

            when(contaRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(conta));
            when(chavePixRepository.save(entity)).thenReturn(entity);

            try (MockedStatic<ChavePixMapper> mocked = mockStatic(ChavePixMapper.class)) {
                mocked.when(() -> ChavePixMapper.toEntity(req, conta)).thenReturn(entity);
                mocked.when(() -> ChavePixMapper.toDTO(entity)).thenReturn(resposta);

                ChavePixResponse response = chavePixService.criarPropriaChave(req, auth);

                mocked.verify(() -> ChavePixMapper.toEntity(req, conta));
                mocked.verify(() -> ChavePixMapper.toDTO(entity));
                verify(contaRepository).findByUsuarioEmail(auth.getName());
                verify(chavePixRepository).save(entity);
                assertEquals(resposta, response);
            }
        }

        @Test
        void criarPropriaChaveContaNaoEncontrada() {
            Authentication auth = new UsernamePasswordAuthenticationToken("marliesterdasilva@nokia.com", null, List.of());
            ChavePixRequest req = new ChavePixRequest(1L, TipoChave.ALEATORIA, "2999.99");

            when(contaRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.criarPropriaChave(req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(contaRepository).findByUsuarioEmail(auth.getName());
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }

        @Test
        void criarPropriaChaveContaUsuarioDesativados() {
            Authentication auth = new UsernamePasswordAuthenticationToken("marliesterdasilva@nokia.com", null, List.of());
            ChavePixRequest req = new ChavePixRequest(1L, TipoChave.ALEATORIA, "2999.99");

            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ENCERRADO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.BLOQUEADA, 1L, Instant.now());

            when(contaRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(conta));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.criarPropriaChave(req, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(contaRepository).findByUsuarioEmail(auth.getName());
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }
    }

    @Nested
    class AtualizarClienteChave {

        @Test
        void atualizarClienteChave() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("levi.thiago.fernandes@focoreducao.com.br", null, List.of());
            ChavePixRequest req = new ChavePixRequest(1L, TipoChave.ALEATORIA, "2999.99");

            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", true, Instant.now());
            ChavePixResponse resposta = new ChavePixResponse(entity.getConta().getId(), entity.getTipo(), entity.getValor(), entity.getAtiva(), entity.getCriadaEm());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));
            when(chavePixRepository.save(entity)).thenReturn(entity);

            try (MockedStatic<ChavePixMapper> mocked = mockStatic(ChavePixMapper.class)) {
                mocked.when(() -> ChavePixMapper.toDTO(entity)).thenReturn(resposta);

                ChavePixResponse response = chavePixService.atualizarClienteChave(id, req, auth);

                mocked.verify(() -> ChavePixMapper.toDTO(entity));
                assertEquals(resposta, response);
                verify(chavePixRepository).findById(id);
                verify(contaRepository).findById(req.contaId());
                verify(chavePixRepository).save(entity);
            }
        }

        @Test
        void atualizarClienteChaveNaoEncontrada() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("levi.thiago.fernandes@focoreducao.com.br", null, List.of());
            ChavePixRequest req = new ChavePixRequest(1L, TipoChave.ALEATORIA, "2999.99");

            when(chavePixRepository.findById(id)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.atualizarClienteChave(id, req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(chavePixRepository).findById(id);
            verify(contaRepository, never()).findById(req.contaId());
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }

        @Test
        void atualizarClienteChaveContaNaoEncontrada() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("levi.thiago.fernandes@focoreducao.com.br", null, List.of());
            ChavePixRequest req = new ChavePixRequest(1L, TipoChave.ALEATORIA, "2999.99");

            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", true, Instant.now());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.atualizarClienteChave(id, req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(chavePixRepository).findById(id);
            verify(contaRepository).findById(req.contaId());
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }

        @Test
        void atualizarClienteContasDiferentes() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("levi.thiago.fernandes@focoreducao.com.br", null, List.of());
            ChavePixRequest req = new ChavePixRequest(1L, TipoChave.ALEATORIA, "2999.99");

            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Usuario u2 = new Usuario(2L, "Levi Thiago", "263.172.023-64", "levi.thiago@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Agencia a2 = new Agencia(2L, "002", "Agencia 002", "Olind", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            Conta conta1 = new Conta(1L, u2, a2, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", true, Instant.now());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta1));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.atualizarClienteChave(id, req, auth));

            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            verify(chavePixRepository).findById(id);
            verify(contaRepository).findById(req.contaId());
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }

        @Test
        void atualizarClienteChaveNaoAutenticado() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("levi.fernandes@focoreducao.com.br", null, List.of());
            ChavePixRequest req = new ChavePixRequest(1L, TipoChave.ALEATORIA, "2999.99");

            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", true, Instant.now());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.atualizarClienteChave(id, req, auth));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
            verify(chavePixRepository).findById(id);
            verify(contaRepository).findById(req.contaId());
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }

        @Test
        void atualizarClienteChaveContasEUsuariosDesativados() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("levi.thiago.fernandes@focoreducao.com.br", null, List.of());
            ChavePixRequest req = new ChavePixRequest(1L, TipoChave.ALEATORIA, "2999.99");

            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ENCERRADO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.BLOQUEADA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", false, Instant.now());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.atualizarClienteChave(id, req, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(chavePixRepository).findById(id);
            verify(contaRepository).findById(req.contaId());
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }
    }

    @Nested
    class DesativarClienteChave {

        @Test
        void desativarClienteChave() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("levi.thiago.fernandes@focoreducao.com.br", null, List.of());
            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", true, Instant.now());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));
            when(chavePixRepository.save(entity)).thenReturn(entity);

            chavePixService.desativarClienteChave(id, auth);

            assertFalse(entity.getAtiva());
            verify(chavePixRepository).findById(id);
            verify(chavePixRepository).save(entity);
        }

        @Test
        void desativarClienteChaveNaoEncontrada() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("levi.thiago.fernandes@focoreducao.com.br", null, List.of());

            when(chavePixRepository.findById(id)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.desativarClienteChave(id, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(chavePixRepository).findById(id);
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }

        @Test
        void desativarClienteEmailsDiferentes() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("levi.thiago@focoreducao.com.br", null, List.of());
            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", true, Instant.now());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.desativarClienteChave(id, auth));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
            verify(chavePixRepository).findById(id);
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }

        @Test
        void desativarClienteContaOuUsuarioDesativados() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("levi.thiago.fernandes@focoreducao.com.br", null, List.of());
            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ENCERRADO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.BLOQUEADA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", false, Instant.now());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.desativarClienteChave(id, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(chavePixRepository).findById(id);
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }
    }

    @Nested
    class DeletarAuthenticado {

        @Test
        void deletar() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("levi.thiago.fernandes@focoreducao.com.br", null, List.of());
            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", false, Instant.now());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));

            chavePixService.deletarAuthenticado(id, auth);

            ArgumentCaptor<ChavePix> captor = ArgumentCaptor.forClass(ChavePix.class);

            verify(chavePixRepository).delete(captor.capture());

            ChavePix value = captor.getValue();

            verify(chavePixRepository).findById(id);
            assertFalse(value.getAtiva());
            assertEquals(TipoConta.CORRENTE, value.getConta().getTipo());
        }

        @Test
        void deletarChavePixNaoEncontrada() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("levi.thiago.fernandes@focoreducao.com.br", null, List.of());

            when(chavePixRepository.findById(id)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.deletarAuthenticado(id, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(chavePixRepository).findById(id);
            verify(chavePixRepository, never()).delete(any(ChavePix.class));
        }

        @Test
        void deletarNaoAuthenticado() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("levi.thiago@focoreducao.com.br", null, List.of());
            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", false, Instant.now());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.deletarAuthenticado(id, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(chavePixRepository).findById(id);
            verify(chavePixRepository, never()).delete(any(ChavePix.class));
        }

        @Test
        void deletarChavePixAtiva() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("levi.thiago.fernandes@focoreducao.com.br", null, List.of());
            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", true, Instant.now());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.deletarAuthenticado(id, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(chavePixRepository).findById(id);
            verify(chavePixRepository, never()).delete(any(ChavePix.class));
        }

        @Test
        void deletarContaDesativada() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("levi.thiago.fernandes@focoreducao.com.br", null, List.of());
            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ENCERRADA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", false, Instant.now());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.deletarAuthenticado(id, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(chavePixRepository).findById(id);
            verify(chavePixRepository, never()).delete(any(ChavePix.class));
        }

        @Test
        void deletarUsuarioDesativado() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("levi.thiago.fernandes@focoreducao.com.br", null, List.of());
            Usuario usuario = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ENCERRADO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");
            Conta conta = new Conta(1L, usuario, agencia, "929129", TipoConta.CORRENTE, new BigDecimal("39293.90"), new BigDecimal("23999.00"), StatusConta.ATIVA, 1L, Instant.now());
            ChavePix entity = new ChavePix(1L, conta, TipoChave.ALEATORIA, "2999.99", false, Instant.now());

            when(chavePixRepository.findById(id)).thenReturn(Optional.of(entity));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.deletarAuthenticado(id, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(chavePixRepository).findById(id);
            verify(chavePixRepository, never()).delete(any(ChavePix.class));
        }

    }

}
