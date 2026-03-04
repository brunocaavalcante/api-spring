# Arquitetura do Projeto — Clean Architecture com Spring Boot

---

## O que é Clean Architecture?

Clean Architecture é um conjunto de princípios criado por **Robert C. Martin (Uncle Bob)** que organiza o código de forma que:

1. **O negócio é independente de frameworks** — o Spring Boot é um detalhe, não o centro
2. **O negócio é independente do banco de dados** — PostgreSQL, MongoDB, qualquer um
3. **O negócio é testável sem infraestrutura** — testes unitários sem banco, sem HTTP
4. **As dependências sempre apontam para dentro** — camadas externas dependem das internas, nunca o contrário

> "The architecture should scream what the system does, not what framework it uses."
>
> — Robert C. Martin

---

## A Regra Fundamental: Dependency Rule

```
       ┌──────────────────────────────────┐
       │           ADAPTERS               │  ← Controllers, Presenters
       │   ┌──────────────────────────┐   │
       │   │      APPLICATION         │   │  ← Use Cases
       │   │   ┌──────────────────┐   │   │
       │   │   │     DOMAIN       │   │   │  ← Entidades, Regras
       │   │   └──────────────────┘   │   │
       │   └──────────────────────────┘   │
       └──────────────────────────────────┘
              INFRASTRUCTURE (JPA, etc)
```

**As dependências só apontam para DENTRO.**
- `Adapters` conhece `Application` e `Domain`
- `Application` conhece apenas `Domain`
- `Domain` não conhece ninguém

`Infrastructure` implementa interfaces definidas no `Domain` — isso é **Inversão de Dependência (DIP)**.

---

## Organização de Pacotes — Package by Feature

Este projeto usa **Package by Feature** (também chamado de *Vertical Slice*): cada módulo de negócio é uma pasta autossuficiente com suas próprias camadas internas. Isso é diferente do **Package by Layer** (organizar por camada técnica), que é mais comum em tutoriais.

```
com.api.apispring/
│
├── ApiSpringApplication.java
│
├── modules/                          ← cada feature é um "mini-projeto"
│   │
│   ├── user/                         ← MÓDULO: Usuários
│   │   ├── adapters/
│   │   │   └── controllers/
│   │   │       └── UserController.java        ← REST endpoints
│   │   ├── application/
│   │   │   ├── dto/
│   │   │   │   ├── UserRequestDTO.java        ← Java Record (entrada)
│   │   │   │   ├── UserResponseDTO.java       ← Java Record (saída)
│   │   │   │   └── UpdateUserRequestDTO.java
│   │   │   ├── mapper/
│   │   │   │   └── UserMapper.java            ← Domain → DTO (MapStruct)
│   │   │   └── usecase/
│   │   │       ├── CreateUserUseCase.java
│   │   │       ├── FindUserUseCase.java
│   │   │       ├── ListUsersUseCase.java
│   │   │       ├── UpdateUserUseCase.java
│   │   │       └── DeleteUserUseCase.java
│   │   ├── domain/
│   │   │   ├── model/
│   │   │   │   └── User.java                 ← Entidade de domínio (Java puro)
│   │   │   ├── repositories/
│   │   │   │   └── UserRepository.java       ← Interface (port de saída)
│   │   │   └── exception/
│   │   │       └── UserNotFoundException.java
│   │   └── infrastructure/
│   │       └── persistence/
│   │           ├── adapter/
│   │           │   └── UserRepositoryAdapter.java  ← implementa UserRepository
│   │           ├── entity/
│   │           │   └── UserEntity.java             ← @Entity JPA
│   │           ├── mapper/
│   │           │   └── UserEntityMapper.java        ← Entity ↔ Domain
│   │           └── repositories/
│   │               └── UserJpaRepository.java       ← Spring Data JPA
│   │
│   └── client/                       ← MÓDULO: Clientes (mesma estrutura)
│       ├── adapters/controllers/      ClientController.java
│       ├── application/dto/           ClientRequestDTO, ClientResponseDTO
│       ├── application/mapper/        ClientMapper.java
│       ├── application/usecase/       Create, Find, List, Delete
│       ├── domain/model/              Client.java
│       ├── domain/repositories/       ClientRepository.java
│       ├── domain/exception/          ClientNotFoundException.java
│       └── infrastructure/persistence/ Entity, Mapper, Adapter, JpaRepository
│
└── shared/                           ← Código compartilhado entre módulos
    ├── adapters/
    │   └── GlobalExceptionHandler.java  ← Trata exceções → HTTP codes
    ├── exception/
    │   └── BusinessException.java       ← Exceção genérica de negócio
    └── infrastructure/security/
        ├── SecurityConfig.java          ← Spring Security + OAuth2
        ├── JwtAuthConverter.java        ← Extrai roles do Keycloak
        └── OpenApiConfig.java           ← Swagger UI + JWT button
```

