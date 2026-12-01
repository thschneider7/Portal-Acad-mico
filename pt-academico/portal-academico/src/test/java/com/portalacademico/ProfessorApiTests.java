package com.portalacademico;

import com.portalacademico.repository.ProfessorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProfessorApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProfessorRepository professorRepository;

    private Long idDaMateria(String materia) {
        return professorRepository.findByMateria(materia).orElseThrow().getId();
    }

    @Test
    void listaOsQuatorzeProfessoresEmOrdemAlfabetica() throws Exception {
        mockMvc.perform(get("/api/professores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(14))
                .andExpect(jsonPath("$[0].nome").value("André Souza"));
    }

    @Test
    void detalhaProfessorComSuasTurmasOrdenadas() throws Exception {
        Long id = idDaMateria("Matemática");

        mockMvc.perform(get("/api/professores/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Rafael Nunes"))
                .andExpect(jsonPath("$.aulas.length()").value(3))
                .andExpect(jsonPath("$.aulas[0].turma").value("1M1"))
                .andExpect(jsonPath("$.aulas[0].numero").value(2))
                .andExpect(jsonPath("$.aulas[0].diasSemana").value("Segunda-feira a sexta-feira"))
                .andExpect(jsonPath("$.aulas[0].horario").value("07:50 – 08:40"))
                .andExpect(jsonPath("$.aulas[1].turma").value("2M2"))
                .andExpect(jsonPath("$.aulas[2].turma").value("3M3"));
    }

    @Test
    void professorInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/api/professores/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void idNaoNumericoRetorna400() throws Exception {
        mockMvc.perform(get("/api/professores/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void criaProfessor() throws Exception {
        String json = """
                {"nome":"Paulo Mendes","tratamento":"Prof.","materia":"Educação Ambiental"}
                """;

        mockMvc.perform(post("/api/professores").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Paulo Mendes"))
                .andExpect(jsonPath("$.materia").value("Educação Ambiental"));

        mockMvc.perform(get("/api/professores"))
                .andExpect(jsonPath("$.length()").value(15));
    }

    @Test
    void materiaJaAtribuidaRetorna409() throws Exception {
        String json = """
                {"nome":"Outra Pessoa","tratamento":"Prof.","materia":"Matemática"}
                """;

        mockMvc.perform(post("/api/professores").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict());
    }

    @Test
    void tratamentoInvalidoRetorna400() throws Exception {
        String json = """
                {"nome":"Paulo Mendes","tratamento":"Dr.","materia":"Educação Ambiental"}
                """;

        mockMvc.perform(post("/api/professores").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void atualizaProfessor() throws Exception {
        Long id = idDaMateria("Artes");
        String json = """
                {"nome":"Helena Viana Souza","tratamento":"Profª.","materia":"Artes"}
                """;

        mockMvc.perform(put("/api/professores/" + id).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Helena Viana Souza"));
    }

    @Test
    void atualizarComMateriaDeOutroProfessorRetorna409() throws Exception {
        Long id = idDaMateria("Artes");
        String json = """
                {"nome":"Helena Viana","tratamento":"Profª.","materia":"Matemática"}
                """;

        mockMvc.perform(put("/api/professores/" + id).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict());
    }

    @Test
    void professorComAulasNaoPodeSerExcluido() throws Exception {
        Long id = idDaMateria("Matemática");

        mockMvc.perform(delete("/api/professores/" + id))
                .andExpect(status().isConflict());
    }

    @Test
    void professorSemAulasPodeSerExcluido() throws Exception {
        String json = """
                {"nome":"Paulo Mendes","tratamento":"Prof.","materia":"Educação Ambiental"}
                """;
        mockMvc.perform(post("/api/professores").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());

        Long id = idDaMateria("Educação Ambiental");

        mockMvc.perform(delete("/api/professores/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/professores/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void trocarMateriaDeUmaAulaAtualizaAsTurmasDoProfessor() throws Exception {
        String json = """
                {"materias":["Artes","Matemática","Biologia","História","Geografia","Educação Física"]}
                """;
        mockMvc.perform(put("/api/turmas/1M1").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());

        Long idMarina = idDaMateria("Língua Portuguesa");

        mockMvc.perform(get("/api/professores/" + idMarina))
                .andExpect(jsonPath("$.aulas.length()").value(1))
                .andExpect(jsonPath("$.aulas[0].turma").value("2M2"));
    }
}
