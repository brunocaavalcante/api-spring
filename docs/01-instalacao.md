# Instalação e Configuração do Ambiente

Guia completo para preparar o ambiente de desenvolvimento no **Windows** para trabalhar com este projeto.

---

## Ferramentas Necessárias

| Ferramenta | Versão mínima | Finalidade |
|---|---|---|
| JDK (Java) | **21 LTS** | Runtime e compilador Java |
| Maven | **3.9+** | Build e gerenciamento de dependências |
| Docker Desktop | **Última** | Rodar PostgreSQL e Keycloak em containers |
| Git | **Última** | Controle de versão |
| VS Code | **Última** | IDE |

---

## 1. JDK 21 LTS

Spring Boot 3.x **exige Java 17+**. Usamos o Java 21 por ser o LTS mais recente.

### Instalação (Windows)

Baixe o **Microsoft Build of OpenJDK 21**:
> https://aka.ms/download-jdk/microsoft-jdk-21-windows-x64.msi

Execute o instalador `.msi`. Ele já configura o `JAVA_HOME` automaticamente.

### Configurar variáveis de ambiente manualmente (se necessário)

Abra o PowerShell **como administrador** e execute:

```powershell
# Configurar JAVA_HOME para o usuário atual
[Environment]::SetEnvironmentVariable(
    "JAVA_HOME",
    "C:\Program Files\Microsoft\jdk-21.0.10.7-hotspot",
    [EnvironmentVariableTarget]::User
)

# Adicionar o bin do JDK ao PATH
[Environment]::SetEnvironmentVariable(
    "Path",
    [Environment]::GetEnvironmentVariable("Path", "User") + ";C:\Program Files\Microsoft\jdk-21.0.10.7-hotspot\bin",
    [EnvironmentVariableTarget]::User
)
```

### Verificar instalação

Abra um **novo** terminal e execute:

```powershell
java -version
# Resultado esperado:
# openjdk version "21.0.10" 2026-01-20 LTS
# OpenJDK Runtime Environment Microsoft-... (build 21.0.10+7-LTS)
```

---

## 2. Maven 3.9+

O Maven é o gerenciador de build do projeto. Ele lê o `pom.xml` e cuida de:
- Baixar dependências
- Compilar o código
- Rodar testes
- Empacotar o JAR

### Instalação (Windows)

1. Acesse: https://maven.apache.org/download.cgi
2. Baixe o arquivo binário: `apache-maven-3.9.9-bin.zip`
3. Extraia em `C:\tools\maven`

```
C:\tools\maven\
├── bin\
│   ├── mvn       (shell Linux/Mac)
│   └── mvn.cmd   (Windows)
├── conf\
│   └── settings.xml
└── lib\
```

4. Adicione ao PATH via PowerShell:

```powershell
[Environment]::SetEnvironmentVariable(
    "Path",
    [Environment]::GetEnvironmentVariable("Path", "User") + ";C:\tools\maven\bin",
    [EnvironmentVariableTarget]::User
)
```

### Verificar instalação

```powershell
mvn -version
# Resultado esperado:
# Apache Maven 3.9.9
# Java version: 21.0.10, vendor: Microsoft
```

> **Dica:** O Maven usa o JDK apontado por `JAVA_HOME`. Por isso, é essencial configurar `JAVA_HOME` antes do Maven.

---

## 3. Docker Desktop

O Docker permite rodar **PostgreSQL** e **Keycloak** como containers, sem precisar instalar nada diretamente no Windows.

### Instalação

1. Acesse: https://www.docker.com/products/docker-desktop/
2. Baixe e execute o instalador
3. Durante a instalação, selecione: **"Use WSL 2 instead of Hyper-V"** (melhor performance)
4. Reinicie o computador se solicitado

### Verificar instalação

```powershell
docker --version
# Docker version 27.x.x

docker compose version
# Docker Compose version v2.x.x
```

### Iniciar a infraestrutura do projeto

Com o Docker Desktop aberto, execute na raiz do projeto:

```powershell
# Sobe PostgreSQL + Keycloak em segundo plano
docker compose up -d

# Verificar status
docker compose ps

# Parar tudo
docker compose down

# Ver logs em tempo real
docker compose logs -f

# Ver logs de um serviço específico
docker compose logs -f keycloak
docker compose logs -f postgres
```

#### Serviços disponíveis após `docker compose up -d`:

