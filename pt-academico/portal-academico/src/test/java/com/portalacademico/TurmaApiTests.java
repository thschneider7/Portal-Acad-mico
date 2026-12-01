package com.portalacademico;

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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TurmaApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listaAsTresTurmasIniciaisOrdenadasPorCodigo() throws Exception {
        mockMvc.perform(get("/api/turmas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].codigo").value("1M1"))
                .andExpect(jsonPath("$[2].codigo").value("3M3"))
                .andExpect(jsonPath("$[0].aulas.length()").value(6));
    }

    @Test
    void buscaTurmaPorCodigoIgnorandoMaiusculas() throws Exception {
        mockMvc.perform(get("/api/turmas/1m1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("1M1"))
                .andExpect(jsonPath("$.aulas[0].numero").value(1))
                .andExpect(jsonPath("$.aulas[0].horario").value("07:00 – 07:50"))
                .andExpect(jsonPath("$.aulas[0].materia").value("Língua Portuguesa"))
                .andExpect(jsonPath("$.aulas[0].professor").value("Profª. Marina Alves"));
    }

    @Test
    void turmaInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/api/turmas/9Z9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void criaTurmaComProfessorPreenchidoPelaMateria() throws Exception {
        String json = """
                {"codigo":"4M4","materias":["Matemática","Física","Química","Biologia","História","Artes"]}
                """;

        mockMvc.perform(post("/api/turmas").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/turmas/4M4"))
                .andExpect(jsonPath("$.codigo").value("4M4"))
                .andExpect(jsonPath("$.aulas.length()").value(6))
                .andExpect(jsonPath("$.aulas[1].professor").value("Prof. Lucas Ferreira"))
                .andExpect(jsonPath("$.aulas[3].horario").value("09:50 – 10:40"));

        mockMvc.perform(get("/api/turmas"))
                .andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void codigoDuplicadoRetorna409MesmoEmMinusculas() throws Exception {
        String json = """
                {"codigo":"1m1","materias":["Matemática","Física","Química","Biologia","História","Artes"]}
                """;

        mockMvc.perform(post("/api/turmas").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict());
    }

    @Test
    void quantidadeErradaDeMateriasRetorna400() throws Exception {
        String json = """
                {"codigo":"5M5","materias":["Matemática","Física"]}
                """;

        mockMvc.perform(post("/api/turmas").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes.length()").value(1));
    }

    @Test
    void materiaSemProfessorRetorna400() throws Exception {
        String json = """
                {"codigo":"5M5","materias":["Matemática","Física","Química","Biologia","História","Astrologia"]}
                """;

        mockMvc.perform(post("/api/turmas").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Matéria sem professor cadastrado: Astrologia."));
    }

    @Test
    void corpoInvalidoRetorna400() throws Exception {
        mockMvc.perform(post("/api/turmas").contentType(MediaType.APPLICATION_JSON).content("isso nao e json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void atualizaMateriasEProfessorAcompanha() throws Exception {
        String json = """
                {"materias":["Artes","Matemática","Biologia","História","Geografia","Educação Física"]}
                """;

        mockMvc.perform(put("/api/turmas/1M1").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aulas[0].materia").value("Artes"))
                .andExpect(jsonPath("$.aulas[0].professor").value("Profª. Helena Viana"))
                .andExpect(jsonPath("$.aulas[1].professor").value("Prof. Rafael Nunes"));

        mockMvc.perform(get("/api/turmas/1M1"))
                .andExpect(jsonPath("$.aulas[0].professor").value("Profª. Helena Viana"));
    }

    @Test
    void atualizarTurmaInexistenteRetorna404() throws Exception {
        String json = """
                {"materias":["Artes","Matemática","Biologia","História","Geografia","Educação Física"]}
                """;

        mockMvc.perform(put("/api/turmas/9Z9").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isNotFound());
    }

    @Test
    void excluiTurmaERemoveDaListagem() throws Exception {
        mockMvc.perform(delete("/api/turmas/1M1"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/turmas/1M1"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/turmas"))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void excluirTurmaInexistenteRetorna404() throws Exception {
        mockMvc.perform(delete("/api/turmas/9Z9"))
                .andExpect(status().isNotFound());
    }
}
