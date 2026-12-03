Mercado360 — Guia de Compras do Mercado Central de Teresina

Projeto acadêmico do *II InterConnect Evolution — Prototipagem Técnica (MVP)*, do curso de Engenharia de Software do Centro Universitário Santo Agostinho (UNIFSA).

O *Mercado360* é uma aplicação desktop para pesquisar produtos do Mercado Central de Teresina (PI), consultar preços, categorias, bancas e suas localizações. O sistema também disponibiliza cadastro e gerenciamento de produtos, com dados armazenados no PostgreSQL.

## Integrantes

- Luiz Eduardo Carvalho de Sousa
- Nicolas Bruno Soares
- Antônio Vítor de Matos Cruz
- Davi Negreiros dos Reis

## Funcionalidades

- Pesquisa de produtos por nome e filtro por categoria.
- Consulta de preços e localização das bancas.
- Cadastro, consulta, edição e exclusão de produtos.
- Indicadores de produtos, bancas e categorias.
- Armazenamento dos dados em PostgreSQL por meio de JDBC.

## Tecnologias

| Tecnologia | Utilização |
|---|---|
| Java 21 | Desenvolvimento da aplicação e regras de negócio |
| JavaFX, FXML e CSS | Interface gráfica desktop |
| PostgreSQL e JDBC | Persistência e consultas aos dados |
| Maven | Dependências, compilação e execução |
| JUnit 5 | Testes automatizados |
| Figma | Protótipo da interface |
| Git e GitHub | Versionamento e colaboração |

## Arquitetura e padrões de projeto

O sistema organiza suas responsabilidades em camadas: *JavaFX/FXML → Controller → Service → DAO/JDBC → PostgreSQL*. Os principais pacotes Java são app, controller, model, service, dao e config.

- *MVC:* separa apresentação, controle e modelos do sistema.
- *DAO:* concentra as operações SQL nas classes de persistência, como ProdutoDaoImpl e BancaDaoImpl.
- *Strategy:* oferece diferentes estratégias de ordenação de produtos.
- *Factory:* centraliza a seleção das estratégias de ordenação por meio de OrdenacaoFactory.

O projeto também aplica encapsulamento, herança, classe abstrata (EntidadeBase), interfaces, polimorfismo, coleções e tratamento de exceções. O acesso ao banco é feito diretamente por JDBC, sem ORM.

## Diagramas do projeto

### Modelagem do banco de dados
- [Modelo ER conceitual](database/mer_conceitual.drawio)
- [Modelo ER lógico](database/der_logico.drawio)

### Modelagem UML
- [Diagrama de Casos de Uso](database/uml/uml_casos_de_uso.drawio)
- [Diagrama de Classes](database/uml/uml_classes.drawio)
- [Diagrama de Componentes](database/uml/uml_componentes.drawio)

## Banco de dados

A modelagem possui duas entidades principais:

- *Banca:* id (chave primária), nome, numero e setor.
- *Produto:* id (chave primária), nome, categoria, preco e banca_id (chave estrangeira).

Uma banca pode estar associada a vários produtos, enquanto cada produto pertence a uma banca (*relacionamento 1:N*).

O arquivo [database/inicializacao_mercado360.sql](database/inicializacao_mercado360.sql) cria as tabelas, define as restrições e carrega os dados iniciais: *3 bancas, 21 produtos e 4 categorias*.

### Exemplos de consultas SQL

*INNER JOIN — produtos e bancas*

```sql
SELECT p.nome AS produto, p.categoria, p.preco,
       b.nome AS banca, b.numero, b.setor
FROM produto p
INNER JOIN banca b ON p.banca_id = b.id
ORDER BY p.nome;
```


*GROUP BY e COUNT — produtos por banca*

```sql
SELECT b.nome AS banca, COUNT(p.id) AS quantidade_produtos
FROM banca b
LEFT JOIN produto p ON p.banca_id = b.id
GROUP BY b.id, b.nome
ORDER BY quantidade_produtos DESC;
```


*GROUP BY, SUM e COUNT — estatísticas por categoria*

```sql
SELECT categoria,
       COUNT(*) AS quantidade_produtos,
       SUM(preco) AS soma_precos_cadastrados
FROM produto
GROUP BY categoria
ORDER BY categoria;
```


## Como baixar e executar o sistema

### 1. Pré-requisitos

Instale **JDK 21**, **Apache Maven** e **PostgreSQL**. O pgAdmin 4 é recomendado para criar e consultar o banco.

Confira as versões no terminal:

```powershell
java -version
mvn -version
```


### 2. Baixar o projeto