### Package by Feature vs. Package by Layer

| | Package by Layer (tradicional) | Package by Feature (este projeto) |
|---|---|---|
| Organização | Por tipo técnico (controller, service...) | Por módulo de negócio |
| Adicionar campo em `Client` | Toca arquivos em 4 pastas | Toca arquivos em 1 pasta |
| Novo módulo `produto/` | Dispersa pelo projeto inteiro | Cria uma pasta independente |
| Times paralelos | Conflito de merge frequente | Times trabalham em pastas separadas |
| Migrar para microserviços | Difícil — tudo misturado | Cada `modules/x/` vira um serviço |
| Clean Architecture? | ✅ | ✅ — a regra de dependência é a mesma |

> **Importante:** Package by Feature não viola a Clean Architecture. A regra de dependência (domain não conhece infra) continua sendo respeitada — apenas a organização de pastas muda.

---

## Cada Camada em Detalhe

### Camada 1 — Domain (Domínio)

É o **coração** do sistema. Contém as regras de negócio que existem independente de qualquer tecnologia.

**O que vai aqui:**
- Entidades de negócio
- Regras e validações de negócio
- Interfaces dos repositórios (ports)
- Exceções de domínio

**O que NUNCA vai aqui:**
- `@Entity`, `@Table` (JPA)
- `@Component`, `@Service` (Spring)
- `@JsonProperty` (Jackson)
- Qualquer import de framework

**Exemplo — entidade pura:**
```java
// domain/model/User.java
public class User {
    private UUID id;
    private String name;
    private String email;
    private boolean active;

    // Regra de negócio: quem define o ID é o domínio, não o banco
    public User(String name, String email, String keycloakId) {
        this.id = UUID.randomUUID();  // domínio controla
        this.active = true;
    }

    // Comportamento de negócio — não apenas um setter
    public void deactivate() {
        this.active = false;
        this.updatedAt = LocalDateTime.now();
    }

    // Validação de negócio
    public boolean hasValidEmail() {
        return email != null && email.contains("@");
    }
}
```

**Exemplo — porta de saída (interface):**
```java
// domain/repository/UserRepository.java
public interface UserRepository {
    // O domínio declara o que PRECISA — sem saber como é feito
    Optional<User> findById(UUID id);
    User save(User user);
    boolean existsByEmail(String email);
}
```

---

### Camada 2 — Application (Casos de Uso)

Orquestra o domínio para executar ações de negócio específicas. Um caso de uso = uma ação = uma classe.

**Regra:** cada Use Case tem **uma única responsabilidade** (SRP — Single Responsibility Principle).

**Por que Um Use Case por classe?**