| Serviço | URL | Credenciais |
|---|---|---|
| PostgreSQL | `localhost:5432` | user: `appuser` / pass: `apppassword` |
| Keycloak Admin | http://localhost:8080 | user: `admin` / pass: `admin` |
| API (Spring Boot) | http://localhost:8081 | — (via JWT) |
| Swagger UI | http://localhost:8081/swagger-ui/index.html | — |

---

## 4. Git

1. Acesse: https://git-scm.com/download/win
2. Execute o instalador com as opções padrão
3. Recomendado: selecione **"Git Bash"** como terminal padrão

```powershell
git --version
# git version 2.x.x
```

### Configuração inicial do Git

```bash
git config --global user.name "Seu Nome"
git config --global user.email "seu@email.com"
git config --global core.autocrlf false  # importante no Windows!
```

> **Por que `core.autocrlf false`?**
> O Windows usa `\r\n` (CRLF) como quebra de linha, enquanto Linux/Mac usam `\n` (LF).
> O projeto está configurado com `"files.eol": "\n"` no VS Code para sempre usar LF.
> `core.autocrlf false` garante que o Git não converta as quebras de linha ao fazer commits,
> evitando diffs gigantes de arquivos não modificados.

---

## 5. Configurar o Keycloak

Após `docker compose up -d`, aguarde ~30 segundos para o Keycloak inicializar e siga os passos:

### 5.1 — Criar o Realm

1. Acesse http://localhost:8080
2. Faça login: **admin / admin**
3. No menu superior esquerdo, clique em **"master"** → **"Create Realm"**
4. **Realm name:** `api-realm`
5. Clique em **Create**

### 5.2 — Criar o Client

1. No menu lateral: **Clients** → **Create client**
2. **Client ID:** `api-client`
3. **Client type:** `OpenID Connect`
4. Clique em **Next**
5. **Client authentication:** ative (toggle ON) — torna o client `confidential`
6. Clique em **Save**
7. Na aba **Credentials**, copie o **Client Secret** — você precisará dele nos testes HTTP

### 5.3 — Criar as Roles

1. No menu lateral: **Realm roles** → **Create role**
2. Crie a role `ADMIN` → Save
3. Crie a role `USER` → Save

### 5.4 — Criar um Usuário de Teste

1. **Users** → **Add user**
2. **Username:** `admin.teste`
3. **Email:** `admin@teste.com`
4. **Email verified:** ON
5. Clique em **Create**
6. Aba **Credentials** → **Set password** → Defina `senha123` → **Temporary:** OFF
7. Aba **Role mapping** → **Assign role** → Selecione `ADMIN` → Assign

### 5.5 — Obter Token JWT para Testes

```powershell
# Cole o Client Secret obtido no passo 5.2
$clientSecret = "SEU_CLIENT_SECRET"

# Obter o token
$response = Invoke-RestMethod `
    -Uri "http://localhost:8080/realms/api-realm/protocol/openid-connect/token" `
    -Method POST `
    -ContentType "application/x-www-form-urlencoded" `
    -Body "grant_type=password&client_id=api-client&client_secret=$clientSecret&username=admin.teste&password=senha123"

# Exibir o token
$response.access_token
```

Cole o token no arquivo `requests/api.http` na variável `@token`.

---

## 6. Rodar a Aplicação

```powershell
# Na raiz do projeto, com Docker já rodando
mvn spring-boot:run

# Com perfil específico
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Ou compilar e rodar o JAR
mvn clean package -DskipTests
java -jar target/api-spring-0.0.1-SNAPSHOT.jar
```

A aplicação sobe na porta **8081** (configurado no `application.yml` para não conflitar com o Keycloak na 8080).

---

## Resumo do setup completo

```powershell
# 1. Verificar ferramentas
java -version    # → 21.x.x
mvn -version     # → 3.9.x
docker --version # → 27.x.x
git --version    # → 2.x.x

# 2. Clonar / entrar no projeto
cd "C:\Users\Bruno C\Desktop\Projetos\api-spring"

# 3. Subir infraestrutura
docker compose up -d

# 4. Aguardar ~30s e acessar Keycloak
# http://localhost:8080 → configurar realm, client, roles e usuário

# 5. Compilar o projeto
mvn clean compile

# 6. Rodar a aplicação
mvn spring-boot:run

# 7. Testar via Swagger UI
# http://localhost:8081/swagger-ui/index.html
```
