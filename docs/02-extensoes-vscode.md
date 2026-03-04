# Extensões e Configurações do VS Code

Guia para transformar o VS Code em uma IDE Java/Spring Boot completa.

---

## Por que VS Code para Java?

O VS Code não é uma IDE Java nativa (como IntelliJ IDEA), mas com as extensões certas ele oferece:

- **Language Server Protocol (LSP)**: autocomplete, navegação de código, refatoração
- **Debugging**: breakpoints, watch expressions, call stack
- **Maven**: integração com o build
- **Spring Boot**: LiveReload, Bean viewer, endpoint viewer
- **Docker**: gerenciamento de containers sem sair do editor

A chave é o **Extension Pack for Java** da Microsoft, que instala 6 extensões de uma vez.

---

## Extensões Obrigatórias

### 1. Extension Pack for Java
**ID:** `vscjava.vscode-java-pack`

Este pack instala automaticamente **6 extensões** essenciais:

| Extensão incluída | O que faz |
|---|---|
| Language Support for Java (Red Hat) | Autocomplete, erros inline, navegação, refatoração |
| Debugger for Java (Microsoft) | Debug com breakpoints, watch, call stack |
| Test Runner for Java (Microsoft) | Roda testes JUnit/TestNG direto pelo editor |
| Maven for Java (Microsoft) | Executa goals Maven, gerencia o pom.xml |
| Project Manager for Java (Microsoft) | Visão de projetos Java, classpath, JDKs |
| IntelliCode (Microsoft) | Sugestões de código baseadas em IA |

```
# Instalar via Quick Open (Ctrl+P):
ext install vscjava.vscode-java-pack
```

---

### 2. Spring Boot Extension Pack
**ID:** `vmware.vscode-boot-dev-pack`

Instala **3 extensões** focadas em Spring Boot:

| Extensão incluída | O que faz |
|---|---|
| Spring Boot Tools | Análise de `application.yml`, live beans, live endpoints |
| Spring Initializr Java Support | Gera projetos Spring Boot diretamente no VS Code |
| Spring Boot Dashboard | Painel para iniciar/parar/debugar aplicações Spring |

**Como usar o Spring Initializr:**
1. `Ctrl+Shift+P` → `Spring Initializr: Create a Maven Project`
2. Selecione versão, linguagem, group, artifact
3. Escolha as dependências
4. Selecione a pasta destino

**Como usar o Spring Boot Dashboard:**
- Aparece na barra lateral esquerda (ícone de folha)
- Clique no botão ▶ para iniciar a aplicação
- Mostra Beans registrados, Endpoints mapeados (quando a app está rodando)

```
ext install vmware.vscode-boot-dev-pack
```

---

### 3. Lombok Annotations Support for VS Code
**ID:** `GabrielBB.vscode-lombok`

**Por que é crítico:** O Lombok gera código (`getters`, `setters`, `builders`) em tempo de compilação. Sem esta extensão, o Language Server do VS Code não enxerga esses métodos gerados e acusa erros falsos em todo lugar.

**Exemplo do problema sem a extensão:**
```java
@Data  // Lombok gera getters e setters
public class UserEntity {
    private String name;
}

// Sem a extensão, esta linha seria sublinhada em vermelho:
entity.getName();  // ❌ "Method getName() does not exist"
```

**Com a extensão instalada:**
```java
entity.getName();  // ✅ Reconhecido corretamente
```

```
ext install GabrielBB.vscode-lombok
```

> Além da extensão, o `settings.json` também precisa de:
> ```json
> "java.jdt.ls.lombokSupport.enabled": true
> ```

---

### 4. XML
**ID:** `redhat.vscode-xml`

Oferece suporte completo para o `pom.xml`:
- Autocomplete de `groupId`, `artifactId`, `version`
- Validação de schema XML
- Formatação automática
- Navegação para definições

```
ext install redhat.vscode-xml
```

---

### 5. YAML
**ID:** `redhat.vscode-yaml`

Essencial para `application.yml` e `docker-compose.yml`:
- Validação de indentação (erros de YAML são difíceis de detectar)
- Autocomplete de propriedades Spring Boot (quando combinado com Spring Boot Tools)
- Formatação automática

```
ext install redhat.vscode-yaml
```

---

## Extensões Altamente Recomendadas

### 6. Docker
**ID:** `ms-azuretools.vscode-docker`

- Visualiza containers, imagens, volumes em execução
- Abre terminal dentro de um container com um clique
- Gerencia `docker-compose.yml` visualmente
- Vê logs de containers

```
ext install ms-azuretools.vscode-docker
```

---

### 7. REST Client
**ID:** `humao.rest-client`

Substitui o Postman — você escreve requisições HTTP diretamente em arquivos `.http` no projeto.

**Exemplo** (arquivo `requests/api.http`):
```http
@baseUrl = http://localhost:8081
@token = eyJhb...

### Listar usuários
GET {{baseUrl}}/api/v1/users
Authorization: Bearer {{token}}
Accept: application/json
```

Clique em **"Send Request"** que aparece acima de cada bloco `###`.

**Vantagens sobre Postman:**
- As requisições ficam commitadas no Git junto com o código
- Sem necessidade de exportar/importar coleções
- Variáveis de ambiente versionadas

```
ext install humao.rest-client
```

---

### 8. GitLens
**ID:** `eamodio.gitlens`

- Ver quem fez cada linha de código e quando (Git Blame inline)
- Histórico de alterações de um arquivo
- Comparar branches
- Ver anotações de commits

```
ext install eamodio.gitlens
```

---

### 9. SonarLint
**ID:** `SonarSource.sonarlint-vscode`

