package br.com.cenaflix.podcast;

import jakarta.persistence.*;
import java.net.URI;

/**
 * Episódio de podcast com identidade gerada pelo banco.
 */
@Entity
@Table(name = "podcasts")
public class Podcast {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 150)
    private String produtor;
    @Column(name = "nome_episodio", nullable = false, length = 200)
    private String nomeEpisodio;
    @Column(name = "numero_episodio", nullable = false)
    private int numeroEpisodio;
    @Column(name = "duracao_segundos", nullable = false)
    private int duracaoSegundos;
    @Column(name = "url_repositorio", nullable = false, length = 2048)
    private String urlRepositorio;

    /**
     * Construtor exigido pela JPA.
     */
    protected Podcast() {
    }

    /**
     * Valida e cria um episódio ainda sem ID.
     *
     *
     * @param produtor nome do produtor
     *
     *
     * @param nome título do episódio
     *
     *
     * @param numero número positivo do episódio
     *
     *
     * @param duracao duração no formato HH:MM:SS, até 99 horas
     *
     *
     * @param url endereço HTTP ou HTTPS do repositório
     *
     *
     * @return episódio válido
     *
     *
     * @throws IllegalArgumentException se um campo for inválido
     */
    public static Podcast criar(String produtor, String nome, int numero, String duracao, String url) {
        Podcast p = new Podcast();
        p.produtor = texto(produtor, 150, "Produtor");
        p.nomeEpisodio = texto(nome, 200, "Nome do episódio");
        if (numero < 1) {
            throw new IllegalArgumentException("O número do episódio deve ser maior que zero.");
        }
        p.numeroEpisodio = numero;
        if (duracao == null || !duracao.matches("[0-9]{2}:[0-5][0-9]:[0-5][0-9]")) {
            throw new IllegalArgumentException("Informe a duração no formato HH:MM:SS, como 00:35:20.");
        }
        String[] partes = duracao.split(":");
        p.duracaoSegundos = Integer.parseInt(partes[0]) * 3600 + Integer.parseInt(partes[1]) * 60 + Integer.parseInt(partes[2]);
        if (p.duracaoSegundos == 0) {
            throw new IllegalArgumentException("A duração deve ser maior que zero.");
        }
        p.urlRepositorio = texto(url, 2048, "URL do repositório");
        try {
            URI u = new URI(p.urlRepositorio);
            if (u.getHost() == null || u.getUserInfo() != null || !("https".equalsIgnoreCase(u.getScheme()) || "http".equalsIgnoreCase(u.getScheme()))) {
                throw new IllegalArgumentException();
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Informe uma URL HTTP ou HTTPS válida, sem credenciais.");
        }
        return p;
    }

    private static String texto(String s, int max, String campo) {
        if (s == null || s.isBlank()) {
            throw new IllegalArgumentException(campo + " é obrigatório.");
        }
        String v = s.strip();
        if (v.length() > max) {
            throw new IllegalArgumentException(campo + " aceita até " + max + " caracteres.");
        }
        return v;
    }

    /**
     * Identificador automático.
     *
     * @return ID ou null antes do cadastro
     */
    public Long getId() {
        return id;
    }

    /**
     * Produtor responsável.
     *
     * @return produtor
     */
    public String getProdutor() {
        return produtor;
    }

    /**
     * Título do episódio.
     *
     * @return título
     */
    public String getNomeEpisodio() {
        return nomeEpisodio;
    }

    /**
     * Número do episódio.
     *
     * @return número positivo
     */
    public int getNumeroEpisodio() {
        return numeroEpisodio;
    }

    /**
     * Duração formatada.
     *
     * @return duração HH:MM:SS
     */
    public String getDuracao() {
        return String.format(java.util.Locale.ROOT, "%02d:%02d:%02d", duracaoSegundos / 3600, duracaoSegundos % 3600 / 60, duracaoSegundos % 60);
    }

    /**
     * Endereço do repositório.
     *
     * @return URL
     */
    public String getUrlRepositorio() {
        return urlRepositorio;
    }
}
