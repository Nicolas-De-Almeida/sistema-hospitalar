package trabalhoPratico.sistemaHospitalar.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import trabalhoPratico.sistemaHospitalar.model.Atendimento;
import trabalhoPratico.sistemaHospitalar.model.AtendimentoEmergencia;
import trabalhoPratico.sistemaHospitalar.model.ConsultaEspecializada;
import trabalhoPratico.sistemaHospitalar.model.ConsultaRotina;
import trabalhoPratico.sistemaHospitalar.model.ProcedimentoCirurgico;

public record AtendimentoResponse(
        Long id,
        String modalidade,
        Long pacienteId,
        String pacienteNome,
        Long profissionalId,
        String profissionalNome,
        LocalDate data,
        LocalTime horario,
        String situacao) {

    public static AtendimentoResponse de(Atendimento atendimento) {
        boolean semProfissional = atendimento.getProfissional() == null;
        return new AtendimentoResponse(
                atendimento.getId(),
                nomeDaModalidade(atendimento),
                atendimento.getPaciente().getId(),
                atendimento.getPaciente().getNome(),
                semProfissional ? null : atendimento.getProfissional().getId(),
                semProfissional ? null : atendimento.getProfissional().getNome(),
                atendimento.getData(),
                atendimento.getHorario(),
                atendimento.getSituacao());
    }

    private static String nomeDaModalidade(Atendimento atendimento) {
        return switch (atendimento) {
            case ConsultaRotina consulta -> "Consulta de rotina";
            case ConsultaEspecializada consulta -> "Consulta especializada";
            case AtendimentoEmergencia emergencia -> "Emergência";
            case ProcedimentoCirurgico procedimento -> "Procedimento cirúrgico";
            default -> "Atendimento";
        };
    }
}