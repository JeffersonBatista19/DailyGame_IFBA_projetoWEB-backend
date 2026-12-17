# PRG04 — Programação Web IV
## Projeto: Rotina RPG (back-end) — DailyGame

**Instituição:** Instituto Federal de Educação, Ciência e Tecnologia da Bahia — IFBA Campus Irecê  
**Disciplina:** Programação Web IV (PRG04)  
**Aluno:** Jefferson Batista Amaral  
**Professor:** Jonatas Bastos  

---

## 1. O que é o projeto

**Rotina RPG** é um site de gamificação de rotina **sem punição**: a pessoa só ganha. Quem estuda e trabalha organiza as tarefas como missões de um RPG, e quem não consegue fazer tudo em um dia não perde nada, só não ganha.

| Ideia | Como funciona |
|---|---|
| **Alter ego** | Cada usuário tem um personagem com nome, foto e nível (XP e moedas) |
| **Main e side quests automáticas** | Pelo prazo e pelo impacto, o sistema separa no máximo 3 missões principais por dia. A pessoa pode trocar na mão |
| **Modos** | Batalha (tudo), Calmo (o principal) e Descanso (só o que vence hoje, com um acampamento onde descansar também rende progresso) |
| **Chefe da semana** | Cada missão concluída tira vida do chefe. A pessoa enfrenta quando quiser: ele é derrotado ou foge ferido, nunca há derrota |
| **Calendário** | As missões com prazo aparecem no dia certo |
| **Recompensas e conquistas** | A pessoa cria os próprios prêmios e troca por moedas. Conquistas e frases de motivação são gerenciadas pelo admin |
| **Cenários de fundo** | O admin cadastra cenários (4 fotos do Pexels vêm prontas); a pessoa escolhe um ou envia a própria imagem |

