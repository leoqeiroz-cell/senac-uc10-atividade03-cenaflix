package br.com.cenaflix.podcast;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

/**
 * Tela de login baseada na primeira página do wireframe.
 *
 * @serial exclude
 */
public final class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private final transient Jpa jpa;
    private final JTextField login = new JTextField(26);
    private final JPasswordField senha = new JPasswordField(26);
    private final JButton entrar = new JButton("LOGIN");

    /**
     * Monta a tela.
     *
     * @param jpa infraestrutura compartilhada
     */
    public LoginFrame(Jpa jpa) {
        super("Cenaflix - Login");
        this.jpa = jpa;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        JPanel raiz = Telas.painel();
        raiz.setLayout(new BorderLayout());
        raiz.add(Telas.cabecalho(""), BorderLayout.NORTH);
        JPanel form = Telas.painel();
        form.setLayout(new GridBagLayout());
        Telas.campo(form, login, "Login:", 0);
        Telas.campo(form, senha, "Senha:", 1);
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 4;
        g.insets = new Insets(20, 0, 0, 0);
        form.add(entrar, g);
        JPanel centro = Telas.painel();
        centro.setLayout(new GridBagLayout());
        centro.add(form);
        raiz.add(centro, BorderLayout.CENTER);
        setContentPane(raiz);
        setSize(700, 570);
        setMinimumSize(new Dimension(540, 460));
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(entrar);
        entrar.addActionListener(e -> autenticar());
    }

    private void autenticar() {
        char[] segredo = senha.getPassword();
        String conta = login.getText();
        entrar.setEnabled(false);
        login.setEnabled(false);
        senha.setEnabled(false);
        Telas.tarefa(this, () -> {
            try {
                return new Autenticacao(jpa).entrar(conta, segredo);
            } finally {
                Arrays.fill(segredo, '\0');
            }
        }, s -> {
            JOptionPane.showMessageDialog(this, "Olá " + s.nome() + ", sua permissão é de " + s.perfil().rotulo() + ". Seja bem-vindo!", "Cenaflix", JOptionPane.INFORMATION_MESSAGE);
            new ListaFrame(jpa, s).setVisible(true);
            dispose();
        }, () -> {
            senha.setText("");
            entrar.setEnabled(true);
            login.setEnabled(true);
            senha.setEnabled(true);
        });
    }
}
