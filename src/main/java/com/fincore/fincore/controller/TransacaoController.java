package com.fincore.fincore.controller;

import com.fincore.fincore.model.Transacao;
import com.fincore.fincore.service.TransacaoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import com.fincore.fincore.model.StatusTransacao;
import org.springframework.web.bind.annotation.RequestParam;
import com.fincore.fincore.model.TipoTransacao;
import com.fincore.fincore.dto.FluxoCaixa;
import java.time.LocalDate;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/transacoes")
public class TransacaoController {

    private final TransacaoService transacaoService;

    public TransacaoController(TransacaoService transacaoService) {
        this.transacaoService = transacaoService;
    }

    @GetMapping
    public List<Transacao> listarTodas() {
        return transacaoService.listarTodas();
    }

    @GetMapping("/{id}")
    public Transacao buscarPorId(@PathVariable Long id) {
        return transacaoService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<Transacao> cadastrar(
            @Valid @RequestBody Transacao transacao) {

        Transacao transacaoSalva = transacaoService.cadastrar(transacao);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transacaoSalva);
    }
    @PutMapping("/{id}")
    public ResponseEntity<Transacao> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Transacao transacao) {

        Transacao transacaoAtualizada = transacaoService.atualizar(id, transacao);
        return ResponseEntity.ok(transacaoAtualizada);

    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        transacaoService.deletar(id);
         return ResponseEntity.noContent().build();
    }

    @GetMapping("/status")
    public List<Transacao> buscarPorStatus(
            @RequestParam StatusTransacao status) {

        return transacaoService.buscarPorStatus(status);
    }
    @GetMapping("/tipo")
    public List<Transacao> buscarPorTipo(
            @RequestParam TipoTransacao tipo) {

        return transacaoService.buscarPorTipo(tipo);
    }

    @GetMapping("/filtro")
    public List<Transacao> buscarPorTipoEStatus(
            @RequestParam TipoTransacao tipo,
            @RequestParam StatusTransacao status) {

        return transacaoService.buscarPorTipoEStatus(tipo, status);
    }
    @GetMapping("/vencidas")
    public List<Transacao> buscarVencidas() {
        return transacaoService.buscarVencidas(LocalDate.now());
    }

    @PatchMapping("/{id}/liquidar")
    public Transacao liquidar(
            @PathVariable Long id,
            @RequestBody Map<String, LocalDate> dados) {

        LocalDate dataLiquidacao = dados.get("dataLiquidacao");

        return transacaoService.liquidar(id, dataLiquidacao);
    }
    @GetMapping("/fluxo-caixa")
    public FluxoCaixa consultarFluxoCaixa(
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fim,
            @RequestParam(required = false) String categoria) {

        return transacaoService.calcularFluxoCaixa(
                inicio,
                fim,
                categoria
        );
    }
}