Acesse [Mercado360 no GitHub](https://github.com/soares-nicolas/Mercado360), selecione a branch main, clique em *Code → Download ZIP* e extraia o arquivo.

Ou utilize o Git:

```powershell
git clone https://github.com/soares-nicolas/Mercado360.git
cd Mercado360
```


### 3. Preparar o PostgreSQL

No pgAdmin, crie um banco de dados vazio chamado mercado360_apresentacao. Em seguida, abra o *Query Tool* conectado a esse banco e execute o arquivo database/inicializacao_mercado360.sql.

O script de inicialização deve ser executado *uma única vez, em um banco vazio*.

Para verificar a carga inicial:

```sql
SELECT COUNT(*) AS total_bancas FROM banca;
SELECT COUNT(*) AS total_produtos FROM produto;
```


### 4. Configurar a conexão

Abra um terminal *PowerShell na pasta do projeto*, onde está o arquivo pom.xml, e execute:

```powershell
$env:DB_URL = "jdbc:postgresql://127.0.0.1:5432/mercado360_apresentacao"
$env:DB_USER = "postgres"
$senha = Read-Host "Senha do PostgreSQL" -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $senha).Password
```


Ajuste a porta, o nome do banco ou o usuário caso sua instalação do PostgreSQL utilize configurações diferentes. A senha não deve ser adicionada ao repositório.

### 5. Iniciar a aplicação

Com o terminal configurado, execute:

```powershell
mvn javafx:run
```


Se a instalação Maven não reconhecer o prefixo javafx, utilize a chamada explícita ao plugin:

```powershell
mvn org.openjfx:javafx-maven-plugin:0.0.8:run "-Djavafx.mainClass=com.mercado360.app.Mercado360App"
```


Após fechar a aplicação, remova as variáveis de ambiente da sessão:

```powershell
Remove-Item Env:DB_URL,Env:DB_USER,Env:DB_PASSWORD -ErrorAction SilentlyContinue
```


### 6. Executar testes

```powershell
mvn clean test
```


Na validação de 02/12/2026, os testes automatizados de serviços apresentaram *18 testes aprovados, sem falhas*. Também foram realizados testes manuais de cadastro, consulta, edição e exclusão de produtos, com confirmação dos registros no PostgreSQL.

## Protótipo no Figma

[*Abrir o protótipo do Mercado360*](https://www.figma.com/design/cHfjO75DvTmNQevpik5lwn/Mercado360-%E2%80%94-Prot%C3%B3tipo-Final-JavaFX?node-id=2-589)

### Avaliação pelas heurísticas de Nielsen

| Heurística | Avaliação da interface |
|---|---|
| 1. Visibilidade do status do sistema | Mensagens de confirmação e contagem dos resultados. |
| 2. Correspondência com o mundo real | Termos familiares, como produto, preço, banca e localização. |
| 3. Controle e liberdade do usuário | Opções para limpar, cancelar e confirmar operações. |
| 4. Consistência e padrões | Navegação, cores e botões padronizados. |
| 5. Prevenção de erros | Validação de campos e preços. |
| 6. Reconhecimento em vez de memorização | Menus identificados e textos de orientação. |
| 7. Flexibilidade e eficiência | Busca e filtros rápidos; atalhos podem ser aprimorados. |
| 8. Estética e design minimalista | Organização visual clara, com foco nas tarefas principais. |
| 9. Diagnóstico e recuperação de erros | Mensagens de validação e retorno das operações. |
| 10. Ajuda e documentação | Instruções de instalação e execução neste README. |

## Plano de contingência e escalabilidade

Para a evolução do sistema, foram consideradas as seguintes medidas:

- *Falhas de conexão:* informar o usuário sobre indisponibilidade do banco.
- *Integridade dos registros:* utilizar chaves primárias, estrangeiras e restrições no PostgreSQL.
- *Recuperação:* manter backups e procedimentos de restauração.
- *Crescimento do catálogo:* avaliar índices, paginação e otimização de consultas SQL.
- *Ampliação de acesso:* considerar monitoramento e gerenciamento de conexões conforme a demanda.

## Checklist de inspeção de qualidade

- [x] Estrutura de código organizada em camadas e pacotes.
- [x] Interface desktop desenvolvida com JavaFX e FXML.
- [x] Integração JDBC com PostgreSQL e relacionamento entre Produto e Banca.
- [x] CRUD de produtos validado com registros reais no banco.
- [x] Padrões DAO, Strategy e Factory utilizados no projeto.
- [x] Protótipo disponível no Figma e avaliação heurística documentada.
- [x] Compilação e testes automatizados executados com sucesso na integração.

## Repositório

[GitHub — Mercado360](https://github.com/soares-nicolas/Mercado360)

A integração JavaFX com PostgreSQL por JDBC foi incorporada à branch main pelo *Pull Request #4*.
