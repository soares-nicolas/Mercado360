# Modelo ER Logico - Mercado360

```mermaid
erDiagram
    banca ||--o{ produto : "banca_id (1:N)"

    banca {
        BIGSERIAL id PK "NOT NULL, PK"
        VARCHAR_120 nome "NOT NULL"
        VARCHAR_20 numero UK "NOT NULL, UNIQUE"
        VARCHAR_80 setor "NOT NULL"
    }

    produto {
        BIGSERIAL id PK "NOT NULL, PK"
        VARCHAR_120 nome "NOT NULL"
        VARCHAR_60 categoria "NOT NULL"
        NUMERIC_10_2 preco "NOT NULL, CHECK preco >= 0"
        BIGINT banca_id FK "NOT NULL, FK -> banca(id)"
    }
```