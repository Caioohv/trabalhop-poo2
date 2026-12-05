-- =====================================================================
-- Agenda de Compromissos - script do banco (PostgreSQL)
--
-- Com Docker: este arquivo roda sozinho na PRIMEIRA subida do container
--   docker compose up -d --wait
-- (para rodar de novo após editar: docker compose down -v && docker compose up -d --wait)
--
-- Sem Docker:
--   CREATE DATABASE agenda;
--   \c agenda
--   \i sql/script.sql
-- =====================================================================

DROP TABLE IF EXISTS compromisso;

CREATE TABLE compromisso (
    codigo     SERIAL       PRIMARY KEY,
    descricao  VARCHAR(200) NOT NULL,
    data       DATE         NOT NULL,
    horario    TIME         NOT NULL,
    contato    VARCHAR(100) NOT NULL,
    telefone   VARCHAR(20)  NOT NULL,
    situacao   VARCHAR(10)  NOT NULL DEFAULT 'PENDENTE'
               CHECK (situacao IN ('PENDENTE', 'CONCLUIDO'))
);

-- Dados de exemplo (datas relativas a hoje: sempre haverá atrasados e futuros)
INSERT INTO compromisso (descricao, data, horario, contato, telefone, situacao) VALUES
    ('Consulta no dentista',          CURRENT_DATE - 3, '09:00', 'Dra. Ana',      '5531999990001', 'PENDENTE'),
    ('Entregar relatório de estágio', CURRENT_DATE - 1, '18:00', 'Prof. Marcos',  '5531999990002', 'PENDENTE'),
    ('Reunião do grupo de POO2',      CURRENT_DATE - 2, '14:00', 'Lucas',         '5531999990003', 'CONCLUIDO'),
    ('Pagar mensalidade da academia', CURRENT_DATE,     '23:59', 'Academia Fit',  '5531999990004', 'PENDENTE'),
    ('Aniversário da Júlia',          CURRENT_DATE + 2, '19:30', 'Júlia',         '5531999990005', 'PENDENTE'),
    ('Revisão do carro',              CURRENT_DATE + 7, '08:00', 'Oficina Souza', '5531999990006', 'PENDENTE');
