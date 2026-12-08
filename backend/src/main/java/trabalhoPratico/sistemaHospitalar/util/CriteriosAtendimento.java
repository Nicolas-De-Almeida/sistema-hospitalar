package trabalhoPratico.sistemaHospitalar.util;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.function.Predicate;
import java.text.Normalizer;

import trabalhoPratico.sistemaHospitalar.model.Atendimento;
import trabalhoPratico.sistemaHospitalar.model.AtendimentoEmergencia;
import trabalhoPratico.sistemaHospitalar.model.Consulta;
import trabalhoPratico.sistemaHospitalar.model.enums.StatusConsulta;

public final class CriteriosAtendimento {

    public static final Comparator<Atendimento> MAIS_RECENTE_PRIMEIRO = Comparator
            .comparing(Atendimento::getData)
            .thenComparing(Atendimento::getHorario)
            .reversed();

    // Maior prioridade primeiro e ai em caso de empate, quem chegou antes
    public static final Comparator<AtendimentoEmergencia> PRIORIDADE_E_CHEGADA = Comparator
            .comparingInt((AtendimentoEmergencia item) -> item.getPrioridade().getNivel())
            .reversed()
            .thenComparing(AtendimentoEmergencia::getCriadoEm);

    public static final Predicate<Atendimento> COM_PROFISSIONAL = atendimento -> atendimento.getProfissional() != null;

    private CriteriosAtendimento() {
    }

    public static Predicate<Atendimento> doPaciente(Long pacienteId) {
        return atendimento -> atendimento.getPaciente().getId().equals(pacienteId);
    }

    public static Predicate<Atendimento> doProfissional(Long profissionalId) {
        return atendimento -> atendimento.getProfissional() != null
                && atendimento.getProfissional().getId().equals(profissionalId);
    }

    // Consulta concluída com data
    public static Predicate<Consulta> consultaRealizadaNoPeriodo(LocalDate inicio, LocalDate fim) {
        return consulta -> consulta.getStatus() == StatusConsulta.CONCLUIDA
                && !consulta.getData().isBefore(inicio)
                && !consulta.getData().isAfter(fim);
    }

    public static Predicate<Atendimento> comSituacao(String situacao) {
        String procurada = normalizarSituacao(situacao);
        return atendimento -> normalizarSituacao(atendimento.getSituacao()).equals(procurada);
    }

    private static String normalizarSituacao(String texto) {
        String semAcentos = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcentos.toLowerCase().replaceAll("[ao]\\b", "");
    }

}