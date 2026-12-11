package br.com.cenaflix.podcast;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.*;
import java.util.Base64;

/**
 * Derivação de senhas PBKDF2 com salt individual e comparação em tempo
 * constante.
 */
public final class Senha {

    private static final int ITERACOES = 210000;

    private Senha() {
    }

    /**
     * Deriva um hash para armazenamento.
     *
     * @param senha senha em memória
     *
     * @return hash com parâmetros e salt
     */
    public static String gerar(char[] senha) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return "pbkdf2-sha256$" + ITERACOES + "$" + Base64.getEncoder().encodeToString(salt) + "$" + Base64.getEncoder().encodeToString(derivar(senha, salt, ITERACOES));
    }

    /**
     * Compara a senha com um hash.
     *
     * @param senha senha fornecida
     *
     * @param hash hash armazenado
     *
     * @return correspondência
     */
    public static boolean confere(char[] senha, String hash) {
        if (senha == null || hash == null) {
            return false;
        }
        try {
            String[] partes = hash.split("\\$");
            if (partes.length != 4 || !partes[0].equals("pbkdf2-sha256")) {
                return false;
            }
            int iter = Integer.parseInt(partes[1]);
            if (iter < 100000 || iter > 1000000) {
                return false;
            }
            byte[] salt = Base64.getDecoder().decode(partes[2]);
            byte[] esperado = Base64.getDecoder().decode(partes[3]);
            if (salt.length != 16 || esperado.length != 32) {
                return false;
            }
            return MessageDigest.isEqual(esperado, derivar(senha, salt, iter));
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] derivar(char[] senha, byte[] salt, int iter) {
        PBEKeySpec spec = new PBEKeySpec(senha, salt, iter, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 indisponível.", e);
        } finally {
            spec.clearPassword();
        }
    }
}
