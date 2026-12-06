package trabalhoPratico.sistemaHospitalar.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import trabalhoPratico.sistemaHospitalar.dto.AtendimentoResponse;
import trabalhoPratico.sistemaHospitalar.exception.RecursoNaoEncontradoException;
import trabalhoPratico.sistemaHospitalar.model.Atendimento;
import trabalhoPratico.sistemaHospitalar.model.AtendimentoEmergencia;
import trabalhoPratico.sistemaHospitalar.model.ConsultaRotina;
import trabalhoPratico.sistemaHospitalar.model.Endereco;
import trabalhoPratico.sistemaHospitalar.model.MedicoClinicoGeral;
import trabalhoPratico.sistemaHospitalar.model.Paciente;
import trabalhoPratico.sistemaHospitalar.model.enums.PrioridadeEmergencia;
import trabalhoPratico.sistemaHospitalar.model.enums.StatusConsulta;
import trabalhoPratico.sistemaHospitalar.repository.AtendimentoRepository;
import trabalhoPratico.sistemaHospitalar.repository.PacienteRepository;
import trabalhoPratico.sistemaHospitalar.repository.ProfissionalSaudeRepository;

class AtendimentoServiceTest {

    private AtendimentoRepository atendimentoRepository;
    private PacienteRepository pacienteRepository;
    private ProfissionalSaudeRepository profissionalRepository;
    private AtendimentoService service;

    private ConsultaRotina consultaDaMaria;
    private ConsultaRotina consultaDoJoao;
    private AtendimentoEmergencia emergenciaDaMaria;

    @BeforeEach
    void preparar() {
        atendimentoRepository = mock(AtendimentoRepository.class);
        pacienteRepository = mock(PacienteRepository.class);
        profissionalRepository = mock(ProfissionalSaudeRepository.class);
        service = new AtendimentoService(atendimentoRepository, pacienteRepository, profissionalRepository);

        Paciente maria = paciente("Maria Silva", "12345678901", 1L);
        Paciente joao = paciente("João Souza", "98765432100", 2L);
        MedicoClinicoGeral medico = medicoComExpediente(10L);

        consultaDaMaria = new ConsultaRotina(maria, medico, proximaSegunda(), LocalTime.of(9, 0), "Rotina");
        consultaDoJoao = new ConsultaRotina(joao, medico, proximaSegunda(), LocalTime.of(10, 0), "Rotina");
        emergenciaDaMaria = new AtendimentoEmergencia(maria, PrioridadeEmergencia.ALTA, "Febre alta");

        when(atendimentoRepository.findAll())
                .thenReturn(List.<Atendimento>of(consultaDaMaria, consultaDoJoao, emergenciaDaMaria));
        when(pacienteRepository.existsById(1L)).thenReturn(true);
        when(profissionalRepository.existsById(10L)).thenReturn(true);
    }

    @Test
    void semFiltrosListaTudoDoMaisRecenteParaOMaisAntigo() {
        List<AtendimentoResponse> resposta = service.listar(null, null, null);

        assertEquals(3, resposta.size());
        assertEquals(LocalTime.of(10, 0), resposta.getFirst().horario());
    }

    @Test
    void filtraPorPaciente() {
        List<AtendimentoResponse> resposta = service.listar(1L, null, null);

        assertEquals(2, resposta.size());
        assertTrue(resposta.stream().allMatch(item -> item.pacienteId().equals(1L)));
    }

    @Test
    void filtraPorProfissionalIgnorandoEmergenciaSemProfissional() {
        List<AtendimentoResponse> resposta = service.listar(null, 10L, null);

        assertEquals(2, resposta.size());
    }

    @Test
    void filtraPorSituacao() {
        consultaDoJoao.cancelar();

        List<AtendimentoResponse> resposta = service.listar(
                null, null, StatusConsulta.CANCELADA.getDescricao());

        assertEquals(1, resposta.size());
        assertEquals("Consulta de rotina", resposta.getFirst().modalidade());
    }

    @Test
    void combinaFiltrosAoMesmoTempo() {
        List<AtendimentoResponse> resposta = service.listar(1L, 10L, null);

        assertEquals(1, resposta.size());
        assertEquals(LocalTime.of(9, 0), resposta.getFirst().horario());
    }

    @Test
    void informaQuandoPacienteNaoExiste() {
        assertThrows(RecursoNaoEncontradoException.class, () -> service.listar(99L, null, null));
    }

    @Test
    void informaQuandoProfissionalNaoExiste() {
        assertThrows(RecursoNaoEncontradoException.class, () -> service.listar(null, 99L, null));
    }

    private static Paciente paciente(String nome, String cpf, Long id) {
        Paciente paciente = new Paciente(
                nome, "31999999999", "paciente@exemplo.com", cpf, LocalDate.of(1990, 1, 1),
                new Endereco("Rua A", "10", null, "Centro", "Belo Horizonte", "MG", "30110000"));
        ReflectionTestUtils.setField(paciente, "id", id);
        return paciente;
    }

    private static MedicoClinicoGeral medicoComExpediente(Long id) {
        MedicoClinicoGeral medico = new MedicoClinicoGeral(
                "Carlos Souza", "31999990000", "carlos@hospital.com", "CRM-MG 100");
        medico.adicionarDisponibilidade(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30);
        ReflectionTestUtils.setField(medico, "id", id);
        return medico;
    }

    private static LocalDate proximaSegunda() {
        return LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
    }
}