# Modelo ER Conceitual - Mercado360

```mermaid
erDiagram
    BANCA ||--o{ PRODUTO : "possui / comercializa"

    BANCA {
        string id "Identificador"
        string nome "Nome"
        string numero "Numero"
        string setor "Setor"
    }

    PRODUTO {
        string id "Identificador"
        string nome "Nome"
        string categoria "Categoria"
        string preco "Preco"
    }
```