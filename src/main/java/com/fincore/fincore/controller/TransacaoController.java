package com.fincore.fincore.controller;
import com.fincore.fincore.model.Transacao;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import com.fincore.fincore.service.TransacaoService;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TransacaoController {

    private final TransacaoService transacaoService;

    public TransacaoController(TransacaoService transacaoService) {
        this.transacaoService = transacaoService;
    }
    @GetMapping("/transacoes")
    public List<Transacao> listarTodas() {
        return transacaoService.listarTodas();
    }

}