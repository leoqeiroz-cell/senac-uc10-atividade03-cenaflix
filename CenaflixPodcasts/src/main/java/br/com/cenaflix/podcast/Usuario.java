package br.com.cenaflix.podcast;

import jakarta.persistence.*;

/**
 * Conta persistida; senhas são armazenadas somente como hash com salt.
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 64)
    private String login;
    @Column(nullable = false, length = 100)
    private String nome;
    @Column(name = "senha_hash", nullable = false, length = 255)
    private String senhaHash;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Perfil perfil;
    @Column(nullable = false)
    private boolean ativo;

    /**
     * Construtor exigido pela JPA.
     */
    protected Usuario() {
    }

    Usuario(String login, String nome, String hash, Perfil perfil) {
        this.login = login;
        this.nome = nome;
        this.senhaHash = hash;
        this.perfil = perfil;
        this.ativo = true;
    }

    Long id() {
        return id;
    }

    String nome() {
        return nome;
    }

    String hash() {
        return senhaHash;
    }

    Perfil perfil() {
        return perfil;
    }

    boolean ativo() {
        return ativo;
    }
}
