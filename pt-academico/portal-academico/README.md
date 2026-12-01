# Portal Acadêmico (Spring Boot)

Sistema para gestão de horários de aula de professores.

Stack: Java 17, Spring Boot 3.3, Spring Data JPA (Hibernate) e H2.

## Como rodar

Pré-requisitos: Java 17 ou superior e Maven (ou uma IDE com suporte a Maven, como IntelliJ ou VS Code com as extensões Java).

```bash
mvn spring-boot:run
```

Acesse http://localhost:8080. As 8 páginas HTML ficam em `src/main/resources/static` e são servidas pelo próprio Spring Boot.

Na primeira execução, o `DataLoader` grava 14 professores e as turmas 1M1, 2M2 e 3M3 no banco. Nas execuções seguintes ele não altera nada.

Para rodar os testes:

```bash
mvn test
```

Eles usam um banco em memória e conferem a carga inicial e todos os endpoints da API (sucesso, 404, 409 e 400).

## API REST (etapa 2)

Todas as rotas ficam sob `/api` e trocam JSON.

### Turmas

| Método | Rota | Descrição | Respostas |
|---|---|---|---|
| GET | `/api/turmas` | Lista as turmas com suas 6 aulas | 200 |
| GET | `/api/turmas/{codigo}` | Busca uma turma (ex: `1M1`) | 200, 404 |
| POST | `/api/turmas` | Cria uma turma | 201, 400, 409 |
| PUT | `/api/turmas/{codigo}` | Troca as matérias das 6 aulas | 200, 400, 404 |
| DELETE | `/api/turmas/{codigo}` | Exclui a turma e suas aulas | 204, 404 |

Corpo do POST:
```json
{ "codigo": "4M4", "materias": ["Matemática", "Física", "Química", "Biologia", "História", "Artes"] }
```
Corpo do PUT:
```json
{ "materias": ["Artes", "Matemática", "Biologia", "História", "Geografia", "Educação Física"] }
```

São sempre 6 matérias, uma por aula, na ordem das aulas. O professor de cada aula é definido pela matéria, e o horário é fixo. O código é gravado em maiúsculas, e `1m1` equivale a `1M1`.

### Professores

| Método | Rota | Descrição | Respostas |
|---|---|---|---|
| GET | `/api/professores` | Lista os professores em ordem alfabética | 200 |
| GET | `/api/professores/{id}` | Detalha o professor, com as turmas e os horários dele | 200, 404 |
| POST | `/api/professores` | Cria um professor | 201, 400, 409 |
| PUT | `/api/professores/{id}` | Atualiza nome, tratamento e matéria | 200, 400, 404, 409 |
| DELETE | `/api/professores/{id}` | Exclui o professor | 204, 404, 409 |

Corpo do POST e do PUT:
```json
{ "nome": "Paulo Mendes", "tratamento": "Prof.", "materia": "Educação Ambiental" }
```

O tratamento deve ser `Prof.` ou `Profª.`. Cada matéria tem um único professor. Um professor que ainda tem aulas não pode ser excluído (409): primeiro altere as turmas.

### Erros

Todo erro volta em JSON:
```json
{ "status": 409, "erro": "Conflict", "mensagem": "Já existe uma turma com o código 1M1.", "detalhes": [], "momento": "2026-11-30T20:10:00Z" }
```
Nos erros de validação (400), `detalhes` lista cada campo com problema.

### Testando

Os GET funcionam direto no navegador, por exemplo http://localhost:8080/api/turmas. Para POST, PUT e DELETE, abra o console do navegador (F12) em `http://localhost:8080` e rode:

```js
fetch("/api/turmas", {
  method: "POST",
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify({ codigo: "4M4", materias: ["Matemática", "Física", "Química", "Biologia", "História", "Artes"] })
}).then(r => r.json()).then(console.log);

fetch("/api/turmas/4M4", { method: "DELETE" }).then(r => console.log(r.status));
```

A etapa 4 vai trazer o Swagger, uma tela para testar tudo sem escrever código.

## Banco de dados

O H2 grava em `./data/portal-academico`. Com o servidor rodando, o console fica em http://localhost:8080/h2-console:

- JDBC URL: `jdbc:h2:file:./data/portal-academico`
- User: `sa`
- Password: em branco

| Tabela | Campos principais |
|---|---|
| `professores` | `nome`, `tratamento`, `materia` (única por professor) |
| `turmas` | `codigo` (único) |
| `aulas` | `turma_id`, `professor_id`, `numero` (1 a 6), `horario` |

A exclusão de uma turma remove suas aulas. A matéria de cada aula vem do professor.

## Etapas

1. Projeto Spring Boot, modelo ORM e carga inicial (concluída)
2. Endpoints REST de turmas e professores (concluída)
3. Autenticação básica (Spring Security)
4. Documentação Swagger (springdoc-openapi)
5. Páginas HTML chamando a API no lugar do `localStorage`

Enquanto a etapa 5 não é feita, as páginas continuam gravando no `localStorage` do navegador.
