package repository;

import model.Cliente;
import util.ArquivoUtil;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositório responsável pelo gerenciamento e persistência dos dados de Clientes.
 * Implementa o padrão Singleton e lazy loading para carregamento dos arquivos CSV.
 */
public class ClienteRepository {

    private static ClienteRepository instance;
    private static final String CSV_FILE = "clientes.csv";

    private final Map<Integer, Cliente> cache = new LinkedHashMap<>();
    private boolean carregado = false;
    private boolean autoSalvar = true;

    private ClienteRepository() {
    }

    public static synchronized ClienteRepository getInstance() {
        if (instance == null) {
            instance = new ClienteRepository();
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
                if (campos.length >= 2) {
                    int id = Integer.parseInt(campos[0].trim());
                    String nome = campos[1].trim();
                    Cliente cliente = new Cliente(id, nome);
                    cache.put(id, cliente);
                }
            } catch (Exception e) {
                System.err.println("Erro ao processar linha do CSV de clientes: " + linha + " - " + e.getMessage());
            }
        }
    }

    /**
     * Grava os dados da memória de volta no arquivo CSV.
     */
    private synchronized void salvarNoCSV() {
        StringBuilder sb = new StringBuilder();
        for (Cliente cliente : cache.values()) {
            sb.append(cliente.getId_cliente())
              .append(";")
              .append(cliente.getNome())
              .append("\n");
        }
        ArquivoUtil.salvarDados(sb.toString(), CSV_FILE);
    }

    public synchronized void setAutoSalvar(boolean autoSalvar) {
        this.autoSalvar = autoSalvar;
    }

    public synchronized void salvar() {
        salvarNoCSV();
    }

    /**
     * Inclui um novo cliente no repositório.
     */
    public synchronized void incluir(Cliente cliente) {
        garantirCarregamento();
        if (cache.containsKey(cliente.getId_cliente())) {
            throw new IllegalArgumentException("Cliente com ID " + cliente.getId_cliente() + " já existe.");
        }
        cache.put(cliente.getId_cliente(), cliente);
        if (autoSalvar) {
            salvarNoCSV();
        }
    }

    /**
     * Altera um cliente existente.
     */
    public synchronized void alterar(Cliente cliente) {
        garantirCarregamento();
        if (!cache.containsKey(cliente.getId_cliente())) {
            throw new IllegalArgumentException("Cliente com ID " + cliente.getId_cliente() + " não encontrado.");
        }
        cache.put(cliente.getId_cliente(), cliente);
        if (autoSalvar) {
            salvarNoCSV();
        }
    }

    /**
     * Exclui um cliente pelo ID.
     */
    public synchronized void excluir(int id) {
        garantirCarregamento();
        if (!cache.containsKey(id)) {
            throw new IllegalArgumentException("Cliente com ID " + id + " não encontrado.");
        }
        cache.remove(id);
        if (autoSalvar) {
            salvarNoCSV();
        }
    }

    /**
     * Consulta um cliente pelo ID.
     */
    public synchronized Cliente consultar(int id) {
        garantirCarregamento();
        return cache.get(id);
    }

    /**
     * Retorna a lista de todos os clientes.
     */
    public synchronized List<Cliente> listar() {
        garantirCarregamento();
        return new ArrayList<>(cache.values());
    }
}
