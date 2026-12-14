# Sistema de Cadastro de Pessoas

Aplicação web em Java com Spring Boot para cadastrar, editar, filtrar e excluir pessoas, com login de usuários e páginas protegidas por sessão.

![Tela de login](docs/login.png)

**Stack:** Java 21 · Spring Boot 3 · Spring Data JPA · Hibernate · Thymeleaf · Bootstrap · MySQL / H2 · JUnit 5 · MockMvc · GitHub Actions

## Funcionalidades

- Cadastro e login de usuários, com senha guardada em **BCrypt**
- Todas as páginas, exceto login e cadastro, exigem usuário logado (interceptor de sessão)
- CRUD de pessoas com validação (nome, idade e status)
- Listas de ativos e inativos e busca por nome
- Exclusão por `POST` com confirmação, para evitar apagar registros por um simples link

## Rodando

Sem instalar banco, com H2 em memória:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

Com MySQL (o banco `testespring` é criado se não existir):

```bash
export DB_USER=root
export DB_PASSWORD=sua_senha
./mvnw spring-boot:run
```

Acesse http://localhost:8080, crie um usuário em "Não tem cadastro?" e entre.

| Variável | Padrão |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/testespring?createDatabaseIfNotExist=true` |
| `DB_USER` | `root` |
| `DB_PASSWORD` | vazio |

## Testes

```bash
./mvnw test
```

Os testes usam H2 e cobrem: senha salva com BCrypt e autenticação, e-mail repetido, redirecionamento de páginas protegidas, login válido e inválido, cadastro e exclusão por `POST`.

## Estrutura

```
src/main/java/br/com/testeSpring/
  controller/    login, cadastro e CRUD de pessoas
  service/       regras de usuário (cadastro e autenticação)
  dao/           repositórios Spring Data
  model/         entidades Pessoa e Usuario
  Interceptor/   proteção das páginas por sessão
src/main/resources/templates/   telas Thymeleaf
```
