package br.com.conuv.foodtruck.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.conuv.foodtruck.entity.ComposicaoProduto;
import br.com.conuv.foodtruck.service.ServicoComposicaoProdutos;

@RestController
@RequestMapping("/produtos/{produtoId}/composicao")
public class ComposicaoProdutoController {

    private final ServicoComposicaoProdutos servicoComposicao;

    public ComposicaoProdutoController(
            ServicoComposicaoProdutos servicoComposicao) {
        this.servicoComposicao = servicoComposicao;
    }

    @GetMapping
    public List<ComposicaoProduto> listar(@PathVariable Long produtoId) {
        return servicoComposicao.listarPorProduto(produtoId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ComposicaoProduto adicionar(
            @PathVariable Long produtoId,
            @RequestParam Long ingredienteId,
            @RequestParam BigDecimal quantidadeUtilizada) {

        return servicoComposicao.adicionar(
                produtoId,
                ingredienteId,
                quantidadeUtilizada);
    }

    @DeleteMapping("/{composicaoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long composicaoId) {
        servicoComposicao.remover(composicaoId);
    }
}
