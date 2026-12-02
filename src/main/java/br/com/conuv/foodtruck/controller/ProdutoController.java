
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

import br.com.conuv.foodtruck.entity.Produto;
import br.com.conuv.foodtruck.service.ServicoProdutos;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ServicoProdutos servicoProdutos;

    public ProdutoController(ServicoProdutos servicoProdutos) {
        this.servicoProdutos = servicoProdutos;
    }

    @GetMapping
    public List<Produto> listarTodos() {
        return servicoProdutos.listarTodos();
    }

    @GetMapping("/{id}")
    public Produto buscarPorId(@PathVariable Long id) {
        return servicoProdutos.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Produto cadastrar(@RequestBody Produto produto) {
        return servicoProdutos.salvar(produto);
    }

    @PutMapping("/{id}")
    public Produto atualizar(
            @PathVariable Long id,
            @RequestBody Produto produto) {
        return servicoProdutos.atualizar(id, produto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        servicoProdutos.excluir(id);
    }
}
