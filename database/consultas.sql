-- CONSULTA 1: Produtos e suas respectivas bancas
-- Utiliza INNER JOIN

SELECT
    p.nome AS produto,
    p.categoria,
    p.preco,
    b.nome AS banca,
    b.numero AS localizacao
FROM produto p
INNER JOIN banca b ON p.banca_id = b.id
ORDER BY p.nome;


-- CONSULTA 2: Quantidade de produtos por categoria
-- Utiliza GROUP BY e COUNT

SELECT
    categoria,
    COUNT(*) AS quantidade_produtos
FROM produto
GROUP BY categoria
ORDER BY quantidade_produtos DESC;


-- CONSULTA 3: Quantidade de produtos por banca
-- Utiliza INNER JOIN, GROUP BY e COUNT

SELECT
    b.nome AS banca,
    b.numero,
    COUNT(p.id) AS quantidade_produtos
FROM banca b
INNER JOIN produto p ON p.banca_id = b.id
GROUP BY b.id, b.nome, b.numero
ORDER BY quantidade_produtos DESC;


-- CONSULTA 4: Soma dos preços por categoria
-- Utiliza SUM e GROUP BY

SELECT
    categoria,
    SUM(preco) AS soma_precos,
    COUNT(*) AS quantidade_produtos
FROM produto
GROUP BY categoria
ORDER BY categoria;


-- CONSULTA 5: Resumo dos produtos por banca
-- Utiliza INNER JOIN, GROUP BY, SUM e COUNT

SELECT
    b.nome AS banca,
    b.setor,
    COUNT(p.id) AS total_produtos,
    SUM(p.preco) AS soma_precos
FROM banca b
INNER JOIN produto p ON p.banca_id = b.id
GROUP BY b.id, b.nome, b.setor
ORDER BY b.nome;


-- CONSULTA 6: Indicadores gerais do Mercado360
-- Utiliza COUNT e SUM

SELECT
    COUNT(*) AS total_produtos,
    COUNT(DISTINCT banca_id) AS bancas_com_produtos,
    SUM(preco) AS soma_precos
FROM produto;