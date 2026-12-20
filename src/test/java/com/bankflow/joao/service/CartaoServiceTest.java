package com.bankflow.joao.service;

import com.bankflow.joao.domain.entity.*;
import com.bankflow.joao.domain.roles.*;
import com.bankflow.joao.dto.request.CartaoRequest;
import com.bankflow.joao.dto.response.CartaoResponse;
import com.bankflow.joao.mapper.CartaoMapper;
import com.bankflow.joao.repository.CartaoRepository;
import com.bankflow.joao.repository.ContaRepository;
import com.bankflow.joao.repository.GerenteRepository;
import com.bankflow.joao.service.cartao.CartaoService;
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
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartaoServiceTest {

    @Mock
    CartaoRepository cartaoRepository;

    @Mock
    ContaRepository contaRepository;

    @Mock
    GerenteRepository gerenteRepository;

    @InjectMocks
    CartaoService cartaoService;

    @Nested
    class ListarCartaoGerentes {

        @Test
        void listarCartaoGerentes() {
            Authentication auth = new UsernamePasswordAuthenticationToken("nicolemariafigueiredo@aprimor.com", null, List.of());
            Pageable pageable = PageRequest.of(0, 2);

            Usuario usuario = new Usuario(1L, "Nicole Maria Teresinha Figueiredo", "217.660.601-96", "nicolemariafigueiredo@aprimor.com", "t2Lo4ShbtD", Role.GERENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");

            Gerente gerente = new Gerente(1L, usuario, agencia, "01", true);

            Usuario u1 = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Usuario u2 = new Usuario(2L, "Laura Cristiane das Neves", "149.109.094-43", "laura-dasneves91@ambiente.sp.gov.br", "AqNdQNlKRG", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Usuario u3 = new Usuario(3L, "Yago Manuel Pedro Henrique Carvalho", "689.857.008-04", "yago.manuel.carvalho@infouai.com", "htBkJLjJ4P", Role.CLIENTE, StatusUsuario.ATIVO, null);

            Conta conta1 = new Conta(1L, u1, agencia, "0293", TipoConta.POUPANCA, new BigDecimal("2003.23"), new BigDecimal("5000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Conta conta2 = new Conta(2L, u2, agencia, "2393", TipoConta.CORRENTE, new BigDecimal("4387.54"), new BigDecimal("8000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Conta conta3 = new Conta(3L, u3, agencia, "5593", TipoConta.CORRENTE, new BigDecimal("5329.02"), new BigDecimal("12000.00"), StatusConta.ATIVA, 1L, Instant.now());

            Cartao c1 = new Cartao(1L, conta1, "0932", Bandeira.MASTERCARD, YearMonth.of(2027, 5), new BigDecimal("2000.00"), true);
            Cartao c2 = new Cartao(1L, conta2, "1299", Bandeira.VISA, YearMonth.of(2030, 7), new BigDecimal("5000.00"), true);
            Cartao c3 = new Cartao(1L, conta3, "4321", Bandeira.ELO, YearMonth.of(2035, 2), new BigDecimal("10000.00"), true);

            Page<Cartao> cartaos = new PageImpl<>(List.of(c1, c2, c3), pageable, 3);

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(cartaoRepository.findAllByContaAgenciaId(gerente.getAgencia().getId(), pageable)).thenReturn(cartaos);

            Page<CartaoResponse> resultado = cartaoService.listarCartaoGerente(auth, pageable);

            assertEquals(CartaoMapper.toDTO(c1), resultado.getContent().get(0));
            assertEquals(CartaoMapper.toDTO(c2), resultado.getContent().get(1));
            assertEquals(CartaoMapper.toDTO(c3), resultado.getContent().get(2));

            assertEquals(3, resultado.getTotalElements());
            assertEquals(2, resultado.getTotalPages());
            assertEquals(0, resultado.getNumber());
            assertEquals(2, resultado.getSize());

            verify(cartaoRepository).findAllByContaAgenciaId(gerente.getAgencia().getId(), pageable);
        }

        @Test
        void listarCartaoGerentesGerenteNaoExiste() {
            Authentication auth = new UsernamePasswordAuthenticationToken("Giovanni Giovanni Assis", null, List.of());
            Pageable pageable = PageRequest.of(0, 2);
            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.listarCartaoGerente(auth, pageable));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(cartaoRepository, never()).findAllByContaAgenciaId(anyLong(), any());
        }
    }

    @Nested
    class CriarCartaoGerente {

        @Test
        void criarCartaoGerente() {
            Authentication auth = new UsernamePasswordAuthenticationToken("leandrotheobaptista@easytechconsultoria.com.br", null, List.of());

            Usuario usuarioGerente = new Usuario(1L, "Bárbara Milena Barros", "771.561.938-80", "barbara.milena.barros@fortlar.com.br", "uP6kF3LZBK", Role.GERENTE, StatusUsuario.ATIVO, null);
            Usuario usuario = new Usuario(2L, "Nicolas Kauê da Paz", "694.729.478-91", "nicolas_dapaz@amure.com.br", "8OSm41iJWd", Role.CLIENTE, StatusUsuario.ATIVO, null);

            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");

            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());

            CartaoRequest req = new CartaoRequest(conta.getId(), "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"));

            Gerente gerente = new Gerente(1L, usuarioGerente, agencia, "98983283510", true);

            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);

            CartaoResponse resposta = new CartaoResponse(conta.getId(), "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);

            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));
            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(cartaoRepository.save(cartao)).thenReturn(cartao);

            try (MockedStatic<CartaoMapper> mocked = mockStatic(CartaoMapper.class)) {
                mocked.when(() -> CartaoMapper.toEntity(req, conta)).thenReturn(cartao);
                mocked.when(() -> CartaoMapper.toDTO(cartao)).thenReturn(resposta);

                CartaoResponse response = cartaoService.criarCartaoGerente(req, auth);

                mocked.verify(() -> CartaoMapper.toEntity(req, conta));
                mocked.verify(() -> CartaoMapper.toDTO(cartao));
                assertEquals(resposta, response);
                verify(contaRepository).findById(req.contaId());
                verify(gerenteRepository).findByUsuarioEmail(auth.getName());
                verify(cartaoRepository).save(cartao);
            }
        }

        @Test
        void criarCartaoGerenteContaNaoEncontrada() {
            CartaoRequest req = new CartaoRequest(99L, "1234", Bandeira.ELO, YearMonth.of(2028, 8), new BigDecimal("2000.00"));
            Authentication auth = new UsernamePasswordAuthenticationToken("isaac_thales_lopes@outlock.com", null, List.of());

            when(contaRepository.findById(req.contaId())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.criarCartaoGerente(req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());

            verify(contaRepository).findById(req.contaId());
            verify(gerenteRepository, never()).findByUsuarioEmail(auth.getName());
            verify(cartaoRepository, never()).save(any(Cartao.class));
        }

        @Test
        void criarCartaoGerenteNaoEncontrado() {
            Usuario usuario = new Usuario(1L, "Lucca Theo Benjamin Cavalcanti", "893.726.554-06", "lucca_theo_cavalcanti@r7.com", "hX3rU3Hjr0", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "187", "agencia 0002", "Várzea Grande", "MT");

            Conta conta = new Conta(1L, usuario, agencia, "200", TipoConta.POUPANCA, new BigDecimal("2030.30"), new BigDecimal("2000.00"), StatusConta.ATIVA, 1L, Instant.now());
            CartaoRequest req = new CartaoRequest(conta.getId(), "4313", Bandeira.ELO, YearMonth.of(2028, 8), new BigDecimal("2000.00"));
            Authentication auth = new UsernamePasswordAuthenticationToken("lucca_theo_cavalcanti@r7.com", null, List.of());

            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));
            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.criarCartaoGerente(req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());

            verify(contaRepository).findById(req.contaId());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(cartaoRepository, never()).save(any(Cartao.class));
        }

        @Test
        void criarCartaoGerenteContaAgenciaDiferente() {
            Authentication auth = new UsernamePasswordAuthenticationToken("isaacnoahdarocha@netpont.com.br", null, List.of());

            Usuario usuarioGerente = new Usuario(1L, "Isaac Noah Anderson da Rocha", "015.710.867-81", "isaacnoahdarocha@netpont.com.br", "cPO7m5bsbO", Role.GERENTE, StatusUsuario.ATIVO, null);
            Usuario usuario = new Usuario(2L, "Roberto Marcelo Assis", "323.346.217-49", "robertomarceloassis@badauy.com", "8HS1Nr1gLX", Role.CLIENTE, StatusUsuario.ATIVO, null);

            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Agencia agenciafalsa = new Agencia(2L, "002", "Agencia 002", "São Luís", "MA");

            Conta conta = new Conta(1L, usuario, agenciafalsa, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());

            CartaoRequest req = new CartaoRequest(conta.getId(), "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"));

            Gerente gerente = new Gerente(1L, usuarioGerente, agencia, "98983283510", true);

            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);

            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));
            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.criarCartaoGerente(req, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(contaRepository).findById(req.contaId());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(cartaoRepository, never()).save(cartao);
        }

        @Test
        void criarCartaoGerenteContaOuUsuarioEncerradaOuBloqueada() {
            Authentication auth = new UsernamePasswordAuthenticationToken("andreia_louise_rezende@universo3d.com.br", null, List.of());
            Usuario usuarioGerente = new Usuario(1L, "Andreia Louise Lorena Rezende", "171.853.538-40", "andreia_louise_rezende@universo3d.com.br", "4Kt9hRGiOf", Role.GERENTE, StatusUsuario.ATIVO, null);
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.BLOQUEADO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ENCERRADA, 1L, Instant.now());
            CartaoRequest req = new CartaoRequest(conta.getId(), "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"));
            Gerente gerente = new Gerente(1L, usuarioGerente, agencia, "98983283510", true);
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);

            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));
            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.criarCartaoGerente(req, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(contaRepository).findById(req.contaId());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(cartaoRepository, never()).save(cartao);
        }
    }

    @Nested
    class AtualizarCartaoGerente {

        @Test
        void atualizarCartaoGerente() {
            Long id = 1L;
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.ELO, YearMonth.of(2029, 8), new BigDecimal("3040.00"));
            Authentication auth = new UsernamePasswordAuthenticationToken("jaooo@gmail.com", null, List.of());
            Usuario usuarioGerente = new Usuario(1L, "jv", "932.323.212-02", "jaooo@gmail.com", "SDAdsdaJ9", Role.GERENTE, StatusUsuario.ATIVO, null);
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Gerente gerente = new Gerente(1L, usuarioGerente, agencia, "2102392", true);
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));
            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));
            when(cartaoRepository.save(cartao)).thenReturn(cartao);

            CartaoResponse resposta = new CartaoResponse(conta.getId(), "2333", Bandeira.ELO, YearMonth.of(2029, 8), new BigDecimal("3040.00"), true);

            try (MockedStatic<CartaoMapper> mocked = mockStatic(CartaoMapper.class)) {
                mocked.when(() -> CartaoMapper.toDTO(cartao)).thenReturn(resposta);

                CartaoResponse response = cartaoService.atualizarCartaoGerente(id, req, auth);

                mocked.verify(() -> CartaoMapper.toDTO(cartao));
                verify(cartaoRepository).findById(id);
                verify(gerenteRepository).findByUsuarioEmail(auth.getName());
                verify(contaRepository).findById(req.contaId());
                verify(cartaoRepository).save(cartao);
                assertEquals(resposta, response);
                assertEquals("2333", response.ultimos4());
                assertEquals(Bandeira.ELO, response.bandeira());
                assertEquals(YearMonth.of(2029, 8), response.validade());
                assertEquals(0, new BigDecimal("3040.00").compareTo(response.limite()));
            }
        }

        @Test
        void atualizarCartaoGerenteCartaoNaoEncontrado() {
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.ELO, YearMonth.of(2029, 8), new BigDecimal("3040.00"));
            Authentication auth = new UsernamePasswordAuthenticationToken("jaooo@gmail.com", null, List.of());

            when(cartaoRepository.findById(99L)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.atualizarCartaoGerente(99L, req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(cartaoRepository).findById(99L);
            verify(gerenteRepository, never()).findByUsuarioEmail(auth.getName());
            verify(contaRepository, never()).findById(req.contaId());
            verify(cartaoRepository, never()).save(any(Cartao.class));
        }

        @Test
        void atualizarCartaoGerenteNaoEncontrado() {
            Long id = 1L;
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.ELO, YearMonth.of(2029, 8), new BigDecimal("3040.00"));
            Authentication auth = new UsernamePasswordAuthenticationToken("jaooo@gmail.com", null, List.of());
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.BLOQUEADO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ENCERRADA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));
            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.atualizarCartaoGerente(id, req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(cartaoRepository).findById(id);
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(contaRepository, never()).findById(req.contaId());
            verify(cartaoRepository, never()).save(any(Cartao.class));
        }

        @Test
        void atualizarCartaoGerenteCartaoAgenciasDiferentes() {
            Long id = 1L;
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.ELO, YearMonth.of(2029, 8), new BigDecimal("3040.00"));
            Authentication auth = new UsernamePasswordAuthenticationToken("jaooo@gmail.com", null, List.of());
            Usuario usuarioGerente = new Usuario(1L, "jv", "932.323.212-02", "jaooo@gmail.com", "SDAdsdaJ9", Role.GERENTE, StatusUsuario.ATIVO, null);
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.BLOQUEADO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Agencia agencia2 = new Agencia(2L, "002", "Agencia 002", "São Luís", "MA");
            Gerente gerente = new Gerente(1L, usuarioGerente, agencia, "2102392", true);
            Conta conta = new Conta(1L, usuario, agencia2, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ENCERRADA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));
            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.atualizarCartaoGerente(id, req, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(cartaoRepository).findById(id);
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(contaRepository, never()).findById(req.contaId());
            verify(cartaoRepository, never()).save(any(Cartao.class));
        }

        @Test
        void atualizarCartaoGerenteContaNaoEncontrada() {
            Long id = 1L;
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.ELO, YearMonth.of(2029, 8), new BigDecimal("3040.00"));
            Authentication auth = new UsernamePasswordAuthenticationToken("jaooo@gmail.com", null, List.of());
            Usuario usuarioGerente = new Usuario(1L, "jv", "932.323.212-02", "jaooo@gmail.com", "SDAdsdaJ9", Role.GERENTE, StatusUsuario.ATIVO, null);
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.GERENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Gerente gerente = new Gerente(1L, usuarioGerente, agencia, "2102392", true);
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));
            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.atualizarCartaoGerente(id, req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(cartaoRepository).findById(id);
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(contaRepository).findById(req.contaId());
            verify(cartaoRepository, never()).save(any(Cartao.class));
        }

        @Test
        void atualizarCartaoGerenteContasDiferentes() {
            Long id = 1L;
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.ELO, YearMonth.of(2029, 8), new BigDecimal("3040.00"));
            Authentication auth = new UsernamePasswordAuthenticationToken("jaooo@gmail.com", null, List.of());
            Usuario usuarioGerente = new Usuario(1L, "jv", "932.323.212-02", "jaooo@gmail.com", "SDAdsdaJ9", Role.GERENTE, StatusUsuario.ATIVO, null);
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Usuario usuario2 = new Usuario(3L, "Luana Eduarda", "569.447.383-33", "luana_eduarda@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Gerente gerente = new Gerente(1L, usuarioGerente, agencia, "2102392", true);
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Conta conta2 = new Conta(1L, usuario2, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta2, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));
            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.atualizarCartaoGerente(id, req, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(cartaoRepository).findById(id);
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(contaRepository).findById(req.contaId());
            verify(cartaoRepository, never()).save(any(Cartao.class));
        }

        @Test
        void atualizarCartaoGerenteCartaoDesativado() {
            Long id = 1L;
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.ELO, YearMonth.of(2029, 8), new BigDecimal("3040.00"));
            Authentication auth = new UsernamePasswordAuthenticationToken("jaooo@gmail.com", null, List.of());
            Usuario usuarioGerente = new Usuario(1L, "jv", "932.323.212-02", "jaooo@gmail.com", "SDAdsdaJ9", Role.GERENTE, StatusUsuario.ENCERRADO, null);
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.BLOQUEADO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Gerente gerente = new Gerente(1L, usuarioGerente, agencia, "2102392", false);
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ENCERRADA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), false);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));
            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.atualizarCartaoGerente(id, req, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(cartaoRepository).findById(id);
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(contaRepository).findById(req.contaId());
            verify(cartaoRepository, never()).save(any(Cartao.class));
        }
    }

    @Nested
    class DesativarCartaoGerente {

        @Test
        void desativarCartaoGerente() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("jaooo@gmail.com", null, List.of());

            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Usuario usuarioGerente = new Usuario(1L, "jv", "932.323.212-02", "jaooo@gmail.com", "SDAdsdaJ9", Role.GERENTE, StatusUsuario.ATIVO, null);
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Gerente gerente = new Gerente(1L, usuarioGerente, agencia, "2102392", true);
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));
            when(cartaoRepository.save(cartao)).thenReturn(cartao);

            cartaoService.desativarCartaoGerente(id, auth);

            ArgumentCaptor<Cartao> captor = ArgumentCaptor.forClass(Cartao.class);

            verify(cartaoRepository).save(captor.capture());

            Cartao value = captor.getValue();

            assertFalse(value.getAtivo());

            verify(cartaoRepository).findById(id);
            verify(cartaoRepository).save(cartao);
        }

        @Test
        void desativarCartaoGerenteNaoEncontrado() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("jaooo@gmail.com", null, List.of());

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.desativarCartaoGerente(id, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(cartaoRepository, never()).findById(id);
            verify(cartaoRepository, never()).save(any(Cartao.class));
        }

        @Test
        void desativarCartaoGerenteCartaoNaoEncontrado() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("jaooo@gmail.com", null, List.of());

            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Usuario usuarioGerente = new Usuario(1L, "jv", "932.323.212-02", "jaooo@gmail.com", "SDAdsdaJ9", Role.GERENTE, StatusUsuario.ATIVO, null);
            Gerente gerente = new Gerente(1L, usuarioGerente, agencia, "2102392", true);

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(cartaoRepository.findById(id)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.desativarCartaoGerente(id, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(cartaoRepository).findById(id);
            verify(cartaoRepository, never()).save(any(Cartao.class));
        }

        @Test
        void desativarCartaoGerenteAgenciasDiferentes() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("jaooo@gmail.com", null, List.of());

            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Agencia agencia2 = new Agencia(2L, "002", "Agencia 002", "São Luís", "MA");
            Usuario usuarioGerente = new Usuario(1L, "jv", "932.323.212-02", "jaooo@gmail.com", "SDAdsdaJ9", Role.GERENTE, StatusUsuario.ATIVO, null);
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.BLOQUEADO, null);
            Gerente gerente = new Gerente(1L, usuarioGerente, agencia, "2102392", true);
            Conta conta = new Conta(1L, usuario, agencia2, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.desativarCartaoGerente(id, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(cartaoRepository).findById(id);
            verify(cartaoRepository, never()).save(any(Cartao.class));
        }

        @Test
        void desativarCartaoGerenteCartaoInativo() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("jaooo@gmail.com", null, List.of());

            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Usuario usuarioGerente = new Usuario(1L, "jv", "932.323.212-02", "jaooo@gmail.com", "SDAdsdaJ9", Role.GERENTE, StatusUsuario.ATIVO, null);
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.BLOQUEADO, null);
            Gerente gerente = new Gerente(1L, usuarioGerente, agencia, "2102392", true);
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), false);

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.desativarCartaoGerente(id, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(cartaoRepository).findById(id);
            verify(cartaoRepository, never()).save(any(Cartao.class));
        }
    }

    @Nested
    class DeletarCartaoGerente {

        @Test
        void deletarCartaoGerente() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("jaooo@gmail.com", null, List.of());

            Usuario usuarioGerente = new Usuario(1L, "jv", "932.323.212-02", "jaooo@gmail.com", "SDAdsdaJ9", Role.GERENTE, StatusUsuario.ATIVO, null);
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.GERENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Gerente gerente = new Gerente(1L, usuarioGerente, agencia, "2102392", true);
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), false);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));

            cartaoService.deletarCartaoGerente(id, auth);

            ArgumentCaptor<Cartao> captor = ArgumentCaptor.forClass(Cartao.class);

            verify(cartaoRepository).delete(captor.capture());

            Cartao value = captor.getValue();

            assertFalse(value.getAtivo());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(cartaoRepository).findById(id);
        }

        @Test
        void deletarCartaoGerenteAgenciasDiferentes() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("jaooo@gmail.com", null, List.of());

            Usuario usuarioGerente = new Usuario(1L, "jv", "932.323.212-02", "jaooo@gmail.com", "SDAdsdaJ9", Role.GERENTE, StatusUsuario.ATIVO, null);
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.GERENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Agencia agencia2 = new Agencia(12L, "002", "Agencia 002", "São Luís", "MA");
            Gerente gerente = new Gerente(1L, usuarioGerente, agencia, "2102392", true);
            Conta conta = new Conta(1L, usuario, agencia2, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), false);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.deletarCartaoGerente(id, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(cartaoRepository).findById(id);
            verify(cartaoRepository, never()).delete(cartao);
        }

        @Test
        void deletarCartaoGerenteCartaoAindaAtivo() {
            Long id = 1L;
            Authentication auth = new UsernamePasswordAuthenticationToken("jaooo@gmail.com", null, List.of());

            Usuario usuarioGerente = new Usuario(1L, "jv", "932.323.212-02", "jaooo@gmail.com", "SDAdsdaJ9", Role.GERENTE, StatusUsuario.ATIVO, null);
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.GERENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Gerente gerente = new Gerente(1L, usuarioGerente, agencia, "2102392", true);
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.deletarCartaoGerente(id, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(cartaoRepository).findById(id);
            verify(cartaoRepository, never()).delete(cartao);
        }
    }

    @Nested
    class ListarCartaoCliente {

        @Test
        void listarCartaoCliente() {
            Pageable paginas = PageRequest.of(0, 2);
            Authentication auth = new UsernamePasswordAuthenticationToken("luana_eduarda_goncalves@ceuazul.ind.br", null, List.of());

            Usuario usuario = new Usuario(1L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.GERENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());

            Cartao c1 = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2032, 5), new BigDecimal("36000.00"), true);
            Cartao c2 = new Cartao(2L, conta, "3256", Bandeira.VISA, YearMonth.of(2030, 4), new BigDecimal("9500.00"), true);
            Cartao c3 = new Cartao(3L, conta, "4394", Bandeira.MASTERCARD, YearMonth.of(2035, 8), new BigDecimal("20000.00"), true);

            Page<Cartao> page = new PageImpl<>(List.of(c1, c2, c3), paginas, 3);

            when(cartaoRepository.findAllByContaUsuarioEmail(auth.getName(), paginas)).thenReturn(page);

            Page<CartaoResponse> cartaos = cartaoService.listarCartaoCliente(auth, paginas);

            assertEquals(CartaoMapper.toDTO(c1), cartaos.getContent().get(0));
            assertEquals(CartaoMapper.toDTO(c2), cartaos.getContent().get(1));
            assertEquals(CartaoMapper.toDTO(c3), cartaos.getContent().get(2));

            assertEquals(3, cartaos.getTotalElements());
            assertEquals(2, cartaos.getTotalPages());
            assertEquals(0, cartaos.getNumber());
            assertEquals(2, cartaos.getSize());

            verify(cartaoRepository).findAllByContaUsuarioEmail(auth.getName(), paginas);
        }
    }

    @Nested
    class AtualizarProprioCartao {

        @Test
        void atualizarProprioCartao() {
            Long id = 1L;
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.MASTERCARD, YearMonth.of(2029, 8), new BigDecimal("3040.00"));
            Authentication auth = new UsernamePasswordAuthenticationToken("luana_eduarda_goncalves@ceuazul.ind.br", null, List.of());
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));
            when(cartaoRepository.save(cartao)).thenReturn(cartao);

            CartaoResponse resposta = new CartaoResponse(cartao.getConta().getId(), cartao.getUltimos4(), cartao.getBandeira(), cartao.getValidade(), cartao.getLimite(), cartao.getAtivo());

            try(MockedStatic<CartaoMapper> mocked = mockStatic(CartaoMapper.class)) {
                mocked.when(() -> CartaoMapper.toDTO(cartao)).thenReturn(resposta);

                CartaoResponse response = cartaoService.atualizarProprioCartao(id, req, auth);

                mocked.verify(() -> CartaoMapper.toDTO(cartao));
                assertEquals(resposta, response);
                verify(cartaoRepository).findById(id);
                verify(contaRepository).findById(req.contaId());
                verify(cartaoRepository).save(cartao);
            }
        }

        @Test
        void atualizarProprioCartaoCartaoNaoEncontrado() {
            Long id = 1L;
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.MASTERCARD, YearMonth.of(2029, 8), new BigDecimal("3040.00"));
            Authentication auth = new UsernamePasswordAuthenticationToken("luana_eduarda_goncalves@ceuazul.ind.br", null, List.of());

            when(cartaoRepository.findById(id)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.atualizarProprioCartao(id, req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(cartaoRepository).findById(id);
            verify(contaRepository, never()).findById(req.contaId());
            verify(cartaoRepository, never()).save(any(Cartao.class));
        }

        @Test
        void atualizarProprioCartaoContaNaoEncontrada() {
            Long id = 1L;
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.MASTERCARD, YearMonth.of(2029, 8), new BigDecimal("3040.00"));
            Authentication auth = new UsernamePasswordAuthenticationToken("luana_eduarda_goncalves@ceuazul.ind.br", null, List.of());
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.atualizarProprioCartao(id, req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(cartaoRepository).findById(id);
            verify(contaRepository).findById(req.contaId());
            verify(cartaoRepository, never()).save(cartao);
        }

        @Test
        void atualizarProprioCartaoSemPermissaoParaAlterarConta() {
            Long id = 1L;
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.MASTERCARD, YearMonth.of(2029, 8), new BigDecimal("3040.00"));
            Authentication auth = new UsernamePasswordAuthenticationToken("maistalvesvocenaoentenda@gmail.com", null, List.of());
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.atualizarProprioCartao(id, req, auth));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
            verify(cartaoRepository).findById(id);
            verify(contaRepository).findById(req.contaId());
            verify(cartaoRepository, never()).save(cartao);
        }

        @Test
        void atualizarProprioCartaoDesativado() {
            Long id = 1L;
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.MASTERCARD, YearMonth.of(2029, 8), new BigDecimal("3040.00"));
            Authentication auth = new UsernamePasswordAuthenticationToken("luana_eduarda_goncalves@ceuazul.ind.br", null, List.of());
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), false);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.atualizarProprioCartao(id, req, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(cartaoRepository).findById(id);
            verify(contaRepository).findById(req.contaId());
            verify(cartaoRepository, never()).save(cartao);
        }
    }

    @Nested
    class Listar {

        @Test
        void listar() {
            Pageable paginas = PageRequest.of(0, 2);

            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "Olinda", "PE");

            Usuario u1 = new Usuario(1L, "Levi Thiago Geraldo Fernandes", "263.972.023-64", "levi.thiago.fernandes@focoreducao.com.br", "F0oOl7OPSc", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Usuario u2 = new Usuario(2L, "Laura Cristiane das Neves", "149.109.094-43", "laura-dasneves91@ambiente.sp.gov.br", "AqNdQNlKRG", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Usuario u3 = new Usuario(3L, "Yago Manuel Pedro Henrique Carvalho", "689.857.008-04", "yago.manuel.carvalho@infouai.com", "htBkJLjJ4P", Role.CLIENTE, StatusUsuario.ATIVO, null);

            Conta conta1 = new Conta(1L, u1, agencia, "0293", TipoConta.POUPANCA, new BigDecimal("2003.23"), new BigDecimal("5000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Conta conta2 = new Conta(2L, u2, agencia, "2393", TipoConta.CORRENTE, new BigDecimal("4387.54"), new BigDecimal("8000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Conta conta3 = new Conta(3L, u3, agencia, "5593", TipoConta.CORRENTE, new BigDecimal("5329.02"), new BigDecimal("12000.00"), StatusConta.ATIVA, 1L, Instant.now());

            Cartao c1 = new Cartao(1L, conta1, "0932", Bandeira.MASTERCARD, YearMonth.of(2027, 5), new BigDecimal("2000.00"), true);
            Cartao c2 = new Cartao(1L, conta2, "1299", Bandeira.VISA, YearMonth.of(2030, 7), new BigDecimal("5000.00"), true);
            Cartao c3 = new Cartao(1L, conta3, "4321", Bandeira.ELO, YearMonth.of(2035, 2), new BigDecimal("10000.00"), true);

            Page<Cartao> cartoes = new PageImpl<>(List.of(c1, c2, c3), paginas, 3);

            when(cartaoRepository.findAll(paginas)).thenReturn(cartoes);

            Page<CartaoResponse> cartaos = cartaoService.listar(paginas);

            assertEquals(CartaoMapper.toDTO(c1), cartaos.getContent().get(0));
            assertEquals(CartaoMapper.toDTO(c2), cartaos.getContent().get(1));
            assertEquals(CartaoMapper.toDTO(c3), cartaos.getContent().get(2));

            assertEquals(3, cartaos.getTotalElements());
            assertEquals(2, cartaos.getTotalPages());
            assertEquals(0, cartaos.getNumber());
            assertEquals(2, cartaos.getSize());
            verify(cartaoRepository).findAll(paginas);
        }
    }

    @Nested
    class Criar {

        @Test
        void criar() {
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.ELO, YearMonth.of(2029, 8), new BigDecimal("3040.00"));
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2333", Bandeira.ELO, YearMonth.of(2029, 8), new BigDecimal("3040.00"), false);
            CartaoResponse resposta = new CartaoResponse(cartao.getConta().getId(), cartao.getUltimos4(), cartao.getBandeira(), cartao.getValidade(), cartao.getLimite(), cartao.getAtivo());

            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));
            when(cartaoRepository.save(cartao)).thenReturn(cartao);

            try (MockedStatic<CartaoMapper> mocked = mockStatic(CartaoMapper.class)) {
                mocked.when(() -> CartaoMapper.toEntity(req, conta)).thenReturn(cartao);
                mocked.when(() -> CartaoMapper.toDTO(cartao)).thenReturn(resposta);

                CartaoResponse response = cartaoService.criar(req);

                mocked.verify(() -> CartaoMapper.toEntity(req, conta));
                mocked.verify(() -> CartaoMapper.toDTO(cartao));
                assertEquals(resposta, response);
                verify(contaRepository).findById(req.contaId());
                verify(cartaoRepository).save(cartao);
            }
        }

        @Test
        void criarCartaoNaoEncontrado() {
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.ELO, YearMonth.of(2029, 8), new BigDecimal("3040.00"));

            when(contaRepository.findById(req.contaId())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.criar(req));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(contaRepository).findById(req.contaId());
            verify(cartaoRepository, never()).save(any(Cartao.class));
        }

        @Test
        void criarCartaoContaOuUsuarioInativos() {
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.ELO, YearMonth.of(2029, 8), new BigDecimal("3040.00"));
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ENCERRADO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ENCERRADA, 1L, Instant.now());

            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));

            assertThrows(ResponseStatusException.class, () -> cartaoService.criar(req));
            verify(contaRepository).findById(req.contaId());
            verify(cartaoRepository, never()).save(any(Cartao.class));
        }
    }

    @Nested
    class Atualizar {

        @Test
        void atualizar() {
            Long id = 1L;
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.ELO, YearMonth.of(2029, 8), new BigDecimal("3040.00"));
            Usuario usuario = new Usuario(2L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);
            cartao.setValidade(YearMonth.of(2029, 9));
            CartaoResponse resposta = new CartaoResponse(conta.getId(), "2333", Bandeira.ELO, YearMonth.of(2029, 8), new BigDecimal("3040.00"), true);

            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));
            when(cartaoRepository.save(cartao)).thenReturn(cartao);

            try (MockedStatic<CartaoMapper> mocked = mockStatic(CartaoMapper.class)) {
                mocked.when(() -> CartaoMapper.toDTO(cartao)).thenReturn(resposta);

                CartaoResponse response = cartaoService.atualizar(id, req);

                mocked.verify(() -> CartaoMapper.toDTO(cartao));
                assertEquals(resposta, response);
                verify(cartaoRepository).findById(id);
                verify(contaRepository).findById(req.contaId());
                verify(cartaoRepository).save(cartao);
            }
        }

        @Test
        void atualizarCartaoNaoEncontrado() {
            Long id = 1L;
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.ELO, YearMonth.of(2029, 8), new BigDecimal("3040.00"));

            when(cartaoRepository.findById(id)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.atualizar(id, req));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(cartaoRepository).findById(id);
            verify(contaRepository, never()).findById(req.contaId());
            verify(cartaoRepository, never()).save(any(Cartao.class));
        }

        @Test
        void atualiarCartaoContaNaoEncontrada() {
            Long id = 1L;
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.ELO, YearMonth.of(2029, 8), new BigDecimal("3040.00"));
            Usuario usuario = new Usuario(1L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.atualizar(id, req));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(cartaoRepository).findById(id);
            verify(contaRepository).findById(req.contaId());
            verify(cartaoRepository, never()).save(cartao);
        }

        @Test
        void atualizarCartaoContasDiferentes() {
            Long id = 1L;
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.ELO, YearMonth.of(2029, 8), new BigDecimal("3040.00"));
            Usuario usuario = new Usuario(1L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Usuario usuario2 = new Usuario(2L, "Luana Eduarda", "569.247.383-33", "luana_eduarda@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Agencia agencia2 = new Agencia(2L, "004", "Agencia 004", "São Luís", "MA");
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Conta conta2 = new Conta(2L, usuario2, agencia2, "323", TipoConta.CORRENTE, new BigDecimal("300.00"), new BigDecimal("300.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta2, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.atualizar(id, req));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(cartaoRepository).findById(id);
            verify(contaRepository).findById(req.contaId());
            verify(cartaoRepository, never()).save(cartao);
        }

        @Test
        void atualizarCartaoInativos() {
            Long id = 1L;
            CartaoRequest req = new CartaoRequest(1L, "2333", Bandeira.ELO, YearMonth.of(2029, 8), new BigDecimal("3040.00"));
            Usuario usuario = new Usuario(1L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ENCERRADO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ENCERRADA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), false);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));
            when(contaRepository.findById(req.contaId())).thenReturn(Optional.of(conta));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.atualizar(id, req));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(cartaoRepository).findById(id);
            verify(contaRepository).findById(req.contaId());
            verify(cartaoRepository, never()).save(cartao);
        }
    }

    @Nested
    class deletar {

        @Test
        void deletar() {
            Long id = 1L;
            Usuario usuario = new Usuario(1L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), false);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));

            cartaoService.deletar(1L);

            verify(cartaoRepository).findById(id);
            verify(cartaoRepository).delete(cartao);
        }

        @Test
        void deletarCartaoNaoEncontrado() {
            Long id = 99L;

            when(cartaoRepository.findById(id)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.deletar(id));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(cartaoRepository).findById(id);
            verify(cartaoRepository, never()).delete(any(Cartao.class));
        }

        @Test
        void deletarCartaoAtivo() {
            Long id = 1L;
            Usuario usuario = new Usuario(1L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.deletar(id));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(cartaoRepository).findById(id);
            verify(cartaoRepository, never()).delete(any(Cartao.class));
        }
    }

    @Nested
    class desativar {

        @Test
        void desativar() {
            Long id = 1L;
            Usuario usuario = new Usuario(1L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), true);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));
            when(cartaoRepository.save(cartao)).thenReturn(cartao);

            cartaoService.desativar(id);

            ArgumentCaptor<Cartao> captor = ArgumentCaptor.forClass(Cartao.class);

            verify(cartaoRepository).save(captor.capture());

            Cartao value = captor.getValue();

            assertFalse(value.getAtivo());
            verify(cartaoRepository).findById(id);
            verify(cartaoRepository).save(cartao);
        }

        @Test
        void desativarCartaoNaoEncontrado() {
            Long id = 99L;

            when(cartaoRepository.findById(id)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.desativar(id));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(cartaoRepository).findById(id);
            verify(cartaoRepository, never()).save(any(Cartao.class));
        }

        @Test
        void desativarCartaoJaInativo() {
            Long id = 1L;
            Usuario usuario = new Usuario(1L, "Luana Eduarda Mariah Gonçalves", "569.447.383-33", "luana_eduarda_goncalves@ceuazul.ind.br", "UbUlQLbb5e", Role.CLIENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0007", "Agencia 0007", "São Luís", "MA");
            Conta conta = new Conta(1L, usuario, agencia, "3233", TipoConta.POUPANCA, new BigDecimal("4000.00"), new BigDecimal("30000.00"), StatusConta.ATIVA, 1L, Instant.now());
            Cartao cartao = new Cartao(1L, conta, "2918", Bandeira.ELO, YearMonth.of(2030, 5), new BigDecimal("12000.00"), false);
            cartao.setValidade(YearMonth.of(2029, 9));

            when(cartaoRepository.findById(id)).thenReturn(Optional.of(cartao));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> cartaoService.desativar(id));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(cartaoRepository).findById(id);
            verify(cartaoRepository, never()).save(any(Cartao.class));
        }

    }


}
