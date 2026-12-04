package br.com.conuv.foodtruck.service;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.com.conuv.foodtruck.dto.AlertaEstoqueDTO;
import br.com.conuv.foodtruck.entity.Ingrediente;

import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.lambda.LambdaClient;
import software.amazon.awssdk.services.lambda.model.InvocationType;
import software.amazon.awssdk.services.lambda.model.InvokeRequest;
import software.amazon.awssdk.services.lambda.model.InvokeResponse;

@Service
public class ServicoIntegracaoLambda {

    private static final Logger logger =
            LoggerFactory.getLogger(ServicoIntegracaoLambda.class);

    private final LambdaClient lambdaClient;
    private final ObjectMapper objectMapper;
    private final ServicoAlertasEstoque servicoAlertas;

    private final String nomeFuncao;

    public ServicoIntegracaoLambda(
            LambdaClient lambdaClient,
            ObjectMapper objectMapper,
            ServicoAlertasEstoque servicoAlertas,
            @Value("${aws.lambda.funcao-alerta-estoque:}")
            String nomeFuncao) {

        this.lambdaClient = lambdaClient;
        this.objectMapper = objectMapper;
        this.servicoAlertas = servicoAlertas;
        this.nomeFuncao = nomeFuncao;
    }

    public void verificarEstoque(List<Ingrediente> ingredientes) {

        if (nomeFuncao == null || nomeFuncao.isBlank()) {
            logger.warn("Nome da função Lambda não configurado.");
            return;
        }

        try {

            List<Map<String, Object>> dadosIngredientes =
                    ingredientes.stream()
                            .map(ingrediente -> Map.<String, Object>of(
                                    "ingredienteId", ingrediente.getId(),
                                    "ingredienteNome", ingrediente.getNome(),
                                    "quantidadeDisponivel",
                                    ingrediente.getQuantidadeDisponivel(),
                                    "estoqueMinimo",
                                    ingrediente.getEstoqueMinimo()))
                            .toList();

            Map<String, Object> dadosEnvio =
                    Map.of("ingredientes", dadosIngredientes);

            String json = objectMapper.writeValueAsString(dadosEnvio);

            InvokeRequest requisicao = InvokeRequest.builder()
                    .functionName(nomeFuncao)
                    .invocationType(InvocationType.REQUEST_RESPONSE)
                    .payload(SdkBytes.fromUtf8String(json))
                    .build();

            InvokeResponse resposta = lambdaClient.invoke(requisicao);

            if (resposta.functionError() != null) {
                logger.error(
                        "Erro retornado pela função Lambda: {}",
                        resposta.payload().asUtf8String());
                return;
            }

            String retorno = resposta.payload().asUtf8String();

            JsonNode resultado = objectMapper.readTree(retorno);

            JsonNode alertasJson = resultado.path("alertas");

            if (!alertasJson.isArray()) {
                logger.warn("A Lambda não retornou uma lista de alertas.");
                return;
            }

            List<AlertaEstoqueDTO> alertas =
                    objectMapper.convertValue(
                            alertasJson,
                            new TypeReference<List<AlertaEstoqueDTO>>() {});

            servicoAlertas.registrarAlertas(alertas);

            logger.info(
                    "Verificação Lambda concluída. Alertas recebidos: {}",
                    alertas.size());

        } catch (Exception e) {

            logger.error(
                    "Não foi possível executar a verificação Lambda.",
                    e);
        }
    }
}
