Ao dar início a este projeto, fui primeiro conferir os conteudos disponibilizados no arquivo do challenge 2, na url disponibilizada com instruções para documentar as APIs usando Swagger é recomendado utilizar o SpringFox, que foi descontinuado, por conta disso (e pelo SpringFox não ser compátivel com Spring Boot de versão 3 ou superior), utilizarei Springdoc OpenAPI.

Acabei me deparando com uma questão complexa, eu possuia uma lista transactions em Account que armazenava todas as transactions independente se a conta era source ou target, porem na classe Transaction havia a clara distinção entre a sourceAccount e a targetAccount, dessa forma ao definir a relação como OneToMany e ManyToOne eu inseriria o ManyToOne em duas variáveis, enquanto o OneToMany em apenas uma, e por consequência teria que escolher se o sourceAccount ou o targetAccount mapearia.
A solução escolhida foi remover a lista transactions do Account e a partir de então obter as informações sobre as transactions de uma determinada conta utilizando somente o método findByAccount (já existente no TransactionService), o que não causou nenhum impacto negativo no projeto.

Para essa parte do Challenge exclui todas as implementações relacionadas ao terminal e à exportação para CSV.

Apesar de no meu curso inteiro a injeção de dependências ter sido feita usando somente a annotation @Autowired, pelas minhas pesquisas seu uso não é mais recomendado e o Spring Boot injeta automaticamente, então utilizarei o construtor normalmente.

A classe de domínio Transaction é a única que não vai permitir salvar novos dados via chamada de API, pois isso deve ser feito automaticamente pelo sistema, logo, só é possível "ler" ou buscar dados de Transações, mas não salvar novos dados manualmente.

Optei por popular o projeto com dados de teste automaticamente.

Para a persistência dos dados, optei pelo banco de dados H2 em memória, facilitando os testes e a execução sem necessidade de configuração externa.

Em relação à hierarquia de contas (Account, CheckingAccount, SavingsAccount, BusinessAccount), decidi utilizar a estratégia `InheritanceType.SINGLE_TABLE`. Isso simplifica o modelo de dados mantendo todas as contas em uma única tabela com uma coluna discriminadora, o que é performático para este volume de dados.

Optei por utilizar a AWS (Free Tier) para hospedagem da API REST do projeto. As instruções de acesso e endpoints disponíveis podem ser encontrados no arquivo README.md.