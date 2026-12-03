
package br.com.conuv.foodtruck.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.com.conuv.foodtruck.entity.Pedido;
import br.com.conuv.foodtruck.repository.PedidoRepository;

@Service
public class ServicoPedidos {

    private final PedidoRepository pedidoRepository;

    public ServicoPedidos(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    public Pedido buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));
    }

    public Pedido salvar(Pedido pedido) {
        return pedidoRepository.save(pedido);
    }

    public Pedido atualizar(Long id, Pedido pedido) {
        Pedido existente = buscarPorId(id);

        existente.setNomeCliente(pedido.getNomeCliente());
        existente.setDataPedido(pedido.getDataPedido());
        existente.setStatus(pedido.getStatus());
        existente.setValorTotal(pedido.getValorTotal());

        return pedidoRepository.save(existente);
    }

    public void excluir(Long id) {
        Pedido pedido = buscarPorId(id);
        pedidoRepository.delete(pedido);
    }
}
