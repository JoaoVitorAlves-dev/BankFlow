package com.bankflow.joao.service;

import com.bankflow.joao.domain.entity.*;
import com.bankflow.joao.domain.roles.*;
import com.bankflow.joao.dto.request.BoletoRequest;
import com.bankflow.joao.dto.response.BoletoResponse;
import com.bankflow.joao.mapper.BoletoMapper;
import com.bankflow.joao.repository.BoletoRepository;
import com.bankflow.joao.repository.ContaRepository;
import com.bankflow.joao.repository.GerenteRepository;
import com.bankflow.joao.service.pagamento.BoletoService;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BoletoServiceTest {

    @Mock
    private BoletoRepository boletoRepository;

    @Mock
    private ContaRepository contaRepository;

    @Mock
    private GerenteRepository gerenteRepository;

    @InjectMocks
    private BoletoService service;

    @Nested
    class listar {

        @Test
        void listarGerenteBoletos() {
            Authentication auth = new UsernamePasswordAuthenticationToken("marliesterdasilva@nokia.com", null, List.of());
            Pageable pageable = PageRequest.of(0, 2, Sort.by("valor"));

            Usuario usuario = new Usuario(1L, "Marli Ester Tânia da Silva", "855.889.713-10", "marliesterdasilva@nokia.com", "PXb1Cr03cb", Role.GERENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "São Luís", "MA");

            Gerente gerente = new Gerente(1L, usuario, agencia, "919", true);

            Conta conta = new Conta(
                    1L, usuario, agencia, "001", TipoConta.POUPANCA, new BigDecimal("1000.00"),
                    new BigDecimal("5000.00"), StatusConta.ATIVA, 1L, Instant.now()
            );

            Boleto b1 = new Boleto(1L, conta, "194917009", new BigDecimal("1000.00"), LocalDate.of(2028, 8, 2));
            Boleto b2 = new Boleto(2L, conta, "170091949", new BigDecimal("1000.00"), LocalDate.of(2027, 2, 5));
            Boleto b3 = new Boleto(3L, conta, "100994917", new BigDecimal("1000.00"), LocalDate.of(2027, 5, 17));

            Page<Boleto> paginas = new PageImpl<>(List.of(b1, b2, b3), pageable, 3);

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));
            when(boletoRepository.findAllByContaAgenciaId(gerente.getAgencia().getId(), pageable)).thenReturn(paginas);

            Page<BoletoResponse> resultado = service.listarGerente(auth, pageable);

            assertEquals(BoletoMapper.toDTO(b1), resultado.getContent().get(0));
            assertEquals(BoletoMapper.toDTO(b2), resultado.getContent().get(1));
            assertEquals(BoletoMapper.toDTO(b3), resultado.getContent().get(2));

            assertEquals(3, resultado.getTotalElements());
            assertEquals(2, resultado.getTotalPages());
            assertEquals(0, resultado.getNumber());
            assertEquals(2, resultado.getSize());

            verify(boletoRepository).findAllByContaAgenciaId(gerente.getAgencia().getId(), pageable);
        }

        @Test
        void listarGerenteBoletosErroGerente() {
            Authentication auth = new UsernamePasswordAuthenticationToken("Thomas Diogo Rodrigo Almada", null, List.of());
            Pageable pageable = PageRequest.of(0, 2);

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.listarGerente(auth, pageable));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(boletoRepository, never()).findAllByContaAgenciaId(anyLong(), any());
        }

        @Test
        void listarGerenteBoletos_gerente_inativo() {
            Authentication auth = new UsernamePasswordAuthenticationToken("marliesterdasilva@nokia.com", null, List.of());
            Pageable pageable = PageRequest.of(0, 2, Sort.by("valor"));

            Usuario usuario = new Usuario(1L, "Marli Ester Tânia da Silva", "855.889.713-10", "marliesterdasilva@nokia.com", "PXb1Cr03cb", Role.GERENTE, StatusUsuario.ATIVO, null);
            Agencia agencia = new Agencia(1L, "0001", "Agencia 0001", "São Luís", "MA");

            Gerente gerente = new Gerente(1L, usuario, agencia, "919", false);

            when(gerenteRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(gerente));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.listarGerente(auth, pageable));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
            verify(gerenteRepository).findByUsuarioEmail(auth.getName());
            verify(boletoRepository, never()).findAllByContaAgenciaId(anyLong(), any());
        }

    }

    @Nested
    class criarBoleto {

        @Test
        void criarBoleto() {
            BoletoRequest req = new BoletoRequest(1L, "A", new BigDecimal("120.00"), LocalDate.of(2028, 5, 21));
            Conta conta = new Conta();
            Usuario usuario = new Usuario(1L, "jao", "012-121-211-21", "joao1234@gmail.com", "1234", Role.CLIENTE, StatusUsuario.ATIVO, List.of(conta));
            conta.setUsuario(usuario);
            Boleto boleto = new Boleto(1L, conta, "A", new BigDecimal("120.00"), LocalDate.of(2028, 5, 21));
            BoletoResponse resposta = new BoletoResponse(1L, "A", new BigDecimal("120.00"), LocalDate.of(2028, 5, 21), StatusBoleto.EMITIDO);

            Authentication auth = new UsernamePasswordAuthenticationToken("joao1234@gmail.com", null, List.of());

            when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));
            when(boletoRepository.save(any(Boleto.class))).thenReturn(boleto);

            try (MockedStatic<BoletoMapper> mocked = mockStatic(BoletoMapper.class)) {
                mocked.when(() -> BoletoMapper.toEntity(req, conta)).thenReturn(boleto);
                mocked.when(() -> BoletoMapper.toDTO(boleto)).thenReturn(resposta);

                assertEquals(resposta, service.criarBoletoCliente(req, auth));
                verify(contaRepository).findById(1L);
                verify(boletoRepository).save(any(Boleto.class));
            }
        }

        @Test
        void criarBoleto_conta_nao_encontrada() {
            Conta conta = new Conta();
            Usuario usuario = new Usuario(1L, "jao", "012-121-211-21", "joao1234@gmail.com", "1234", Role.CLIENTE, StatusUsuario.ATIVO, List.of(conta));
            BoletoRequest req = new BoletoRequest(1L, "A", new BigDecimal("100.00"), LocalDate.of(2040, 5, 21));
            conta.setUsuario(usuario);

            Authentication auth = new UsernamePasswordAuthenticationToken("joao1234@gmail.com", null, List.of());

            when(contaRepository.findById(1L)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.criarBoletoCliente(req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(contaRepository).findById(1L);
        }

        @Test
        void criarBoleto_erro_authentication() {
            Conta conta = new Conta();
            Usuario usuario = new Usuario(1L, "jao", "012-121-211-21", "joao1234@gmail.com", "1234", Role.CLIENTE, StatusUsuario.ATIVO, List.of(conta));
            BoletoRequest req = new BoletoRequest(1L, "A", new BigDecimal("100.00"), LocalDate.of(2040, 5, 21));
            conta.setUsuario(usuario);

            Authentication auth = new UsernamePasswordAuthenticationToken("joao134@gmail.com", null, List.of());

            when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.criarBoletoCliente(req, auth));

            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            verify(contaRepository).findById(1L);
        }

        @Test
        void criarBoleto_erro_conta_encerrada() {
            Conta conta = new Conta();
            conta.setStatus(StatusConta.ENCERRADA);
            Usuario usuario = new Usuario(1L, "jao", "012-121-211-21", "joao1234@gmail.com", "1234", Role.CLIENTE, StatusUsuario.ATIVO, List.of(conta));
            BoletoRequest req = new BoletoRequest(1L, "A", new BigDecimal("100.00"), LocalDate.of(2040, 5, 21));
            conta.setUsuario(usuario);

            Authentication auth = new UsernamePasswordAuthenticationToken("joao1234@gmail.com", null, List.of());

            when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.criarBoletoCliente(req, auth));

            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
            verify(contaRepository).findById(1L);
        }
    }

    @Nested
    class deletarBoleto_cliente {

        @Test
        void deletarBoleto() {
            Boleto boleto = new Boleto();
            Conta conta = new Conta();
            Usuario usuario = new Usuario(1L, "joao", "012122121", "joao2121@gmail.com", "1234", Role.CLIENTE, StatusUsuario.ATIVO, List.of(conta));

            boleto.setConta(conta);
            conta.setUsuario(usuario);
            boleto.setStatus(StatusBoleto.CANCELADO);

            when(boletoRepository.findById(1L)).thenReturn(Optional.of(boleto));

            Authentication auth = new UsernamePasswordAuthenticationToken("joao2121@gmail.com", null, List.of());

            service.deletarBoletoCliente(1L, auth);

            verify(boletoRepository).delete(boleto);
            verify(boletoRepository).findById(1L);
        }

        @Test
        void deletarBoleto_erro_autenticacao() {
            Boleto boleto = new Boleto();
            Conta conta = new Conta();
            Usuario usuario = new Usuario(1L, "joao", "012122121", "joao2121@gmail.com", "1234", Role.CLIENTE, StatusUsuario.ATIVO, List.of(conta));

            boleto.setConta(conta);
            conta.setUsuario(usuario);
            boleto.setStatus(StatusBoleto.CANCELADO);

            when(boletoRepository.findById(1L)).thenReturn(Optional.of(boleto));

            Authentication auth = new UsernamePasswordAuthenticationToken("joao20@gmail.com", null, List.of());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.deletarBoletoCliente(1L, auth));

            verify(boletoRepository).findById(1L);
            verify(boletoRepository, never()).delete(any(Boleto.class));
            assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        }

        @Test
        void deletarBoleto_erro_status_emitido() {
            Boleto boleto = new Boleto();
            Conta conta = new Conta();
            Usuario usuario = new Usuario(1L, "joao", "012122121", "joao2121@gmail.com", "1234", Role.CLIENTE, StatusUsuario.ATIVO, List.of(conta));

            boleto.setConta(conta);
            conta.setUsuario(usuario);
            boleto.setStatus(StatusBoleto.EMITIDO);

            when(boletoRepository.findById(1L)).thenReturn(Optional.of(boleto));

            Authentication auth = new UsernamePasswordAuthenticationToken("joao2121@gmail.com", null, List.of());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.deletarBoletoCliente(1L, auth));

            verify(boletoRepository).findById(1L);
            verify(boletoRepository, never()).delete(any(Boleto.class));
            assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
        }

        @Test
        void deletarBoleto_erro_boleto_nao_encontrado() {
            Boleto boleto = new Boleto();
            Conta conta = new Conta();
            Usuario usuario = new Usuario(1L, "joao", "012122121", "joao2121@gmail.com", "1234", Role.CLIENTE, StatusUsuario.ATIVO, List.of(conta));

            boleto.setConta(conta);
            conta.setUsuario(usuario);
            boleto.setStatus(StatusBoleto.CANCELADO);

            when(boletoRepository.findById(1L)).thenReturn(Optional.empty());

            Authentication auth = new UsernamePasswordAuthenticationToken("joao2121@gmail.com", null, List.of());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.deletarBoletoCliente(1L, auth));

            verify(boletoRepository).findById(1L);
            verify(boletoRepository, never()).delete(any(Boleto.class));
            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        }

    }

}
