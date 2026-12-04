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

import br.com.conuv.foodtruck.entity.Ingrediente;
import br.com.conuv.foodtruck.service.ServicoIngredientes;

@RestController
@RequestMapping("/ingredientes")
public class IngredienteController {

    private final ServicoIngredientes servicoIngredientes;

    public IngredienteController(ServicoIngredientes servicoIngredientes) {
        this.servicoIngredientes = servicoIngredientes;
    }

    @GetMapping
    public List<Ingrediente> listarTodos() {
        return servicoIngredientes.listarTodos();
    }

    @GetMapping("/{id}")
    public Ingrediente buscarPorId(@PathVariable Long id) {
        return servicoIngredientes.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Ingrediente cadastrar(@RequestBody Ingrediente ingrediente) {
        return servicoIngredientes.cadastrar(ingrediente);
    }

    @PutMapping("/{id}")
    public Ingrediente atualizar(
            @PathVariable Long id,
            @RequestBody Ingrediente ingrediente) {
        return servicoIngredientes.atualizar(id, ingrediente);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        servicoIngredientes.excluir(id);
    }
}
