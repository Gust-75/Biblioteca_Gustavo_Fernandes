# Sistema de Biblioteca — Spring MVC + Thymeleaf + JPA + H2

Projeto Integrador da disciplina de Desenvolvimento Web MVC com Java (Aulas 1–8).

## Requisitos
- JDK 17+
- Maven (ou use a IDE)

## Como executar
```bash
mvn spring-boot:run
```
Acesse: http://localhost:8080  
Console do banco: http://localhost:8080/h2-console  
JDBC URL: `jdbc:h2:file:./data/biblioteca` · usuário `sa` · senha vazia

Os dados ficam no arquivo `./data/biblioteca.mv.db`, então **persistem ao reiniciar** a aplicação.
Para zerar o banco, pare a aplicação e apague a pasta `data/`.

## Módulos (CRUD completo, exceto Empréstimos)
| Módulo | Rotas |
|---|---|
| Livros | `/livros`, `/livros/novo`, `/livros/editar/{id}`, `POST /livros/salvar`, `POST /livros/excluir/{id}` |
| Autores | `/autores` (mesmo padrão) |
| Categorias | `/categorias` (mesmo padrão) |
| Usuários | `/usuarios` (mesmo padrão) |
| Empréstimos | `/emprestimos`, `/emprestimos/novo`, `POST /emprestimos/devolver/{id}` |

## Arquitetura
```
Navegador → Controller → (Service) → Repository → H2
                 ↓
              Model/Entity → View (Thymeleaf)
```
- `model/` entidades JPA (Aula 4 e 7)
- `repository/` interfaces `JpaRepository` (Aula 7)
- `controller/` rotas, `findById`, `save`, `deleteById` (Aulas 5–8)
- `service/EmprestimoService` regras de empréstimo/devolução (antecipa Aula 9)
- `templates/` views Thymeleaf com fragmentos reutilizáveis (`fragments/layout.html`)

## Detalhes
- Exclusão usa `POST` com `confirm()` em JavaScript (desafio da Aula 8).
- Formulário reutilizado para cadastro e edição (`th:object` + campo `id` oculto).
- Validação com Bean Validation (`@NotBlank`, `@Email`) e mensagens com `th:errors`.
- Livro emprestado fica indisponível; ao devolver, volta a ficar disponível.
- Na primeira execução, `DataInitializer` insere alguns dados de exemplo.
