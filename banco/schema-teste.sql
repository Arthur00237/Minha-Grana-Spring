-- Banco usado apenas pelos testes de integração (RepositorioJdbcIntegracaoTest). Os testes apagam os dados dele.

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS minhagrana_teste
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE minhagrana_teste;

CREATE TABLE IF NOT EXISTS categorias (
    id   INT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS receitas (
    id        INT PRIMARY KEY AUTO_INCREMENT,
    descricao VARCHAR(100)  NOT NULL,
    valor     DECIMAL(12,2) NOT NULL CHECK (valor > 0),
    data      DATE          NOT NULL,
    origem    VARCHAR(50)   NOT NULL
);

CREATE TABLE IF NOT EXISTS despesas (
    id           INT PRIMARY KEY AUTO_INCREMENT,
    descricao    VARCHAR(100)  NOT NULL,
    valor        DECIMAL(12,2) NOT NULL CHECK (valor > 0),
    data         DATE          NOT NULL,
    categoria_id INT           NOT NULL,
    FOREIGN KEY (categoria_id) REFERENCES categorias(id) ON DELETE RESTRICT
);

