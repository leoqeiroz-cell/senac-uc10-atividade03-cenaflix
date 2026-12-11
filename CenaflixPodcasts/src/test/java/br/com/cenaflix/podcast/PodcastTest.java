package br.com.cenaflix.podcast;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import jakarta.persistence.EntityManager;

/**
 * Testes de integração JPA. Use cenaflix.test.url para uma base MySQL exclusiva
 * de testes.
 */
class PodcastTest {

    private static Jpa jpa;
    private static Autenticacao auth;
    private PodcastService admin, operador, usuario;

    @BeforeAll
    static void iniciar() {
        String url = System.getProperty("cenaflix.test.url", "jdbc:h2:mem:podcasts;MODE=MySQL;DB_CLOSE_DELAY=-1");
        boolean mysql = url.startsWith("jdbc:mysql:");
        if (mysql && !url.matches(".*ATIVIDADE3_[A-Z0-9_]*TESTES(?:\\?.*)?$")) {
            throw new IllegalArgumentException("Use uma base ATIVIDADE3_...TESTES exclusiva para testes.");
        }
        Map<String, Object> p = new HashMap<>();
        p.put("jakarta.persistence.jdbc.url", url);
        p.put("jakarta.persistence.jdbc.user", System.getProperty("cenaflix.test.user", "sa"));
        p.put("jakarta.persistence.jdbc.password", System.getProperty("cenaflix.test.password", ""));
        p.put("jakarta.persistence.jdbc.driver", mysql ? "com.mysql.cj.jdbc.Driver" : "org.h2.Driver");
        p.put("hibernate.hbm2ddl.auto", mysql ? "validate" : "create-drop");
        jpa = new Jpa(p);
        auth = new Autenticacao(jpa);
        try (EntityManager em = jpa.abrir()) {
            em.getTransaction().begin();
            if (!mysql) {
                for (Perfil perfil : Perfil.values()) {
                    em.persist(new Usuario(perfil.name().toLowerCase(Locale.ROOT), perfil.rotulo(), Senha.gerar("Teste@2026".toCharArray()), perfil));
                }
            }
            em.getTransaction().commit();
        }
    }

    private Sessao sessao(Perfil p) {
        boolean mysql = System.getProperty("cenaflix.test.url", "").startsWith("jdbc:mysql:");
        String login = mysql ? switch (p) {
            case ADMINISTRADOR ->
                "admin";
            case OPERADOR ->
                "operador";
            case USUARIO ->
                "usuario";
        } : p.name().toLowerCase(Locale.ROOT);
        String senha = mysql ? switch (p) {
            case ADMINISTRADOR ->
                "Cenaflix@Adm2026";
            case OPERADOR ->
                "Cenaflix@Ope2026";
            case USUARIO ->
                "Cenaflix@Usu2026";
        } : "Teste@2026";
        return auth.entrar(login, senha.toCharArray());
    }

    @BeforeEach
    void preparar() {
        try (EntityManager em = jpa.abrir()) {
            em.getTransaction().begin();
            em.createQuery("DELETE FROM Podcast").executeUpdate();
            em.getTransaction().commit();
        }
        admin = new PodcastService(jpa, sessao(Perfil.ADMINISTRADOR));
        operador = new PodcastService(jpa, sessao(Perfil.OPERADOR));
        usuario = new PodcastService(jpa, sessao(Perfil.USUARIO));
    }

    @AfterAll
    static void encerrar() {
        if (jpa != null) {
            jpa.close();
        }
    }

    private Podcast episodio(String produtor) {
        return Podcast.criar(produtor, "Tecnologia e pessoas", 1, "00:35:20", "https://example.com/podcast/1");
    }

    @Test
    void autenticaTresPerfis() {
        for (Perfil p : Perfil.values()) {
            assertEquals(p, sessao(p).perfil());
        }
    }

    @Test
    void rejeitaCredenciaisInvalidasEInjecao() {
        for (String login : List.of("inexistente", "' OR '1'='1", "admin' --", "")) {
            assertThrows(SecurityException.class, () -> auth.entrar(login, "qualquer".toCharArray()));
        }
        assertThrows(SecurityException.class, () -> auth.entrar("admin", "errada".toCharArray()));
    }

    @Test
    void persisteGeraIdEListaEmOutroContexto() {
        long id = operador.cadastrar(episodio("Produção Escola"));
        assertTrue(id > 0);
        Podcast p = usuario.listar("").get(0);
        assertEquals(id, p.getId());
        assertEquals("00:35:20", p.getDuracao());
        assertEquals(1, p.getNumeroEpisodio());
        assertEquals("Tecnologia e pessoas", p.getNomeEpisodio());
        assertEquals("https://example.com/podcast/1", p.getUrlRepositorio());
    }

