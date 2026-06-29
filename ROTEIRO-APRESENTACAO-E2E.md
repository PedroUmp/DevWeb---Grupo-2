# Testes E2E com Playwright — Como rodar + Roteiro de apresentação

> Projeto: **Hortifruti** — API Java/Spring Boot (`:8080`) + Frontend React/Vite (`:5173`) + MySQL.
> Os testes E2E dirigem um **navegador real** contra o **sistema real**. Nada é mockado.

---

# PARTE 1 — COMO RODAR

## 1.0 Pré-requisitos (faz **uma vez** por máquina)

Já estão prontos nesta máquina, mas ficam registrados aqui:

| Item | Como verificar / instalar |
|---|---|
| **JDK 25** | `java -version` deve mostrar 25. Instalado em `C:\Program Files\Eclipse Adoptium\jdk-25.0.3.9-hotspot` e `JAVA_HOME` apontando pra lá. |
| **MySQL 8** rodando | Serviço `MySQL80` ativo (porta 3306). |
| **Schema `desweb`** | `CREATE DATABASE IF NOT EXISTS desweb;` |
| **Senha do banco** | O backend conecta como `root`. A senha está em `src/main/resources/application.properties` (`spring.datasource.password`). ⚠️ Ver nota de segurança no fim. |
| **Navegador do Playwright** | Baixado uma vez (ver passo abaixo). |
| **Dependências do front** | `npm install` na pasta do frontend. |

**Baixar o navegador do Playwright (1ª vez):**
```powershell
# na pasta do backend
.\mvnw.cmd exec:java "-Dexec.mainClass=com.microsoft.playwright.CLI" "-Dexec.args=install chromium" "-Dexec.classpathScope=test"
```
> Obs.: a dependência do Playwright é de escopo `test`, por isso o `-Dexec.classpathScope=test` é necessário — sem ele a classe `com.microsoft.playwright.CLI` não é encontrada.

**Instalar dependências do front (1ª vez):**
```powershell
cd C:\Users\gabri\Documents\DevWeb---Grupo-2---Front-
npm install
```

---

## 1.1 No dia da apresentação — subir tudo (3 terminais)

São **3 processos** que precisam estar no ar **ao mesmo tempo**. Use 3 terminais (PowerShell).

### Terminal 1 — Banco (já roda como serviço)
O MySQL sobe sozinho com o Windows. Se precisar, garanta o schema:
```powershell
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -uroot -p -e "CREATE DATABASE IF NOT EXISTS desweb;"
```

### Terminal 2 — Backend (API :8080)
```powershell
cd C:\Users\gabri\Documents\DevWeb---Grupo-2
.\mvnw.cmd spring-boot:run
```
Espere aparecer **`Started ApirestfulApplication`**. Nesse boot o banco é recriado e populado (`ddl-auto=create`): **2 usuários** (admin@mail.com / desweb) e **12 produtos**.

### Terminal 3 — Frontend (Vite :5173)
```powershell
cd C:\Users\gabri\Documents\DevWeb---Grupo-2---Front-
npm run dev
```
Espere o **`VITE ready` → http://localhost:5173/**. Abra essa URL no navegador para conferir que aparece a lista de produtos.

> Dica: o Vite escuta em `localhost` (IPv6). Se algum script checar `127.0.0.1:5173` pode dizer "fechada" mesmo estando no ar — confira por `http://localhost:5173`.

---

## 1.2 Rodar a suíte E2E (4º terminal)

