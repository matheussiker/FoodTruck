package br.com.conuv.foodtruck.dto;

import java.math.BigDecimal;

public class ComposicaoProdutoDTO {

    private Long id;
    private Long produtoId;
    private String produtoNome;
    private Long ingredienteId;
    private String ingredienteNome;
    private String unidadeMedida;
    private BigDecimal quantidadeUtilizada;

    public ComposicaoProdutoDTO(
            Long id,
            Long produtoId,
            String produtoNome,
            Long ingredienteId,
            String ingredienteNome,
            String unidadeMedida,
            BigDecimal quantidadeUtilizada) {
        this.id = id;
        this.produtoId = produtoId;
        this.produtoNome = produtoNome;
        this.ingredienteId = ingredienteId;
        this.ingredienteNome = ingredienteNome;
        this.unidadeMedida = unidadeMedida;
        this.quantidadeUtilizada = quantidadeUtilizada;
    }

    public Long getId() {
        return id;
    }

    public Long getProdutoId() {
        return produtoId;
    }

    public String getProdutoNome() {
        return produtoNome;
    }

    public Long getIngredienteId() {
        return ingredienteId;
    }

    public String getIngredienteNome() {
        return ingredienteNome;
    }

    public String getUnidadeMedida() {
        return unidadeMedida;
    }

    public BigDecimal getQuantidadeUtilizada() {
        return quantidadeUtilizada;
    }
}
