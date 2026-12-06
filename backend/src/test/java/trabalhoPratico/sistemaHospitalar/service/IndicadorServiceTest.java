package trabalhoPratico.sistemaHospitalar.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import trabalhoPratico.sistemaHospitalar.dto.ConsultasRealizadasResponse;
import trabalhoPratico.sistemaHospitalar.dto.ContagemResponse;
import trabalhoPratico.sistemaHospitalar.dto.QuartosIndicadorResponse;
import trabalhoPratico.sistemaHospitalar.exception.RegraDeNegocioException;
import trabalhoPratico.sistemaHospitalar.model.Atendimento;
import trabalhoPratico.sistemaHospitalar.model.AtendimentoEmergencia;
import trabalhoPratico.sistemaHospitalar.model.Consulta;
import trabalhoPratico.sistemaHospitalar.model.ConsultaRotina;
import trabalhoPratico.sistemaHospitalar.model.MedicoClinicoGeral;
import trabalhoPratico.sistemaHospitalar.model.Quarto;
import trabalhoPratico.sistemaHospitalar.model.enums.StatusConsulta;
import trabalhoPratico.sistemaHospitalar.repository.AtendimentoRepository;
import trabalhoPratico.sistemaHospitalar.repository.ConsultaRepository;
import trabalhoPratico.sistemaHospitalar.repository.QuartoRepository;

class IndicadorServiceTest {

    private static final LocalDate INICIO = LocalDate.of(2026, 12, 1);
    private static final LocalDate FIM = LocalDate.of(2026, 12, 31);

    private AtendimentoRepository atendimentoRepository;
    private ConsultaRepository consultaRepository;
    private QuartoRepository quartoRepository;
    private IndicadorService service;

    @BeforeEach
    void preparar() {
        atendimentoRepository = mock(AtendimentoRepository.class);
        consultaRepository = mock(ConsultaRepository.class);
        quartoRepository = mock(QuartoRepository.class);
        service = new IndicadorService(atendimentoRepository, consultaRepository, quartoRepository);
    }

    private Consulta consulta(StatusConsulta status, LocalDate data) {
        Consulta consulta = mock(Consulta.class);
        when(consulta.getStatus()).thenReturn(status);
        when(consulta.getData()).thenReturn(data);
        return consulta;
    }

    private ConsultaRotina consultaDoMedico(String nomeDoMedico) {
        MedicoClinicoGeral medico = mock(MedicoClinicoGeral.class);
        when(medico.getNome()).thenReturn(nomeDoMedico);
        ConsultaRotina consulta = mock(ConsultaRotina.class);
        when(consulta.getProfissional()).thenReturn(medico);
        return consulta;
    }

    private Quarto quarto(boolean temVaga) {
        Quarto quarto = mock(Quarto.class);
        when(quarto.temVaga()).thenReturn(temVaga);
        return quarto;
    }

    @Test
    void contaApenasConsultasConcluidasDentroDoPeriodo() {
        List<Consulta> consultas = List.of(
                consulta(StatusConsulta.CONCLUIDA, LocalDate.of(2026, 12, 10)),
                consulta(StatusConsulta.CONCLUIDA, LocalDate.of(2026, 12, 20)),
                consulta(StatusConsulta.AGENDADA, LocalDate.of(2026, 12, 15)),
                consulta(StatusConsulta.CONCLUIDA, LocalDate.of(2026, 11, 30)));
        when(consultaRepository.findAll()).thenReturn(consultas);

        ConsultasRealizadasResponse resposta = service.consultasRealizadas(INICIO, FIM);

        assertEquals(2, resposta.total());
        assertEquals(INICIO, resposta.inicio());
        assertEquals(FIM, resposta.fim());
    }

    @Test
    void periodoIncluiAsDatasDosExtremos() {
        List<Consulta> consultas = List.of(
                consulta(StatusConsulta.CONCLUIDA, INICIO),
                consulta(StatusConsulta.CONCLUIDA, FIM));
        when(consultaRepository.findAll()).thenReturn(consultas);

        assertEquals(2, service.consultasRealizadas(INICIO, FIM).total());
    }

    @Test
    void rejeitaPeriodoComFimAntesDoInicio() {
        assertThrows(RegraDeNegocioException.class, () -> service.consultasRealizadas(FIM, INICIO));
    }

    @Test
    void agrupaAtendimentosPorModalidadeDoMaiorParaOMenor() {
        List<Atendimento> atendimentos = List.of(
                mock(AtendimentoEmergencia.class),
                mock(ConsultaRotina.class),
                mock(ConsultaRotina.class));
        when(atendimentoRepository.findAll()).thenReturn(atendimentos);

        List<ContagemResponse> resposta = service.atendimentosPorModalidade();

        assertEquals(2, resposta.size());
        assertEquals(new ContagemResponse("Consulta de rotina", 2), resposta.get(0));
        assertEquals(new ContagemResponse("Emergência", 1), resposta.get(1));
    }

    @Test
    void agrupaAtendimentosPorProfissionalIgnorandoOsSemProfissional() {
        List<Atendimento> atendimentos = List.of(
                consultaDoMedico("Dra. Ana"),
                consultaDoMedico("Dr. Bruno"),
                consultaDoMedico("Dr. Bruno"),
                mock(AtendimentoEmergencia.class));
        when(atendimentoRepository.findAll()).thenReturn(atendimentos);

        List<ContagemResponse> resposta = service.atendimentosPorProfissional();

        assertEquals(2, resposta.size());
        assertEquals(new ContagemResponse("Dr. Bruno", 2), resposta.get(0));
        assertEquals(new ContagemResponse("Dra. Ana", 1), resposta.get(1));
    }

    @Test
    void contaQuartosDisponiveisEOcupados() {
        List<Quarto> quartos = List.of(quarto(true), quarto(false), quarto(false));
        when(quartoRepository.findAll()).thenReturn(quartos);

        QuartosIndicadorResponse resposta = service.quartos();

        assertEquals(3, resposta.total());
        assertEquals(1, resposta.disponiveis());
        assertEquals(2, resposta.ocupados());
    }
}