Análise estática de código em tempo real:
- Detecta bugs, vulnerabilidades e code smells
- Mesmas regras do SonarQube/SonarCloud
- Explica o problema e como corrigir
- Integra com Java, YAML, XML

```
ext install SonarSource.sonarlint-vscode
```

---

### 10. Error Lens
**ID:** `usernamehw.errorlens`

Exibe mensagens de erro e warning **inline no código**, na mesma linha onde ocorrem, tornando muito mais fácil identificar problemas sem precisar passar o mouse em cada sublinhado.

```
ext install usernamehw.errorlens
```

---

## Instalar Tudo de Uma Vez

Abra o terminal integrado do VS Code (`Ctrl+` `` ` ``) e execute:

```powershell
code --install-extension vscjava.vscode-java-pack
code --install-extension vmware.vscode-boot-dev-pack
code --install-extension GabrielBB.vscode-lombok
code --install-extension redhat.vscode-xml
code --install-extension redhat.vscode-yaml
code --install-extension ms-azuretools.vscode-docker
code --install-extension humao.rest-client
code --install-extension eamodio.gitlens
code --install-extension SonarSource.sonarlint-vscode
code --install-extension usernamehw.errorlens
```

---

## Configuração do settings.json

O arquivo de configuração do VS Code está em:
- Windows: `%APPDATA%\Code\User\settings.json`
- Abrir com: `Ctrl+Shift+P` → `Preferences: Open User Settings (JSON)`

### Configuração completa usada neste projeto

```jsonc
{
    // ===== JAVA =====
    // Aponta o Language Server para o JDK 21
    "java.jdt.ls.java.home": "C:\\Program Files\\Microsoft\\jdk-21.0.10.7-hotspot",

    // Runtime disponível (permite ter múltiplos JDKs e trocar por projeto)
    "java.configuration.runtimes": [
        {
            "name": "JavaSE-21",
            "path": "C:\\Program Files\\Microsoft\\jdk-21.0.10.7-hotspot",
            "default": true
        }
    ],

    // CRÍTICO: sem isso, Lombok causa falsos erros no editor
    "java.jdt.ls.lombokSupport.enabled": true,

    // Mostra nomes dos parâmetros inline: método("name: João", "email: x@y.com")
    "java.inlayHints.parameterNames.enabled": "all",

    // Análise de NullPointerException automática
    "java.compile.nullAnalysis.mode": "automatic",

    // Formata Java ao salvar
    "[java]": {
        "editor.formatOnSave": true,
        "editor.defaultFormatter": "redhat.java"
    },

    // ===== MAVEN =====
    "maven.executable.path": "C:\\tools\\maven\\bin\\mvn.cmd",
    "maven.terminal.useJavaHome": true,

    // ===== SPRING BOOT =====
    // Alerta para propriedades desconhecidas no application.yml
    "spring-boot.ls.problem.application-properties.UNKNOWN_PROPERTY_KEY": "WARNING",

    // ===== EDITOR =====
    "editor.tabSize": 4,
    "editor.insertSpaces": true,
    "editor.formatOnSave": true,
    "editor.rulers": [120],         // linha guia em 120 caracteres (padrão Java)
    "files.encoding": "utf8",
    "files.eol": "\n",              // LF no Windows = sem conflito de Git

    // ===== YAML =====
    "[yaml]": {
        "editor.formatOnSave": true,
        "editor.tabSize": 2         // YAML usa 2 espaços por convenção
    },

    // ===== XML (pom.xml) =====
    "[xml]": {
        "editor.formatOnSave": true,
        "editor.tabSize": 4
    },

    // ===== DOCKER =====
    "docker.showStartPage": false,

    // ===== EXPLORER — ocultar arquivos gerados =====
    "files.exclude": {
        "**/.classpath": true,      // gerado pelo Java Extension
        "**/.project": true,        // gerado pelo Java Extension
        "**/.settings": true,       // gerado pelo Java Extension
        "**/.factorypath": true,    // annotation processors (MapStruct/Lombok)
        "**/target": true           // pasta de build do Maven
    }
}
```

---

## Atalhos Úteis para Java no VS Code

| Atalho | Ação |
|---|---|
| `Ctrl+Shift+P` | Paleta de comandos |
| `Ctrl+.` | Quick fix / sugestões de correção |
| `F12` | Ir para definição |
| `Alt+F12` | Peek definition (sem sair do arquivo atual) |
| `Shift+F12` | Ver todas as referências |
| `F2` | Renomear símbolo (refatoração) |
| `Ctrl+Shift+O` | Ir para símbolo no arquivo |
| `Ctrl+T` | Buscar símbolo no workspace |
| `Alt+Shift+F` | Formatar arquivo |
| `Ctrl+/` | Comentar/descomentar linha |
| `Ctrl+Shift+F` | Buscar em todos os arquivos |
| `Ctrl+` `` ` `` | Abrir/fechar terminal integrado |
| `Ctrl+Shift+X` | Abrir painel de extensões |

---

## Dicas para Performance

O Java Language Server consome memória. Se o VS Code estiver lento:

1. **Aumentar memória do Language Server** — adicione ao `settings.json`:
   ```json
   "java.jdt.ls.vmargs": "-Xmx2G -Xms512m"
   ```

2. **Excluir pastas desnecessárias da indexação:**
   ```json
   "java.project.excludeFolderFromScan": ["target"]
   ```

3. **Desativar extensões não usadas por workspace** — clique com botão direito na extensão → *Disable (Workspace)*

4. **Reload Window após mudanças no pom.xml:**
   `Ctrl+Shift+P` → `Java: Clean Language Server Workspace` → Reload
