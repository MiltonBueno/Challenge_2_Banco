# Banking REST API

Second part of a Java challenge. The [first one](https://github.com/MiltonBueno/Challenge_1_Banco) was a banking system that ran in the terminal. Here I dropped the menu and the CSV export and turned it into a REST API with Spring Boot, JPA and an in-memory H2 database.

It has clients, agencies, accounts (checking, savings and business) and transactions. You can deposit, withdraw, transfer and change an account's credit limit.

## Running

Java 21 is required.

```bash
sh mvnw spring-boot:run
```

On Windows, use `.\mvnw.cmd spring-boot:run`.

Then open http://localhost:8080/swagger-ui.html. The app starts with two accounts, `0001` (Alice, checking) and `0002` (Bob, business), so you can try a transfer right away:

```bash
curl -X POST http://localhost:8080/accounts/0001/transfer \
  -H "Content-Type: application/json" \
  -d '{"targetAccountNumber":"0002","amount":50}'
```

The H2 console is at http://localhost:8080/h2-console (`jdbc:h2:mem:testdb`, user `sa`, no password).

## Rules

- Between 8 PM and 6 AM a transfer can't go above R$ 1,000.
- Withdrawals and transfers can use the balance plus the credit limit. Checking accounts start with a limit of R$ 1,000, business accounts with R$ 50,000 and savings with zero.
- Business accounts pay 0.75% on every deposit, withdrawal and transfer they make.
- An account that already has transactions can't be deleted.

## Some decisions

In the first version, `Account` had a list with all its transactions. With JPA that got complicated, because a transaction points to two accounts (source and target) and a `@OneToMany` can only be mapped by one of them. I removed the list and now look the transactions up by account when I need them.

Transactions can only be read or deleted through the API. They are created by the system when a deposit, withdrawal or transfer happens.

The challenge suggested SpringFox for the docs, but it was discontinued and doesn't work with Spring Boot 3, so I used springdoc-openapi.

The three account types share one table (`SINGLE_TABLE`), which is enough for this amount of data.

There are more notes, in Portuguese, in [docs](docs/Decisoes_Tecnicas_e_Arquiteturais.md). I also deployed the API to AWS Elastic Beanstalk, on the free tier.

There is no login, and the client password is saved as plain text, so don't use this as a base for anything real.

## Transfer, step by step

```mermaid
sequenceDiagram
    actor User as API client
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

<details>
<summary>Class diagram</summary>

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

</details>
