-- SENAC UC10 - Atividade 3 - Cenaflix Podcasts
-- Execute no MySQL 8.0.16 ou superior com uma conta autorizada a criar o banco.
-- Não remove tabelas nem altera senhas de contas já existentes.
CREATE DATABASE IF NOT EXISTS ATIVIDADE3 CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE ATIVIDADE3;
CREATE TABLE IF NOT EXISTS usuarios (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  login VARCHAR(64) NOT NULL UNIQUE,
  nome VARCHAR(100) NOT NULL,
  senha_hash VARCHAR(255) NOT NULL,
  perfil ENUM('ADMINISTRADOR','OPERADOR','USUARIO') NOT NULL,
  ativo BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE IF NOT EXISTS podcasts (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  produtor VARCHAR(150) NOT NULL,
  nome_episodio VARCHAR(200) NOT NULL,
  numero_episodio INT NOT NULL,
  duracao_segundos INT NOT NULL,
  url_repositorio VARCHAR(2048) NOT NULL,
  CONSTRAINT chk_numero CHECK (numero_episodio > 0),
  CONSTRAINT chk_duracao CHECK (duracao_segundos BETWEEN 1 AND 359999)
);
-- Contas de demonstração para avaliação local; não reutilizar em produção.
INSERT INTO usuarios(login,nome,senha_hash,perfil,ativo) VALUES
('admin', 'Administrador', 'pbkdf2-sha256$210000$ftJVLPv68rMUqOsD510Kpg==$lfM+Rt4Tj5Ar527oiiPaLW/U7+5ErdXLVFmm6UTiBl8=', 'ADMINISTRADOR', TRUE),
('operador', 'Operador', 'pbkdf2-sha256$210000$gYjUOpXmLbSzAH6vQhqtgQ==$lQH3EyUBJF6tGWaxxffaJ4TjqpRW9A/CbL1hFPFZFX0=', 'OPERADOR', TRUE),
('usuario', 'Usuário', 'pbkdf2-sha256$210000$SLfAplQcUOmGSKlwhBahfA==$YDAG26vUa9deJtA9Xhv8n9YH92qgDIu98GpUVQioxIg=', 'USUARIO', TRUE)
ON DUPLICATE KEY UPDATE login=usuarios.login;
