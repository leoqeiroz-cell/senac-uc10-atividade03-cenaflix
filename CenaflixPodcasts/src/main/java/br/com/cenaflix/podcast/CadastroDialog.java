package br.com.cenaflix.podcast;

import javax.swing.*;
import java.awt.*;

/**
 * Cadastro de podcast conforme a terceira página do wireframe.
 *
 * @serial exclude
 */
public final class CadastroDialog extends JDialog {

    private static final long serialVersionUID = 1L;
    private final transient PodcastService service;
    private final transient Runnable atualizar;
    private final JTextField produtor = new JTextField(30), nome = new JTextField(30), numero = new JTextField(8), duracao = new JTextField(30), url = new JTextField(30);
    private final JTextField id = new JTextField("Gerado pelo banco", 18);
    private final JButton cadastrar = new JButton("Cadastrar"), voltar = new JButton("Ver Listagem");

    /**
     * Monta o cadastro. A autorização é verificada novamente ao salvar.
     *
     *
     * @param pai janela de listagem
     *
     * @param service operações da sessão
     *
     * @param atualizar atualização após gravação
     */
    public CadastroDialog(JFrame pai, PodcastService service, Runnable atualizar) {
        super(pai, "Cenaflix - Cadastrar podcast", true);
        this.service = service;
        this.atualizar = atualizar;
        JPanel raiz = Telas.painel();
        raiz.setLayout(new BorderLayout());
        raiz.add(Telas.cabecalho("CADASTRAR PODCAST"), BorderLayout.NORTH);
        JPanel form = Telas.painel();
        form.setLayout(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(0, 70, 12, 70));
        Telas.campo(form, produtor, "Produtor", 0);
        Telas.campo(form, nome, "Nome do Episódio", 1);
        Telas.campo(form, numero, "Nº do Episódio", 2);
        Telas.campo(form, duracao, "Duração (HH:MM:SS)", 3);
        Telas.campo(form, url, "URL do repositório", 4);
        id.setEditable(false);
        Telas.campo(form, id, "ID", 5);
        raiz.add(form, BorderLayout.CENTER);
        JPanel botoes = Telas.painel();
        botoes.setBorder(BorderFactory.createEmptyBorder(8, 20, 20, 20));
        botoes.add(cadastrar);
        botoes.add(voltar);
        raiz.add(botoes, BorderLayout.SOUTH);
        setContentPane(raiz);
        setSize(690, 710);
        setMinimumSize(new Dimension(570, 680));
        setLocationRelativeTo(pai);
        getRootPane().setDefaultButton(cadastrar);
        voltar.addActionListener(e -> dispose());
        cadastrar.addActionListener(e -> salvar());
    }

    private void salvar() {
        final Podcast p;
        try {
            p = Podcast.criar(produtor.getText(), nome.getText(), Integer.parseInt(numero.getText().strip()), duracao.getText().strip(), url.getText());
        } catch (NumberFormatException e) {
            Telas.erro(this, new IllegalArgumentException("Informe um número de episódio inteiro, maior que zero."));
            return;
        } catch (IllegalArgumentException e) {
            Telas.erro(this, e);
            return;
        }
        cadastrar.setEnabled(false);
        voltar.setEnabled(false);
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        Telas.tarefa(this, () -> service.cadastrar(p), gerado -> {
            id.setText(Long.toString(gerado));
            atualizar.run();
            JOptionPane.showMessageDialog(this, "Podcast cadastrado com sucesso. ID: " + gerado + ".");
            produtor.setText("");
            nome.setText("");
            numero.setText("");
            duracao.setText("");
            url.setText("");
            produtor.requestFocusInWindow();
        }, () -> {
            cadastrar.setEnabled(true);
            voltar.setEnabled(true);
            setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        });
    }
}
