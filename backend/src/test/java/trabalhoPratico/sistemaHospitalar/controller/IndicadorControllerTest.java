package trabalhoPratico.sistemaHospitalar.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import trabalhoPratico.sistemaHospitalar.dto.ConsultasRealizadasResponse;
import trabalhoPratico.sistemaHospitalar.dto.ContagemResponse;
import trabalhoPratico.sistemaHospitalar.dto.QuartosIndicadorResponse;
import trabalhoPratico.sistemaHospitalar.exception.RegraDeNegocioException;
import trabalhoPratico.sistemaHospitalar.service.IndicadorService;

@WebMvcTest(IndicadorController.class)
class IndicadorControllerTest {

    private static final LocalDate INICIO = LocalDate.of(2026, 12, 1);
    private static final LocalDate FIM = LocalDate.of(2026, 12, 31);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IndicadorService indicadorService;

    @Test
    void devolveConsultasRealizadasNoPeriodo() throws Exception {
        when(indicadorService.consultasRealizadas(INICIO, FIM))
                .thenReturn(new ConsultasRealizadasResponse(INICIO, FIM, 7));

        mockMvc.perform(get("/api/indicadores/consultas-realizadas")
                        .param("inicio", "2026-12-01")
                        .param("fim", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(7));
    }

    @Test
    void periodoInvalidoRetorna422() throws Exception {
        when(indicadorService.consultasRealizadas(FIM, INICIO))
                .thenThrow(new RegraDeNegocioException("A data final não pode ser anterior à data inicial."));

        mockMvc.perform(get("/api/indicadores/consultas-realizadas")
                        .param("inicio", "2026-12-31")
                        .param("fim", "2026-12-01"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem").value("A data final não pode ser anterior à data inicial."));
    }

    @Test
    void semParametrosDePeriodoRetorna400() throws Exception {
        mockMvc.perform(get("/api/indicadores/consultas-realizadas"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void devolveAtendimentosPorModalidade() throws Exception {
        when(indicadorService.atendimentosPorModalidade())
                .thenReturn(List.of(new ContagemResponse("Emergência", 3)));

        mockMvc.perform(get("/api/indicadores/atendimentos-por-modalidade"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rotulo").value("Emergência"))
                .andExpect(jsonPath("$[0].total").value(3));
    }

    @Test
    void devolveAtendimentosPorProfissional() throws Exception {
        when(indicadorService.atendimentosPorProfissional())
                .thenReturn(List.of(new ContagemResponse("Dra. Ana", 5)));

        mockMvc.perform(get("/api/indicadores/atendimentos-por-profissional"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rotulo").value("Dra. Ana"));
    }

    @Test
    void devolveQuartosDisponiveisEOcupados() throws Exception {
        when(indicadorService.quartos()).thenReturn(new QuartosIndicadorResponse(10, 4, 6));

        mockMvc.perform(get("/api/indicadores/quartos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disponiveis").value(4))
                .andExpect(jsonPath("$.ocupados").value(6));
    }
}