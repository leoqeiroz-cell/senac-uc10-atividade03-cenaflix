package br.com.cenaflix.podcast;

import jakarta.persistence.*;
import java.util.*;

/**
 * Casos de uso com transação, parâmetros vinculados e autorização no banco.
 */
public final class PodcastService {

    private final Jpa jpa;
    private final Sessao sessao;

    /**
     * Cria o serviço de uma sessão.
     *
     * @param jpa infraestrutura
     *
     * @param sessao identidade autenticada
     */
    public PodcastService(Jpa jpa, Sessao sessao) {
        this.jpa = Objects.requireNonNull(jpa);
        this.sessao = Objects.requireNonNull(sessao);
    }

    private void autorizar(EntityManager em, boolean cadastro, boolean exclusao) {
        Usuario u = em.find(Usuario.class, sessao.id());
        if (u == null || !u.ativo() || (cadastro && !u.perfil().podeCadastrar()) || (exclusao && !u.perfil().podeExcluir())) {
            throw new SecurityException("Seu perfil não permite esta operação. Entre novamente se sua permissão mudou.");
        }
    }

    /**
     * Pesquisa por trecho literal do produtor, sem distinguir maiúsculas e
     * minúsculas.
     *
     *
     * @param produtor trecho ou vazio para todos
     *
     * @return episódios ordenados por ID
     */
    public List<Podcast> listar(String produtor) {
        try (EntityManager em = jpa.abrir()) {
            autorizar(em, false, false);
            String filtro = Objects.requireNonNullElse(produtor, "").strip().toLowerCase(Locale.ROOT).replace("!", "!!").replace("%", "!%").replace("_", "!_");
            return em.createQuery("SELECT p FROM Podcast p WHERE lower(p.produtor) LIKE :produtor ESCAPE '!' ORDER BY p.id", Podcast.class).setParameter("produtor", "%" + filtro + "%").getResultList();
        }
    }

    /**
     * Persiste um novo episódio.
     *
     * @param podcast episódio validado
     *
     * @return ID gerado
     */
    public long cadastrar(Podcast podcast) {
        Objects.requireNonNull(podcast);
        if (podcast.getId() != null) {
            throw new IllegalArgumentException("Este episódio já foi cadastrado.");
        }
        try (EntityManager em = jpa.abrir()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                autorizar(em, true, false);
                em.persist(podcast);
                tx.commit();
                return podcast.getId();
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    /**
     * Exclui um episódio existente, somente para administrador.
     *
     *
     * @param id ID selecionado
     *
     * @throws IllegalArgumentException se o registro não existir
     */
    public void excluir(long id) {
        try (EntityManager em = jpa.abrir()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                autorizar(em, false, true);
                Podcast p = em.find(Podcast.class, id);
                if (p == null) {
                    throw new IllegalArgumentException("O episódio já foi excluído. Atualize a listagem.");
                }
                em.remove(p);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }
}
