package repository;

import model.Pedido;
import model.Item;
import model.Produto;
import util.ArquivoUtil;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositório responsável pelo gerenciamento e persistência dos dados de Pedidos.
 * Implementa o padrão Singleton, lazy loading, e exclusão em cascata com restauração de estoque.
 */
public class PedidoRepository {

    private static PedidoRepository instance;
    private static final String CSV_FILE = "pedidos.csv";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE; // yyyy-MM-dd

    private final Map<Integer, Pedido> cache = new LinkedHashMap<>();
    private boolean carregado = false;

    private PedidoRepository() {
    }

    public static synchronized PedidoRepository getInstance() {
        if (instance == null) {
            instance = new PedidoRepository();
        }
        return instance;
    }

    private synchronized void garantirCarregamento() {
        if (!carregado) {
            carregarDoCSV();
            carregado = true;
        }
    }

    /**
     * Carrega os dados do arquivo CSV para a memória.
     */
    private void carregarDoCSV() {
        cache.clear();
        String conteudo = ArquivoUtil.carregarDados(CSV_FILE);
        if (conteudo == null || conteudo.trim().isEmpty()) {
            return;
        }

        String[] linhas = conteudo.split("\n");
        for (String linha : linhas) {
            if (linha.trim().isEmpty()) {
                continue;
            }
            try {
                String[] campos = linha.split(";");
                if (campos.length >= 5) {
                    int cod = Integer.parseInt(campos[0].trim());
                    int idCliente = Integer.parseInt(campos[1].trim());
                    LocalDate dtPedido = LocalDate.parse(campos[2].trim(), DATE_FORMATTER);
                    
                    String strEntrega = campos[3].trim();
                    LocalDate dtEntrega = (strEntrega.isEmpty() || strEntrega.equalsIgnoreCase("null")) 
                                            ? null : LocalDate.parse(strEntrega, DATE_FORMATTER);
                                            
                    double total = Double.parseDouble(campos[4].trim());

                    Pedido pedido = new Pedido(cod, idCliente, dtPedido, dtEntrega, total);
                    cache.put(cod, pedido);
                }
            } catch (Exception e) {
                System.err.println("Erro ao processar linha do CSV de pedidos: " + linha + " - " + e.getMessage());
            }
        }
    }

    /**
     * Grava os dados da memória de volta no arquivo CSV.
     */
    private synchronized void salvarNoCSV() {
        StringBuilder sb = new StringBuilder();
        for (Pedido pedido : cache.values()) {
            String strEntrega = (pedido.getDt_entrega() == null) ? "" : pedido.getDt_entrega().format(DATE_FORMATTER);
            sb.append(pedido.getCod_pedido())
              .append(";")
              .append(pedido.getId_cliente())
              .append(";")
              .append(pedido.getDt_pedido().format(DATE_FORMATTER))
              .append(";")
              .append(strEntrega)
              .append(";")
              .append(pedido.getVlr_total())
              .append("\n");
        }
        ArquivoUtil.salvarDados(sb.toString(), CSV_FILE);
    }

    /**
     * Inclui um novo pedido no repositório.
     */
    public synchronized void incluir(Pedido pedido) {
        garantirCarregamento();
        if (cache.containsKey(pedido.getCod_pedido())) {
            throw new IllegalArgumentException("Pedido com código " + pedido.getCod_pedido() + " já existe.");
        }
        cache.put(pedido.getCod_pedido(), pedido);
        salvarNoCSV();
    }

    /**
     * Altera um pedido existente.
     */
    public synchronized void alterar(Pedido pedido) {
        garantirCarregamento();
        if (!cache.containsKey(pedido.getCod_pedido())) {
            throw new IllegalArgumentException("Pedido com código " + pedido.getCod_pedido() + " não encontrado.");
        }
        cache.put(pedido.getCod_pedido(), pedido);
        salvarNoCSV();
    }

    /**
     * Exclui um pedido pelo código (exclui em cascata seus itens e restaura o estoque do produto).
     */
    public synchronized void excluir(int cod) {
        garantirCarregamento();
        if (!cache.containsKey(cod)) {
            throw new IllegalArgumentException("Pedido com código " + cod + " não encontrado.");
        }

        // 1. Obter todos os itens deste pedido
        ItemRepository itemRepo = ItemRepository.getInstance();
        ProdutoRepository produtoRepo = ProdutoRepository.getInstance();
        List<Item> itensPedido = itemRepo.listarPorPedido(cod);

        // 2. Para cada item: restaurar estoque do produto e excluir item
        for (Item item : itensPedido) {
            Produto p = produtoRepo.consultar(item.getCod_produto());
            if (p != null) {
                // Devolve as quantidades compradas de volta ao estoque
                p.setQtde_produto(p.getQtde_produto() + item.getQtde_itens());
                produtoRepo.alterar(p);
            }
            // Exclui o item do repositório
            itemRepo.excluir(item.getCod_pedido(), item.getSeq_item());
        }

        // 3. Remover o pedido
        cache.remove(cod);
        salvarNoCSV();
    }

    /**
     * Consulta um pedido pelo código.
     */
    public synchronized Pedido consultar(int cod) {
        garantirCarregamento();
        return cache.get(cod);
    }

    /**
     * Retorna a lista de todos os pedidos.
     */
    public synchronized List<Pedido> listar() {
        garantirCarregamento();
        return new ArrayList<>(cache.values());
    }
}