Com os 3 no ar, na pasta do **backend**:
```powershell
cd C:\Users\gabri\Documents\DevWeb---Grupo-2
.\mvnw.cmd test "-Dtest=JornadaE2ETest"
```
Uma janela do **Chromium abre e se dirige sozinha** (modo visível + câmera lenta, ótimo para projetar). No fim espera-se:
```
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

> ⚠️ **Não rode `mvn test` "pelado"**: isso também executa `ApirestfulApplicationTests` (`@SpringBootTest`), que sobe um 2º contexto. Use sempre `-Dtest=JornadaE2ETest`.

### Erro comum: "JAVA_HOME ... is not defined correctly"
Acontece quando o terminal foi **aberto antes** do JDK ser instalado/configurado (ele cacheia as variáveis). No VS Code, abrir outro terminal na mesma janela pode continuar herdando o ambiente antigo.
- **Solução rápida (cole no terminal que vai rodar o `mvnw`):**
  ```powershell
  $env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-25.0.3.9-hotspot'
  $env:Path = "$env:JAVA_HOME\bin;$env:Path"
  ```
- **Solução permanente:** feche e reabra o VS Code por completo (não só o terminal). O `JAVA_HOME` já está salvo no nível do usuário; um terminal novo de verdade pega o valor certo.
- O terminal do `npm run dev` (frontend) **não** precisa de `JAVA_HOME`.

### Re-rodar do zero
O **cenário 4 apaga o produto "Abacate"** do banco de verdade. Para repetir a apresentação limpa:
1. No Terminal 2, pare o backend (`Ctrl + C`).
2. Suba de novo (`.\mvnw.cmd spring-boot:run`) — o `ddl-auto=create` recria o "Abacate".

---

## 1.3 Ver os artefatos (para os slides)
Gerados em `target/` após cada execução:
- `target/e2e-prints/*.png` — print de cada passo.
- `target/e2e-videos/*.webm` — vídeo de cada cenário.
- `target/e2e-traces/*.zip` — trace navegável (timeline + DOM + rede).

Abrir o **Trace Viewer** do cenário destaque:
```powershell
.\mvnw.cmd exec:java "-Dexec.mainClass=com.microsoft.playwright.CLI" "-Dexec.args=show-trace target/e2e-traces/deveRemoverProdutoComoAdmin.zip" "-Dexec.classpathScope=test"
```

---
---

# PARTE 2 — ROTEIRO DE APRESENTAÇÃO (o que falar)

## Slide 1 — O que é teste E2E (End-to-End)
- É o teste que exercita o sistema **como o usuário final usaria**, do começo ao fim.
- Comparando as três camadas de teste (pirâmide de testes):
  - **Unitário:** testa uma classe/função isolada (ex.: um método do service). Rápido, mas não garante que as peças conversam.
  - **Integração:** testa várias camadas juntas dentro do app (ex.: `@SpringBootTest` + MockMvc). Sobe o Spring, mas **não usa navegador nem o front real**.
  - **E2E:** testa o sistema **inteiro e real** — navegador → frontend → API → banco. É o que mais se aproxima da experiência do usuário.
- **Frase-chave:** "No E2E, nada é mockado: é um navegador de verdade clicando na nossa tela de verdade, que chama a nossa API de verdade, que grava no MySQL de verdade."

## Slide 2 — A ferramenta: por que Playwright (e não Selenium)
- O grupo já citou **Selenium**. Nós usamos o **Playwright**, da **Microsoft**.
- Por quê:
  - **Adoção:** ultrapassou o Selenium em popularidade nos últimos anos.
  - **Binding oficial em Java** — encaixa no nosso projeto Maven/JUnit 5.
  - **Auto-waiting:** ele espera o elemento ficar pronto sozinho. **Sem `Thread.sleep`**, sem esperas frágeis.
  - **Asserts que re-tentam:** se a tela ainda está carregando, o assert tenta de novo até um timeout (15s no nosso caso) antes de falhar → testes mais estáveis.
  - **Evidências embutidas:** gera **print + vídeo + trace** automaticamente — perfeito para apresentar e depurar.

## Slide 3 — A arquitetura do nosso teste
```
   [ Playwright ]                                        
        │ dirige                                          
        ▼                                                 
  Chromium real ──HTTP──▶ Frontend React/Vite (:5173)     
                                │ chama                    
                                ▼                          
                         API Spring Boot (:8080)          
                                │ JPA/JDBC                 
                                ▼                          
                            MySQL (desweb)                 
```
- O "usuário" entra pela **URL do frontend** (`localhost:5173`). É o front quem chama a API.
- A API valida com **Spring Security (JWT)** e persiste no MySQL.
- Tudo **rodando de verdade**, em processos separados.

## Slide 4 — A suíte: 4 cenários que contam uma história
A classe `JornadaE2ETest` tem 4 testes em ordem:

1. **Leitura (sem login):** abre a lista e confirma que **"Banana" e "Cenoura"** aparecem.
   → *Prova que o front buscou na API, que leu o MySQL.*
2. **Login válido (caminho feliz):** loga como admin; o menu passa a mostrar **"Sair"**.
   → *Prova que o Spring Security validou e devolveu um JWT real.*
3. **Login inválido (caminho triste):** senha errada → aparece a **mensagem de erro** (401 real da API).
   → *Prova que o erro de autenticação é tratado de ponta a ponta.*
4. **Escrita autenticada (DESTAQUE):** admin abre o **"Abacate"**, clica em **Remover**, vê a confirmação, e o produto **some da lista**.
   → *Prova o fluxo completo: DELETE autorizado (role ADMIN) + JWT + remoção real no banco.*

> Detalhe técnico bacana de comentar: no cenário 4 navegamos **clicando nos links do app** (sem recarregar a página), porque o token JWT fica **em memória** — se recarregasse, o token se perderia e o DELETE voltaria 401.

## Slide 5 — As evidências (mostrar na tela)
- Abrir um **print** (`target/e2e-prints/04b-lista-sem-abacate.png`) mostrando a lista sem o Abacate.
- Tocar alguns segundos de um **vídeo** (`target/e2e-videos/*.webm`).
- Abrir o **Trace Viewer** do cenário 4: dá pra navegar a linha do tempo, ver o DOM em cada passo e as chamadas de rede (inclusive o `DELETE` com o cabeçalho `Authorization`).

## Slide 6 — Prova de sanidade ("será que o teste testa mesmo?")
Para mostrar que o verde tem valor, a gente quebra de propósito e mostra o **vermelho**:
- **Opção A:** no cenário 1, trocar `linkProduto("Banana")` por `linkProduto("Tomate")` (não existe) → o teste falha esperando um produto que não está lá.
- **Opção B:** no cenário 4, comentar a linha `logarComo(...)` → sem token, o DELETE volta **401**, o Abacate não some e o teste falha.

## Slide 7 — Resultado real desta execução
- **4 testes, 4 verdes** — `Tests run: 4, Failures: 0, Errors: 0` → **BUILD SUCCESS**.
- Confirmado no banco: a lista foi de **12 → 11 produtos** e o **Abacate** sumiu (count = 0).
- Tempo total da suíte: ~40s (com câmera lenta ligada para a apresentação).

## Encerramento (1 frase)
"Com Playwright provamos, com um navegador real e evidências em vídeo, que a jornada completa do usuário — ler, logar, errar a senha e remover um produto — funciona de ponta a ponta, do clique na tela até o registro no MySQL."

---

## ⚠️ Nota de segurança (antes de commitar)
O `application.properties` está com a **senha real do MySQL** em texto. Esse arquivo é versionado no Git.
- **Não commite a senha real.** Antes de subir, reverta para um placeholder (`password`) ou passe a senha por variável de ambiente:
  ```powershell
  $env:SPRING_DATASOURCE_PASSWORD = 'SUA_SENHA'
  .\mvnw.cmd spring-boot:run
  ```
  (O Spring Boot lê `SPRING_DATASOURCE_PASSWORD` e sobrepõe o valor do `application.properties`.)
