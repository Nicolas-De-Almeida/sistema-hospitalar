package trabalhoPratico.sistemaHospitalar.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import trabalhoPratico.sistemaHospitalar.dto.DisponibilidadeRequest;
import trabalhoPratico.sistemaHospitalar.dto.DisponibilidadeResponse;
import trabalhoPratico.sistemaHospitalar.dto.ProfissionalRequest;
import trabalhoPratico.sistemaHospitalar.dto.ProfissionalResponse;
import trabalhoPratico.sistemaHospitalar.dto.StatusProfissionalRequest;
import trabalhoPratico.sistemaHospitalar.exception.ConflitoException;
import trabalhoPratico.sistemaHospitalar.exception.RecursoNaoEncontradoException;
import trabalhoPratico.sistemaHospitalar.exception.RegraDeNegocioException;
import trabalhoPratico.sistemaHospitalar.model.Cirurgiao;
import trabalhoPratico.sistemaHospitalar.model.MedicoClinicoGeral;
import trabalhoPratico.sistemaHospitalar.model.MedicoEspecialista;
import trabalhoPratico.sistemaHospitalar.model.ProfissionalSaude;
import trabalhoPratico.sistemaHospitalar.model.enums.CategoriaProfissional;
import trabalhoPratico.sistemaHospitalar.model.enums.Especialidade;
import trabalhoPratico.sistemaHospitalar.model.Atendimento;
import trabalhoPratico.sistemaHospitalar.repository.DisponibilidadeAtendimentoRepository;
import trabalhoPratico.sistemaHospitalar.repository.ProfissionalSaudeRepository;
import trabalhoPratico.sistemaHospitalar.dto.ProcedimentoCirurgicoResponse;
import trabalhoPratico.sistemaHospitalar.exception.ProfissionalIncompativelException;
import trabalhoPratico.sistemaHospitalar.model.Endereco;
import trabalhoPratico.sistemaHospitalar.model.Paciente;
import trabalhoPratico.sistemaHospitalar.model.ProcedimentoCirurgico;
import trabalhoPratico.sistemaHospitalar.model.enums.SalaCirurgica;
import trabalhoPratico.sistemaHospitalar.model.enums.TipoCirurgia;


class ProfissionalServiceTest {

    private ProfissionalSaudeRepository repository;
    private DisponibilidadeAtendimentoRepository disponibilidadeRepository;
    private ProfissionalService service;

