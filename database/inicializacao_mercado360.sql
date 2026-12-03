-- MERCADO360 - CATALOGO ORIGINAL JAVA FX (21 PRODUTOS, 3 BANCAS)
-- Execute APENAS EM UM BANCO NOVO E VAZIO, por exemplo mercado360_apresentacao.
-- Codificacao: UTF-8. Nao possui DROP, TRUNCATE ou exclusao de dados.
-- Os dados sao os mesmos do Mercado360App.java da interface original.

SET client_encoding TO 'UTF8';
CREATE EXTENSION IF NOT EXISTS unaccent;

CREATE TABLE banca (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    numero VARCHAR(20) NOT NULL UNIQUE,
    setor VARCHAR(80) NOT NULL
);

CREATE TABLE produto (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    categoria VARCHAR(60) NOT NULL,
    preco NUMERIC(10, 2) NOT NULL CHECK (preco > 0),
    banca_id BIGINT NOT NULL REFERENCES banca(id) ON DELETE RESTRICT
);

INSERT INTO banca (nome, numero, setor) VALUES
  ('Dona Maria', 'A-12', 'Hortifruti'),
  ('Seu João', 'B-03', 'Mercearia'),
  ('Seu Carlos', 'C-05', 'Açougue');

INSERT INTO produto (nome, categoria, preco, banca_id) VALUES
  ('Açaí', 'Frutas', 15.00, (SELECT id FROM banca WHERE numero = 'A-12')),
  ('Manga', 'Frutas', 6.50, (SELECT id FROM banca WHERE numero = 'A-12')),
  ('Banana', 'Frutas', 5.00, (SELECT id FROM banca WHERE numero = 'A-12')),
  ('Maçã', 'Frutas', 9.90, (SELECT id FROM banca WHERE numero = 'A-12')),
  ('Melancia', 'Frutas', 18.00, (SELECT id FROM banca WHERE numero = 'A-12')),
  ('Laranja', 'Frutas', 4.50, (SELECT id FROM banca WHERE numero = 'A-12')),
  ('Tomate', 'Verduras e Legumes', 7.50, (SELECT id FROM banca WHERE numero = 'A-12')),
  ('Alface', 'Verduras e Legumes', 3.00, (SELECT id FROM banca WHERE numero = 'A-12')),
  ('Cenoura', 'Verduras e Legumes', 5.50, (SELECT id FROM banca WHERE numero = 'A-12')),
  ('Batata', 'Verduras e Legumes', 6.00, (SELECT id FROM banca WHERE numero = 'A-12')),
  ('Cebola', 'Verduras e Legumes', 5.90, (SELECT id FROM banca WHERE numero = 'A-12')),
  ('Carne bovina', 'Carnes', 38.90, (SELECT id FROM banca WHERE numero = 'C-05')),
  ('Frango', 'Carnes', 14.90, (SELECT id FROM banca WHERE numero = 'C-05')),
  ('Linguiça', 'Carnes', 19.90, (SELECT id FROM banca WHERE numero = 'C-05')),
  ('Costela bovina', 'Carnes', 29.90, (SELECT id FROM banca WHERE numero = 'C-05')),
  ('Farinha', 'Mercearia', 8.00, (SELECT id FROM banca WHERE numero = 'B-03')),
  ('Arroz', 'Mercearia', 25.90, (SELECT id FROM banca WHERE numero = 'B-03')),
  ('Feijão', 'Mercearia', 9.50, (SELECT id FROM banca WHERE numero = 'B-03')),
  ('Açúcar', 'Mercearia', 4.90, (SELECT id FROM banca WHERE numero = 'B-03')),
  ('Café', 'Mercearia', 18.90, (SELECT id FROM banca WHERE numero = 'B-03')),
  ('Óleo', 'Mercearia', 7.90, (SELECT id FROM banca WHERE numero = 'B-03'));

-- Controles de qualidade; executados depois da importacao.
SELECT 'bancas' AS tipo, COUNT(*) AS quantidade FROM banca
UNION ALL
SELECT 'produtos', COUNT(*) FROM produto;

SELECT p.nome AS produto, p.preco, b.nome AS banca, b.setor, b.numero
FROM produto p INNER JOIN banca b ON b.id = p.banca_id
ORDER BY p.nome;