```
❌ Approach tradicional (God Service):
UserService {
    createUser()    ← 50 linhas
    updateUser()    ← 40 linhas
    deleteUser()    ← 20 linhas
    findUser()      ← 15 linhas
    listUsers()     ← 10 linhas
    sendWelcomeEmail() ← mistura com outras responsabilidades!
    validatePassword() ← cresce sem fim...
}
// Problema: 200+ linhas, difícil de testar, tudo acoplado

✅ Approach Clean Architecture:
CreateUserUseCase  { execute() }  ← 30 linhas, responsabilidade clara
UpdateUserUseCase  { execute() }  ← 25 linhas
DeleteUserUseCase  { execute() }  ← 15 linhas
FindUserUseCase    { execute() }  ← 10 linhas
// Benefício: cada classe é fácil de testar e entender
```

**Exemplo — caso de uso:**
```java
// modules/user/application/usecase/CreateUserUseCase.java
@Service
@RequiredArgsConstructor
public class CreateUserUseCase {

    // Depende da INTERFACE do domínio — não sabe que existe JPA
    private final UserRepository userRepository;

    @Transactional
    public UserResponseDTO execute(UserRequestDTO request) {

        // 1. Validação de regra de negócio
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException("E-mail já cadastrado");
        }

        // 2. Cria entidade de domínio (não JPA Entity!)
        User user = new User(request.name(), request.email(), request.keycloakId());

        // 3. Persiste via porta (polimorfismo — poderia ser qualquer banco)
        User saved = userRepository.save(user);

        // 4. Retorna DTO (não expõe a entidade de domínio)
        return new UserResponseDTO(saved.getId(), saved.getName(), saved.getEmail(), ...);
    }
}
```

**DTOs (Data Transfer Objects):**

Usamos **Java Records** por serem imutáveis e eliminar boilerplate:

```java
// modules/user/application/dto/UserRequestDTO.java
public record UserRequestDTO(
    @NotBlank String name,     // Bean Validation
    @Email String email,
    @NotBlank String keycloakId
) {}
// Automaticamente gerado: construtor, getters (name(), email()...), equals, toString
```

---

### Camada 3 — Infrastructure (Infraestrutura)

Implementa os detalhes tecnológicos. Aqui entram JPA, Spring Security, Keycloak, etc.

**Esta camada implementa interfaces definidas no Domínio — isso é a Inversão de Dependência.**

#### Persistence (Persistência)

```
DOMÍNIO define a interface:          INFRAESTRUTURA implementa:
UserRepository (interface)    ←←←    UserRepositoryAdapter (classe)
  findById()                           findById() → jpaRepository.findById()
  save()                               save()     → jpaRepository.save()
```

**JPA Entity vs. Domain Entity:**

```java
// ❌ Misturado (errado):
@Entity
@Table(name = "users")
public class User {  // entidade de domínio com annotations JPA
    @Id UUID id;
    @Column String name;
    // Domínio acoplado ao JPA!
}

// ✅ Separado (Clean Architecture):
// domain/model/User.java — JavaScript puro
public class User {
    private UUID id;
    private String name;
}

// infrastructure/persistence/entity/UserEntity.java — só JPA
@Entity @Table(name = "users")
public class UserEntity {
    @Id UUID id;
    @Column String name;
}
```

**MapStruct faz a conversão entre os dois:**

```java
@Mapper(componentModel = "spring")
public interface UserEntityMapper {
    // Gerado automaticamente em compilação:
    User toDomain(UserEntity entity);
    UserEntity toEntity(User domain);
}
```

#### Adapter Pattern

O `UserRepositoryAdapter` implementa a interface do domínio usando JPA:

```java
@Component  // Spring registra este bean
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepository {  // ← domínio

    private final UserJpaRepository jpaRepository;  // Spring Data
    private final UserEntityMapper mapper;           // MapStruct

    @Override
    public User save(User user) {
        UserEntity entity = mapper.toEntity(user);      // Domain → JPA
        UserEntity saved = jpaRepository.save(entity);  // JPA → banco
        return mapper.toDomain(saved);                   // JPA → Domain
    }
}
```

#### Security (Segurança)

**Como o Keycloak funciona com Spring Boot 3:**

