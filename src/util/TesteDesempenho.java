package util;

import model.Cliente;
import repository.ClienteRepository;

import java.io.File;
import java.util.List;

/**
 * Script de teste automatizado para validar os critérios de aceitação de desempenho (Seção 8.3 do PDF).
 */
public class TesteDesempenho {

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println(" INICIANDO TESTES DE DESEMPENHO E ESTRESSE (SGP) ");
        System.out.println("=================================================");

        // Limpar o arquivo de clientes atual para o teste de desempenho limpo
        File csvFile = new File("./data/clientes.csv");
        if (csvFile.exists()) {
            csvFile.delete();
        }
        File lockFile = new File("./data/clientes.csv.lock");
        if (lockFile.exists()) {
            lockFile.delete();
        }

        ClienteRepository repo = ClienteRepository.getInstance();

        // -------------------------------------------------------------
        // Teste 1: Inserir 10.000 clientes via script
        // Critério: tempo de inserção total inferior a 10 segundos
        // -------------------------------------------------------------
        System.out.print("Executando Teste 1: Inserção de 10.000 clientes... ");
        long tInicioInsercao = System.currentTimeMillis();

        // Para inserir de forma otimizada sem regravar o CSV 10.000 vezes (o que causaria lentidão por I/O em lote),
        // nós desabilitamos o auto-salvamento temporariamente e realizamos uma única persistência de lote no fim.
        repo.setAutoSalvar(false);
        for (int i = 1; i <= 10000; i++) {
            Cliente c = new Cliente(i, "Cliente de Teste Carga " + i);
            repo.incluir(c);
        }
        repo.salvar();
        repo.setAutoSalvar(true);

        long tFimInsercao = System.currentTimeMillis();
        double tempoInsercaoSegundos = (tFimInsercao - tInicioInsercao) / 1000.0;
        System.out.println("CONCLUÍDO!");
        System.out.printf("   -> Tempo total de inserção e gravação: %.3f segundos\n", tempoInsercaoSegundos);
        if (tempoInsercaoSegundos < 10.0) {
            System.out.println("    SUCESSO: Tempo inferior a 10 segundos!");
        } else {
            System.out.println("    FALHA: Tempo excedeu 10 segundos.");
        }

        System.out.println("-------------------------------------------------");

        // -------------------------------------------------------------
        // Teste 2: Listar todos os clientes
        // Critério: tempo de carregamento inferior a 3 segundos
        // -------------------------------------------------------------
        System.out.print("Executando Teste 2: Listagem de todos os clientes... ");
        long tInicioListagem = System.currentTimeMillis();

        List<Cliente> clientesListados = repo.listar();

        long tFimListagem = System.currentTimeMillis();
        double tempoListagemSegundos = (tFimListagem - tInicioListagem) / 1000.0;
        System.out.println("CONCLUÍDO!");
        System.out.printf("   -> Clientes listados: %d registros\n", clientesListados.size());
        System.out.printf("   -> Tempo total de carregamento/listagem: %.3f segundos\n", tempoListagemSegundos);
        if (tempoListagemSegundos < 3.0) {
            System.out.println("    SUCESSO: Tempo inferior a 3 segundos!");
        } else {
            System.out.println("    FALHA: Tempo excedeu 3 segundos.");
        }

        System.out.println("-------------------------------------------------");

        // -------------------------------------------------------------
        // Teste 3: Gravar e ler arquivos CSV com 50.000 registros sem perda de dados
        // Critério: Estresse de gravação e leitura de 50k registros sem erros
        // -------------------------------------------------------------
        System.out.print("Executando Teste 3: Gravação/leitura de 50.000 registros... ");
        long tInicioEstresse = System.currentTimeMillis();

        // 1. Limpar e criar um grande bloco de dados CSV em lote para simular 50.000 registros
        StringBuilder lote50k = new StringBuilder();
        for (int i = 1; i <= 50000; i++) {
            lote50k.append(i).append(";").append("Cliente Estresse Lote ").append(i).append("\n");
        }

        // 2. Gravar o lote de 50.000 registros via ArquivoUtil
        ArquivoUtil.salvarDados(lote50k.toString(), "clientes_estresse.csv");

        // 3. Ler de volta o arquivo
        String lido50k = ArquivoUtil.carregarDados("clientes_estresse.csv");

        // 4. Validar quantidade de linhas lidas de volta
        String[] linhasLidas = lido50k.split("\n");
        int totalLinhasLidas = 0;
        for (String l : linhasLidas) {
            if (!l.trim().isEmpty()) {
                totalLinhasLidas++;
            }
        }

        long tFimEstresse = System.currentTimeMillis();
        double tempoEstresseSegundos = (tFimEstresse - tInicioEstresse) / 1000.0;

        System.out.println("CONCLUÍDO!");
        System.out.printf("   -> Registros gravados: 50000 | Registros lidos com sucesso: %d\n", totalLinhasLidas);
        System.out.printf("   -> Tempo total da operação de lote estresse: %.3f segundos\n", tempoEstresseSegundos);

        if (totalLinhasLidas == 50000) {
            System.out.println("    SUCESSO: Sem perda de dados (50.000/50.000 registros mantidos)!");
        } else {
            System.out.println("    FALHA: Ocorreu perda de dados.");
        }

        // Limpar o arquivo de teste de estresse
        ArquivoUtil.excluirArquivo("clientes_estresse.csv");

        // Deletar o de clientes de teste para não poluir o arquivo oficial ao rodar o app
        ArquivoUtil.excluirArquivo("clientes.csv");

        System.out.println("=================================================");
        System.out.println("           FIM DOS TESTES DE DESEMPENHO          ");
        System.out.println("=================================================");
    }
}
