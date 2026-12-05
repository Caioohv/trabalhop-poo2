# Agenda de Compromissos (POO2)

Trabalho de POO2: Java Swing + JDBC (PostgreSQL) + padrão Command + `java.util.logging`.

Alunos: Caio Vieira e Victor Franco

## Requisitos
- Java 21 e Maven
- Docker (para o PostgreSQL)

## Banco de dados
```bash
docker compose up -d --wait      # sobe o PostgreSQL na porta 5440 e roda sql/script.sql
```
O script `sql/script.sql` só roda na **primeira** subida (volume vazio). Depois de editar o script:
```bash
docker compose down -v && docker compose up -d --wait
```
A conexão fica configurada em `src/main/resources/db.properties`.

## Executar
```bash
mvn compile exec:java
```

## Logs
- Arquivo: `logs/agenda.log`, uma linha por registro no formato da classe `MyFormatter`:
  `thread::nível::classe::método::data::mensagem`
- O arquivo recebe todos os níveis (até FINEST). O console mostra só INFO ou acima.
- Para descartar os logs de alguma classe (exemplo de `Filter`):
  `-Dagenda.log.ignorar=br.edu.ifmg.agenda.dao.ConnectionFactory`
