package br.com.conuv.foodtruck.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.conuv.foodtruck.entity.AlertaEstoque;
import br.com.conuv.foodtruck.service.ServicoAlertasEstoque;

@RestController
@RequestMapping("/alertas-estoque")
public class AlertaEstoqueController {

    private final ServicoAlertasEstoque servico;

    public AlertaEstoqueController(ServicoAlertasEstoque servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<AlertaEstoque> listarTodos() {
        return servico.listarTodos();
    }

    @PutMapping("/{id}/visualizado")
    public void marcarComoVisualizado(@PathVariable Long id) {
        servico.marcarComoVisualizado(id);
    }
}
