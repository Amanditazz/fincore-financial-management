# FinCore: Sistema de Gestão Financeira

## Contexto do desafio

A FinCore, empresa fictícia em expansão, ainda controla suas receitas, despesas e compromissos financeiros por meio de planilhas dispersas. Essa fragmentação dificulta a obtenção de uma visão consolidada das movimentações, dos valores disponíveis, das contas vencidas e das obrigações futuras.

O desafio consiste em desenvolver o núcleo de um sistema capaz de centralizar essas operações e garantir a integridade dos registros financeiros.

O FinCore é uma API REST desenvolvida em Java e Spring Boot para gerenciamento de receitas, despesas e compromissos financeiros.

O projeto foi desenvolvido para o desafio técnico DEV1 — Engenharia de Software e tem como objetivo oferecer funcionalidades para organizar transações financeiras, controlar vencimentos, gerar lançamentos recorrentes e acompanhar o fluxo de caixa.

## Tecnologias

- Java 25
- Spring Boot
- Spring Data JPA
- Hibernate
- SQLite
- Maven
- JUnit 5

## Como o projeto está organizado

A aplicação foi estruturada em camadas para separar as responsabilidades de cada parte do sistema.

- `controller`: recebe as requisições HTTP e disponibiliza os endpoints.
- `service`: concentra as regras de negócio.
- `repository`: realiza as operações de acesso ao banco de dados.
- `model`: contém as entidades e os tipos utilizados pela aplicação.
- `dto`: organiza os dados utilizados nas respostas da API.
- `exception`: reúne as exceções específicas e o tratamento de erros.

## Funcionalidades

### Transações financeiras

O sistema permite cadastrar, consultar, atualizar e excluir receitas e despesas. Também é possível:

- Consultar transações por tipo e status.
- Combinar filtros de tipo e status em uma mesma consulta.
- Identificar transações vencidas.
- Liquidar transações, registrando a data correspondente.
- Consultar uma transação individualmente pelo ID.

### Recorrências

É possível cadastrar recorrências mensais e gerar transações dentro de um período informado.

A geração verifica se já existe uma transação vinculada à mesma recorrência e data de vencimento, evitando lançamentos duplicados.

Quando o mês não possui o dia de vencimento configurado, a data é ajustada para o último dia daquele mês. Por exemplo, uma recorrência configurada para o dia 31 terá o vencimento ajustado para o último dia de fevereiro.

### Fluxo de caixa

A consulta do fluxo de caixa considera um período informado e permite filtrar os resultados por categoria.

A resposta apresenta:

- Total de receitas realizadas;
- Total de despesas realizadas;
- Saldo realizado;
- Total de receitas pendentes;
- Total de despesas pendentes;
- Saldo projetado.

Para calcular os valores, o sistema considera a data de liquidação das transações liquidadas e a data de vencimento das transações pendentes.

### Validações e tratamento de erros

A aplicação possui validações para garantir a consistência dos registros e impedir operações inválidas.

Também conta com exceções específicas e tratamento global de erros, permitindo retornar respostas HTTP adequadas para situações como transações ou recorrências não encontradas e dados inválidos.

## Regras de negócio

- As transações devem possuir descrição, categoria, tipo, valor, data de vencimento e status.
- Os valores devem ser positivos e são representados com `BigDecimal`, evitando problemas de precisão em operações monetárias.
- Os tipos disponíveis são `RECEITA` e `DESPESA`.
- Os status disponíveis são `PENDENTE`, `LIQUIDADO` e `CANCELADO`.
- Uma transação liquidada deve possuir data de liquidação.
- Não é permitido liquidar uma transação mais de uma vez ou liquidar uma transação cancelada.
- Uma transação pendente é considerada vencida quando sua data de vencimento é anterior à data de referência.
- A geração de recorrências evita a criação de lançamentos duplicados para a mesma recorrência e data de vencimento.
- Quando o dia configurado para uma recorrência não existir em determinado mês, o vencimento é ajustado para o último dia do mês.

