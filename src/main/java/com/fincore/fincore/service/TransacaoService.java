package com.fincore.fincore.service;

import com.fincore.fincore.exception.TransacaoNaoEncontradaException;
import com.fincore.fincore.model.Transacao;
import com.fincore.fincore.repository.TransacaoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;

    public TransacaoService(TransacaoRepository transacaoRepository) {
        this.transacaoRepository = transacaoRepository;
    }

    public List<Transacao> listarTodas() {
        return transacaoRepository.findAll();
    }

    public Transacao buscarPorId(Long id) {
        return transacaoRepository.findById(id)
                .orElseThrow(() -> new TransacaoNaoEncontradaException(id));
    }

    public Transacao cadastrar(Transacao transacao) {
        return transacaoRepository.save(transacao);
    }

    public Transacao atualizar(Long id, Transacao transacao) {
        Transacao transacaoExistente = buscarPorId(id);

        transacao.setId(transacaoExistente.getId());

        return transacaoRepository.save(transacao);
    }
    public void deletar(Long id) {
        Transacao transacao = buscarPorId(id);
        transacaoRepository.delete(transacao);
    }
}