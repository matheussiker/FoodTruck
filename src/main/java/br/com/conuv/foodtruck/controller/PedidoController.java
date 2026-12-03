
package br.com.conuv.foodtruck.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.conuv.foodtruck.entity.Pedido;
import br.com.conuv.foodtruck.service.ServicoPedidos;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final ServicoPedidos servicoPedidos;

    public PedidoController(ServicoPedidos servicoPedidos) {
        this.servicoPedidos = servicoPedidos;
    }

    @GetMapping
    public List<Pedido> listarTodos() {
        return servicoPedidos.listarTodos();
    }

    @GetMapping("/{id}")
    public Pedido buscarPorId(@PathVariable Long id) {
        return servicoPedidos.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pedido salvar(@RequestBody Pedido pedido) {
        return servicoPedidos.salvar(pedido);
    }

    @PutMapping("/{id}")
    public Pedido atualizar(@PathVariable Long id, @RequestBody Pedido pedido) {
        return servicoPedidos.atualizar(id, pedido);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        servicoPedidos.excluir(id);
    }
}
