-- Consultar disciplinas, turmas, dias da semana e horários de um professor.
-- Substitua 2 pelo ID desejado (Rafael Nunes é ID 2 na carga inicial).
SELECT
    p.id AS professor_id,
    p.tratamento,
    p.nome AS professor,
    p.materia AS disciplina,
    t.codigo AS turma,
    a.numero AS numero_aula,
    a.dias_semana,
    a.horario
FROM professores p
JOIN aulas a ON a.professor_id = p.id
JOIN turmas t ON t.id = a.turma_id
WHERE p.id = 2
ORDER BY t.codigo, a.numero;
