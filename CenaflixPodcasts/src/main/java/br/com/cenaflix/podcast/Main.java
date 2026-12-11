package br.com.cenaflix.podcast;

import javax.swing.*;
import java.nio.file.*;

/**
 * Ponto de entrada da aplicação desktop.
 */
public final class Main {

    private Main() {
    }

    /**
     * Inicia com configuração externa.
     *
     *
     * @param args caminho opcional para db.properties
     */
    public static void main(String[] args) {
        Path arquivo = Path.of(args.length == 0 ? "db.properties" : args[0]);
        try {
            Jpa jpa = Jpa.carregar(arquivo);
            Runtime.getRuntime().addShutdownHook(new Thread(jpa::close, "fechar-jpa"));
            SwingUtilities.invokeLater(() -> new LoginFrame(jpa).setVisible(true));
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, "Não foi possível ler " + arquivo + ". Copie db.properties.example, configure o MySQL e tente novamente.", "Configuração do Cenaflix", JOptionPane.ERROR_MESSAGE));
        }
    }
}
