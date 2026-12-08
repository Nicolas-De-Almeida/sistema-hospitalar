package trabalhoPratico.sistemaHospitalar.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;

import org.junit.jupiter.api.Test;

import trabalhoPratico.sistemaHospitalar.exception.AtendimentoIndisponivelException;
import trabalhoPratico.sistemaHospitalar.exception.QuartoSemVagasException;
import trabalhoPratico.sistemaHospitalar.exception.RegraDeNegocioException;
import trabalhoPratico.sistemaHospitalar.model.enums.Especialidade;
import trabalhoPratico.sistemaHospitalar.model.enums.PrioridadeEmergencia;
import trabalhoPratico.sistemaHospitalar.model.enums.SalaCirurgica;
import trabalhoPratico.sistemaHospitalar.model.enums.SituacaoQuarto;
import trabalhoPratico.sistemaHospitalar.model.enums.StatusConsulta;
import trabalhoPratico.sistemaHospitalar.model.enums.TipoCirurgia;
import trabalhoPratico.sistemaHospitalar.model.enums.TipoQuarto;

// Testes direto nas classes de domínio sem service, sem banco
class RegrasDeDominioTest {

    // Consultas: situações 

    @Test
    void consultaAgendadaNaoPodeSerIniciadaSemConfirmar() {
        ConsultaRotina consulta = consultaDeRotina(paciente("11111111111"), clinicoComExpediente());

        assertThrows(RegraDeNegocioException.class, consulta::iniciar);
        assertEquals(StatusConsulta.AGENDADA, consulta.getStatus());
    }

    @Test
    void consultaConcluidaNaoVoltaASerAgendadaNemRemarcada() {
        ConsultaRotina consulta = consultaDeRotina(paciente("11111111111"), clinicoComExpediente());
        consulta.confirmar();
        consulta.iniciar();
        consulta.concluir("Paciente liberado.");

        assertThrows(RegraDeNegocioException.class, () -> consulta.remarcar(proximaSegunda(), LocalTime.of(10, 0)));
        assertThrows(RegraDeNegocioException.class, consulta::confirmar);
        assertThrows(RegraDeNegocioException.class, consulta::cancelar);
        assertEquals(StatusConsulta.CONCLUIDA, consulta.getStatus());
    }

    @Test
    void consultaCanceladaNaoPodeSerConcluidaSemNovoAgendamento() {
        ConsultaRotina consulta = consultaDeRotina(paciente("11111111111"), clinicoComExpediente());
        consulta.cancelar();

        assertThrows(RegraDeNegocioException.class, () -> consulta.concluir("Obs."));
        assertThrows(RegraDeNegocioException.class, consulta::iniciar);
        assertEquals(StatusConsulta.CANCELADA, consulta.getStatus());
    }

    @Test
    void consultaMarcadaComoFaltaNaoPodeSerConcluida() {
        ConsultaRotina consulta = consultaDeRotina(paciente("11111111111"), clinicoComExpediente());
        consulta.registrarFalta();

        assertThrows(RegraDeNegocioException.class, () -> consulta.concluir(null));
        assertEquals(StatusConsulta.NAO_COMPARECEU, consulta.getStatus());
    }

    @Test
    void consultaCanceladaLiberaOHorarioDoProfissional() {
        MedicoClinicoGeral medico = clinicoComExpediente();
        ConsultaRotina consulta = consultaDeRotina(paciente("11111111111"), medico);
        consulta.cancelar();

        consultaDeRotina(paciente("22222222222"), medico);
    }

    // Encaminhamento do clínico geral

    @Test
    void clinicoGeralEncaminhaPacienteParaEspecialista() {
        Paciente paciente = paciente("11111111111");
        MedicoEspecialista cardiologista = especialistaComExpediente("CRM-MG 200", Especialidade.CARDIOLOGIA);

        ConsultaEspecializada encaminhada = clinicoComExpediente().encaminhar(
                paciente, cardiologista, proximaSegunda(), LocalTime.of(9, 0), "Dor no peito");

        assertEquals(Especialidade.CARDIOLOGIA, encaminhada.getEspecialidade());
        assertEquals(StatusConsulta.AGENDADA, encaminhada.getStatus());
        assertEquals(cardiologista, encaminhada.getProfissional());
        assertEquals(1, paciente.getConsultas().size());
    }

    @Test
    void encaminhamentoRespeitaAAgendaDoEspecialista() {
        MedicoEspecialista cardiologista = especialistaComExpediente("CRM-MG 200", Especialidade.CARDIOLOGIA);
        MedicoClinicoGeral clinico = clinicoComExpediente();
        clinico.encaminhar(paciente("11111111111"), cardiologista, proximaSegunda(), LocalTime.of(9, 0), "Dor no peito");

        Paciente outroPaciente = paciente("22222222222");
        assertThrows(AtendimentoIndisponivelException.class, () -> clinico.encaminhar(
                outroPaciente, cardiologista, proximaSegunda(), LocalTime.of(9, 0), "Palpitação"));
    }

