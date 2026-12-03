package br.com.conuv.foodtruck.service;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

@Service
public class ServicoImagens {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    @Value("${aws.s3.bucket}")
    private String nomeBucket;

    public ServicoImagens(
            S3Client s3Client,
            S3Presigner s3Presigner) {

        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
    }

    public String enviarImagem(MultipartFile arquivo) {

        if (arquivo == null || arquivo.isEmpty()) {
            throw new IllegalArgumentException("Selecione uma imagem");
        }

        if (arquivo.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "A imagem deve ter no máximo 5 MB");
        }

        String tipo = arquivo.getContentType();

        String extensao;

        if ("image/jpeg".equals(tipo)) {
            extensao = ".jpg";
        } else if ("image/png".equals(tipo)) {
            extensao = ".png";
        } else if ("image/webp".equals(tipo)) {
            extensao = ".webp";
        } else {
            throw new IllegalArgumentException(
                    "Formato inválido. Utilize JPG, PNG ou WEBP");
        }

        String chave = "produtos/" + UUID.randomUUID() + extensao;

        try (InputStream arquivoInput = arquivo.getInputStream()) {

            PutObjectRequest requisicao = PutObjectRequest.builder()
                    .bucket(nomeBucket)
                    .key(chave)
                    .contentType(tipo)
                    .build();

            s3Client.putObject(
                    requisicao,
                    RequestBody.fromInputStream(
                            arquivoInput,
                            arquivo.getSize()));

            return chave;

        } catch (IOException e) {
            throw new RuntimeException(
                    "Erro ao ler a imagem enviada", e);
        }
    }

    public String gerarUrlTemporaria(String chave) {

        GetObjectRequest requisicao = GetObjectRequest.builder()
                .bucket(nomeBucket)
                .key(chave)
                .build();

        GetObjectPresignRequest requisicaoAssinada =
                GetObjectPresignRequest.builder()
                        .signatureDuration(Duration.ofHours(1))
                        .getObjectRequest(requisicao)
                        .build();

        return s3Presigner.presignGetObject(requisicaoAssinada)
                .url()
                .toString();
    }

    public void excluirImagem(String chave) {

        if (chave == null || chave.isBlank()) {
            return;
        }

        DeleteObjectRequest requisicao = DeleteObjectRequest.builder()
                .bucket(nomeBucket)
                .key(chave)
                .build();

        s3Client.deleteObject(requisicao);
    }
}
