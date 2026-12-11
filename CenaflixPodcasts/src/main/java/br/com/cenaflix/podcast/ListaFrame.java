package br.com.cenaflix.podcast;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.*;
import java.awt.*;
import java.util.List;

/**
 * Lista episódios e filtra por produtor; ações refletem o perfil autenticado.
 *
 * @serial exclude
 */
public final class ListaFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private final transient Jpa jpa;
    private final transient Sessao sessao;
    private final transient PodcastService service;
    private final JTextField filtro = new JTextField(26);
    private final DefaultTableModel modelo = new DefaultTableModel(new String[]{"ID", "Produtor", "Nome do Episódio", "Nº Episódio", "Duração", "URL do Repo"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return c == 0 ? Long.class : c == 3 ? Integer.class : String.class;
        }
    };
    private final JTable tabela = new JTable(modelo);
    private final JButton cadastrar = new JButton("Cadastrar");
    private final JButton excluir = new JButton("Excluir selecionado");
    private final JLabel status = new JLabel("Carregando...");
    private long consulta;
    private boolean ocupado;

    /**
     * Monta a listagem.
     *
     * @param jpa infraestrutura
     *
     * @param sessao identidade autenticada
     */
    public ListaFrame(Jpa jpa, Sessao sessao) {
        super("Cenaflix - Listagem");
        this.jpa = jpa;
        this.sessao = sessao;
        service = new PodcastService(jpa, sessao);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        JPanel raiz = Telas.painel();
        raiz.setLayout(new BorderLayout(12, 12));
        raiz.setBorder(BorderFactory.createEmptyBorder(0, 30, 22, 30));
        raiz.add(Telas.cabecalho("LISTAGEM"), BorderLayout.NORTH);
        JPanel centro = Telas.painel();
        centro.setLayout(new BorderLayout(0, 18));
        JPanel busca = Telas.painel();
        busca.setLayout(new BorderLayout(20, 0));
        JLabel label = Telas.rotulo("Pesquisar podcast por produtor");
        label.setLabelFor(filtro);
        busca.add(label, BorderLayout.WEST);
        busca.add(filtro, BorderLayout.CENTER);
        centro.add(busca, BorderLayout.NORTH);
        tabela.setRowHeight(28);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setAutoCreateRowSorter(true);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(230);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(240);
        centro.add(new JScrollPane(tabela), BorderLayout.CENTER);
        raiz.add(centro, BorderLayout.CENTER);
        JPanel rodape = Telas.painel();
        rodape.setLayout(new BorderLayout(8, 8));
        JPanel acoes = Telas.painel();
        acoes.setLayout(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        JButton atualizar = new JButton("Atualizar");
        JButton sair = new JButton("Sair");
        acoes.add(excluir);
        acoes.add(atualizar);
        acoes.add(sair);
        acoes.add(cadastrar);
        rodape.add(new JLabel(sessao.nome() + " | " + sessao.perfil().rotulo()), BorderLayout.NORTH);
        rodape.add(status, BorderLayout.CENTER);
        rodape.add(acoes, BorderLayout.SOUTH);
        raiz.add(rodape, BorderLayout.SOUTH);
        setContentPane(raiz);
        setSize(1100, 660);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);
        javax.swing.Timer atraso = new javax.swing.Timer(300, e -> recarregar());
        atraso.setRepeats(false);
        filtro.getDocument().addDocumentListener(new DocumentListener() {
            private void mudou() {
                consulta++;
                ocupado = true;
                permissoes();
                atraso.restart();
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                mudou();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                mudou();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                mudou();
            }
        });
        tabela.getSelectionModel().addListSelectionListener(e -> permissoes());
        cadastrar.addActionListener(e -> new CadastroDialog(this, service, () -> recarregar()).setVisible(true));
        excluir.addActionListener(e -> excluir());
        atualizar.addActionListener(e -> recarregar());
        sair.addActionListener(e -> {
            consulta++;
            atraso.stop();
            new LoginFrame(jpa).setVisible(true);
            dispose();
        });
        permissoes();
        recarregar();
    }

    private void permissoes() {
        cadastrar.setEnabled(!ocupado && sessao.perfil().podeCadastrar());
        excluir.setEnabled(!ocupado && sessao.perfil().podeExcluir() && tabela.getSelectedRow() >= 0);
    }

    private void recarregar() {
        long numero = ++consulta;
        String termo = filtro.getText();
        ocupado = true;
        permissoes();
        status.setText("Consultando...");
        Telas.tarefa(this, () -> service.listar(termo), dados -> {
            if (numero == consulta && isDisplayable()) {
                preencher(dados);
            }
        }, () -> {
            if (numero == consulta) {
                ocupado = false;
                permissoes();
                if (status.getText().equals("Consultando...")) {
                    status.setText("Consulta não concluída. Use Atualizar para tentar novamente.");
                }
            }
        });
    }

    private void preencher(List<Podcast> dados) {
        modelo.setRowCount(0);
        for (Podcast p : dados) {
            modelo.addRow(new Object[]{p.getId(), p.getProdutor(), p.getNomeEpisodio(), p.getNumeroEpisodio(), p.getDuracao(), p.getUrlRepositorio()});
        }
        status.setText(dados.size() + " episódio(s) encontrado(s).");
    }

    private void excluir() {
        int selecionada = tabela.getSelectedRow();
        if (selecionada < 0 || !sessao.perfil().podeExcluir()) {
            return;
        }
        int linha = tabela.convertRowIndexToModel(selecionada);
        long id = (Long) modelo.getValueAt(linha, 0);
        if (JOptionPane.showConfirmDialog(this, "Excluir o episódio #" + id + " - " + modelo.getValueAt(linha, 2) + "?", "Confirmar exclusão", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        ocupado = true;
        permissoes();
        Telas.tarefa(this, () -> {
            service.excluir(id);
            return id;
        }, apagado -> JOptionPane.showMessageDialog(this, "Episódio #" + apagado + " excluído."), () -> recarregar());
    }
}
