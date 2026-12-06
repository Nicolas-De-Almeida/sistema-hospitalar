package trabalhoPratico.sistemaHospitalar.util;

import java.util.Comparator;
import java.util.function.Predicate;

import trabalhoPratico.sistemaHospitalar.model.Atendimento;
import trabalhoPratico.sistemaHospitalar.model.AtendimentoEmergencia;

// Prontos para usar com a classe consultas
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

    private CriteriosAtendimento() {
    }

    public static Predicate<Atendimento> doPaciente(Long pacienteId) {
        return atendimento -> atendimento.getPaciente().getId().equals(pacienteId);
    }

    public static Predicate<Atendimento> doProfissional(Long profissionalId) {
        return atendimento -> atendimento.getProfissional() != null
                && atendimento.getProfissional().getId().equals(profissionalId);
    }

    public static Predicate<Atendimento> comSituacao(String situacao) {
        return atendimento -> atendimento.getSituacao().equalsIgnoreCase(situacao.trim());
    }
}