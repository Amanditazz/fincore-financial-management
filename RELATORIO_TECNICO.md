# Relatório Técnico — FinCore

## 1. Contexto do projeto

O FinCore foi desenvolvido como solução para um desafio de gerenciamento financeiro. A proposta parte de uma situação em que uma empresa precisa organizar suas receitas, despesas e compromissos financeiros, mas ainda não possui um sistema centralizado para acompanhar essas informações.

Sem esse controle, fica mais difícil consultar transações, acompanhar vencimentos, identificar valores pendentes e entender a situação financeira da empresa.

A partir desse cenário, desenvolvi uma API REST em Java com Spring Boot. O objetivo foi permitir o cadastro e o gerenciamento de transações financeiras, além de oferecer recursos para trabalhar com lançamentos recorrentes e consultar o fluxo de caixa.

## 2. Entendimento do desafio

Durante a análise do desafio, percebi que não bastava implementar as operações básicas de cadastro, consulta, atualização e exclusão. Também era necessário considerar situações que fazem parte da rotina financeira, como o vencimento de uma despesa, a confirmação de um pagamento e a repetição de lançamentos ao longo dos meses.

Um detalhe que exigiu atenção foi a diferença entre os meses do calendário, já que nem todos possuem a mesma quantidade de dias. Isso precisava ser considerado principalmente na geração de transações recorrentes.

Com isso, organizei a implementação em três partes principais:

- **Gerenciamento de transações:** cadastro, consulta, atualização, exclusão e aplicação de filtros.
- **Recorrências:** criação de lançamentos que se repetem mensalmente, evitando a geração de registros duplicados.
- **Fluxo de caixa:** consulta de receitas e despesas, considerando seus diferentes estados e datas.

A intenção foi desenvolver uma API que não apenas armazenasse os dados, mas também aplicasse regras para evitar inconsistências nas operações.

## 3. Organização da aplicação

Organizei o projeto em camadas para separar as responsabilidades de cada parte da aplicação.

A estrutura ficou dividida em:

- **Controller:** recebe as requisições HTTP, encaminha as operações para os serviços e retorna as respostas.
- **Service:** concentra as regras de negócio e controla o que acontece durante cada operação.
- **Repository:** realiza as consultas e operações de persistência no banco de dados por meio do Spring Data JPA.
- **Model:** contém as entidades e os enums utilizados para representar os dados do sistema.
- **DTO:** reúne objetos utilizados para transportar informações específicas, como os dados retornados na consulta do fluxo de caixa.
- **Exception:** contém exceções próprias da aplicação e o tratamento centralizado dos erros.

Essa separação ajudou a manter cada parte responsável por suas próprias tarefas e facilitou a organização durante a implementação das funcionalidades.

## 4. Decisões técnicas e implementação

### 4.1. Modelagem das transações

A entidade `Transacao` representa os lançamentos financeiros do sistema. Entre seus atributos estão descrição, categoria, tipo, status, valor, data de vencimento e data de liquidação.

Para o tipo de transação, utilizei o enum `TipoTransacao`, com as opções `RECEITA` e `DESPESA`. Já o status é representado pelo enum `StatusTransacao`, que possui os valores `PENDENTE`, `LIQUIDADO` e `CANCELADO`.

A utilização de enums evita que esses campos recebam valores diferentes dos previstos pelo sistema e facilita a aplicação das regras de negócio.

Também utilizei `BigDecimal` para representar os valores financeiros. Essa escolha foi feita porque operações monetárias precisam de precisão decimal, e os tipos `float` e `double` podem apresentar imprecisões em determinados cálculos.

### 4.2. Persistência dos dados

Para a persistência, utilizei Spring Data JPA, Hibernate e SQLite.

O Spring Data JPA permite realizar operações e consultas sem precisar escrever manualmente todas as instruções SQL. Também foram definidos métodos no Repository para buscar transações por status, tipo, combinações de filtros e outras condições necessárias ao funcionamento da aplicação.

A entidade `Transacao` também possui um relacionamento com `Recorrencia`, permitindo identificar quando um lançamento foi gerado a partir de uma configuração de recorrência.

### 4.3. Gerenciamento das transações

Implementei as operações de cadastro, consulta, atualização e exclusão de transações.

Além dessas operações, foram adicionadas consultas por tipo e status, incluindo a possibilidade de combinar os dois filtros. Também foi criado um endpoint para consultar transações vencidas.

Durante essa implementação, precisei considerar que nem toda transação pode passar por qualquer alteração. Por exemplo, uma transação liquidada precisa possuir uma data de liquidação. Além disso, uma transação não pode ser liquidada novamente, e uma transação cancelada não deve ser liquidada.

Essas condições foram tratadas nas regras de negócio para evitar estados inconsistentes.

### 4.4. Geração de transações recorrentes

A funcionalidade de recorrência permite cadastrar uma configuração e gerar transações mensais a partir dela, dentro de um período informado.

Um cuidado importante foi lidar com meses que não possuem todos os dias. Por exemplo, uma recorrência configurada para o dia 31 não pode gerar uma data inexistente em fevereiro. Nesse caso, a aplicação utiliza o último dia disponível do mês.

Também implementei uma verificação para impedir que uma mesma recorrência gere mais de uma transação com a mesma data de vencimento. Isso evita duplicações quando a geração é solicitada novamente para um período que já foi processado.

### 4.5. Consulta do fluxo de caixa

O fluxo de caixa foi desenvolvido para reunir informações sobre receitas e despesas em determinado período, permitindo também filtrar os resultados por categoria.

A consulta apresenta os totais de receitas realizadas, despesas realizadas e saldo realizado. Também considera os valores pendentes para calcular o saldo projetado.