```
Cliente HTTP                Keycloak                    API Spring Boot
    │                          │                              │
    │  1. POST /token          │                              │
    │  (login + senha)         │                              │
    │─────────────────────────►│                              │
    │                          │                              │
    │  2. retorna JWT          │                              │
    │◄─────────────────────────│                              │
    │                          │                              │
    │  3. GET /api/v1/users    │                              │
    │  Authorization: Bearer JWT────────────────────────────►│
    │                          │                              │
    │                          │  4. valida assinatura JWT    │
    │                          │◄────────────────────────────►│
    │                          │  (busca chaves públicas)     │
    │                          │                              │
    │                          │                              │  5. JwtAuthConverter
    │                          │                              │     extrai roles
    │                          │                              │
    │  6. retorna dados        │                              │
    │◄──────────────────────────────────────────────────────────
```

**O Spring Boot NÃO precisa de adapter do Keycloak** (o antigo `keycloak-spring-boot-adapter` está deprecated). Usa apenas `spring-boot-starter-oauth2-resource-server` que valida JWTs de qualquer provedor compatível com OpenID Connect.

---

### Camada 4 — Adapters (Interface com o Mundo)

Controllers REST que recebem requisições HTTP e delegam para Use Cases.

**Regra:** controllers são **finos** — sem lógica de negócio.

```java
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    // Recebe Use Cases (não repositories, não services genéricos)
    private final CreateUserUseCase createUserUseCase;
    private final FindUserUseCase findUserUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponseDTO create(@Valid @RequestBody UserRequestDTO request) {
        // Controller só delega — sem if, sem lógica de negócio aqui
        return createUserUseCase.execute(request);
    }
}
```

---

## Fluxo Completo de uma Requisição

Exemplo: `POST /api/v1/users` — criar um usuário

```
HTTP Request
    │
    ▼
[SecurityFilterChain]              ← valida JWT, extrai roles
    │
    ▼
[UserController.create()]          ← recebe @RequestBody, chama @Valid
    │
    ▼
[CreateUserUseCase.execute()]      ← lógica de negócio
    │  ├─ verifica email duplicado (userRepository.existsByEmail)
    │  ├─ cria User (domínio)
    │  └─ chama userRepository.save(user)
    │
    ▼
[UserRepositoryAdapter.save()]     ← implementa a interface do domínio
    │  ├─ mapper.toEntity(user)    ← User → UserEntity (MapStruct)
    │  ├─ jpaRepository.save()     ← Spring Data → SQL → PostgreSQL
    │  └─ mapper.toDomain(entity)  ← UserEntity → User (MapStruct)
    │
    ▼
[UserController]                   ← recebe UserResponseDTO de volta
    │
    ▼
HTTP Response (201 Created)
    {
      "id": "uuid...",
      "name": "João",
      "email": "joao@email.com",
      "active": true,
      "createdAt": "2026-03-03T..."
    }
```

---

## Princípios SOLID Aplicados

| Princípio | Como aplicado |
|---|---|
| **S** — Single Responsibility | Um Use Case por operação, não um God Service |
| **O** — Open/Closed | Novos Use Cases sem modificar os existentes |
| **L** — Liskov Substitution | `UserRepositoryAdapter` substitui `UserRepository` sem quebrar o contrato |
| **I** — Interface Segregation | `UserRepository` tem apenas métodos necessários para o domínio |
| **D** — Dependency Inversion | Use Cases dependem de interfaces (porta), não de JPA diretamente |

---

## Vantagens Concretas desta Arquitetura

### 1. Testabilidade

```java
// Teste unitário do CreateUserUseCase — SEM banco de dados, SEM Spring
class CreateUserUseCaseTest {

    @Mock
    UserRepository userRepository;  // ← mock da INTERFACE, não do JPA

    @InjectMocks
    CreateUserUseCase createUserUseCase;

    @Test
    void shouldThrowWhenEmailAlreadyExists() {
        when(userRepository.existsByEmail("x@x.com")).thenReturn(true);

        assertThrows(BusinessException.class, () ->
            createUserUseCase.execute(new UserRequestDTO("João", "x@x.com", "kc-123"))
        );
    }
}
```

