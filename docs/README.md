# Documentação — API Spring Boot Clean Architecture

Bem-vindo à documentação deste projeto. Os guias abaixo cobrem tudo o que você precisa para instalar, configurar e entender a arquitetura.

---

## Índice

| # | Documento | Conteúdo |
|---|---|---|
| 01 | [Instalação e Configuração](./01-instalacao.md) | JDK 21, Maven, Docker, Git, Keycloak setup passo a passo |
| 02 | [Extensões e VS Code](./02-extensoes-vscode.md) | Extensões obrigatórias e recomendadas, settings.json, atalhos |
| 03 | [Arquitetura do Projeto](./03-arquitetura.md) | Clean Architecture, Package by Feature, SOLID, fluxo de uma requisição |

---

## Início Rápido

```powershell
# 1. Verificar pré-requisitos
java -version   # → 21.x.x
mvn -version    # → 3.9.x
docker --version

# 2. Subir banco e Keycloak
docker compose up -d

# 3. Compilar
mvn clean compile

# 4. Rodar
mvn spring-boot:run

# 5. Acessar
# Swagger UI → http://localhost:8081/swagger-ui/index.html
# Keycloak   → http://localhost:8080 (admin/admin)
```

---

## Stack Tecnológica

| Tecnologia | Versão | Uso |
|---|---|---|
| Java | 21 LTS | Linguagem |
| Spring Boot | 3.4.0 | Framework principal |
| Spring Security + OAuth2 | 6.x | Autenticação JWT |
| Spring Data JPA | 3.x | Persistência |
| PostgreSQL | 16 | Banco de dados |
| Keycloak | 26.1.0 | Servidor de identidade (JWT) |
| MapStruct | 1.6.3 | Mapeamento entre objetos |
| Lombok | 1.18.36 | Redução de boilerplate |
| Springdoc OpenAPI | 2.7.0 | Documentação (Swagger UI) |
| Docker | Latest | Containers de infraestrutura |
| Maven | 3.9.x | Build e dependências |
