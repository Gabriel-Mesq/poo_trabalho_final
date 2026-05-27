package util;

import model.Cliente;
import model.Produto;
import model.Pedido;
import model.Item;

import java.time.LocalDate;
import java.util.List;

/**
 * Classe responsável por centralizar as regras de validação de dados
 * e de integridade referencial do sistema.
 */
public class Validador {

    /**
     * Valida os dados de um Cliente.
     */
    public static boolean validarCliente(Cliente cliente, StringBuilder msgErro) {
        if (cliente == null) {
            msgErro.append("Cliente inválido (nulo).\n");
            return false;
        }
        boolean valido = true;

        if (cliente.getId_cliente() <= 0) {
            msgErro.append("O ID do cliente deve ser um valor positivo maior que zero.\n");
            valido = false;
        }

        if (cliente.getNome() == null || cliente.getNome().trim().isEmpty()) {
            msgErro.append("O nome do cliente é um campo obrigatório.\n");
            valido = false;
        }

        return valido;
    }

    /**
     * Valida os dados de um Produto.
     */
    public static boolean validarProduto(Produto produto, StringBuilder msgErro) {
        if (produto == null) {
            msgErro.append("Produto inválido (nulo).\n");
            return false;
        }
        boolean valido = true;

        if (produto.getCod_produto() <= 0) {
            msgErro.append("O código do produto deve ser um valor positivo maior que zero.\n");
            valido = false;
        }

        if (produto.getNome() == null || produto.getNome().trim().isEmpty()) {
            msgErro.append("O nome do produto é um campo obrigatório.\n");
            valido = false;
        }

        if (produto.getPreco() < 0) {
            msgErro.append("O preço do produto não pode ser negativo.\n");
            valido = false;
        }

        if (produto.getQtde_produto() < 0) {
            msgErro.append("A quantidade em estoque do produto não pode ser negativa.\n");
            valido = false;
        }

        return valido;
    }

    /**
     * Valida os dados de um Pedido.
     */
    public static boolean validarPedido(Pedido pedido, boolean clienteExiste, StringBuilder msgErro) {
        if (pedido == null) {
            msgErro.append("Pedido inválido (nulo).\n");
            return false;
        }
        boolean valido = true;

        if (pedido.getCod_pedido() <= 0) {
            msgErro.append("O código do pedido deve ser um valor positivo maior que zero.\n");
            valido = false;
        }

        if (pedido.getId_cliente() <= 0) {
            msgErro.append("O ID do cliente associado deve ser maior que zero.\n");
            valido = false;
        } else if (!clienteExiste) {
            msgErro.append("O cliente informado (ID: ").append(pedido.getId_cliente()).append(") não existe.\n");
            valido = false;
        }

        if (pedido.getDt_pedido() == null) {
            msgErro.append("A data do pedido é obrigatória.\n");
            valido = false;
        }

        if (pedido.getDt_entrega() != null && pedido.getDt_pedido() != null) {
            if (pedido.getDt_entrega().isBefore(pedido.getDt_pedido())) {
                msgErro.append("A data de entrega não pode ser anterior à data do pedido.\n");
                valido = false;
            }
        }

        if (pedido.getVlr_total() < 0) {
            msgErro.append("O valor total do pedido não pode ser negativo.\n");
            valido = false;
        }

        return valido;
    }

    /**
     * Valida os dados de um Item de pedido.
     */
    public static boolean validarItem(Item item, boolean produtoExiste, int estoqueDisponivel, boolean isNovaInclusao, int quantidadeAntiga, StringBuilder msgErro) {
        if (item == null) {
            msgErro.append("Item de pedido inválido (nulo).\n");
            return false;
        }
        boolean valido = true;

        if (item.getCod_pedido() <= 0) {
            msgErro.append("O código do pedido deve ser maior que zero.\n");
            valido = false;
        }

        if (item.getSeq_item() <= 0) {
            msgErro.append("O sequencial do item deve ser maior que zero.\n");
            valido = false;
        }

        if (item.getCod_produto() <= 0) {
            msgErro.append("O código do produto deve ser maior que zero.\n");
            valido = false;
        } else if (!produtoExiste) {
            msgErro.append("O produto informado (Código: ").append(item.getCod_produto()).append(") não existe.\n");
            valido = false;
        }

        if (item.getQtde_itens() <= 0) {
            msgErro.append("A quantidade de itens deve ser maior que zero.\n");
            valido = false;
        } else if (produtoExiste) {
            // Se for inclusão, a quantidade nova não pode exceder o estoque.
            // Se for alteração, a diferença de estoque necessária não pode exceder o estoque disponível.
            int estoqueEfetivoDisponivel = isNovaInclusao ? estoqueDisponivel : (estoqueDisponivel + quantidadeAntiga);
            if (item.getQtde_itens() > estoqueEfetivoDisponivel) {
                msgErro.append("Quantidade solicitada (")
                      .append(item.getQtde_itens())
                      .append(") excede o estoque disponível (")
                      .append(estoqueEfetivoDisponivel)
                      .append(").\n");
                valido = false;
            }
        }

        if (item.getPreco_uni_item() <= 0) {
            msgErro.append("O preço unitário do item deve ser maior que zero.\n");
            valido = false;
        }

        if (item.getPreco_total() <= 0) {
            msgErro.append("O preço total do item deve ser maior que zero.\n");
            valido = false;
        }

        return valido;
    }

    /**
     * Verifica se um cliente pode ser excluído (não possui vínculos ativos com pedidos).
     */
    public static boolean podeExcluirCliente(int idCliente, List<Pedido> todosPedidos, StringBuilder msgErro) {
        for (Pedido p : todosPedidos) {
            if (p.getId_cliente() == idCliente) {
                msgErro.append("Não é permitido excluir o cliente pois ele possui pedidos ativos (Pedido Código: ")
                      .append(p.getCod_pedido()).append(").\n");
                return false;
            }
        }
        return true;
    }

    /**
     * Verifica se um produto pode ser excluído (não possui vínculos ativos com itens de pedido).
     */
    public static boolean podeExcluirProduto(int codProduto, List<Item> todosItens, StringBuilder msgErro) {
        for (Item item : todosItens) {
            if (item.getCod_produto() == codProduto) {
                msgErro.append("Não é permitido excluir o produto pois ele possui vínculos em pedidos ativos (Pedido Código: ")
                      .append(item.getCod_pedido()).append(", Sequencial: ").append(item.getSeq_item()).append(").\n");
                return false;
            }
        }
        return true;
    }
}
