package trabalhoPratico.sistemaHospitalar.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import org.junit.jupiter.api.Test;

import trabalhoPratico.sistemaHospitalar.model.Atendimento;
import trabalhoPratico.sistemaHospitalar.model.AtendimentoEmergencia;
import trabalhoPratico.sistemaHospitalar.model.ConsultaRotina;
import trabalhoPratico.sistemaHospitalar.model.Endereco;
import trabalhoPratico.sistemaHospitalar.model.MedicoClinicoGeral;
import trabalhoPratico.sistemaHospitalar.model.Paciente;
import trabalhoPratico.sistemaHospitalar.model.enums.PrioridadeEmergencia;

class CriteriosAtendimentoTest {

    // Consulta concluída, consulta agendada, emergência concluída e emergência aguardando
    private final List<Atendimento> atendimentos = montarAtendimentos();

    @Test
    void situacaoIgnoraGeneroDaPalavra() {
        assertEquals(2, Consultas.contar(atendimentos, CriteriosAtendimento.comSituacao("Concluída")));
        assertEquals(2, Consultas.contar(atendimentos, CriteriosAtendimento.comSituacao("Concluído")));
    }

    @Test
    void situacaoIgnoraMaiusculasEAcentos() {
        assertEquals(2, Consultas.contar(atendimentos, CriteriosAtendimento.comSituacao("  CONCLUIDA ")));
        assertEquals(1, Consultas.contar(atendimentos, CriteriosAtendimento.comSituacao("aguardando avaliacao")));
    }

    @Test
    void situacaoDiferenteNaoEncontraNada() {
        assertEquals(0, Consultas.contar(atendimentos, CriteriosAtendimento.comSituacao("Cancelada")));
        assertEquals(1, Consultas.contar(atendimentos, CriteriosAtendimento.comSituacao("Agendada")));
    }

    @Test
    void situacaoNoMasculinoEncontraConsultaAgendada() {
        List<Atendimento> agendados = Consultas.filtrar(atendimentos, CriteriosAtendimento.comSituacao("Agendado"));

        assertEquals(1, agendados.size());
        assertTrue(agendados.getFirst() instanceof ConsultaRotina);
    }

    private static List<Atendimento> montarAtendimentos() {
        MedicoClinicoGeral medico = new MedicoClinicoGeral(
                "Carlos Souza", "31999990000", "carlos@hospital.com", "CRM-MG 100");
        medico.adicionarDisponibilidade(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(18, 0), 30);
        LocalDate segunda = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        ConsultaRotina concluida = new ConsultaRotina(paciente("11111111111"), medico, segunda, LocalTime.of(9, 0), "Revisão");
        concluida.confirmar();
        concluida.iniciar();
        concluida.concluir(null);
        ConsultaRotina agendada = new ConsultaRotina(paciente("22222222222"), medico, segunda, LocalTime.of(10, 0), "Revisão");

        AtendimentoEmergencia emergenciaConcluida = new AtendimentoEmergencia(
                paciente("33333333333"), PrioridadeEmergencia.ALTA, "Falta de ar");
        emergenciaConcluida.iniciarAvaliacao(medico);
        emergenciaConcluida.concluir(null);
        AtendimentoEmergencia aguardando = new AtendimentoEmergencia(
                paciente("44444444444"), PrioridadeEmergencia.BAIXA, "Dor leve");

        return List.of(concluida, agendada, emergenciaConcluida, aguardando);
    }

    private static Paciente paciente(String cpf) {
        return new Paciente(
                "Maria Silva", "31999999999", "maria@exemplo.com", cpf,
                LocalDate.of(1990, 1, 1),
                new Endereco("Rua A", "10", null, "Centro", "Belo Horizonte", "MG", "30110000"));
    }
}