    @BeforeEach
    void preparar() {
        repository = mock(ProfissionalSaudeRepository.class);
        disponibilidadeRepository = mock(DisponibilidadeAtendimentoRepository.class);
        service = new ProfissionalService(repository, disponibilidadeRepository);
        when(repository.saveAndFlush(any(ProfissionalSaude.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));
        when(disponibilidadeRepository.saveAndFlush(any()))
                .thenAnswer(invocacao -> invocacao.getArgument(0));
    }

    @Test
    void cadastraClinicoGeral() {
        ProfissionalResponse resposta = service.cadastrar(requestClinico());

        assertEquals(CategoriaProfissional.CLINICO_GERAL, resposta.categoria());
        assertEquals(Especialidade.CLINICO_GERAL, resposta.especialidade());
        assertEquals("CRM-MG 100", resposta.registroProfissional());
    }

    @Test
    void cadastraEspecialistaComSuaEspecialidade() {
        ProfissionalResponse resposta = service.cadastrar(requestEspecialista());

        assertEquals(CategoriaProfissional.ESPECIALISTA, resposta.categoria());
        assertEquals(Especialidade.CARDIOLOGIA, resposta.especialidade());
    }

    @Test
    void cadastraCirurgiaoComAreaCirurgica() {
        ProfissionalResponse resposta = service.cadastrar(requestCirurgiao());

        assertEquals(CategoriaProfissional.CIRURGIAO, resposta.categoria());
        assertEquals("Cirurgia cardíaca", resposta.areaCirurgica());
    }

    @Test
    void rejeitaRegistroProfissionalDuplicado() {
        when(repository.existsByRegistroProfissional("CRM-MG 100")).thenReturn(true);

        assertThrows(ConflitoException.class, () -> service.cadastrar(requestClinico()));
    }

    @Test
    void filtraProfissionaisPorEspecialidade() {
        when(repository.findByEspecialidade(Especialidade.CARDIOLOGIA))
                .thenReturn(List.of(especialista()));

        List<ProfissionalResponse> resposta = service.listar(Especialidade.CARDIOLOGIA);

        assertEquals(1, resposta.size());
        assertEquals(Especialidade.CARDIOLOGIA, resposta.getFirst().especialidade());
        verify(repository).findByEspecialidade(Especialidade.CARDIOLOGIA);
    }

    @Test
    void listaApenasProfissionaisDisponiveisNoHorario() {
        MedicoEspecialista comExpediente = especialista();
        comExpediente.adicionarDisponibilidade(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30);
        MedicoEspecialista semExpediente = new MedicoEspecialista(
                "Bia Alves", "31999993333", "bia@hospital.com", "CRM-MG 201", Especialidade.CARDIOLOGIA);
        when(repository.findByEspecialidade(Especialidade.CARDIOLOGIA))
                .thenReturn(List.of(comExpediente, semExpediente));

        // 23/11/2026 é uma segunda-feira
        List<ProfissionalResponse> resposta = service.listarDisponiveis(
                Especialidade.CARDIOLOGIA, LocalDate.of(2026, 11, 23), LocalTime.of(9, 0));

        assertEquals(1, resposta.size());
        assertEquals("Ana Lima", resposta.getFirst().nome());
    }

        @Test
    void excluiProfissionalSemHistorico() {
        MedicoEspecialista profissional = especialista();
        when(repository.findById(1L)).thenReturn(Optional.of(profissional));

        service.excluir(1L);

        verify(repository).delete(profissional);
    }

    @Test
    void naoExcluiProfissionalComAtendimentos() {
        ProfissionalSaude profissional = mock(ProfissionalSaude.class);
        when(profissional.getAtendimentos()).thenReturn(List.of(mock(Atendimento.class)));
        when(repository.findById(1L)).thenReturn(Optional.of(profissional));

        assertThrows(ConflitoException.class, () -> service.excluir(1L));
        verify(repository, never()).delete(any(ProfissionalSaude.class));
    }

    @Test
    void naoExcluiProfissionalComInternacoes() {
        when(repository.findById(1L)).thenReturn(Optional.of(especialista()));
        when(repository.possuiInternacoes(1L)).thenReturn(true);

        assertThrows(ConflitoException.class, () -> service.excluir(1L));
        verify(repository, never()).delete(any(ProfissionalSaude.class));
    }

    @Test
    void informaQuandoExcluirProfissionalQueNaoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.excluir(99L));
    }
    
    @Test
    void naoPermiteAlterarCategoriaDoProfissional() {
        when(repository.findById(1L)).thenReturn(Optional.of(clinico()));

        assertThrows(RegraDeNegocioException.class,
                () -> service.atualizar(1L, requestEspecialista()));
    }

    @Test
    void desativaProfissional() {
        MedicoClinicoGeral profissional = clinico();
        when(repository.findById(1L)).thenReturn(Optional.of(profissional));

        ProfissionalResponse resposta = service.alterarStatus(1L, new StatusProfissionalRequest(false));

        assertFalse(resposta.ativo());
    }

    @Test
    void adicionaDisponibilidade() {
        MedicoClinicoGeral profissional = clinico();
        when(repository.findById(1L)).thenReturn(Optional.of(profissional));

        DisponibilidadeResponse resposta = service.adicionarDisponibilidade(
                1L, new DisponibilidadeRequest(
                        DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30));

        assertEquals(DayOfWeek.MONDAY, resposta.diaSemana());
        assertEquals(1, profissional.getDisponibilidades().size());
    }

    @Test
    void rejeitaDisponibilidadesSobrepostas() {
        MedicoClinicoGeral profissional = clinico();
        profissional.adicionarDisponibilidade(
                DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30);
        when(repository.findById(1L)).thenReturn(Optional.of(profissional));

        assertThrows(RegraDeNegocioException.class, () -> service.adicionarDisponibilidade(
                1L, new DisponibilidadeRequest(
                        DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(14, 0), 30)));
    }

    @Test
    void informaQuandoProfissionalNaoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void profissionalNovoComecaAtivo() {
        assertTrue(service.cadastrar(requestClinico()).ativo());
    }

    @Test
    void guardaORegistroSempreNoFormatoPadrao() {
        for (String digitado : List.of("crm-mg 100", "CRM/MG 100", "Crm Mg 100", "CRM-MG100")) {
            ProfissionalRequest request = new ProfissionalRequest(
                    "Carlos Souza", "31999990000", "carlos@hospital.com", digitado,
                    CategoriaProfissional.CLINICO_GERAL, null, null);

            assertEquals("CRM-MG 100", service.cadastrar(request).registroProfissional());
        }
    }

    @Test
    void rejeitaRegistroForaDoFormato() {
        for (String invalido : List.of("12345", "ABC", "CRM-MG", "CRM-XX 100", "CRM-MG ABC", "CRM-MG 12345678")) {
            ProfissionalRequest request = new ProfissionalRequest(
                    "Carlos Souza", "31999990000", "carlos@hospital.com", invalido,
                    CategoriaProfissional.CLINICO_GERAL, null, null);

            assertThrows(RegraDeNegocioException.class, () -> service.cadastrar(request));
        }
    }

    @Test
    void listaSomenteProcedimentosRealizadosPeloCirurgiao() {
        Cirurgiao cirurgiao = cirurgiao();
        cirurgiao.adicionarDisponibilidade(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(18, 0), 30);
        procedimento(cirurgiao, LocalTime.of(9, 0), "11111111111", "Colecistectomia");
        ProcedimentoCirurgico concluido = procedimento(cirurgiao, LocalTime.of(14, 0), "22222222222", "Apendicectomia");
        concluido.iniciar();
        concluido.concluir("Sem intercorrências.");
        when(repository.findById(3L)).thenReturn(Optional.of(cirurgiao));

        List<ProcedimentoCirurgicoResponse> realizados = service.listarProcedimentosRealizados(3L);

        assertEquals(1, realizados.size());
        assertEquals("Apendicectomia", realizados.getFirst().descricao());
        assertEquals("Maria Silva", realizados.getFirst().pacienteNome());
        assertEquals(LocalDate.now(), realizados.getFirst().dataEfetiva());
    }

    @Test
    void somenteCirurgiaoTemProcedimentosRealizados() {
        when(repository.findById(1L)).thenReturn(Optional.of(clinico()));

        assertThrows(ProfissionalIncompativelException.class, () -> service.listarProcedimentosRealizados(1L));
    }

    @Test
    void procedimentosRealizadosInformaQuandoProfissionalNaoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.listarProcedimentosRealizados(99L));
    }

    private static ProcedimentoCirurgico procedimento(Cirurgiao cirurgiao, LocalTime horario, String cpf, String descricao) {
        Paciente paciente = new Paciente(
                "Maria Silva", "31999999999", "maria@exemplo.com", cpf,
                LocalDate.of(1990, 1, 1),
                new Endereco("Rua A", "10", null, "Centro", "Belo Horizonte", "MG", "30110000"));
        LocalDate segunda = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        return new ProcedimentoCirurgico(paciente, cirurgiao, segunda, horario,
                descricao, TipoCirurgia.ELETIVA, SalaCirurgica.SALA_1, null);
    }

    private static ProfissionalRequest requestClinico() {
        return new ProfissionalRequest(
                "Carlos Souza", "31999990000", "carlos@hospital.com", " crm-mg 100 ",
                CategoriaProfissional.CLINICO_GERAL, null, null);
    }

    private static ProfissionalRequest requestEspecialista() {
        return new ProfissionalRequest(
                "Ana Lima", "31999991111", "ana@hospital.com", "CRM-MG 200",
                CategoriaProfissional.ESPECIALISTA, Especialidade.CARDIOLOGIA, null);
    }

    private static ProfissionalRequest requestCirurgiao() {
        return new ProfissionalRequest(
                "Paulo Rocha", "31999992222", "paulo@hospital.com", "CRM-MG 300",
                CategoriaProfissional.CIRURGIAO, null, "Cirurgia cardíaca");
    }

    private static MedicoClinicoGeral clinico() {
        return new MedicoClinicoGeral(
                "Carlos Souza", "31999990000", "carlos@hospital.com", "CRM-MG 100");
    }

    private static MedicoEspecialista especialista() {
        return new MedicoEspecialista(
                "Ana Lima", "31999991111", "ana@hospital.com", "CRM-MG 200",
                Especialidade.CARDIOLOGIA);
    }

    @SuppressWarnings("unused")
    private static Cirurgiao cirurgiao() {
        return new Cirurgiao(
                "Paulo Rocha", "31999992222", "paulo@hospital.com", "CRM-MG 300",
                "Cirurgia cardíaca");
    }
}
