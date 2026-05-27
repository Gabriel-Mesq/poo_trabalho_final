package model;

import repository.ClienteRepository;
import java.util.List;

/**
 * Classe de modelo para representação de um Cliente.
 */
public class Cliente {

    private int id_cliente;
    private String nome;

    public Cliente() {
    }

    public Cliente(int id_cliente, String nome) {
        this.id_cliente = id_cliente;
        this.nome = nome;
    }

    public int getId_cliente() {
        return id_cliente;
    }

    public void setId_cliente(int id_cliente) {
        this.id_cliente = id_cliente;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    // Métodos Active Record delegados para o repositório correspondente

    public void incluir() {
        ClienteRepository.getInstance().incluir(this);
    }

    public void alterar() {
        ClienteRepository.getInstance().alterar(this);
    }

    public void excluir() {
        ClienteRepository.getInstance().excluir(this.id_cliente);
    }

    public Cliente consultar() {
        return ClienteRepository.getInstance().consultar(this.id_cliente);
    }

    public List<Cliente> listar() {
        return ClienteRepository.getInstance().listar();
    }

    @Override
    public String toString() {
        return nome + " (ID: " + id_cliente + ")";
    }
}
