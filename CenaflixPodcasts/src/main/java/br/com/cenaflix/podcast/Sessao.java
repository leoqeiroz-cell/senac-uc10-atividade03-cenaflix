package br.com.cenaflix.podcast;

/**
 * Identidade autenticada mantida durante a navegação.
 */
public final class Sessao {

    private final long id;
    private final String nome;
    private final Perfil perfil;

    Sessao(Usuario u) {
        id = u.id();
        nome = u.nome();
        perfil = u.perfil();
    }

    long id() {
        return id;
    }

    /**
     * Nome de exibição.
     *
     * @return nome da pessoa
     */
    public String nome() {
        return nome;
    }

    /**
     * Perfil no momento do login. Operações revalidam o perfil no banco.
     *
     * @return perfil
     */
    public Perfil perfil() {
        return perfil;
    }
}
