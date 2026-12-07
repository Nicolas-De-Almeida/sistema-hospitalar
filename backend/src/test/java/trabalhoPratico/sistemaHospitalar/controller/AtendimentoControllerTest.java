package trabalhoPratico.sistemaHospitalar.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import trabalhoPratico.sistemaHospitalar.dto.AtendimentoResponse;
import trabalhoPratico.sistemaHospitalar.exception.RecursoNaoEncontradoException;
import trabalhoPratico.sistemaHospitalar.service.AtendimentoService;

@WebMvcTest(AtendimentoController.class)
class AtendimentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AtendimentoService atendimentoService;

    @Test
    void listaTodosOsAtendimentosSemFiltros() throws Exception {
        when(atendimentoService.listar(null, null, null))
                .thenReturn(List.of(responsePadrao()));

        mockMvc.perform(get("/api/atendimentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].pacienteNome").value("Maria Silva"));
    }

    @Test
    void filtraAtendimentosPorPacienteProfissionalESituacao() throws Exception {
        when(atendimentoService.listar(1L, 2L, "Agendada"))
                .thenReturn(List.of(responsePadrao()));

        mockMvc.perform(get("/api/atendimentos")
                        .param("pacienteId", "1")
                        .param("profissionalId", "2")
                        .param("situacao", "Agendada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].situacao").value("Agendada"));
    }

    @Test
    void retorna404QuandoPacienteOuProfissionalDoFiltroNaoExiste() throws Exception {
        when(atendimentoService.listar(99L, null, null))
                .thenThrow(new RecursoNaoEncontradoException("Paciente não encontrado: 99."));

        mockMvc.perform(get("/api/atendimentos").param("pacienteId", "99"))
                .andExpect(status().isNotFound());
    }

    private static AtendimentoResponse responsePadrao() {
        return new AtendimentoResponse(
                10L, "CONSULTA_ROTINA",
                1L, "Maria Silva", 2L, "Carlos Souza",
                LocalDate.of(2099, 1, 5), LocalTime.of(9, 0),
                "Agendada");
    }
}