package com.bankflow.joao.service;

import com.bankflow.joao.domain.entity.Agencia;
import com.bankflow.joao.dto.request.AgenciaRequest;
import com.bankflow.joao.dto.response.AgenciaResponse;
import com.bankflow.joao.mapper.AgenciaMapper;
import com.bankflow.joao.repository.AgenciaRepository;
import com.bankflow.joao.service.conta.AgenciaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AgenciaServiceTest {

    @Mock
    private AgenciaRepository agenciaRepository;

    @InjectMocks
    private AgenciaService agenciaService;

    @Captor
    private ArgumentCaptor<Agencia> agenciaCaptor;

    @Test
    void listarAgencias() {
        Pageable pageable = PageRequest.of(0, 2, Sort.by("nome"));

        Agencia a1 = new Agencia(1L, "0001", "Agencia 0001", "Joinvile", "SC");
        Agencia a2 = new Agencia(2L, "0002", "Agencia 0002", "Joinvile", "SC");
        Agencia a3 = new Agencia(3L, "0003", "Agencia 0003", "Joinvile", "SC");

        Page<Agencia> paginas = new PageImpl<>(List.of(a1, a2, a3), pageable, 3);

        when(agenciaRepository.findAll(pageable)).thenReturn(paginas);

        Page<AgenciaResponse> listar = agenciaService.listar(pageable);

        assertEquals(AgenciaMapper.toDTO(a1), listar.getContent().get(0));
        assertEquals(AgenciaMapper.toDTO(a2), listar.getContent().get(1));
        assertEquals(AgenciaMapper.toDTO(a3), listar.getContent().get(2));

        assertEquals(3, listar.getTotalElements());
        assertEquals(2, listar.getTotalPages());
        assertEquals(0, listar.getNumber());
        assertEquals(2, listar.getSize());

        verify(agenciaRepository).findAll(pageable);
    }

    @Test
    void criarAgencia() {
        AgenciaRequest request = new AgenciaRequest("89520-000", "Agencia ZERO", "Balneario", "Santa Catarina");

        when(agenciaRepository.save(any(Agencia.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        agenciaService.criar(request);

        verify(agenciaRepository).save(agenciaCaptor.capture());
        Agencia salva = agenciaCaptor.getValue();

        assertEquals("Agencia ZERO", salva.getNome());
        assertEquals("Balneario", salva.getCidade());
        assertEquals("89520-000", salva.getCodigo());
        assertEquals("Santa Catarina", salva.getEstado());
    }

    @Test
    void atualizarAgencia() {
        Agencia existente = new Agencia();
        existente.setNome("Agencia Antiga");

        AgenciaRequest agencia = new AgenciaRequest("1021102-121", "Agencia Nova", "Angra", "Rio de Janeiro");

        when(agenciaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(agenciaRepository.save(any(Agencia.class))).thenAnswer(inv -> inv.getArgument(0));

        agenciaService.atualizar(1L, agencia);

        verify(agenciaRepository).save(agenciaCaptor.capture());
        Agencia salva = agenciaCaptor.getValue();

        assertEquals("Agencia Nova", salva.getNome());
        assertEquals("Angra", salva.getCidade());
    }

    @Test
    void atualizarAgencia_inexistente() {
        AgenciaRequest agencia = new AgenciaRequest("1021102-121", "Agencia nova", "Angra", "Rio de Janeiro");

        when(agenciaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> agenciaService.atualizar(99L, agencia));

        verify(agenciaRepository, never()).save(any());
    }

    @Test
    void deletarAgencia() {
        Agencia agencia = new Agencia();
        agencia.setNome("Agencia");

        when(agenciaRepository.findById(1L)).thenReturn(Optional.of(agencia));

        agenciaService.deletar(1L);

        verify(agenciaRepository).delete(agencia);
    }

}
