
package com.fincore.fincore.service;

import com.fincore.fincore.model.Recorrencia;
import com.fincore.fincore.model.TipoTransacao;
import com.fincore.fincore.model.Transacao;
import com.fincore.fincore.repository.RecorrenciaRepository;
import com.fincore.fincore.repository.TransacaoRepository;
import com.fincore.fincore.exception.RecorrenciaNaoEncontradaException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
public class RecorrenciaServiceTest {

    @Mock
    private RecorrenciaRepository recorrenciaRepository;

    @Mock
    private TransacaoRepository transacaoRepository;

    @InjectMocks
    private RecorrenciaService recorrenciaService;

    @Test
    void deveCadastrarRecorrencia() {
        Recorrencia recorrencia = new Recorrencia(
                "Mensalidade da academia",
                "Saude",
                TipoTransacao.DESPESA,
                new BigDecimal("99.90"),
                10,
                LocalDate.of(2027, 1, 1),
                null
        );

        when(recorrenciaRepository.save(recorrencia))
                .thenReturn(recorrencia);

        Recorrencia resultado = recorrenciaService.cadastrar(recorrencia);

        assertNotNull(resultado);
        assertEquals(recorrencia, resultado);

        verify(recorrenciaRepository).save(recorrencia);
    }

    @Test
    void deveGerarTransacoesMensais() {
        Recorrencia recorrencia = new Recorrencia(
                "Mensalidade da academia",
                "Saude",
                TipoTransacao.DESPESA,
                new BigDecimal("99.90"),
                10,
                LocalDate.of(2027, 1, 1),
                null
        );

        ReflectionTestUtils.setField(recorrencia, "id", 1L);

        when(recorrenciaRepository.findById(1L))
                .thenReturn(Optional.of(recorrencia));

        when(transacaoRepository.existsByRecorrencia_IdAndDataVencimento(
                1L,
                LocalDate.of(2027, 1, 10)
        )).thenReturn(false);

        when(transacaoRepository.save(any(Transacao.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<Transacao> resultado = recorrenciaService.gerarTransacoes(
                1L,
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 3, 31)
        );

        assertEquals(3, resultado.size());

        assertEquals(
                LocalDate.of(2027, 1, 10),
                resultado.get(0).getDataVencimento()
        );

        assertEquals(
                LocalDate.of(2027, 2, 10),
                resultado.get(1).getDataVencimento()
        );

        assertEquals(
                LocalDate.of(2027, 3, 10),
                resultado.get(2).getDataVencimento()
        );

        verify(transacaoRepository, times(3))
                .save(any(Transacao.class));
    }

    @Test
    void naoDeveGerarTransacoesDuplicadas() {
        Recorrencia recorrencia = new Recorrencia(
                "Mensalidade da academia",
                "Saude",
                TipoTransacao.DESPESA,
                new BigDecimal("99.90"),
                10,
                LocalDate.of(2027, 1, 1),
                null
        );

        ReflectionTestUtils.setField(recorrencia, "id", 1L);

        when(recorrenciaRepository.findById(1L))
                .thenReturn(Optional.of(recorrencia));

        when(transacaoRepository.existsByRecorrencia_IdAndDataVencimento(
                1L,
                LocalDate.of(2027, 1, 10)
        )).thenReturn(true);

        when(transacaoRepository.save(any(Transacao.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<Transacao> resultado = recorrenciaService.gerarTransacoes(
                1L,
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 3, 31)
        );

        assertEquals(2, resultado.size());

        assertEquals(
                LocalDate.of(2027, 2, 10),
                resultado.get(0).getDataVencimento()
        );

        assertEquals(
                LocalDate.of(2027, 3, 10),
                resultado.get(1).getDataVencimento()
        );

        verify(transacaoRepository, times(2))
                .save(any(Transacao.class));
    }

    @Test
    void naoDeveGerarTransacoesComDatasNulas() {
        assertThrows(
                IllegalArgumentException.class,
                () -> recorrenciaService.gerarTransacoes(
                        1L,
                        null,
                        LocalDate.of(2027, 3, 31)
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> recorrenciaService.gerarTransacoes(
                        1L,
                        LocalDate.of(2027, 1, 1),
                        null
                )
        );
    }

    @Test
    void naoDeveGerarTransacoesComDataFinalAnterior() {
        assertThrows(
                IllegalArgumentException.class,
                () -> recorrenciaService.gerarTransacoes(
                        1L,
                        LocalDate.of(2027, 3, 31),
                        LocalDate.of(2027, 1, 1)
                )
        );
    }

    @Test
    void naoDeveGerarTransacoesAntesDaDataInicioDaRecorrencia() {
        Recorrencia recorrencia = new Recorrencia(
                "Mensalidade da academia",
                "Saude",
                TipoTransacao.DESPESA,
                new BigDecimal("99.90"),
                10,
                LocalDate.of(2027, 3, 15),
                null
        );

        ReflectionTestUtils.setField(recorrencia, "id", 1L);

        when(recorrenciaRepository.findById(1L))
                .thenReturn(Optional.of(recorrencia));

        when(transacaoRepository.existsByRecorrencia_IdAndDataVencimento(
                1L,
                LocalDate.of(2027, 4, 10)
        )).thenReturn(false);

        when(transacaoRepository.save(any(Transacao.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<Transacao> resultado = recorrenciaService.gerarTransacoes(
                1L,
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 5, 31)
        );

        assertEquals(2, resultado.size());

        assertEquals(
                LocalDate.of(2027, 4, 10),
                resultado.get(0).getDataVencimento()
        );

        assertEquals(
                LocalDate.of(2027, 5, 10),
                resultado.get(1).getDataVencimento()
        );

        verify(transacaoRepository, times(2))
                .save(any(Transacao.class));
    }

    @Test
    void naoDeveGerarTransacoesDepoisDaDataFimDaRecorrencia() {
        Recorrencia recorrencia = new Recorrencia(
                "Mensalidade da academia",
                "Saude",
                TipoTransacao.DESPESA,
                new BigDecimal("99.90"),
                10,
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 2, 15)
        );

        ReflectionTestUtils.setField(recorrencia, "id", 1L);

        when(recorrenciaRepository.findById(1L))
                .thenReturn(Optional.of(recorrencia));

        when(transacaoRepository.existsByRecorrencia_IdAndDataVencimento(
                1L,
                LocalDate.of(2027, 1, 10)
        )).thenReturn(false);

        when(transacaoRepository.save(any(Transacao.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<Transacao> resultado = recorrenciaService.gerarTransacoes(
                1L,
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 4, 30)
        );

        assertEquals(2, resultado.size());

        assertEquals(
                LocalDate.of(2027, 1, 10),
                resultado.get(0).getDataVencimento()
        );

        assertEquals(
                LocalDate.of(2027, 2, 10),
                resultado.get(1).getDataVencimento()
        );

        verify(transacaoRepository, times(2))
                .save(any(Transacao.class));
    }

    @Test
    void naoDeveGerarTransacoesQuandoPeriodoForPosteriorAoFimDaRecorrencia() {
        Recorrencia recorrencia = new Recorrencia(
                "Mensalidade da academia",
                "Saude",
                TipoTransacao.DESPESA,
                new BigDecimal("99.90"),
                10,
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 2, 15)
        );

        ReflectionTestUtils.setField(recorrencia, "id", 1L);

        when(recorrenciaRepository.findById(1L))
                .thenReturn(Optional.of(recorrencia));

        List<Transacao> resultado = recorrenciaService.gerarTransacoes(
                1L,
                LocalDate.of(2027, 3, 1),
                LocalDate.of(2027, 4, 30)
        );

        assertEquals(0, resultado.size());

        verify(transacaoRepository, times(0))
                .save(any(Transacao.class));
    }
    @Test
    void deveAjustarVencimentoEmMesesMaisCurtos() {
        Recorrencia recorrencia = new Recorrencia(
                "Mensalidade",
                "Saude",
                TipoTransacao.DESPESA,
                new BigDecimal("99.90"),
                31,
                LocalDate.of(2027, 1, 1),
                null
        );

        ReflectionTestUtils.setField(recorrencia, "id", 1L);

        when(recorrenciaRepository.findById(1L))
                .thenReturn(Optional.of(recorrencia));

        when(transacaoRepository.save(any(Transacao.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<Transacao> resultado = recorrenciaService.gerarTransacoes(
                1L,
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 3, 31)
        );

        assertEquals(3, resultado.size());

        assertEquals(LocalDate.of(2027, 1, 31),
                resultado.get(0).getDataVencimento());

        assertEquals(LocalDate.of(2027, 2, 28),
                resultado.get(1).getDataVencimento());

        assertEquals(LocalDate.of(2027, 3, 31),
                resultado.get(2).getDataVencimento());

        verify(transacaoRepository, times(3))
                .save(any(Transacao.class));
    }
    @Test
    void naoDeveGerarTransacoesParaRecorrenciaInexistente() {
        when(recorrenciaRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                RecorrenciaNaoEncontradaException.class,
                () -> recorrenciaService.gerarTransacoes(
                        99L,
                        LocalDate.of(2027, 1, 1),
                        LocalDate.of(2027, 3, 31)
                )
        );

        verify(transacaoRepository, times(0))
                .save(any(Transacao.class));
    }
    @Test
    void naoDeveGerarTransacoesQuandoNaoHouverVencimentoNoPeriodo() {
        Recorrencia recorrencia = new Recorrencia(
                "Mensalidade",
                "Saude",
                TipoTransacao.DESPESA,
                new BigDecimal("99.90"),
                10,
                LocalDate.of(2027, 1, 1),
                null
        );

        ReflectionTestUtils.setField(recorrencia, "id", 1L);

        when(recorrenciaRepository.findById(1L))
                .thenReturn(Optional.of(recorrencia));

        List<Transacao> resultado = recorrenciaService.gerarTransacoes(
                1L,
                LocalDate.of(2027, 1, 11),
                LocalDate.of(2027, 1, 31)
        );

        assertEquals(0, resultado.size());

        verify(transacaoRepository, times(0))
                .save(any(Transacao.class));
    }
}