O front-end (React) fica em outro repositório: `DailyGame_IFBA_projetoWEB` (https://github.com/JeffersonBatista19/DailyGame_IFBA_projetoWEB).

---

## 2. Como executar

### Pré-requisitos
Java 21 e IntelliJ IDEA (ou o Maven que vem com ele).

### Passos
1. Abrir a pasta no IntelliJ → aguardar o Maven baixar as dependências (se algo ficar vermelho: aba **Maven → Reload**)
2. Executar a classe `Prg04BackendApplication`
3. A API sobe em `http://localhost:8080`
4. Para ver o site, rodar também o front-end (veja o README do repositório do React)

Por padrão o banco é o **H2 em memória** (veja a seção abaixo para usar o Supabase).

### Banco de dados: H2 (padrão) ou Supabase (PostgreSQL)

| Modo | Quando usar | Dados |
|---|---|---|
| **H2 em memória** (padrão) | Rodar rápido, sem configurar nada. Também é o banco dos testes | Voltam ao inicial cada vez que a API reinicia |
| **Supabase (PostgreSQL)** | Apresentação e uso real | Ficam salvos online e **não somem ao reiniciar** |

Para usar o Supabase, ative o perfil `supabase` e defina 3 variáveis de ambiente. **A senha do banco nunca vai para o repositório**, ela existe só na sua máquina:

| Variável | Valor (do painel do Supabase: Connect → Session pooler) |
|---|---|
| `SUPABASE_DB_URL` | `jdbc:postgresql://<host-do-pooler>:5432/postgres` |
| `SUPABASE_DB_USER` | `postgres.<id-do-projeto>` |
| `SUPABASE_DB_PASSWORD` | a senha que você definiu ao criar o projeto |

No IntelliJ: **Run → Edit Configurations → Prg04BackendApplication**. Em *Active profiles* escreva `supabase` e, em *Environment variables*, as três variáveis (`NOME=valor;NOME2=valor2`). Na primeira execução o Hibernate cria as tabelas sozinho (`ddl-auto=update`) e os dados iniciais (administrador, conquistas, mensagens e cenários) são cadastrados só se o banco estiver vazio. As tabelas ficam visíveis em **Table Editor** no painel do Supabase.

Observação: os tokens de login continuam na memória do servidor, então reiniciar a API pede novo login, mas as contas e os dados continuam salvos.

### Contas de exemplo

| Quem | E-mail | Senha |
|---|---|---|
| **Administrador** | `admin@rotina.com` | `admin123` |
| Usuários comuns (exemplo) | `ana.souza@email.com`, `bruno.lima@email.com`, `diego.alves@email.com`... | `senha123` |

`carla.dias@email.com` está **inativa** (não consegue entrar) e `elaine.rocha@email.com` está pendente, para mostrar os estados no painel. A senha do admin está em `application.properties` (`app.admin.senha`): troque antes de usar para valer.

Console do banco: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:prg04db`, usuário `sa`, senha em branco).

---

## 3. Arquitetura

Pacotes por funcionalidade, seguindo o projeto exemplo do professor (`controller`, `dao`, `entity`, `dto`, `service`):

```
src/main/java/br/edu/ifba/prg04/backend/
├── infrastructure/
│   ├── config/       CorsConfig, WebConfig (liga o interceptador), PasswordConfig (BCrypt), DadosIniciais
│   ├── entity/       PersistenceEntity (classe base com o id)
│   ├── exception/    ApiExceptionHandler (@RestControllerAdvice) e as exceções (400, 401, 403, 404)
│   ├── mapper/       ObjectMapperUtil (ModelMapper)
│   └── security/     TokenService e AuthInterceptor (a "trava" de login e de admin)
├── auth/             login, cadastro e perfil
├── usuario/          CRUD de usuários (área do admin)
├── personagem/       nome, foto, XP, moedas, fundo e cenário escolhido
├── categoria/  missao/  chefe/  dia/  recompensa/  conquista/  mensagem/  cenario/
├── admin/            conteúdo do jogo e números gerais
└── client/           SpringClient (consome a API com WebClient)
```

### Segurança (login simples, só com o que vimos em aula)
- **Senha criptografada** com BCrypt: ninguém vê a senha de verdade, nem o admin.
- **Token de login:** `POST /auth/login` devolve um token, que o front-end manda em `Authorization: Bearer ...`. Os tokens ficam na memória (se a API reiniciar, é preciso entrar de novo).
- **Trava no back-end:** o `AuthInterceptor` roda antes de cada requisição. Sem token → **401**. Conta inativa → **403**. Rotas `/admin` e `/usuarios` só para quem é **ADMIN** → **403** para os outros.
- **Cada pessoa só enxerga os próprios dados** (missões, recompensas, chefe...).
- **DTOs:** a API nunca devolve a entidade. A senha não sai em nenhuma resposta.
- O cadastro pelo site cria sempre um usuário comum. Admin só nasce na classe `DadosIniciais` ou é promovido por outro admin.

---

## 4. Modelo de classes

14 entidades (13 classes de domínio mais `UsuarioConquista`, a tabela de ligação do N:N) e 12 relacionamentos.

```mermaid
erDiagram
    USUARIO ||--|| PERSONAGEM : tem
    USUARIO ||--o{ CATEGORIA : cria
    USUARIO ||--o{ MISSAO : tem
    CATEGORIA ||--o{ MISSAO : agrupa
    MISSAO ||--o{ PASSO : tem
    MISSAO ||--o{ CONCLUSAO : gera
    USUARIO ||--o{ CHEFE : enfrenta
    USUARIO ||--o{ REGISTRO_DIA : registra
    USUARIO ||--o{ RECOMPENSA : cria
    RECOMPENSA ||--o{ RESGATE : "é resgatada"
    USUARIO ||--o{ USUARIO_CONQUISTA : ganha
    CONQUISTA ||--o{ USUARIO_CONQUISTA : "refere-se a"
    CENARIO ||--o{ USUARIO : "é escolhido por"
    USUARIO {
        string nome
        string email
        string senha "BCrypt"
        string status
        string papel "USER ou ADMIN"
    }
    MISSAO {
        string titulo
        date prazo
        int impacto
        string tipo "MAIN ou SIDE"
    }
    MENSAGEM {
        string texto
        string gatilho
    }
```

| # | Relacionamento | Tipo |
|---|---|---|
| 1 | Usuario – Personagem | 1:1 |
| 2 | Usuario – Categoria | 1:N |
| 3 | Usuario – Missao | 1:N |
| 4 | Categoria – Missao | 1:N |
| 5 | Missao – Passo | 1:N |
| 6 | Missao – Conclusao | 1:N |
| 7 | Usuario – Chefe | 1:N |
| 8 | Usuario – RegistroDia | 1:N |
| 9 | Usuario – Recompensa | 1:N |
| 10 | Recompensa – Resgate | 1:N |
| 11 | Usuario – Conquista (via `UsuarioConquista`) | N:N |
| 12 | Usuario – Cenario | N:1 |

`Mensagem` (frases de motivação) não se liga a outras classes. Ao excluir um usuário, os dados dele somem junto (`ON DELETE CASCADE` no banco).

---

## 5. Endpoints

**URL base:** `http://localhost:8080` · Tudo exige login, menos `/auth/login` e `/auth/register`.

| Área | Rotas |
|---|---|
| **Login** | `POST /auth/login` · `POST /auth/register` · `GET /auth/me` · `POST /auth/logout` |
| **Personagem** | `GET`/`PUT /personagem` · `PUT`/`DELETE /personagem/fundo` · `PUT /personagem/cenario` |
| **Categorias** | `GET`/`POST /categorias` · `DELETE /categorias/{id}` |
| **Missões** | `GET`/`POST /missoes` · `DELETE /missoes/{id}` · `PUT /missoes/{id}/tipo` · `POST /missoes/{id}/concluir` · `POST /missoes/{id}/desfazer` · `POST /missoes/passos/{id}/concluir` |
| **Chefe** | `GET`/`PUT /chefe` · `POST /chefe/enfrentar` |
| **Dia** | `GET /dia` · `PUT /dia/modo` · `POST /dia/descansar` |
| **Recompensas** | `GET`/`POST /recompensas` · `DELETE /recompensas/{id}` · `POST /recompensas/{id}/resgatar` |
| **Conquistas e cenários** | `GET /conquistas` · `GET /cenarios` |
| **Admin: usuários** (ADMIN) | `GET /usuarios/findall?page=&size=&sort=&busca=` · `GET /usuarios/findbyid/{id}` · `POST /usuarios/save` · `PUT /usuarios/update` · `DELETE /usuarios/delete/{id}` |
| **Admin: conteúdo** (ADMIN) | `GET`/`POST /admin/{conquistas,mensagens,cenarios}` · `PUT`/`DELETE /admin/{...}/{id}` · `GET /admin/estatisticas` |

Códigos: **200/201/204** sucesso · **400** dados inválidos (com o campo que falhou) · **401** sem login · **403** sem permissão · **404** não encontrado. Todo erro vem no mesmo formato (`ApiExceptionHandler`).

A coleção do Postman está em [`postman/PRG04-RotinaRPG.postman_collection.json`](postman/PRG04-RotinaRPG.postman_collection.json): rode primeiro **Login admin**, que guarda o token.

---

## 6. Testes automatizados

33 testes. Cada um sobe a aplicação com um banco novo.

| Classe | O que confere |
|---|---|
| `AuthEAdminTest` | login, cadastro, 401/403, conta inativa, painel de usuários do admin (busca, desativar, excluir, não excluir a si mesmo) |
| `JogoTest` | prioridade main/side (máx. 3), concluir e desfazer, passos, nível, chefe, dia e descanso, recompensas, conquistas e conteúdo do admin |
| `UsuarioControllerTest` | CRUD de usuários, paginação, ordenação, validações de campo |
| `UsuarioServiceTransactionTest` | `@Transactional`: erro depois de gravar desfaz a gravação |
| `SpringClientTest` | WebClient consumindo a própria API (com login) |

Como rodar: no IntelliJ, botão direito em `src/test/java` → **Run 'All Tests'**.

---

## 7. Histórico das atividades

| Aula | Conteúdo |
|---|---|
| 18 e 19 | API REST com GET, POST, PUT e DELETE, camadas e códigos HTTP |
| 20 | DTO, ObjectMapper (ModelMapper) e tratamento global de exceções |
| 21 | `@Transactional`, Bean Validation e handler de erros de campo |
| 22 | Paginação com `Pageable` e consumo de API com WebClient |

Os comentários `// Aula N:` e `// Projeto:` no código marcam o que veio de cada etapa.
