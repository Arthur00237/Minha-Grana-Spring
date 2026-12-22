# Minha Grana – versão web (Spring)

Projeto Integrador, **etapa 9**: o sistema de controle de gastos pessoais agora roda na web.

| Camada | O que é | Origem |
|---|---|---|
| Núcleo (modelo, regras, repositórios JDBC) | `src/main/java/minhagrana/{modelo,servico,repositorio,util,excecao,app}` | etapa 6 |
| API REST (Spring MVC) | `src/main/java/minhagrana/web` | etapa 9 |
| Front-end (HTML, CSS, JS) | `src/main/resources/static` | etapa 8 (o `api.js` agora usa `fetch`) |
| Testes JUnit | `src/test/java` | etapa 7 + novos testes |
| Banco MySQL | `banco/schema.sql` | etapa 6 |

## Como executar (NetBeans)
1. Instale **JDK 21**, **MySQL** e o **NetBeans** (com suporte a Maven).
2. Crie o banco: abra `banco/schema.sql` no MySQL Workbench e execute (ou `mysql -u root -p < banco/schema.sql`).
3. Configure a senha do MySQL **sem editar o código**. Crie o arquivo `config/application.properties` na raiz do projeto:
   ```
   minhagrana.db.usuario=root
   minhagrana.db.senha=SUA_SENHA
   ```
   (a pasta `config/` é ignorada pelo Git). Também funcionam as variáveis de ambiente `MINHAGRANA_DB_USER` e `MINHAGRANA_DB_PASSWORD`.
4. No NetBeans: *File > Open Project* e escolha a pasta. Clique com o botão direito no projeto > **Run**. (Ou, no terminal: `mvn spring-boot:run`.)
5. Abra http://localhost:8080

## Como rodar os testes
```
mvn test
```
Os testes de unidade rodam sem banco. `RepositorioJdbcIntegracaoTest` usa o banco `minhagrana_teste` (crie com `banco/schema-teste.sql`) e é **ignorado** se ele não existir. Para outro usuário/senha: `mvn test -Dminhagrana.db.usuario=root -Dminhagrana.db.senha=SUA_SENHA`. Esse teste **apaga os dados** do banco de teste (nunca do `minhagrana`).

## API REST
| Método e caminho | O que faz |
|---|---|
| `GET /api/categorias` · `GET /api/categorias/totais` | lista categorias (com quantidade e total gasto) |
| `POST /api/categorias` `{nome}` | cria (400 se vazia, repetida ou com mais de 50 letras) |
| `DELETE /api/categorias/{id}` | exclui (400 se houver despesas) |
| `GET/POST /api/receitas` `{descricao, valorCent, dataISO, origem}` | receitas |
| `GET/POST /api/despesas` `{descricao, valorCent, dataISO, categoriaId}` | despesas |
| `GET /api/lancamentos?tipo=&de=&ate=` | lançamentos do mais recente ao mais antigo |
| `GET /api/resumo?tipo=&de=&ate=` | receitas, despesas, saldo e % gasto |
| `GET /api/relatorios/categorias?tipo=&de=&ate=` | gasto por categoria |

Dinheiro trafega em **centavos inteiros** (`2500,00` = `250000`) e é convertido para `BigDecimal` no servidor. Datas em `aaaa-mm-dd`. Erros de validação voltam como HTTP 400 `{"mensagem": "..."}`; falhas de banco como HTTP 500 sem detalhes técnicos.

## Segurança
- SQL com `PreparedStatement` (sem concatenação).
- O front-end monta a tela com `textContent` (sem `innerHTML`), então HTML digitado aparece como texto.
- Todas as regras são validadas de novo no servidor, mesmo que o JavaScript já valide.

## Controle de falhas
Falhas encontradas nos testes são registradas em **GitHub Issues** (rótulos `bug`, `alta`/`média`/`baixa`) e corrigidas com commits que citam o número da issue.
