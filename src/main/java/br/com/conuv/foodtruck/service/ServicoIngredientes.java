package br.com.conuv.foodtruck.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import br.com.conuv.foodtruck.entity.Ingrediente;
import br.com.conuv.foodtruck.exception.DadosInvalidosException;
import br.com.conuv.foodtruck.exception.RecursoNaoEncontradoException;
import br.com.conuv.foodtruck.repository.IngredienteRepository;

@Service
public class ServicoIngredientes {

    private final IngredienteRepository ingredienteRepository;
    private final ServicoIntegracaoLambda servicoIntegracaoLambda;

    public ServicoIngredientes(
            IngredienteRepository ingredienteRepository,
            ServicoIntegracaoLambda servicoIntegracaoLambda) {

        this.ingredienteRepository = ingredienteRepository;
        this.servicoIntegracaoLambda = servicoIntegracaoLambda;
    }

    public List<Ingrediente> listarTodos() {
        return ingredienteRepository.findAll();
    }

    public Ingrediente buscarPorId(Long id) {
        return ingredienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ingrediente não encontrado"));
    }

    @Transactional
    public Ingrediente cadastrar(Ingrediente ingrediente) {
        validarIngrediente(ingrediente);

        if (ingredienteRepository.existsByNomeIgnoreCase(
                ingrediente.getNome().trim())) {
            throw new DadosInvalidosException(
                    "Já existe um ingrediente com esse nome");
        }

        ingrediente.setNome(ingrediente.getNome().trim());

        Ingrediente salvo = ingredienteRepository.save(ingrediente);

        verificarEstoqueDepoisDoCommit(salvo);

        return salvo;
    }

    @Transactional
    public Ingrediente atualizar(Long id, Ingrediente dados) {
        Ingrediente ingrediente = buscarPorId(id);

        validarIngrediente(dados);

        ingredienteRepository.findAll().stream()
                .filter(outro -> outro.getNome()
                        .equalsIgnoreCase(dados.getNome().trim()))
                .filter(outro -> !outro.getId().equals(id))
                .findFirst()
                .ifPresent(outro -> {
                    throw new DadosInvalidosException(
                            "Já existe outro ingrediente com esse nome");
                });

        ingrediente.setNome(dados.getNome().trim());
        ingrediente.setUnidadeMedida(dados.getUnidadeMedida().trim());
        ingrediente.setQuantidadeDisponivel(
                dados.getQuantidadeDisponivel());
        ingrediente.setEstoqueMinimo(dados.getEstoqueMinimo());

        Ingrediente salvo = ingredienteRepository.save(ingrediente);

        verificarEstoqueDepoisDoCommit(salvo);

        return salvo;
    }

    @Transactional
    public void excluir(Long id) {
        Ingrediente ingrediente = buscarPorId(id);
        ingredienteRepository.delete(ingrediente);
    }

    private void verificarEstoqueDepoisDoCommit(Ingrediente ingrediente) {

        List<Ingrediente> snapshot = List.of(ingrediente);

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {
                        servicoIntegracaoLambda.verificarEstoque(snapshot);
                    }
                });
    }

    private void validarIngrediente(Ingrediente ingrediente) {
        if (ingrediente.getNome() == null
                || ingrediente.getNome().isBlank()) {
            throw new DadosInvalidosException(
                    "O nome do ingrediente é obrigatório");
        }

        if (ingrediente.getUnidadeMedida() == null
                || ingrediente.getUnidadeMedida().isBlank()) {
            throw new DadosInvalidosException(
                    "A unidade de medida é obrigatória");
        }

        if (ingrediente.getQuantidadeDisponivel() == null
                || ingrediente.getQuantidadeDisponivel()
                        .compareTo(BigDecimal.ZERO) < 0) {
            throw new DadosInvalidosException(
                    "A quantidade disponível não pode ser negativa");
        }

        if (ingrediente.getEstoqueMinimo() == null
                || ingrediente.getEstoqueMinimo()
                        .compareTo(BigDecimal.ZERO) < 0) {
            throw new DadosInvalidosException(
                    "O estoque mínimo não pode ser negativo");
        }
    }
}
