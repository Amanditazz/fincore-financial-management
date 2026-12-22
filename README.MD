# FinCore — Sistema de Gestão Financeira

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

O sistema permite cadastrar, consultar, atualizar e excluir receitas e despesas. Também é possível consultar transações por tipo e status, identificar lançamentos vencidos e realizar a liquidação de uma transação, registrando sua data.

### Recorrências

É possível cadastrar recorrências mensais e gerar transações dentro de um período informado. O sistema verifica se um lançamento já foi gerado para evitar duplicidades. Quando o mês não possui o dia de vencimento configurado, o vencimento é ajustado para o último dia do mês.

### Fluxo de caixa

A consulta do fluxo de caixa considera um período e permite filtrar os resultados por categoria. A resposta apresenta:

- Total de receitas realizadas;
- Total de despesas realizadas;
- Saldo realizado;
- Total de receitas pendentes;
- Total de despesas pendentes;
- Saldo projetado.

Para calcular os valores, o sistema considera a data de liquidação das transações liquidadas e a data de vencimento das transações pendentes.

## Regras de negócio

- As transações devem possuir descrição, categoria, tipo, valor, data de vencimento e status.
- Os valores devem ser positivos e são representados com `BigDecimal`, evitando problemas de precisão em operações monetárias.
- Os status disponíveis são `PENDENTE`, `LIQUIDADO` e `CANCELADO`.
- Uma transação liquidada deve possuir data de liquidação.
- Não é permitido liquidar uma transação mais de uma vez ou liquidar uma transação cancelada.
- Uma transação pendente é considerada vencida quando sua data de vencimento é anterior à data de referência.
- A geração de recorrências evita a criação de lançamentos duplicados.

## Endpoints

Os principais endpoints da API estão organizados abaixo.

### Transações — `/transacoes`

- `GET /transacoes` — lista todas as transações.
- `GET /transacoes/{id}` — consulta uma transação pelo ID.
- `POST /transacoes` — cadastra uma transação.
- `PUT /transacoes/{id}` — atualiza uma transação.
- `DELETE /transacoes/{id}` — remove uma transação.
- `GET /transacoes/status?status=PENDENTE` — consulta transações por status.
- `GET /transacoes/tipo?tipo=RECEITA` — consulta transações por tipo.
- `GET /transacoes/filtro?tipo=DESPESA&status=PENDENTE` — consulta por tipo e status.
- `GET /transacoes/vencidas` — lista transações vencidas.
- `PATCH /transacoes/{id}/liquidar` — realiza a liquidação de uma transação.
- `GET /transacoes/fluxo-caixa?inicio=2026-12-01&fim=2026-12-31` — consulta o fluxo de caixa.

Na consulta do fluxo de caixa, também é possível informar o parâmetro opcional `categoria`.

Para liquidar uma transação, envie a data no corpo da requisição:

```json
{
  "dataLiquidacao": "2026-12-21"
}
```

### Recorrências — `/api/recorrencias`

- `POST /api/recorrencias` — cadastra uma recorrência.
- `GET /api/recorrencias/{id}` — consulta uma recorrência pelo ID.
- `POST /api/recorrencias/{id}/gerar` — gera transações para um período informado.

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

## Melhorias futuras

Algumas funcionalidades podem ser desenvolvidas posteriormente, como uma interface gráfica, documentação interativa com Swagger, integração com Docker e exportação de relatórios.

## Aprendizado durante o desenvolvimento

O desenvolvimento do FinCore também representou uma oportunidade de ampliar meus conhecimentos em desenvolvimento back-end. Ao longo do projeto, tive contato com conceitos e tecnologias que ainda não dominava completamente, como Spring Boot, JPA, Hibernate e persistência de dados com SQLite.

Diante desses desafios, busquei estudar os conceitos envolvidos, investigar erros, compreender diferentes possibilidades de implementação e aprofundar meu entendimento sobre as decisões técnicas do projeto.

Utilizei ferramentas de Inteligência Artificial como apoio nesse processo, tanto para esclarecer dúvidas e explorar alternativas quanto para auxiliar na elaboração e revisão de trechos de código. As sugestões foram analisadas e adaptadas às necessidades da aplicação, e as funcionalidades foram verificadas por meio de testes.

Mais do que concluir a implementação, o projeto foi uma oportunidade de sair da minha zona de conforto, aprender novas tecnologias e desenvolver minha capacidade de lidar com problemas que ainda não sabia resolver,  como alguém que está aprendendo, mas que tem iniciativa de encarar desafios e tentar absorver ao máximo.