## Endpoints

Os principais endpoints da API estão organizados abaixo.

### Transações — `/transacoes`

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/transacoes` | Lista todas as transações. |
| GET | `/transacoes/{id}` | Consulta uma transação pelo ID. |
| POST | `/transacoes` | Cadastra uma transação. |
| PUT | `/transacoes/{id}` | Atualiza uma transação. |
| DELETE | `/transacoes/{id}` | Remove uma transação. |
| GET | `/transacoes/status?status=PENDENTE` | Consulta transações por status. |
| GET | `/transacoes/tipo?tipo=RECEITA` | Consulta transações por tipo. |
| GET | `/transacoes/filtro?tipo=DESPESA&status=PENDENTE` | Consulta por tipo e status. |
| GET | `/transacoes/vencidas` | Lista transações vencidas. |
| PATCH | `/transacoes/{id}/liquidar` | Realiza a liquidação de uma transação. |
| GET | `/transacoes/fluxo-caixa?inicio=2026-12-01&fim=2026-12-31` | Consulta o fluxo de caixa. |

Na consulta do fluxo de caixa, também é possível informar o parâmetro opcional `categoria`.

Para liquidar uma transação, envie a data no corpo da requisição:

```json
{
  "dataLiquidacao": "2026-12-21"
}
```

### Recorrências — `/api/recorrencias`

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/recorrencias` | Cadastra uma recorrência. |
| GET | `/api/recorrencias/{id}` | Consulta uma recorrência pelo ID. |
| POST | `/api/recorrencias/{id}/gerar` | Gera transações para um período informado. |

Exemplo de geração de transações:

```http
POST /api/recorrencias/1/gerar?inicioPeriodo=2027-01-01&fimPeriodo=2027-03-31
```

## Como executar

É necessário ter o JDK 25 e o Git instalados.

Primeiro, clone o repositório:

```bash
git clone https://github.com/Amanditazz/fincore-financial-management.git
cd fincore-financial-management
```

Para iniciar a aplicação no Windows, execute:

```powershell
.\mvnw.cmd spring-boot:run
```

A aplicação será iniciada na porta `8080`. O banco de dados utilizado é o SQLite, configurado por meio do arquivo `fincore.db`.

Para executar os testes automatizados:

```powershell
.\mvnw.cmd test
```

## Testes automatizados

Foram desenvolvidos testes para verificar o comportamento dos serviços, as operações de persistência e as regras de negócio da aplicação.

Os cenários incluem operações com transações, geração de recorrências, validações, prevenção de duplicidade e tratamento de situações inválidas.

## Melhorias futuras

Algumas funcionalidades podem ser desenvolvidas posteriormente, como uma interface gráfica para interação com a API, documentação interativa com Swagger, integração com Docker e exportação de relatórios financeiros.

## Aprendizado durante o desenvolvimento

O desenvolvimento do FinCore também representou uma oportunidade de ampliar meus conhecimentos em desenvolvimento back-end. Ao longo do projeto, tive contato com conceitos e tecnologias que ainda não dominava completamente, como Spring Boot, JPA, Hibernate e persistência de dados com SQLite.

Diante desses desafios, busquei estudar os conceitos envolvidos, investigar erros, compreender diferentes possibilidades de implementação e aprofundar meu entendimento sobre as decisões técnicas do projeto.

Utilizei ferramentas de Inteligência Artificial como apoio nesse processo,  para esclarecer dúvidas e ajudar com estudos e conceitos novos. As funcionalidades foram verificadas por meio de testes.

Mais do que concluir o projeto, considero que o desenvolvimento do FinCore foi uma oportunidade de aprender na prática e enfrentar desafios que ainda não sabia resolver. Durante o processo, precisei pesquisar, testar alternativas e buscar compreender conceitos novos. Sei que ainda tenho muito a aprender, mas encarar problemas desconhecidos e buscar soluções foi uma das partes mais importantes dessa experiência.