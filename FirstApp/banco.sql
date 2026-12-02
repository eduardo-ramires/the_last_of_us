-- Banco do projeto (mesmo usado em Db.java)
CREATE DATABASE IF NOT EXISTS bdaula01
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE bdaula01;

-- Exemplo original (Pessoa)
CREATE TABLE IF NOT EXISTS pessoa (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    nome    VARCHAR(100) NOT NULL,
    sexo    CHAR(1)      NOT NULL,   -- 'M' ou 'F'
    idioma  VARCHAR(10)
);

-- ===== Módulo de Notícias - Museu Treze de Maio =====

-- perfil: ADMIN, EDITOR ou LEITOR
-- senha: hash BCrypt (nunca texto puro)
CREATE TABLE IF NOT EXISTS usuario (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    nome    VARCHAR(100) NOT NULL,
    email   VARCHAR(100) NOT NULL UNIQUE,
    senha   VARCHAR(100) NOT NULL,
    perfil  VARCHAR(10)  NOT NULL,
    ativo   BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS categoria (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    nome  VARCHAR(50) NOT NULL
);

-- situacao: RASCUNHO, PUBLICADA ou ARQUIVADA
CREATE TABLE IF NOT EXISTS noticia (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    titulo           VARCHAR(150) NOT NULL,
    resumo           VARCHAR(255) NOT NULL,
    texto            TEXT         NOT NULL,
    imagem_capa      VARCHAR(255),
    categoria_id     INT          NOT NULL,
    autor_id         INT          NOT NULL,
    data_publicacao  DATE,
    situacao         VARCHAR(10)  NOT NULL DEFAULT 'RASCUNHO',
    destaque         BOOLEAN      NOT NULL DEFAULT FALSE,
    FOREIGN KEY (categoria_id) REFERENCES categoria(id),
    FOREIGN KEY (autor_id)     REFERENCES usuario(id)
);

-- Categorias iniciais
INSERT INTO categoria (nome) VALUES
('Exposições'), ('Eventos'), ('Acervo'), ('Comunidade'), ('Oficinas');

-- O usuário administrador NÃO é criado aqui:
-- o próprio sistema cria (admin@museu.com / admin123) ao abrir, se não existir nenhum usuário.
