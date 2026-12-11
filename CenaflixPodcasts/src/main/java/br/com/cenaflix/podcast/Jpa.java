package br.com.cenaflix.podcast;

import jakarta.persistence.*;
import java.nio.file.*;
import java.io.*;
import java.util.*;

/**
 * Mantém uma fábrica JPA compartilhada e cria EntityManagers por operação.
 */
public final class Jpa implements AutoCloseable {

    private final Map<String, Object> propriedades;
    private EntityManagerFactory fabrica;

    /**
     * Define propriedades de conexão.
     *
     * @param propriedades opções JPA/Hibernate
     */
    public Jpa(Map<String, Object> propriedades) {
        this.propriedades = Map.copyOf(propriedades);
    }

    /**
     * Lê a configuração externa.
     *
     * @param arquivo arquivo properties
     *
     * @return infraestrutura configurada
     *
     * @throws IOException se o arquivo não puder ser lido
     */
    public static Jpa carregar(Path arquivo) throws IOException {
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(arquivo)) {
            p.load(in);
        }
        Map<String, Object> m = new HashMap<>();
        for (String chave : List.of("url", "user", "password")) {
            String valor = p.getProperty("db." + chave);
            if (valor == null || (!chave.equals("password") && valor.isBlank())) {
                throw new IOException("Propriedade db." + chave + " ausente.");
            }
            m.put("jakarta.persistence.jdbc." + chave, valor);
        }
        m.put("jakarta.persistence.jdbc.driver", "com.mysql.cj.jdbc.Driver");
        m.put("hibernate.connection.pool_size", "4");
        return new Jpa(m);
    }

    /**
     * Abre um contexto independente. Inicialização deve ocorrer fora da EDT.
     *
     *
     * @return contexto que deve ser fechado pelo chamador
     */
    public synchronized EntityManager abrir() {
        if (fabrica == null) {
            fabrica = Persistence.createEntityManagerFactory("cenaflixPU", propriedades);
        }
        return fabrica.createEntityManager();
    }

    /**
     * Libera as conexões.
     */
    @Override
    public synchronized void close() {
        if (fabrica != null && fabrica.isOpen()) {
            fabrica.close();
        }
    }
}
