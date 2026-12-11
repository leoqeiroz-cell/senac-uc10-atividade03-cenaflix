-- OPCIONAL: substitua a senha abaixo antes de executar como administrador MySQL.
-- A aplicação usa uma conta técnica; os perfis são conferidos nas contas da tabela usuarios.
CREATE USER IF NOT EXISTS 'cenaflix_podcasts'@'localhost' IDENTIFIED BY 'SUBSTITUA_POR_SUA_SENHA_LOCAL';
GRANT SELECT ON ATIVIDADE3.usuarios TO 'cenaflix_podcasts'@'localhost';
GRANT SELECT, INSERT, DELETE ON ATIVIDADE3.podcasts TO 'cenaflix_podcasts'@'localhost';
