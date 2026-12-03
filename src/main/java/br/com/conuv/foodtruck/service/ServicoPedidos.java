package br.com.conuv.foodtruck.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.conuv.foodtruck.entity.ItemPedido;
import br.com.conuv.foodtruck.entity.Pedido;
import br.com.conuv.foodtruck.entity.Produto;
import br.com.conuv.foodtruck.repository.PedidoRepository;
import br.com.conuv.foodtruck.repository.ProdutoRepository;

@Service
public class ServicoPedidos {

    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;

    public ServicoPedidos(
            PedidoRepository pedidoRepository,
            ProdutoRepository produtoRepository) {

        this.pedidoRepository = pedidoRepository;
        this.produtoRepository = produtoRepository;
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    public Pedido buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Pedido não encontrado"));
    }

    @Transactional
    public Pedido salvar(Pedido pedido) {

        if (pedido.getItens() == null || pedido.getItens().isEmpty()) {
            throw new RuntimeException(
                    "O pedido precisa ter pelo menos um produto");
        }

        pedido.setDataPedido(LocalDateTime.now());
        pedido.setStatus("PENDENTE");

        BigDecimal total = BigDecimal.ZERO;

        for (ItemPedido item : pedido.getItens()) {

            if (item.getQuantidade() == null ||
                    item.getQuantidade() <= 0) {
                throw new RuntimeException("Quantidade inválida");
            }

            if (item.getProduto() == null ||
                    item.getProduto().getId() == null) {
                throw new RuntimeException("Produto inválido");
            }

            Long produtoId = item.getProduto().getId();

            Produto produto = produtoRepository.findById(produtoId)
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Produto não encontrado: " + produtoId));

            item.setProduto(produto);
            item.setPedido(pedido);
            item.setPrecoUnitario(produto.getPreco());

            BigDecimal subtotal = produto.getPreco()
                    .multiply(BigDecimal.valueOf(item.getQuantidade()));

            total = total.add(subtotal);
        }

        pedido.setValorTotal(total);

        return pedidoRepository.save(pedido);
    }

    @Transactional
    public Pedido atualizar(Long id, Pedido pedido) {

        Pedido existente = buscarPorId(id);

        existente.setNomeCliente(pedido.getNomeCliente());

        List<ItemPedido> novosItens = pedido.getItens() == null
                ? new ArrayList<>()
                : new ArrayList<>(pedido.getItens());

        existente.getItens().clear();

        BigDecimal total = BigDecimal.ZERO;

        for (ItemPedido item : novosItens) {

            if (item.getQuantidade() == null ||
                    item.getQuantidade() <= 0) {
                throw new RuntimeException("Quantidade inválida");
            }

            if (item.getProduto() == null ||
                    item.getProduto().getId() == null) {
                throw new RuntimeException("Produto inválido");
            }

            Long produtoId = item.getProduto().getId();

            Produto produto = produtoRepository.findById(produtoId)
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Produto não encontrado: " + produtoId));

            item.setProduto(produto);
            item.setPrecoUnitario(produto.getPreco());

            BigDecimal subtotal = produto.getPreco()
                    .multiply(BigDecimal.valueOf(item.getQuantidade()));

            total = total.add(subtotal);

            existente.adicionarItem(item);
        }

        existente.setValorTotal(total);

        return pedidoRepository.save(existente);
    }

    public void excluir(Long id) {
        Pedido pedido = buscarPorId(id);
        pedidoRepository.delete(pedido);
    }
}