    // Profissionais

    @Test
    void especialistaNaoAceitaEspecialidadeGeral() {
        assertThrows(RegraDeNegocioException.class, () -> new MedicoEspecialista(
                "Ana Lima", "31999991111", "ana@hospital.com", "CRM-MG 200", Especialidade.CLINICO_GERAL));
        assertThrows(RegraDeNegocioException.class, () -> new MedicoEspecialista(
                "Ana Lima", "31999991111", "ana@hospital.com", "CRM-MG 200", Especialidade.CIRURGIA_GERAL));
    }

    @Test
    void cirurgiaoListaSomenteProcedimentosConcluidos() {
        Cirurgiao cirurgiao = new Cirurgiao("Paulo Rocha", "31999992222", "paulo@hospital.com", "CRM-MG 300", "Cirurgia cardíaca");
        cirurgiao.adicionarDisponibilidade(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(18, 0), 30);
        ProcedimentoCirurgico agendado = procedimento(paciente("11111111111"), cirurgiao, LocalTime.of(9, 0), SalaCirurgica.SALA_1);
        ProcedimentoCirurgico concluido = procedimento(paciente("22222222222"), cirurgiao, LocalTime.of(14, 0), SalaCirurgica.SALA_2);
        concluido.iniciar();
        concluido.concluir("Sem intercorrências.");

        assertEquals(1, cirurgiao.getProcedimentosRealizados().size());
        assertEquals(concluido, cirurgiao.getProcedimentosRealizados().getFirst());
        assertFalse(cirurgiao.getProcedimentosRealizados().contains(agendado));
    }

    // Emergência

    @Test
    void pacienteNaoPodeTerDuasEmergenciasAbertasAoMesmoTempo() {
        Paciente paciente = paciente("11111111111");
        new AtendimentoEmergencia(paciente, PrioridadeEmergencia.ALTA, "Falta de ar");

        assertThrows(AtendimentoIndisponivelException.class,
                () -> new AtendimentoEmergencia(paciente, PrioridadeEmergencia.CRITICA, "Dor no peito"));
        assertTrue(paciente.possuiEmergenciaEmAberto());
    }

    @Test
    void pacientePodeTerNovaEmergenciaDepoisDeConcluirAAnterior() {
        Paciente paciente = paciente("11111111111");
        AtendimentoEmergencia primeira = new AtendimentoEmergencia(paciente, PrioridadeEmergencia.ALTA, "Falta de ar");
        primeira.iniciarAvaliacao(clinicoComExpediente());
        primeira.concluir("Estabilizado.");

        assertFalse(paciente.possuiEmergenciaEmAberto());
        new AtendimentoEmergencia(paciente, PrioridadeEmergencia.BAIXA, "Dor leve");
    }

    @Test
    void emergenciaNasceAguardandoESoDepoisPassaAEmAtendimentoEConcluido() {
        AtendimentoEmergencia emergencia = new AtendimentoEmergencia(
                paciente("11111111111"), PrioridadeEmergencia.MODERADA, "Febre alta");
        assertTrue(emergencia.isAguardandoAvaliacao());
        assertThrows(RegraDeNegocioException.class, () -> emergencia.concluir("Sem avaliar"));

        emergencia.iniciarAvaliacao(clinicoComExpediente());
        assertTrue(emergencia.isEmAtendimento());

        emergencia.concluir("Medicado.");
        assertTrue(emergencia.isConcluido());
    }

    //  Quartos e internações 

    @Test
    void quartoComDuasVagasRecusaOTerceiroPaciente() {
        Quarto quarto = new Quarto("101", 1, 2, TipoQuarto.APARTAMENTO);
        MedicoClinicoGeral responsavel = clinicoComExpediente();

        internar(paciente("11111111111"), responsavel, quarto);
        assertEquals(SituacaoQuarto.DISPONIVEL, quarto.situacao());
        internar(paciente("22222222222"), responsavel, quarto);

        assertEquals(2, quarto.ocupacaoAtual());
        assertEquals(SituacaoQuarto.OCUPADO, quarto.situacao());
        assertFalse(quarto.temVaga());
        assertThrows(QuartoSemVagasException.class, () -> internar(paciente("33333333333"), responsavel, quarto));
        assertEquals(2, quarto.ocupacaoAtual());
    }

    @Test
    void altaLiberaAVagaEOQuartoVoltaAFicarDisponivel() {
        Quarto quarto = new Quarto("UTI-01", 2, 1, TipoQuarto.UTI);
        Internacao internacao = internar(paciente("11111111111"), clinicoComExpediente(), quarto);
        assertEquals(SituacaoQuarto.OCUPADO, quarto.situacao());

        internacao.darAlta(LocalDate.now());

        assertEquals(SituacaoQuarto.DISPONIVEL, quarto.situacao());
        assertEquals(0, quarto.ocupacaoAtual());
        assertEquals(LocalDate.now(), internacao.getDataEfetivaAlta());
        internar(paciente("22222222222"), clinicoComExpediente(), quarto);
    }