    @Test
    void filtroPorTrechoIgnoraCaixaETrataCuringasLiteralmente() {
        admin.cadastrar(episodio("Rádio Escola"));
        admin.cadastrar(episodio("100%_! local"));
        assertEquals(1, usuario.listar("ESCOLA").size());
        for (String literal : List.of("%", "_", "!")) {
            assertEquals(1, usuario.listar(literal).size());
        }
        assertTrue(usuario.listar("' OR 1=1 --").isEmpty());
    }

    @Test
    void somenteAdministradorExclui() {
        long id = admin.cadastrar(episodio("Rádio"));
        assertThrows(SecurityException.class, () -> operador.excluir(id));
        assertThrows(SecurityException.class, () -> usuario.excluir(id));
        assertEquals(1, usuario.listar("").size());
        admin.excluir(id);
        assertTrue(usuario.listar("").isEmpty());
        assertThrows(IllegalArgumentException.class, () -> admin.excluir(id));
    }

    @Test
    void usuarioNaoCadastraMesmoChamandoServicoDiretamente() {
        assertThrows(SecurityException.class, () -> usuario.cadastrar(episodio("Teste")));
        assertTrue(admin.listar("").isEmpty());
    }

    @Test
    void permissaoAlteradaNoBancoValeNaSessaoExistente() {
        Sessao s = sessao(Perfil.OPERADOR);
        PodcastService servico = new PodcastService(jpa, s);
        try (EntityManager em = jpa.abrir()) {
            em.getTransaction().begin();
            em.createQuery("UPDATE Usuario u SET u.perfil = :p WHERE u.id = :id").setParameter("p", Perfil.USUARIO).setParameter("id", s.id()).executeUpdate();
            em.getTransaction().commit();
        }
        try {
            assertThrows(SecurityException.class, () -> servico.cadastrar(episodio("Teste")));
        } finally {
            try (EntityManager em = jpa.abrir()) {
                em.getTransaction().begin();
                em.createQuery("UPDATE Usuario u SET u.perfil = :p WHERE u.id = :id").setParameter("p", Perfil.OPERADOR).setParameter("id", s.id()).executeUpdate();
                em.getTransaction().commit();
            }
        }
    }

    @Test
    void contaDesativadaPerdeAcesso() {
        Sessao s = sessao(Perfil.USUARIO);
        PodcastService servico = new PodcastService(jpa, s);
        try (EntityManager em = jpa.abrir()) {
            em.getTransaction().begin();
            em.createQuery("UPDATE Usuario u SET u.ativo = false WHERE u.id = :id").setParameter("id", s.id()).executeUpdate();
            em.getTransaction().commit();
        }
        try {
            assertThrows(SecurityException.class, () -> servico.listar(""));
        } finally {
            try (EntityManager em = jpa.abrir()) {
                em.getTransaction().begin();
                em.createQuery("UPDATE Usuario u SET u.ativo = true WHERE u.id = :id").setParameter("id", s.id()).executeUpdate();
                em.getTransaction().commit();
            }
        }
    }

    @Test
    void validaObrigatoriosDuracaoNumeroEUrl() {
        for (String produtor : Arrays.asList(null, " ", "a".repeat(151))) {
            assertThrows(IllegalArgumentException.class, () -> episodio(produtor));
        }
        for (String duracao : List.of("00:00:00", "10:60:00", "-1:30:00", "1:10:00", "100:00:00")) {
            assertThrows(IllegalArgumentException.class, () -> Podcast.criar("P", "N", 1, duracao, "https://example.com"));
        }
        for (String url : List.of("javascript:alert(1)", "ftp://example.com", "https://user:pwd@example.com", "https://", "https://dominio com espaço")) {
            assertThrows(IllegalArgumentException.class, () -> Podcast.criar("P", "N", 1, "00:00:01", url));
        }
        assertThrows(IllegalArgumentException.class, () -> Podcast.criar("P", "N", 0, "00:01:00", "https://example.com"));
        assertThrows(IllegalArgumentException.class, () -> Podcast.criar("P", " ", 1, "00:01:00", "https://example.com"));
        assertEquals("99:59:59", Podcast.criar("P", "N", 1, "99:59:59", "http://example.com").getDuracao());
    }

    @Test
    void senhasUsamSaltEValidacao() {
        char[] senha = "Senha de demonstração".toCharArray();
        String a = Senha.gerar(senha), b = Senha.gerar(senha);
        assertNotEquals(a, b);
        assertTrue(Senha.confere(senha, a));
        assertFalse(Senha.confere("errada".toCharArray(), a));
        assertFalse(Senha.confere(senha, "hash inválido"));
        Arrays.fill(senha, '\0');
    }
}
