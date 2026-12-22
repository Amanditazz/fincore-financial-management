
package com.fincore.fincore.service;

import com.fincore.fincore.dto.FluxoCaixa;
import com.fincore.fincore.exception.TransacaoInvalidaException;
import com.fincore.fincore.model.StatusTransacao;
import com.fincore.fincore.model.TipoTransacao;
import com.fincore.fincore.model.Transacao;
import com.fincore.fincore.repository.TransacaoRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransacaoServiceTest {

    @Mock
    private TransacaoRepository transacaoRepository;

    @InjectMocks
    private TransacaoService transacaoService;

    @Test
    void deveLancarExcecaoQuandoDatasForemNulas() {

        assertThrows(
                TransacaoInvalidaException.class,
                () -> transacaoService.calcularFluxoCaixa(
                        null,
                        null,
                        null
                )
        );

        verifyNoInteractions(transacaoRepository);
    }

    @Test
    void deveLancarExcecaoQuandoDataFinalForAnteriorADataInicial() {

        LocalDate inicio = LocalDate.of(2026, 12, 20);
        LocalDate fim = LocalDate.of(2026, 12, 10);

        assertThrows(
                TransacaoInvalidaException.class,
                () -> transacaoService.calcularFluxoCaixa(
                        inicio,
                        fim,
                        null
                )
        );

        verifyNoInteractions(transacaoRepository);
    }

    @Test
    void deveCalcularCorretamenteReceitasDespesasESaldoRealizado() {

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 31);

        Transacao receita = new Transacao(
                "Salário",
                "Trabalho",
                TipoTransacao.RECEITA,
                new BigDecimal("3000.00"),
                LocalDate.of(2026, 12, 5),
                StatusTransacao.LIQUIDADO,
                LocalDate.of(2026, 12, 5),
                null
        );

        Transacao despesa = new Transacao(
                "Aluguel",
                "Moradia",
                TipoTransacao.DESPESA,
                new BigDecimal("1200.00"),
                LocalDate.of(2026, 12, 10),
                StatusTransacao.LIQUIDADO,
                LocalDate.of(2026, 12, 10),
                null
        );

        when(transacaoRepository.buscarPorLiquidacaoNoPeriodo(
                null,
                TipoTransacao.RECEITA,
                StatusTransacao.LIQUIDADO,
                inicio,
                fim
        )).thenReturn(List.of(receita));

        when(transacaoRepository.buscarPorLiquidacaoNoPeriodo(
                null,
                TipoTransacao.DESPESA,
                StatusTransacao.LIQUIDADO,
                inicio,
                fim
        )).thenReturn(List.of(despesa));

        when(transacaoRepository.buscarPorVencimentoNoPeriodo(
                null,
                TipoTransacao.RECEITA,
                StatusTransacao.PENDENTE,
                inicio,
                fim
        )).thenReturn(List.of());

        when(transacaoRepository.buscarPorVencimentoNoPeriodo(
                null,
                TipoTransacao.DESPESA,
                StatusTransacao.PENDENTE,
                inicio,
                fim
        )).thenReturn(List.of());

        FluxoCaixa resultado = transacaoService.calcularFluxoCaixa(
                inicio,
                fim,
                null
        );

        assertEquals(
                new BigDecimal("3000.00"),
                resultado.getTotalReceitasRealizadas()
        );

        assertEquals(
                new BigDecimal("1200.00"),
                resultado.getTotalDespesasRealizadas()
        );

        assertEquals(
                new BigDecimal("1800.00"),
                resultado.getSaldoRealizado()
        );
    }

    @Test
    void deveCalcularCorretamenteReceitasDespesasPendentesESaldoProjetado() {

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 31);

        Transacao receitaPendente = new Transacao(
                "Pagamento de serviço",
                "Serviços",
                TipoTransacao.RECEITA,
                new BigDecimal("500.00"),
                LocalDate.of(2026, 12, 15),
                StatusTransacao.PENDENTE,
                null,
                null
        );

        Transacao despesaPendente = new Transacao(
                "Conta de energia",
                "Moradia",
                TipoTransacao.DESPESA,
                new BigDecimal("200.00"),
                LocalDate.of(2026, 12, 20),
                StatusTransacao.PENDENTE,
                null,
                null
        );

        when(transacaoRepository.buscarPorLiquidacaoNoPeriodo(
                null,
                TipoTransacao.RECEITA,
                StatusTransacao.LIQUIDADO,
                inicio,
                fim
        )).thenReturn(List.of());

        when(transacaoRepository.buscarPorLiquidacaoNoPeriodo(
                null,
                TipoTransacao.DESPESA,
                StatusTransacao.LIQUIDADO,
                inicio,
                fim
        )).thenReturn(List.of());

        when(transacaoRepository.buscarPorVencimentoNoPeriodo(
                null,
                TipoTransacao.RECEITA,
                StatusTransacao.PENDENTE,
                inicio,
                fim
        )).thenReturn(List.of(receitaPendente));

        when(transacaoRepository.buscarPorVencimentoNoPeriodo(
                null,
                TipoTransacao.DESPESA,
                StatusTransacao.PENDENTE,
                inicio,
                fim
        )).thenReturn(List.of(despesaPendente));

        FluxoCaixa resultado = transacaoService.calcularFluxoCaixa(
                inicio,
                fim,
                null
        );

        assertEquals(
                new BigDecimal("0"),
                resultado.getSaldoRealizado()
        );

        assertEquals(
                new BigDecimal("500.00"),
                resultado.getTotalReceitasPendentes()
        );

        assertEquals(
                new BigDecimal("200.00"),
                resultado.getTotalDespesasPendentes()
        );

        assertEquals(
                new BigDecimal("300.00"),
                resultado.getSaldoProjetado()
        );
    }

    @Test
    void deveAplicarFiltroDeCategoriaSemEspacosExtras() {

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 31);

        Transacao receita = new Transacao(
                "Salário",
                "Trabalho",
                TipoTransacao.RECEITA,
                new BigDecimal("700.00"),
                LocalDate.of(2026, 12, 5),
                StatusTransacao.LIQUIDADO,
                LocalDate.of(2026, 12, 5),
                null
        );

        when(transacaoRepository.buscarPorLiquidacaoNoPeriodo(
                "Trabalho",
                TipoTransacao.RECEITA,
                StatusTransacao.LIQUIDADO,
                inicio,
                fim
        )).thenReturn(List.of(receita));

        when(transacaoRepository.buscarPorLiquidacaoNoPeriodo(
                "Trabalho",
                TipoTransacao.DESPESA,
                StatusTransacao.LIQUIDADO,
                inicio,
                fim
        )).thenReturn(List.of());

        when(transacaoRepository.buscarPorVencimentoNoPeriodo(
                "Trabalho",
                TipoTransacao.RECEITA,
                StatusTransacao.PENDENTE,
                inicio,
                fim
        )).thenReturn(List.of());

        when(transacaoRepository.buscarPorVencimentoNoPeriodo(
                "Trabalho",
                TipoTransacao.DESPESA,
                StatusTransacao.PENDENTE,
                inicio,
                fim
        )).thenReturn(List.of());

        FluxoCaixa resultado = transacaoService.calcularFluxoCaixa(
                inicio,
                fim,
                "  Trabalho  "
        );

        assertEquals(
                new BigDecimal("700.00"),
                resultado.getTotalReceitasRealizadas()
        );

        verify(transacaoRepository).buscarPorLiquidacaoNoPeriodo(
                "Trabalho",
                TipoTransacao.RECEITA,
                StatusTransacao.LIQUIDADO,
                inicio,
                fim
        );
    }

    @Test
    void deveRetornarValoresZeradosQuandoNaoExistiremTransacoes() {

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 31);

        when(transacaoRepository.buscarPorLiquidacaoNoPeriodo(
                null,
                TipoTransacao.RECEITA,
                StatusTransacao.LIQUIDADO,
                inicio,
                fim
        )).thenReturn(List.of());

        when(transacaoRepository.buscarPorLiquidacaoNoPeriodo(
                null,
                TipoTransacao.DESPESA,
                StatusTransacao.LIQUIDADO,
                inicio,
                fim
        )).thenReturn(List.of());

        when(transacaoRepository.buscarPorVencimentoNoPeriodo(
                null,
                TipoTransacao.RECEITA,
                StatusTransacao.PENDENTE,
                inicio,
                fim
        )).thenReturn(List.of());

        when(transacaoRepository.buscarPorVencimentoNoPeriodo(
                null,
                TipoTransacao.DESPESA,
                StatusTransacao.PENDENTE,
                inicio,
                fim
        )).thenReturn(List.of());

        FluxoCaixa resultado = transacaoService.calcularFluxoCaixa(
                inicio,
                fim,
                null
        );

        assertEquals(
                BigDecimal.ZERO,
                resultado.getTotalReceitasRealizadas()
        );

        assertEquals(
                BigDecimal.ZERO,
                resultado.getTotalDespesasRealizadas()
        );

        assertEquals(
                BigDecimal.ZERO,
                resultado.getSaldoRealizado()
        );

        assertEquals(
                BigDecimal.ZERO,
                resultado.getTotalReceitasPendentes()
        );

        assertEquals(
                BigDecimal.ZERO,
                resultado.getTotalDespesasPendentes()
        );

        assertEquals(
                BigDecimal.ZERO,
                resultado.getSaldoProjetado()
        );
    }
    @Test
    void naoDevePermitirLiquidarUmaTransacaoDuasVezes() {

        Transacao transacao = new Transacao(
                "Salário",
                "Trabalho",
                TipoTransacao.RECEITA,
                new BigDecimal("3000.00"),
                LocalDate.of(2026, 12, 20),
                StatusTransacao.LIQUIDADO,
                LocalDate.of(2026, 12, 20),
                null
        );

        when(transacaoRepository.findById(1L))
                .thenReturn(java.util.Optional.of(transacao));

        TransacaoInvalidaException excecao = assertThrows(
                TransacaoInvalidaException.class,
                () -> transacaoService.liquidar(
                        1L,
                        LocalDate.of(2026, 12, 21)
                )
        );

        assertEquals(
                "Esta transação já foi liquidada.",
                excecao.getMessage()
        );

        verify(transacaoRepository, never()).save(any(Transacao.class));
    }

    @Test
    void naoDeveCadastrarTransacaoLiquidadaSemDataDeLiquidacao() {

        Transacao transacao = new Transacao(
                "Salário",
                "Trabalho",
                TipoTransacao.RECEITA,
                new BigDecimal("3000.00"),
                LocalDate.of(2026, 12, 20),
                StatusTransacao.LIQUIDADO,
                null,
                null
        );

        TransacaoInvalidaException excecao = assertThrows(
                TransacaoInvalidaException.class,
                () -> transacaoService.cadastrar(transacao)
        );

        assertEquals(
                "Uma transação liquidada deve possuir data de liquidação.",
                excecao.getMessage()
        );

        verify(transacaoRepository, never()).save(any(Transacao.class));
    }

    @Test
    void naoDeveAtualizarTransacaoLiquidadaSemDataDeLiquidacao() {

        Transacao transacaoExistente = new Transacao(
                "Salário antigo",
                "Trabalho",
                TipoTransacao.RECEITA,
                new BigDecimal("2500.00"),
                LocalDate.of(2026, 12, 10),
                StatusTransacao.PENDENTE,
                null,
                null
        );

        Transacao transacaoAtualizada = new Transacao(
                "Salário atualizado",
                "Trabalho",
                TipoTransacao.RECEITA,
                new BigDecimal("3000.00"),
                LocalDate.of(2026, 12, 20),
                StatusTransacao.LIQUIDADO,
                null,
                null
        );

        when(transacaoRepository.findById(1L))
                .thenReturn(java.util.Optional.of(transacaoExistente));

        TransacaoInvalidaException excecao = assertThrows(
                TransacaoInvalidaException.class,
                () -> transacaoService.atualizar(1L, transacaoAtualizada)
        );

        assertEquals(
                "Uma transação liquidada deve possuir data de liquidação.",
                excecao.getMessage()
        );

        verify(transacaoRepository, never()).save(any(Transacao.class));
    }

}
