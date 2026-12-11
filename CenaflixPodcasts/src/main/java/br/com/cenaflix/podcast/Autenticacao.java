package br.com.cenaflix.podcast;

import jakarta.persistence.EntityManager;

/**
 * Autentica contas ativas com consulta parametrizada.
 */
public final class Autenticacao {

    private final Jpa jpa;

    /**
     * Cria o serviço.
     *
     * @param jpa infraestrutura
     */
    public Autenticacao(Jpa jpa) {
        this.jpa = jpa;
    }

    /**
     * Autentica sem revelar se a conta existe.
     *
     *
     * @param login identificação da conta
     *
     * @param senha senha fornecida
     *
     *
     * @return sessão autenticada
     *
     * @throws SecurityException se as credenciais forem inválidas
     */
    public Sessao entrar(String login, char[] senha) {
        if (login == null || login.isBlank() || senha == null || senha.length == 0) {
            throw falha();
        }
        try (EntityManager em = jpa.abrir()) {
            var usuarios = em.createQuery("SELECT u FROM Usuario u WHERE u.login = :login AND u.ativo = true", Usuario.class).setParameter("login", login.strip()).getResultList();
            if (usuarios.size() != 1 || !Senha.confere(senha, usuarios.get(0).hash())) {
                throw falha();
            }
            return new Sessao(usuarios.get(0));
        }
    }

    private static SecurityException falha() {
        return new SecurityException("Login ou senha inválidos.");
    }
}
