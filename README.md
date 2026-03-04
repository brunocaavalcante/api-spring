# API Spring Boot — Clean Architecture

API RESTful construída com **Spring Boot 3**, seguindo os princípios da **Clean Architecture**, com autenticação via **Keycloak (JWT)** e persistência no **PostgreSQL**.

Projeto criado com fins didáticos — cada arquivo possui comentários explicando o "porquê" de cada decisão de design.

---

## Módulos

- **Usuários** — CRUD completo com soft delete e autenticação via Keycloak
- **Clientes** — CRUD vinculado ao usuário criador, com CPF/CNPJ

## Arquitetura

**Package by Feature** — cada módulo de negócio é autossuficiente com suas próprias camadas (domain, application, infrastructure, adapters). Código compartilhado fica em `shared/`.

```
modules/
├── user/        ← domain · application · infrastructure · adapters
└── client/      ← domain · application · infrastructure · adapters
shared/          ← security · exceptions · handlers globais
```

---

## Pré-requisitos

- [JDK 21 LTS](https://aka.ms/download-jdk/microsoft-jdk-21-windows-x64.msi)
- [Maven 3.9+](https://maven.apache.org/download.cgi)
- [Docker Desktop](https://www.docker.com/products/docker-desktop/)

---

## Como Rodar

```powershell
# 1. Subir infraestrutura (PostgreSQL + Keycloak)
docker compose up -d

# 2. Rodar a API
mvn spring-boot:run

# 3. Acessar
# → Swagger UI: http://localhost:8081/swagger-ui/index.html
# → Keycloak:   http://localhost:8080  (admin / admin)
```

---

## Documentação

Consulte a pasta [`docs/`](./docs/README.md) para guias detalhados:

- [Instalação e Configuração do Ambiente](./docs/01-instalacao.md)
- [Extensões e Configurações do VS Code](./docs/02-extensoes-vscode.md)
- [Arquitetura do Projeto (Clean Architecture)](./docs/03-arquitetura.md)

---

## Stack

`Spring Boot 3.4` · `Java 21` · `PostgreSQL 16` · `Keycloak 26` · `MapStruct` · `Lombok` · `Swagger UI`
