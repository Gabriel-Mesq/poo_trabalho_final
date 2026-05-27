package controller;

import model.Produto;
import model.Item;
import repository.ProdutoRepository;
import repository.ItemRepository;
import util.Validador;

import java.util.List;

/**
 * Controlador para a entidade Produto.
 * Gerencia a lógica de negócios e as interações com o modelo e os repositórios.
 */
public class ProdutoController {

    private final ProdutoRepository repo = ProdutoRepository.getInstance();

    public void incluirProduto(Produto produto) {
        StringBuilder msgErro = new StringBuilder();
        if (!Validador.validarProduto(produto, msgErro)) {
            throw new IllegalArgumentException(msgErro.toString());
        }
        repo.incluir(produto);
    }

    public void alterarProduto(Produto produto) {
        StringBuilder msgErro = new StringBuilder();
        if (!Validador.validarProduto(produto, msgErro)) {
            throw new IllegalArgumentException(msgErro.toString());
        }
        repo.alterar(produto);
    }

    public void excluirProduto(int cod) {
        StringBuilder msgErro = new StringBuilder();
        List<Item> todosItens = ItemRepository.getInstance().listar();
        
        if (!Validador.podeExcluirProduto(cod, todosItens, msgErro)) {
            throw new IllegalArgumentException(msgErro.toString());
        }
        
        repo.excluir(cod);
    }

    public Produto consultarProduto(int cod) {
        return repo.consultar(cod);
    }

    public List<Produto> listarProdutos() {
        return repo.listar();
    }
}
