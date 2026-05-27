package model;

import repository.ProdutoRepository;
import java.util.List;

/**
 * Classe de modelo para representação de um Produto.
 */
public class Produto {

    private int cod_produto;
    private String nome;
    private double preco;
    private int qtde_produto;

    public Produto() {
    }

    public Produto(int cod_produto, String nome, double preco, int qtde_produto) {
        this.cod_produto = cod_produto;
        this.nome = nome;
        this.preco = preco;
        this.qtde_produto = qtde_produto;
    }

    public int getCod_produto() {
        return cod_produto;
    }

    public void setCod_produto(int cod_produto) {
        this.cod_produto = cod_produto;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public int getQtde_produto() {
        return qtde_produto;
    }

    public void setQtde_produto(int qtde_produto) {
        this.qtde_produto = qtde_produto;
    }

    // Métodos Active Record delegados para o repositório correspondente

    public void incluir() {
        ProdutoRepository.getInstance().incluir(this);
    }

    public void alterar() {
        ProdutoRepository.getInstance().alterar(this);
    }

    public void excluir() {
        ProdutoRepository.getInstance().excluir(this.cod_produto);
    }

    public Produto consultar() {
        return ProdutoRepository.getInstance().consultar(this.cod_produto);
    }

    public List<Produto> listar() {
        return ProdutoRepository.getInstance().listar();
    }

    @Override
    public String toString() {
        return nome + " (Cód: " + cod_produto + ")";
    }
}
