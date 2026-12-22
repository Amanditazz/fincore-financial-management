

package com.fincore.fincore.service;

import com.fincore.fincore.exception.RecorrenciaInvalidaException;
import com.fincore.fincore.exception.RecorrenciaNaoEncontradaException;
import com.fincore.fincore.model.Recorrencia;
import com.fincore.fincore.model.StatusTransacao;
import com.fincore.fincore.model.Transacao;
import com.fincore.fincore.repository.RecorrenciaRepository;
import com.fincore.fincore.repository.TransacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
public class RecorrenciaService {

    private final RecorrenciaRepository recorrenciaRepository;
    private final TransacaoRepository transacaoRepository;

    public RecorrenciaService(
            RecorrenciaRepository recorrenciaRepository,
            TransacaoRepository transacaoRepository) {

        this.recorrenciaRepository = recorrenciaRepository;
        this.transacaoRepository = transacaoRepository;
    }

    public Recorrencia cadastrar(Recorrencia recorrencia) {
        return recorrenciaRepository.save(recorrencia);
    }

    public Recorrencia buscarPorId(Long id) {
        return recorrenciaRepository.findById(id)
                .orElseThrow(() -> new RecorrenciaNaoEncontradaException(id));
    }

    @Transactional
    public List<Transacao> gerarTransacoes(
            Long recorrenciaId,
            LocalDate inicioPeriodo,
            LocalDate fimPeriodo) {

        if (inicioPeriodo == null || fimPeriodo == null) {
            throw new RecorrenciaInvalidaException(
                    "As datas do período são obrigatórias."
            );
        }

        if (fimPeriodo.isBefore(inicioPeriodo)) {
            throw new RecorrenciaInvalidaException(
                    "A data final não pode ser anterior à data inicial."
            );
        }

        Recorrencia recorrencia = buscarPorId(recorrenciaId);

        LocalDate inicio = inicioPeriodo.isAfter(recorrencia.getDataInicio())
                ? inicioPeriodo
                : recorrencia.getDataInicio();

        LocalDate fim = fimPeriodo;

        if (recorrencia.getDataFim() != null
                && recorrencia.getDataFim().isBefore(fim)) {
            fim = recorrencia.getDataFim();
        }

        List<Transacao> transacoesGeradas = new ArrayList<>();

        if (inicio.isAfter(fim)) {
            return transacoesGeradas;
        }

        YearMonth mesAtual = YearMonth.from(inicio);
        YearMonth ultimoMes = YearMonth.from(fim);

        while (!mesAtual.isAfter(ultimoMes)) {

            int diaVencimento = Math.min(
                    recorrencia.getDiaVencimento(),
                    mesAtual.lengthOfMonth()
            );

            LocalDate dataVencimento = mesAtual.atDay(diaVencimento);

            boolean dentroDoPeriodo =
                    !dataVencimento.isBefore(inicio)
                            && !dataVencimento.isAfter(fim);

            if (dentroDoPeriodo) {

                boolean jaExiste =
                        transacaoRepository.existsByRecorrencia_IdAndDataVencimento(
                                recorrencia.getId(),
                                dataVencimento
                        );

                if (!jaExiste) {

                    Transacao transacao = new Transacao(
                            recorrencia.getDescricao(),
                            recorrencia.getCategoria(),
                            recorrencia.getTipo(),
                            recorrencia.getValor(),
                            dataVencimento,
                            StatusTransacao.PENDENTE,
                            null,
                            recorrencia
                    );

                    Transacao salva = transacaoRepository.save(transacao);
                    transacoesGeradas.add(salva);
                }
            }

            mesAtual = mesAtual.plusMonths(1);
        }

        return transacoesGeradas;
    }
}
