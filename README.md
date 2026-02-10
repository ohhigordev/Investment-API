# 📈 Investment Portfolio Management API

Esta é uma API REST robusta desenvolvida com **Spring Boot** para o gerenciamento inteligente de carteiras de investimentos. O projeto foca na integridade dos dados financeiros, cálculos automatizados de preço médio e performance da carteira.

## 🚀 Principais Funcionalidades

* **Gestão de Transações:** CRUD completo (Create, Read, Update, Delete) de operações de Compra e Venda.
* **Consolidação de Carteira:** Agrupamento automático por ativo (Ticker) com cálculo de quantidade total e preço médio ponderado.
* **Dashboard de Performance:** Visão geral do patrimônio, lucro/prejuízo (P&L) e rentabilidade percentual.
* **Blindagem de Negócio:**
    * Validação de saldo para impedir vendas a descoberto.
    * Proteção de integridade em edições e deleções que poderiam gerar saldo negativo no histórico.

## 🛠️ Tecnologias Utilizadas

* **Java 21**
* **Spring Boot 3.4**
* **Spring Data JPA** (Persistência de dados)
* **H2 Database** (Banco de dados em memória para desenvolvimento)
* **Lombok** (Código limpo e produtivo)
* **Bean Validation** (Garantia de integridade nas entradas)
* **Java Streams API** (Processamento complexo de dados e agrupamentos)

## 🏗️ Arquitetura do Projeto

O projeto segue o padrão de camadas para garantir manutenibilidade:

1.  **Domain:** Entidades e Enums (Regras centrais).
2.  **Web/DTO:** Objetos de transferência para garantir segurança na exposição dos dados.
3.  **Repository:** Interface de comunicação com o banco de dados.
4.  **Service:** Camada de inteligência (Cálculos de preço médio e validações de saldo).
5.  **Controller:** Exposição dos endpoints REST.

## 🚦 Endpoints Principais

| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/transaction` | Registra uma nova compra ou venda. |
| `GET` | `/api/transaction/summary` | Retorna os ativos agrupados com preço médio. |
| `GET` | `/api/transaction/dashboard` | Retorna o resumo financeiro total da carteira. |
| `PUT` | `/api/transaction/{id}` | Atualiza uma transação (com validação de impacto). |
| `DELETE` | `/api/transaction/{id}` | Remove uma transação (com validação de saldo). |

## ⚙️ Como Executar

1.  Clone o repositório.
2.  Certifique-se de ter o **JDK 21** instalado.
3.  Execute o projeto via sua IDE favorita ou pelo terminal:
    ```bash
    ./mvnw spring-boot:run
    ```
4.  Acesse o Console do H2 para verificar as tabelas:
    * **URL:** `http://localhost:8080/h2-console`
    * **JDBC URL:** `jdbc:h2:mem:investdb`
    * **User:** `sa`
    * **Password:** (em branco)

---
Desenvolvido por [Seu Nome/Higor] para fins de estudo em Java e Ecossistema Spring.
