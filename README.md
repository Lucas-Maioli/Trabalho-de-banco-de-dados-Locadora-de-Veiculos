# Sistema de Locadora de Veículos — Banco de Dados (COM10129)

Projeto desenvolvido para a disciplina **COM10129 - Banco de Dados** (2026/2) do curso de Bacharelado em Sistemas de Informação da **Universidade Federal do Espírito Santo (UFES - Campus Alegre)**, ministrada pelo Prof. Antônio Almeida de Barros Junior.

## Integrantes do Grupo
* **Cássio Alcure** (Líder)
* **Lucas Maioli**
* **João Nascimento**
* **Juliana Bento**

## Estrutura do Repositório
* `01-projeto-tecnico/`: Documentação técnica (Requisitos, Matriz de Rastreabilidade, Dicionário de Dados e Modelo Relacional no MySQL Workbench).
* `02-banco-de-dados/`: Scripts SQL de criação (`ddl.sql`) e povoamento (`dml.sql`, com 100 registros por tabela).
* `03-sistema-crud/`: Aplicação Java (JDBC) com operações CRUD completas para o módulo de Clientes e Endereços.
* `04-relatorio-desenvolvimento/`: Relatório de divisão e acompanhamento das atividades realizadas por cada membro.

## Como Executar

### 1. Banco de Dados (MySQL 8.0+)
Execute os scripts na seguinte ordem:
1. `02-banco-de-dados/ddl.sql`
2. `02-banco-de-dados/dml.sql`

### 2. Sistema Java (Módulo Clientes)
1. Configure a senha do seu servidor MySQL em `03-sistema-crud/src/br/ufes/locadora/config/ConexaoBD.java`.
2. Adicione o driver `mysql-connector-j` na pasta `03-sistema-crud/lib/`.
3. Compile e execute pelo terminal dentro da pasta `03-sistema-crud/`:

```bash
# Linux / macOS
javac -cp ".:lib/*" -d bin src/br/ufes/locadora/**/*.java
java -cp "bin:lib/*" br.ufes.locadora.app.Main

# Windows (PowerShell / CMD)
javac -cp ".;lib/*" -d bin src\br\ufes\locadora\config\*.java src\br\ufes\locadora\model\*.java src\br\ufes\locadora\dao\*.java src\br\ufes\locadora\app\*.java
java -cp "bin;lib/*" br.ufes.locadora.app.Main
```
