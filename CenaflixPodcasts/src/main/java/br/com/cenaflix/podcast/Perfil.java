package br.com.cenaflix.podcast;

/**
 * Permissões disponíveis no Cenaflix.
 */
public enum Perfil {
    /**
     * Pode cadastrar, excluir e listar.
     */
    ADMINISTRADOR,
    /**
     * Pode cadastrar e listar.
     */
    OPERADOR,
    /**
     * Pode somente listar.
     */
    USUARIO;

    /**
     * Indica se o perfil pode cadastrar.
     *
     * @return permissão de cadastro
     */
    public boolean podeCadastrar() {
        return this != USUARIO;
    }

    /**
     * Indica se o perfil pode excluir.
     *
     * @return permissão de exclusão
     */
    public boolean podeExcluir() {
        return this == ADMINISTRADOR;
    }

    /**
     * Nome legível para apresentação.
     *
     * @return nome do perfil
     */
    public String rotulo() {
        return switch (this) {
            case ADMINISTRADOR ->
                "Administrador";
            case OPERADOR ->
                "Operador";
            case USUARIO ->
                "Usuário";
        };
    }
}