    @Test
    void naoDaAltaDuasVezesNemAntesDaEntrada() {
        Internacao internacao = internar(paciente("11111111111"), clinicoComExpediente(),
                new Quarto("101", 1, 2, TipoQuarto.APARTAMENTO));

        assertThrows(RegraDeNegocioException.class, () -> internacao.darAlta(LocalDate.now().minusDays(1)));
        internacao.darAlta(LocalDate.now());
        assertThrows(RegraDeNegocioException.class, () -> internacao.darAlta(LocalDate.now()));
    }

    @Test
    void pacienteComInternacaoAtivaNaoPodeSerInternadoEmOutroQuarto() {
        Paciente paciente = paciente("11111111111");
        MedicoClinicoGeral responsavel = clinicoComExpediente();
        internar(paciente, responsavel, new Quarto("101", 1, 2, TipoQuarto.APARTAMENTO));

        assertThrows(RegraDeNegocioException.class,
                () -> internar(paciente, responsavel, new Quarto("102", 1, 2, TipoQuarto.APARTAMENTO)));
    }

    @Test
    void historicoDeInternacoesGuardaDatasEQuartoUsado() {
        Paciente paciente = paciente("11111111111");
        Quarto quarto = new Quarto("101", 1, 2, TipoQuarto.APARTAMENTO);
        Internacao internacao = internar(paciente, clinicoComExpediente(), quarto);
        internacao.darAlta(LocalDate.now());

        assertEquals(1, paciente.getInternacoes().size());
        assertEquals(LocalDate.now(), paciente.getInternacoes().getFirst().getDataEntrada());
        assertEquals(LocalDate.now(), paciente.getInternacoes().getFirst().getDataEfetivaAlta());
        assertEquals(quarto, paciente.getInternacoes().getFirst().getQuarto());
    }

    @Test
    void quartoRecusaAndarForaDoIntervaloECapacidadeAcimaDoTipo() {
        assertThrows(RegraDeNegocioException.class, () -> new Quarto("101", -1, 2, TipoQuarto.APARTAMENTO));
        assertThrows(RegraDeNegocioException.class, () -> new Quarto("101", 100, 2, TipoQuarto.APARTAMENTO));
        assertThrows(RegraDeNegocioException.class, () -> new Quarto("101", 1, 0, TipoQuarto.APARTAMENTO));
        assertThrows(RegraDeNegocioException.class, () -> new Quarto("UTI-01", 1, 2, TipoQuarto.UTI));
        new Quarto("T-00", 0, 1, TipoQuarto.ISOLAMENTO);
        new Quarto("T-99", 99, 6, TipoQuarto.ENFERMARIA);
    }

    // Montagem dos objetos 

    private static ConsultaRotina consultaDeRotina(Paciente paciente, MedicoClinicoGeral medico) {
        return new ConsultaRotina(paciente, medico, proximaSegunda(), LocalTime.of(9, 0), "Revisão geral");
    }

    private static ProcedimentoCirurgico procedimento(Paciente paciente, Cirurgiao cirurgiao,
                                                      LocalTime horario, SalaCirurgica sala) {
        return new ProcedimentoCirurgico(paciente, cirurgiao, proximaSegunda(), horario,
                "Apendicectomia", TipoCirurgia.ELETIVA, sala, null);
    }

    private static Internacao internar(Paciente paciente, ProfissionalSaude responsavel, Quarto quarto) {
        return new Internacao(paciente, responsavel, quarto, LocalDate.now(), LocalDate.now().plusDays(3), null);
    }

    private static MedicoClinicoGeral clinicoComExpediente() {
        MedicoClinicoGeral medico = new MedicoClinicoGeral(
                "Carlos Souza", "31999990000", "carlos@hospital.com", "CRM-MG 100");
        medico.adicionarDisponibilidade(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(18, 0), 30);
        return medico;
    }

    private static MedicoEspecialista especialistaComExpediente(String registro, Especialidade especialidade) {
        MedicoEspecialista medico = new MedicoEspecialista(
                "Ana Lima", "31999991111", "ana@hospital.com", registro, especialidade);
        medico.adicionarDisponibilidade(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(18, 0), 30);
        return medico;
    }

    private static Paciente paciente(String cpf) {
        return new Paciente(
                "Maria Silva", "31999999999", "maria@exemplo.com", cpf,
                LocalDate.of(1990, 1, 1),
                new Endereco("Rua A", "10", null, "Centro", "Belo Horizonte", "MG", "30110000"));
    }

    private static LocalDate proximaSegunda() {
        return LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
    }
}