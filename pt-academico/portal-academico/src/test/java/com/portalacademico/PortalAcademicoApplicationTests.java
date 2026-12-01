package com.portalacademico;

import com.portalacademico.model.Aula;
import com.portalacademico.model.Turma;
import com.portalacademico.repository.ProfessorRepository;
import com.portalacademico.repository.TurmaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class PortalAcademicoApplicationTests {

    @Autowired
    private TurmaRepository turmaRepository;

    @Autowired
    private ProfessorRepository professorRepository;

    @Test
    void carregaDadosIniciais() {
        assertEquals(3, turmaRepository.count());
        assertEquals(14, professorRepository.count());
    }

    @Test
    @Transactional
    void turmaTemSeisAulasOrdenadasComProfessor() {
        Turma turma = turmaRepository.findByCodigo("1M1").orElseThrow();

        assertEquals(6, turma.getAulas().size());

        Aula primeira = turma.getAulas().get(0);
        assertEquals(1, primeira.getNumero());
        assertEquals("07:00 – 07:50", primeira.getHorario());
        assertEquals("Língua Portuguesa", primeira.getProfessor().getMateria());
        assertEquals("Marina Alves", primeira.getProfessor().getNome());
    }
}
