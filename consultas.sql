-- =====================================================================
-- Consultas para mostrar os dados na apresentação.
-- Só LEEM o banco: pode rodar quantas vezes quiser.
-- (Não confundir com o banco.sql, que APAGA e recria tudo.)
-- =====================================================================

-- Clientes cadastrados
SELECT * FROM lanhouse.usuario;

-- Computadores: herança em tabela única (a coluna tipo diz a subclasse)
SELECT * FROM lanhouse.computador;

-- Histórico de sessões
SELECT * FROM lanhouse.sessao;

-- Histórico com o tipo do PC (JOIN entre sessao e computador, como no SessaoDAO)
SELECT s.login, s.numero_pc, c.tipo, s.inicio, s.fim, s.minutos_debitados
FROM lanhouse.sessao s
JOIN lanhouse.computador c ON c.numero = s.numero_pc
ORDER BY s.inicio;
