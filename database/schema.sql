-- Extensão para buscas sem acento
CREATE EXTENSION IF NOT EXISTS unaccent;

-- Remoção segura para recriação limpa
DROP TABLE IF EXISTS produto;
DROP TABLE IF EXISTS banca;

-- Tabela de bancas do Mercado Central de Teresina
CREATE TABLE banca (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    numero VARCHAR(20) NOT NULL UNIQUE,
    setor VARCHAR(80) NOT NULL
);

-- Tabela de produtos vinculados a cada banca
CREATE TABLE produto (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    categoria VARCHAR(60) NOT NULL,
    preco NUMERIC(10, 2) NOT NULL CHECK (preco >= 0),
    banca_id BIGINT NOT NULL REFERENCES banca(id) ON DELETE CASCADE
);

-- Dados de exemplo iniciais
INSERT INTO banca (nome, numero, setor) VALUES
    ('Banca Sabor do Piauí', 'A-01', 'Temperos e Ervas'),
    ('Hortifruti São José', 'B-12', 'Hortifruti'),
    ('Doces & Mel da Terra', 'C-05', 'Doces e Laticínios'),
    ('Artesanato Teresina', 'D-08', 'Artesanato');

INSERT INTO produto (nome, categoria, preco, banca_id) VALUES
    ('Pimenta de Cheiro (pacote)', 'Temperos', 5.00, 1),
    ('Colorau Artesanal 200g', 'Temperos', 6.50, 1),
    ('Banana Prata (dúzia)', 'Hortifruti', 6.50, 2),
    ('Cheiro-Verde (maço)', 'Ervas', 3.00, 2),
    ('Doce de Buriti 400g', 'Doces', 12.50, 3),
    ('Queijo Coalho Artesanal (kg)', 'Laticinios', 28.00, 3),
    ('Rede de Algodão Tradicional', 'Artesanato', 85.00, 4);