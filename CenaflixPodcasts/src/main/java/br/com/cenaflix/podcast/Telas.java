package br.com.cenaflix.podcast;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.concurrent.Callable;

/**
 * Elementos visuais comuns às três telas do wireframe.
 */
final class Telas {

    static final Color FUNDO = new Color(221, 221, 221);

    private Telas() {
    }

    static JPanel painel() {
        JPanel p = new JPanel();
        p.setBackground(FUNDO);
        return p;
    }

    static JPanel cabecalho(String subtitulo) {
        JPanel p = painel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel marca = new JLabel("CENAFLIX");
        marca.setFont(new Font("SansSerif", Font.BOLD, 38));
        marca.setAlignmentX(.5f);
        p.add(marca);
        if (!subtitulo.isEmpty()) {
            JLabel sub = new JLabel(subtitulo);
            sub.setFont(new Font("SansSerif", Font.BOLD, 18));
            sub.setAlignmentX(.5f);
            p.add(Box.createVerticalStrut(14));
            p.add(sub);
        }
        p.setBorder(BorderFactory.createEmptyBorder(24, 20, 20, 20));
        return p;
    }

    static JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.BOLD, 15));
        return l;
    }

    static void campo(JPanel p, JComponent c, String label, int linha) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = linha * 2;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 0, 3, 0);
        JLabel l = rotulo(label);
        l.setLabelFor(c);
        p.add(l, g);
        g.gridy++;
        g.insets = new Insets(0, 0, 8, 0);
        p.add(c, g);
    }

    static <T> void tarefa(Component pai, Callable<T> trabalho, Consumer<T> sucesso, Runnable fim) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return trabalho.call();
            }

            @Override
            protected void done() {
                try {
                    sucesso.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    erro(pai, e.getCause());
                } finally {
                    fim.run();
                }
            }
        }.execute();
    }

    static void erro(Component pai, Throwable e) {
        String mensagem;
        if (e instanceof SecurityException || e instanceof IllegalArgumentException) {
            mensagem = e.getMessage();
        } else {
            mensagem = "Não foi possível concluir a operação. Confira o MySQL, o script SQL e o arquivo db.properties.";
            java.util.logging.Logger.getLogger("cenaflix").log(java.util.logging.Level.WARNING, "Falha na persistência", e);
        }
        JOptionPane.showMessageDialog(pai, mensagem, "Cenaflix", JOptionPane.ERROR_MESSAGE);
    }
}