Foi necessário diferenciar as datas utilizadas em cada situação: para transações liquidadas, a consulta considera a data de liquidação; para transações pendentes, considera a data de vencimento.

Os resultados são organizados em um DTO chamado `FluxoCaixa`, que reúne os valores calculados antes de serem retornados pela API.

## 5. Validações e tratamento de erros

Durante a implementação, incluí validações para evitar o cadastro de informações incompletas ou inválidas.

Entre elas estão a obrigatoriedade de campos como descrição, categoria, tipo, status e data de vencimento, além da validação para que o valor da transação seja maior que zero.

Também foram criadas exceções específicas, como `TransacaoNaoEncontradaException`, `TransacaoInvalidaException` e `RecorrenciaNaoEncontradaException`.

O tratamento dessas exceções foi centralizado em um componente global, permitindo retornar respostas HTTP adequadas. Por exemplo, quando um registro não é encontrado, a API retorna o status 404. Já situações de dados inválidos retornam o status 400.

Essa abordagem evita que erros sejam tratados de maneira diferente em cada endpoint e facilita a identificação do problema durante o uso da API.

## 6. Testes

Utilizei JUnit 5 para testar partes importantes da aplicação.

Os testes contemplam operações e regras relacionadas às transações e às recorrências. Entre os cenários considerados estão consultas, validações, geração de lançamentos e situações em que uma operação não deve ser permitida.

Também foram realizados testes para verificar se as regras implementadas funcionam em situações específicas, como a geração de recorrências em meses com diferentes quantidades de dias.

Os testes foram importantes para identificar problemas durante o desenvolvimento e verificar se as alterações realizadas não comprometiam comportamentos que já estavam implementados.

## 7. Dificuldades encontradas

Uma das principais dificuldades durante o desenvolvimento foi lidar com conceitos e tecnologias que eu ainda não conhecia bem. Precisei correr atrás de materiais, pesquisar bastante e estudar assuntos novos enquanto desenvolvia o projeto. Em vários momentos, antes de conseguir implementar uma funcionalidade, precisei primeiro entender os conceitos envolvidos e descobrir como aplicá-los na prática.

Isso aconteceu, por exemplo, ao trabalhar com persistência de dados, relacionamentos entre entidades, consultas com Spring Data JPA e organização das responsabilidades entre as camadas da aplicação.

Outro ponto que exigiu atenção foi a implementação das regras de negócio. Algumas operações pareciam simples inicialmente, mas precisavam considerar diferentes estados e condições para que os dados permanecessem consistentes.

Na funcionalidade de recorrência, por exemplo, foi necessário tratar a diferença entre os dias disponíveis em cada mês e impedir a geração de lançamentos duplicados.

Já na consulta do fluxo de caixa, precisei entender como trabalhar com transações realizadas e pendentes, definir qual data deveria ser considerada em cada situação e separar os valores antes de calcular os saldos.

Também precisei lidar com problemas de compilação, validações e integração entre as camadas da aplicação. Nem sempre encontrava a solução imediatamente, então foi necessário analisar os erros, pesquisar e testar alterações até conseguir resolver os problemas.

Além das funcionalidades implementadas, ainda pretendo desenvolver o front-end do FinCore. Durante este desafio, preferi concentrar meus esforços no back-end, principalmente para aprender e aprofundar meus conhecimentos nos conceitos e tecnologias que ainda não dominava.

## 8. Utilização de ferramentas de inteligência artificial

Durante o desenvolvimento, utilizei ferramentas de inteligência artificial como apoio para esclarecer conceitos, investigar erros, comparar alternativas de implementação e revisar partes da documentação.

As sugestões recebidas foram analisadas e adaptadas de acordo com a estrutura e as necessidades do projeto. Também utilizei testes e verificações da aplicação para avaliar o comportamento das implementações.

A ferramenta foi utilizada como apoio ao processo de desenvolvimento, mas foi necessário compreender as soluções propostas e verificar se faziam sentido para o funcionamento da aplicação.

## 9. Melhorias futuras

O FinCore atende às funcionalidades implementadas para o desafio, mas ainda existem possibilidades de evolução.

Entre as melhorias que poderiam ser desenvolvidas estão:

- Criar uma interface para facilitar a utilização da API.
- Adicionar documentação interativa dos endpoints com Swagger/OpenAPI.
- Utilizar Docker para facilitar a configuração e execução do ambiente.
- Implementar recursos para exportar relatórios financeiros.
- Ampliar a cobertura de testes para contemplar mais cenários e situações de erro.
- Adicionar recursos de autenticação e controle de acesso, caso a aplicação passe a ser utilizada por diferentes usuários.

Essas melhorias não fazem parte do escopo implementado, mas poderiam ampliar as possibilidades de utilização do sistema.

## 10. Considerações finais

O desenvolvimento do FinCore envolveu mais do que implementar endpoints para manipular registros. Foi necessário pensar nas regras que envolvem as transações financeiras, nos diferentes estados dos lançamentos e na forma como essas informações seriam utilizadas nas consultas.

Ao longo do projeto, trabalhei com organização em camadas, persistência com JPA, validações, tratamento de exceções, testes e regras de negócio relacionadas a recorrências e fluxo de caixa.

O resultado foi uma API que reúne as funcionalidades propostas para o desafio e que também representou uma oportunidade de aprender e aplicar conceitos de desenvolvimento back-end em uma aplicação mais completa.

### Uma curiosidade do processo

Em meio às pesquisgit status
as para aprender conceitos novos, encontrei um vídeo de um macaco que ensinava algumas ferramentas utilizando bananas como exemplos. Pode parecer inusitado, mas a abordagem visual e descontraída me ajudou a compreender melhor o conteúdo que estava estudando. Foi uma lembrança divertida de que o aprendizado pode acontecer das formas mais inesperadas. :D