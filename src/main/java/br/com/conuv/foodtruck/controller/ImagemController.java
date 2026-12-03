package br.com.conuv.foodtruck.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import br.com.conuv.foodtruck.service.ServicoImagens;

@RestController
@RequestMapping("/imagens")
public class ImagemController {

    private final ServicoImagens servicoImagens;

    public ImagemController(ServicoImagens servicoImagens) {
        this.servicoImagens = servicoImagens;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> enviarImagem(
            @RequestParam("arquivo") MultipartFile arquivo) {

        try {
            String chave = servicoImagens.enviarImagem(arquivo);
            String url = servicoImagens.gerarUrlTemporaria(chave);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "mensagem", "Imagem enviada com sucesso",
                            "chave", chave,
                            "url", url
                    ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erro", e.getMessage()));
        }
    }
}
