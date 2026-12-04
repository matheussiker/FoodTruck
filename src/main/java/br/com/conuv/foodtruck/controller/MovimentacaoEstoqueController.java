package br.com.conuv.foodtruck.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.conuv.foodtruck.entity.MovimentacaoEstoque;
import br.com.conuv.foodtruck.repository.MovimentacaoEstoqueRepository;

@RestController
@RequestMapping("/movimentacoes-estoque")
public class MovimentacaoEstoqueController {

    private final MovimentacaoEstoqueRepository movimentacaoRepository;

    public MovimentacaoEstoqueController(
            MovimentacaoEstoqueRepository movimentacaoRepository) {
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @GetMapping
    public List<MovimentacaoEstoque> listarTodas() {
        return movimentacaoRepository.findAll();
    }

    @GetMapping("/pedido/{pedidoId}")
    public List<MovimentacaoEstoque> listarPorPedido(
            @PathVariable Long pedidoId) {
        return movimentacaoRepository.findByPedidoId(pedidoId);
    }

    @GetMapping("/ingrediente/{ingredienteId}")
    public List<MovimentacaoEstoque> listarPorIngrediente(
            @PathVariable Long ingredienteId) {
        return movimentacaoRepository.findByIngredienteId(ingredienteId);
    }
}
