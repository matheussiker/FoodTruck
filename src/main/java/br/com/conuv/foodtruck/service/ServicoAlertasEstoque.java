
package br.com.conuv.foodtruck.service;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import br.com.conuv.foodtruck.dto.AlertaEstoqueDTO;
import br.com.conuv.foodtruck.entity.AlertaEstoque;
import br.com.conuv.foodtruck.exception.RecursoNaoEncontradoException;
import br.com.conuv.foodtruck.repository.AlertaEstoqueRepository;

@Service
public class ServicoAlertasEstoque {

    private static final Logger logger =
            LoggerFactory.getLogger(ServicoAlertasEstoque.class);

    private final AlertaEstoqueRepository alertaRepository;

    public ServicoAlertasEstoque(
            AlertaEstoqueRepository alertaRepository) {
        this.alertaRepository = alertaRepository;
    }

    public List<AlertaEstoque> listarTodos() {
        return alertaRepository.findAllByOrderByDataCriacaoDesc();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarAlertas(List<AlertaEstoqueDTO> alertas) {

        if (alertas == null || alertas.isEmpty()) {
            logger.warn("Nenhum alerta recebido para gravação.");
            return;
        }

        logger.info("Iniciando gravação de {} alerta(s).", alertas.size());

        int registrados = 0;
        int ignorados = 0;

        for (AlertaEstoqueDTO dto : alertas) {

            if (dto == null || dto.getIngredienteId() == null) {
                logger.warn("Alerta ignorado: ingredienteId não informado.");
                ignorados++;
                continue;
            }

            logger.info(
                    "Processando alerta: ingredienteId={}, nome={}, quantidade={}, mínimo={}",
                    dto.getIngredienteId(),
                    dto.getIngredienteNome(),
                    dto.getQuantidadeDisponivel(),
                    dto.getEstoqueMinimo());

            if (alertaRepository.existsByIngredienteIdAndVisualizadoFalse(
                    dto.getIngredienteId())) {

                logger.info(
                        "Já existe alerta não visualizado para o ingrediente {}.",
                        dto.getIngredienteId());

                ignorados++;
                continue;
            }

            AlertaEstoque alerta = new AlertaEstoque();

            alerta.setIngredienteId(dto.getIngredienteId());
            alerta.setIngredienteNome(dto.getIngredienteNome());
            alerta.setQuantidadeDisponivel(dto.getQuantidadeDisponivel());
            alerta.setEstoqueMinimo(dto.getEstoqueMinimo());

            alerta.setMensagem(
                    dto.getMensagem() != null && !dto.getMensagem().isBlank()
                            ? dto.getMensagem()
                            : "Estoque abaixo do mínimo para o ingrediente "
                                    + dto.getIngredienteNome());

            alerta.setDataCriacao(LocalDateTime.now());
            alerta.setVisualizado(false);

            alertaRepository.saveAndFlush(alerta);

            registrados++;

            logger.info(
                    "Alerta gravado com sucesso. ID={}, ingredienteId={}",
                    alerta.getId(),
                    alerta.getIngredienteId());
        }

        logger.info(
                "Finalizada gravação de alertas. Registrados={}, ignorados={}",
                registrados,
                ignorados);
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