### 2. Troca de banco de dados

Se amanhã precisarmos trocar PostgreSQL por MongoDB:
- `domain/` → **zero mudança** (é Java puro)
- `application/` → **zero mudança** (depende só de interfaces)
- `infrastructure/persistence/` → cria novos adapters MongoDB
- `adapters/` → **zero mudança**

### 3. Troca de framework

Se precisarmos sair do Spring Boot para Quarkus:
- `domain/` → **zero mudança**
- `application/` → apenas os `@Service` e `@Transactional` do Spring (facilmente removíveis)
- `infrastructure/` e `adapters/` → seria necessário adaptar

---

## Anti-patterns que Evitamos

### ❌ Anemic Domain Model
```java
// MAL: entidade sem comportamento, só dados
class User {
    String name;
    boolean active;
    // sem nenhum método de negócio
}

// MAL: lógica de negócio no Service (onde não deveria estar)
class UserService {
    void deactivate(User user) {
        user.setActive(false);   // isso deveria ser user.deactivate()
        user.setUpdatedAt(now());
    }
}
```

### ✅ Rich Domain Model
```java
// BEM: comportamento junto com os dados
class User {
    // ...
    public void deactivate() {      // comportamento na entidade
        this.active = false;
        this.updatedAt = now();     // invariante garantido pela entidade
    }
}
```

---

### ❌ Repository que retorna Entity JPA para o domínio
```java
// MAL: domínio conhece UserEntity (JPA)
public interface UserRepository {
    Optional<UserEntity> findById(UUID id);  // ← UserEntity é infraestrutura!
}
```

### ✅ Repository que retorna objeto de domínio
```java
// BEM: domínio trabalha com User (puro)
public interface UserRepository {
    Optional<User> findById(UUID id);  // ← User é domínio puro
}
// O adaptador faz a conversão UserEntity ↔ User nos bastidores
```

---

## Resumo Visual

```
┌─────────────────────────────────────────────────────────────────────────┐
│  modules/user/                     modules/client/                      │
│  ┌───────────────────────────┐    ┌───────────────────────────┐         │
│  │  adapters/controllers/    │    │  adapters/controllers/    │         │
│  │    UserController         │    │    ClientController        │         │
│  │          ↓                │    │          ↓                │         │
│  │  application/usecase/     │    │  application/usecase/     │         │
│  │    Create/Find/List...    │    │    Create/Find/List...    │         │
│  │          ↓                │    │          ↓                │         │
│  │  domain/model/            │    │  domain/model/            │         │
│  │    User (Java puro)       │    │    Client (Java puro)     │         │
│  │  domain/repositories/     │    │  domain/repositories/     │         │
│  │    UserRepository (iface) │    │    ClientRepository(iface)│         │
│  │          ↑ implementado   │    │          ↑ implementado   │         │
│  │  infrastructure/          │    │  infrastructure/          │         │
│  │    UserEntity (@Entity)   │    │    ClientEntity (@Entity) │         │
│  │    UserRepositoryAdapter  │    │    ClientRepositoryAdapter│         │
│  └───────────────────────────┘    └───────────────────────────┘         │
│                                                                         │
│  shared/                                                                │
│    GlobalExceptionHandler  │  BusinessException                         │
│    SecurityConfig  │  JwtAuthConverter  │  OpenApiConfig                │
└─────────────────────────────────────────────────────────────────────────┘
                                   ↕
                            PostgreSQL 16
                            Keycloak 26
```

**Fluxo das dependências dentro de cada módulo:** `adapters → application → domain ← infrastructure`

O `domain/` de cada módulo é o núcleo estável — não depende de ninguém. O `shared/` contém código que é genuinamente transversal a todos os módulos.
