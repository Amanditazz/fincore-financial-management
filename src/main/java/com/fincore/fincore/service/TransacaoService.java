package com.fincore.fincore.service;

import com.fincore.fincore.exception.TransacaoNaoEncontradaException;
import com.fincore.fincore.model.Transacao;
import com.fincore.fincore.repository.TransacaoRepository;
import org.springframework.stereotype.Service;
import com.fincore.fincore.model.StatusTransacao;
import com.fincore.fincore.model.TipoTransacao;
import com.fincore.fincore.exception.TransacaoInvalidaException;
import java.time.LocalDate;
import com.fincore.fincore.dto.FluxoCaixa;
import java.math.BigDecimal;
import java.util.List;

@Service
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;

    public TransacaoService(TransacaoRepository transacaoRepository) {
        this.transacaoRepository = transacaoRepository;
    }

    private void validarConsistenciaLiquidacao(Transacao transacao) {

        if (transacao.getStatus() == StatusTransacao.LIQUIDADO
                && transacao.getDataLiquidacao() == null) {

            throw new TransacaoInvalidaException(
                    "Uma transação liquidada deve possuir data de liquidação."
            );
        }
    }

    public List<Transacao> listarTodas() {
        return transacaoRepository.findAll();
    }

    public Transacao buscarPorId(Long id) {
        return transacaoRepository.findById(id)
                .orElseThrow(() -> new TransacaoNaoEncontradaException(id));
    }

    public Transacao cadastrar(Transacao transacao) {

        validarConsistenciaLiquidacao(transacao);

        return transacaoRepository.save(transacao);
    }

    public Transacao atualizar(Long id, Transacao transacao) {

        Transacao transacaoExistente = buscarPorId(id);

        validarConsistenciaLiquidacao(transacao);

        transacao.setId(transacaoExistente.getId());

        return transacaoRepository.save(transacao);
    }

    public void deletar(Long id) {
        Transacao transacao = buscarPorId(id);
        transacaoRepository.delete(transacao);
    }

    public Transacao liquidar(Long id, LocalDate dataLiquidacao) {

        Transacao transacao = buscarPorId(id);

        if (transacao.getStatus() == StatusTransacao.LIQUIDADO) {
            throw new TransacaoInvalidaException(
                    "Esta transação já foi liquidada."
            );
        }

        if (transacao.getStatus() == StatusTransacao.CANCELADO) {
            throw new TransacaoInvalidaException(
                    "Não é possível liquidar uma transação cancelada."
            );
        }

        if (dataLiquidacao == null) {
            throw new TransacaoInvalidaException(
                    "A data de liquidação é obrigatória."
            );
        }

        transacao.setStatus(StatusTransacao.LIQUIDADO);
        transacao.setDataLiquidacao(dataLiquidacao);

        return transacaoRepository.save(transacao);
    }

    public List<Transacao> buscarPorStatus(StatusTransacao status) {
        return transacaoRepository.findByStatus(status);
    }

    public List<Transacao> buscarPorTipo(TipoTransacao tipo) {
        return transacaoRepository.findByTipo(tipo);
    }

    public List<Transacao> buscarPorTipoEStatus(
            TipoTransacao tipo,
            StatusTransacao status) {

        return transacaoRepository.findByTipoAndStatus(tipo, status);
    }

    public List<Transacao> buscarVencidas(LocalDate dataReferencia) {
        return transacaoRepository.findByStatusAndDataVencimentoBefore(
                StatusTransacao.PENDENTE,
                dataReferencia
        );
    }

    public FluxoCaixa calcularFluxoCaixa(
            LocalDate inicio,
            LocalDate fim,
            String categoria) {

        if (inicio == null || fim == null) {
            throw new TransacaoInvalidaException(
                    "As datas inicial e final são obrigatórias."
            );
        }

        if (fim.isBefore(inicio)) {
            throw new TransacaoInvalidaException(
                    "A data final não pode ser anterior à data inicial."
            );
        }

        String categoriaFiltro = (categoria == null || categoria.isBlank())
                ? null
                : categoria.trim();

        List<Transacao> receitasRealizadas =
                transacaoRepository.buscarPorLiquidacaoNoPeriodo(
                        categoriaFiltro,
                        TipoTransacao.RECEITA,
                        StatusTransacao.LIQUIDADO,
                        inicio,
                        fim
                );

        List<Transacao> despesasRealizadas =
                transacaoRepository.buscarPorLiquidacaoNoPeriodo(
                        categoriaFiltro,
                        TipoTransacao.DESPESA,
                        StatusTransacao.LIQUIDADO,
                        inicio,
                        fim
                );

        List<Transacao> receitasPendentes =
                transacaoRepository.buscarPorVencimentoNoPeriodo(
                        categoriaFiltro,
                        TipoTransacao.RECEITA,
                        StatusTransacao.PENDENTE,
                        inicio,
                        fim
                );

        List<Transacao> despesasPendentes =
                transacaoRepository.buscarPorVencimentoNoPeriodo(
                        categoriaFiltro,
                        TipoTransacao.DESPESA,
                        StatusTransacao.PENDENTE,
                        inicio,
                        fim
                );

        BigDecimal totalReceitasRealizadas = receitasRealizadas.stream()
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDespesasRealizadas = despesasRealizadas.stream()
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal saldoRealizado = totalReceitasRealizadas.subtract(
                totalDespesasRealizadas
        );

        BigDecimal totalReceitasPendentes = receitasPendentes.stream()
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDespesasPendentes = despesasPendentes.stream()
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal saldoProjetado = saldoRealizado
                .add(totalReceitasPendentes)
                .subtract(totalDespesasPendentes);

        return new FluxoCaixa(
                totalReceitasRealizadas,
                totalDespesasRealizadas,
                saldoRealizado,
                totalReceitasPendentes,
                totalDespesasPendentes,
                saldoProjetado
        );
    }
}
