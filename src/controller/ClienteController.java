package controller;

import model.Cliente;
import model.Pedido;
import repository.ClienteRepository;
import repository.PedidoRepository;
import util.Validador;

import java.util.List;

/**
 * Controlador para a entidade Cliente.
 * Gerencia a lógica de negócios e as interações com o modelo e os repositórios.
 */
public class ClienteController {

    private final ClienteRepository repo = ClienteRepository.getInstance();

    public void incluirCliente(Cliente cliente) {
        StringBuilder msgErro = new StringBuilder();
        if (!Validador.validarCliente(cliente, msgErro)) {
            throw new IllegalArgumentException(msgErro.toString());
        }
        repo.incluir(cliente);
    }

    public void alterarCliente(Cliente cliente) {
        StringBuilder msgErro = new StringBuilder();
        if (!Validador.validarCliente(cliente, msgErro)) {
            throw new IllegalArgumentException(msgErro.toString());
        }
        repo.alterar(cliente);
    }

    public void excluirCliente(int id) {
        StringBuilder msgErro = new StringBuilder();
        List<Pedido> todosPedidos = PedidoRepository.getInstance().listar();
        
        if (!Validador.podeExcluirCliente(id, todosPedidos, msgErro)) {
            throw new IllegalArgumentException(msgErro.toString());
        }
        
        repo.excluir(id);
    }

    public Cliente consultarCliente(int id) {
        return repo.consultar(id);
    }

    public List<Cliente> listarClientes() {
        return repo.listar();
    }
}
