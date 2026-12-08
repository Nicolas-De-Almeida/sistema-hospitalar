package trabalhoPratico.sistemaHospitalar.model.enums;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import static trabalhoPratico.sistemaHospitalar.model.enums.StatusConsulta.AGENDADA;
import static trabalhoPratico.sistemaHospitalar.model.enums.StatusConsulta.CANCELADA;
import static trabalhoPratico.sistemaHospitalar.model.enums.StatusConsulta.CONCLUIDA;
import static trabalhoPratico.sistemaHospitalar.model.enums.StatusConsulta.CONFIRMADA;
import static trabalhoPratico.sistemaHospitalar.model.enums.StatusConsulta.EM_ATENDIMENTO;
import static trabalhoPratico.sistemaHospitalar.model.enums.StatusConsulta.NAO_COMPARECEU;

class StatusConsultaTest {

    @Test
    void consultaAgendadaPodeSerConfirmadaCanceladaOuMarcadaComoFalta() {
        assertEquals(EnumSet.of(CONFIRMADA, CANCELADA, NAO_COMPARECEU), destinosPermitidos(AGENDADA));
    }

    @Test
    void consultaConfirmadaPodeSerIniciadaCanceladaOuMarcadaComoFalta() {
        assertEquals(EnumSet.of(EM_ATENDIMENTO, CANCELADA, NAO_COMPARECEU), destinosPermitidos(CONFIRMADA));
    }

    @Test
    void consultaEmAtendimentoSoPodeSerConcluida() {
        assertEquals(EnumSet.of(CONCLUIDA), destinosPermitidos(EM_ATENDIMENTO));
    }

    @Test
    void situacoesFinaisNaoMudamMais() {
        for (StatusConsulta situacaoFinal : EnumSet.of(CONCLUIDA, CANCELADA, NAO_COMPARECEU)) {
            assertTrue(situacaoFinal.isFinal());
            assertTrue(destinosPermitidos(situacaoFinal).isEmpty(), situacaoFinal + " não deveria ter destino");
        }
    }

    @Test
    void situacoesEmAndamentoNaoSaoFinais() {
        assertFalse(AGENDADA.isFinal());
        assertFalse(CONFIRMADA.isFinal());
        assertFalse(EM_ATENDIMENTO.isFinal());
    }

    @Test
    void nenhumaSituacaoVoltaParaAgendada() {
        for (StatusConsulta origem : StatusConsulta.values()) {
            assertFalse(origem.podeIrPara(AGENDADA), origem + " não pode voltar para Agendada");
        }
    }

    @Test
    void nenhumaSituacaoVaiParaElaMesma() {
        for (StatusConsulta status : StatusConsulta.values()) {
            assertFalse(status.podeIrPara(status));
        }
    }

    private static Set<StatusConsulta> destinosPermitidos(StatusConsulta origem) {
        return Arrays.stream(StatusConsulta.values())
                .filter(origem::podeIrPara)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(StatusConsulta.class)));
    }
}