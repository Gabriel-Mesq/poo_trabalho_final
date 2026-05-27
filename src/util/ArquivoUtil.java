package util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * Classe utilitária para leitura, gravação e exclusão de arquivos com suporte a 
 * escrita atômica e controle de acesso concorrente utilizando FileLock.
 */
public class ArquivoUtil {

    private static final String DATA_DIR = "./data/";

    static {
        ensureDataDirectoryExists();
    }

    private static void ensureDataDirectoryExists() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private static File getLockFile(String nomeArquivo) {
        return new File(DATA_DIR + nomeArquivo + ".lock");
    }

    /**
     * Salva os dados fornecidos em um arquivo de forma atômica (salva em .tmp e renomeia)
     * e protegida por FileLock concorrente.
     */
    public static void salvarDados(String dados, String nomeArquivo) {
        ensureDataDirectoryExists();
        File targetFile = new File(DATA_DIR + nomeArquivo);
        File tempFile = new File(DATA_DIR + nomeArquivo + ".tmp");
        File lockFile = getLockFile(nomeArquivo);

        // Usamos um arquivo de trava (.lock) dedicado para coordenar acessos exclusivos
        try (FileOutputStream lockFos = new FileOutputStream(lockFile);
             FileChannel lockChannel = lockFos.getChannel();
             FileLock lock = lockChannel.lock()) {

            // Escrever dados no arquivo temporário
            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                fos.write(dados.getBytes(StandardCharsets.UTF_8));
                fos.flush();
                // Forçar gravação no disco físico
                fos.getFD().sync();
            }

            // Mover arquivo temporário para o destino final atomicamente
            Files.move(tempFile.toPath(), targetFile.toPath(), 
                       StandardCopyOption.REPLACE_EXISTING, 
                       StandardCopyOption.ATOMIC_MOVE);

        } catch (IOException e) {
            System.err.println("Erro ao salvar dados no arquivo " + nomeArquivo + ": " + e.getMessage());
            e.printStackTrace();
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    /**
     * Carrega e retorna todo o conteúdo do arquivo como String de forma segura com FileLock.
     */
    public static String carregarDados(String nomeArquivo) {
        ensureDataDirectoryExists();
        File targetFile = new File(DATA_DIR + nomeArquivo);
        if (!targetFile.exists()) {
            return "";
        }

        File lockFile = getLockFile(nomeArquivo);

        // Usamos a trava em modo exclusivo (ou compartilhado) para leitura segura
        try (FileOutputStream lockFos = new FileOutputStream(lockFile);
             FileChannel lockChannel = lockFos.getChannel();
             FileLock lock = lockChannel.lock()) {

            byte[] encoded = Files.readAllBytes(targetFile.toPath());
            return new String(encoded, StandardCharsets.UTF_8);

        } catch (IOException e) {
            System.err.println("Erro ao carregar dados do arquivo " + nomeArquivo + ": " + e.getMessage());
            e.printStackTrace();
            return "";
        }
    }

    /**
     * Exclui o arquivo físico correspondente.
     */
    public static void excluirArquivo(String nomeArquivo) {
        ensureDataDirectoryExists();
        File targetFile = new File(DATA_DIR + nomeArquivo);
        File lockFile = getLockFile(nomeArquivo);

        try (FileOutputStream lockFos = new FileOutputStream(lockFile);
             FileChannel lockChannel = lockFos.getChannel();
             FileLock lock = lockChannel.lock()) {

            if (targetFile.exists()) {
                targetFile.delete();
            }

        } catch (IOException e) {
            System.err.println("Erro ao excluir arquivo " + nomeArquivo + ": " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (lockFile.exists()) {
                lockFile.delete();
            }
        }
    }
}
