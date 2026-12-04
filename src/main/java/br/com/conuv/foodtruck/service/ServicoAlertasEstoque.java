package br.com.conuv.foodtruck.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.conuv.foodtruck.dto.AlertaEstoqueDTO;
import br.com.conuv.foodtruck.entity.AlertaEstoque;
import br.com.conuv.foodtruck.exception.RecursoNaoEncontradoException;
import br.com.conuv.foodtruck.repository.AlertaEstoqueRepository;

@Service
public class ServicoAlertasEstoque {

    private final AlertaEstoqueRepository alertaRepository;

    public ServicoAlertasEstoque(
            AlertaEstoqueRepository alertaRepository) {
        this.alertaRepository = alertaRepository;
    }

    public List<AlertaEstoque> listarTodos() {
        return alertaRepository.findAllByOrderByDataCriacaoDesc();
    }

    @Transactional
    public void registrarAlertas(List<AlertaEstoqueDTO> alertas) {

        if (alertas == null || alertas.isEmpty()) {
            return;
        }

        for (AlertaEstoqueDTO dto : alertas) {

            if (dto.getIngredienteId() == null) {
                continue;
            }

            if (alertaRepository.existsByIngredienteIdAndVisualizadoFalse(
                    dto.getIngredienteId())) {
                continue;
            }

            AlertaEstoque alerta = new AlertaEstoque();

            alerta.setIngredienteId(dto.getIngredienteId());
            alerta.setIngredienteNome(dto.getIngredienteNome());
            alerta.setQuantidadeDisponivel(
                    dto.getQuantidadeDisponivel());
            alerta.setEstoqueMinimo(dto.getEstoqueMinimo());
            alerta.setMensagem(dto.getMensagem());
            alerta.setDataCriacao(LocalDateTime.now());
            alerta.setVisualizado(false);

            alertaRepository.save(alerta);
        }
    }

    @Transactional
    public void marcarComoVisualizado(Long id) {

        AlertaEstoque alerta = alertaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Alerta não encontrado: " + id));

        alerta.setVisualizado(true);

        alertaRepository.save(alerta);
    }
}
