# Sistema Bancário - Challenge 2

API RESTful desenvolvida em Java com Spring Boot que permite gerenciar contas, realizar transações e consultar histórico através de endpoints HTTP.

Para mais detalhes sobre as decisões técnicas e arquiteturais do projeto, consulte o arquivo [Decisoes_Tecnicas_e_Arquiteturais.md](docs/Decisoes_Tecnicas_e_Arquiteturais.md).

Os diagramas de classes e sequência estão disponíveis ao final deste documento.

Como Executar:

**Opção 1: Acessar Deploy na AWS (Recomendado)**

A aplicação está rodando na nuvem AWS Elastic Beanstalk e pode ser testada diretamente pelo navegador sem necessidade de instalação local.

- **Documentação Interativa (Swagger):**
  [http://challenge2-banksystem-env.eba-mdekifph.sa-east-1.elasticbeanstalk.com/swagger-ui.html](http://challenge2-banksystem-env.eba-mdekifph.sa-east-1.elasticbeanstalk.com/swagger-ui.html)

- **Endpoint de Exemplo:**
  `/clients` (Lista os clientes pré-carregados)

**Opção 2: Executar Localmente**

Clone ou baixe este repositório para o seu computador.
Em seguida, abra o terminal (CMD, PowerShell ou outro) e navegue até o diretório raiz do projeto `Challenge_2`.

Execute o programa com o comando Maven:

```bash
./mvnw spring-boot:run
```
(No Windows, utilize `.\mvnw.cmd spring-boot:run`)

**Como Usar (Localmente):**

**1 - Documentação Interativa (Swagger)**

Após a inicialização, a documentação completa dos endpoints está disponível em:

http://localhost:8080/swagger-ui.html

Através desta interface é possível testar todas as operações listadas abaixo.

**2 - Banco de Dados (H2)**

O banco de dados em memória pode ser acessado em:
http://localhost:8080/h2-console

- JDBC URL: `jdbc:h2:mem:testdb`
- User: `sa`
- Password: (vazio)

**3 - Operações Disponíveis**

Clientes (Clients):
- Listar todos os clientes
- Buscar cliente por ID
- Cadastrar novo cliente
- Remover cliente

Agências (Agencies):
- Listar todas as agências
- Buscar agência por número
- Cadastrar nova agência
- Remover agência

Contas (Accounts):
- Listar todas as contas
- Buscar conta por número
- Criar nova conta (Corrente, Poupança ou Empresarial)
- Realizar Depósito
- Realizar Saque
- Realizar Transferência
- Alterar limite de crédito
- Remover conta

Transações (Transactions):
- Listar todas as transações
- Buscar transação por ID
- Buscar transações por conta
- Remover transação

**Regras Importantes:**

Tipos de Conta:
- Conta Corrente: Limite inicial de R$ 1.000,00
- Conta Poupança: Limite inicial zero, rendimento de 0,5% ao aplicar juros
- Conta Empresarial: Limite inicial de R$ 50.000,00, taxa de 0,75% sobre o valor em todas as transações (adicionada em saques/transferências, deduzida em depósitos)

Restrições:
- Transferências noturnas (entre 20h e 06h) são limitadas a R$ 1.000,00
- Saques e transferências validam saldo + limite disponível

**Dados de Exemplo**

O sistema é inicializado automaticamente com os seguintes dados:

Clientes:
- Alice (senha: 123)
- Bob (senha: 123)

Contas:
- Conta 0001 (Alice) - Agência 001 - Conta Corrente - Saldo inicial: R$ 1.000,00
- Conta 0002 (Bob) - Agência 002 - Conta Empresarial - Saldo inicial: R$ 5.000,00

Transações pré-carregadas:
- Depósito de R$ 500,00 na conta de Alice
- Saque de R$ 200,00 da conta de Alice
- Transferência de R$ 150,00 de Alice para Bob

**Diagrama de sequência**

O diagrama de sequência ilustra o fluxo de uma operação de transferência via API.

```mermaid
sequenceDiagram
    actor User as Usuário (API Client)
    participant AR as AccountResource
    participant AS as AccountService
    participant RepA as AccountRepository
    participant TS as TransactionService
    participant RepT as TransactionRepository
    participant SA as Source Account
    participant TA as Target Account

    User->>AR: POST /accounts/{accountNumber}/transfer (TransferRequest)
    
    AR->>AS: getAccountByNumber(sourceAccountNumber)
    AS->>RepA: findByAccountNumber(sourceAccountNumber)
    RepA-->>AS: Source Account
    AS-->>AR: Source Account

    AR->>AS: getAccountByNumber(targetAccountNumber)
    AS->>RepA: findByAccountNumber(targetAccountNumber)
    RepA-->>AS: Target Account
    AS-->>AR: Target Account

    AR->>AS: transfer(sourceAccount, targetAccount, amount)

    AS->>AS: Validate amount > 0
    AS->>BankingConfig: Check NIGHT_START, NIGHT_END, NIGHT_TRANSFER_LIMIT
    
    alt Night Time && amount > limit
        AS-->>AR: throws BusinessException
        AR-->>User: 400 Bad Request
    end

    AS->>SA: getMaxAvailable()
    
    alt BusinessAccount
        SA->>SA: (balance + limit) / feeMultiplier
    else Other Account
        SA->>SA: balance + limit
    end
    
    SA-->>AS: maxAvailable

    alt Insufficient Balance
        AS-->>AR: throws InsufficientBalanceException
        AR-->>User: 422 Unprocessable Entity
    end

    AS->>SA: transferValue(amount, targetAccount)
    SA->>SA: balance -= amount (+ fee if Business)
    SA->>TA: receiveTransfer(amount)
    TA->>TA: balance += amount
    
    AS->>RepA: save(sourceAccount)
    AS->>RepA: save(targetAccount)
    
    AS->>TS: registerTransfer(amount, source, target)
    TS->>RepT: save(new Transaction)
    
    AS-->>AR: TransactionDTO
    AR-->>User: 200 OK
```

**Diagrama de classes**

O diagrama de classes apresenta a estrutura da API REST, incluindo Resources, Services, Repositories e Entidades.

```mermaid
classDiagram
    %% Resources
    class AccountResource {
        +createAccount()
        +findByAccountNumber()
        +findAll()
        +deposit()
        +withdraw()
        +transfer()
        +updateLimit()
        +deleteByAccountNumber()
    }
    class ClientResource {
        +save()
        +findAll()
        +findById()
        +deleteById()
    }
    class AgencyResource {
        +save()
        +findAll()
        +findByAgencyNumber()
        +deleteByAgencyNumber()
    }
    class TransactionResource {
        +findAll()
        +findById()
        +deleteById()
        +findByAccountNumber()
    }

    %% Services
    class AccountService {
        +createAccount()
        +findByAccountNumber()
        +findAll()
        +transfer()
        +deposit()
        +withdraw()
        +updateLimit()
        +deleteByAccountNumber()
        +getAccountByNumber()
    }
    class ClientService {
        +save()
        +findAll()
        +findById()
        +deleteById()
    }
    class AgencyService {
        +save()
        +findAll()
        +findByAgencyNumber()
        +deleteByAgencyNumber()
    }
    class TransactionService {
        +findAll()
        +findById()
        +deleteById()
        +findByAccount()
        +registerDeposit()
        +registerWithdraw()
        +registerTransfer()
    }

    %% Repositories (Interfaces)
    class AccountRepository {
        +findByAccountNumber()
        +deleteByAccountNumber()
    }
    class ClientRepository {
        %% Empty (Inherits JpaRepository)
    }
    class AgencyRepository {
        +findByAgencyNumber()
        +deleteByAgencyNumber()
    }
    class TransactionRepository {
        +findBySourceAccountOrTargetAccount()
    }

    %% Entities
    class Account {
        <<abstract>>
        #balance
        #creditLimit
        +withdrawValue()
        +depositValue()
        +receiveTransfer()
        +transferValue()
        +getMaxAvailable()
        +getAccountType()
    }
    class CheckingAccount {
        +getAccountType()
    }
    class SavingsAccount {
        +applyInterest()
        +getAccountType()
    }
    class BusinessAccount {
        +withdrawValue()
        +depositValue()
        +transferValue()
        +getMaxAvailable()
        +getAccountType()
    }
    class Client {
        -name
        -password
        +validatePassword()
    }
    class Agency {
        -agencyNumber
    }
    class Transaction {
        -amount
        -type
        -transactionTime
    }

    %% Relationships
    AccountResource --> AccountService
    ClientResource --> ClientService
    AgencyResource --> AgencyService
    TransactionResource --> TransactionService

    AccountService --> AccountRepository
    ClientService --> ClientRepository
    AgencyService --> AgencyRepository
    TransactionService --> TransactionRepository
    AccountService --> TransactionService
    AccountService --> ClientService
    AccountService --> AgencyService

    AccountRepository ..> Account
    ClientRepository ..> Client
    AgencyRepository ..> Agency
    TransactionRepository ..> Transaction

    Account <|-- CheckingAccount
    Account <|-- SavingsAccount
    Account <|-- BusinessAccount
    
    Account "*" --> "1" Client
    Account "*" --> "1" Agency
    Transaction "*" --> "0..1" Account : sourceAccount
    Transaction "*" --> "0..1" Account : targetAccount
```
