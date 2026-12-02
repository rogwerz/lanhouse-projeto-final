-- =====================================================================
-- Banco de dados da Lan House (MySQL 8.4)
-- Rodar UMA vez no MySQL Workbench, conectado como root
-- (File > Open SQL Script > banco.sql, depois o raio "Execute").
-- Rodar de novo APAGA os dados e recria tudo do zero.
-- =====================================================================

DROP DATABASE IF EXISTS lanhouse;

-- utf8mb4_0900_as_ci: não diferencia maiúsculas (igual ao equals do Usuario),
-- mas diferencia acentos ("joao" e "joão" são logins diferentes).
CREATE DATABASE lanhouse
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_as_ci;

USE lanhouse;

-- ---------------------------------------------------------------------
-- Classe Usuario -> tabela usuario (uma tabela por classe)
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    login          VARCHAR(50)  NOT NULL,
    senha          VARCHAR(50)  NOT NULL,
    saldo_minutos  INT          NOT NULL DEFAULT 0,
    CONSTRAINT pk_usuario PRIMARY KEY (login),
    CONSTRAINT ck_usuario_saldo CHECK (saldo_minutos >= 0)
);

-- ---------------------------------------------------------------------
-- Herança Computador -> ComputadorComum / ComputadorGamer
-- Estratégia: TABELA ÚNICA para a hierarquia, com a coluna "tipo"
-- dizendo qual subclasse deve ser instanciada.
-- O array de hardware é gravado numa coluna, separado por ';'.
-- O status OCUPADO não é gravado: só existe enquanto o programa roda.
-- ---------------------------------------------------------------------
CREATE TABLE computador (
    numero    INT          NOT NULL,
    tipo      VARCHAR(10)  NOT NULL,
    status    VARCHAR(15)  NOT NULL DEFAULT 'LIVRE',
    hardware  VARCHAR(255) NOT NULL,
    CONSTRAINT pk_computador PRIMARY KEY (numero),
    CONSTRAINT ck_computador_tipo   CHECK (tipo IN ('COMUM', 'GAMER')),
    CONSTRAINT ck_computador_status CHECK (status IN ('LIVRE', 'EM_MANUTENCAO'))
);

-- ---------------------------------------------------------------------
-- Classe Sessao -> tabela sessao (histórico das sessões encerradas)
-- Associações 1:N: um usuário tem N sessões; um computador tem N sessões.
-- A chave estrangeira fica no lado N.
-- ON DELETE CASCADE: deletar o cliente apaga também o histórico dele.
-- ---------------------------------------------------------------------
CREATE TABLE sessao (
    id                 INT         NOT NULL AUTO_INCREMENT,
    login              VARCHAR(50) NOT NULL,
    numero_pc          INT         NOT NULL,
    inicio             DATETIME    NOT NULL,
    fim                DATETIME    NOT NULL,
    minutos_debitados  INT         NOT NULL,
    CONSTRAINT pk_sessao PRIMARY KEY (id),
    CONSTRAINT fk_sessao_usuario FOREIGN KEY (login)
        REFERENCES usuario (login) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_sessao_computador FOREIGN KEY (numero_pc)
        REFERENCES computador (numero)
);

-- ---------------------------------------------------------------------
-- Computadores da Lan House (antes ficavam fixos no código)
-- ---------------------------------------------------------------------
INSERT INTO computador (numero, tipo, status, hardware) VALUES
    (1, 'COMUM', 'LIVRE', 'Intel i3;8GB RAM;SSD 240GB'),
    (2, 'COMUM', 'LIVRE', 'Intel i3;8GB RAM;SSD 240GB'),
    (3, 'GAMER', 'LIVRE', 'Intel i7;32GB RAM;RTX 4060;SSD 1TB'),
    (4, 'GAMER', 'LIVRE', 'Intel i7;32GB RAM;RTX 4060;SSD 1TB');

-- ---------------------------------------------------------------------
-- Usuário do MySQL usado pelo programa (em vez do root).
-- Só tem acesso ao banco lanhouse. Deve ser igual ao da ConnectionFactory.
-- ---------------------------------------------------------------------
DROP USER IF EXISTS 'lanhouse'@'localhost';
CREATE USER 'lanhouse'@'localhost' IDENTIFIED BY 'lanhouse123';
GRANT SELECT, INSERT, UPDATE, DELETE ON lanhouse.* TO 'lanhouse'@'localhost';
