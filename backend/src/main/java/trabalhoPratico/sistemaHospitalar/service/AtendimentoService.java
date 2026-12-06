package trabalhoPratico.sistemaHospitalar.service;

import java.util.List;
import java.util.function.Predicate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import trabalhoPratico.sistemaHospitalar.dto.AtendimentoResponse;
import trabalhoPratico.sistemaHospitalar.exception.RecursoNaoEncontradoException;
import trabalhoPratico.sistemaHospitalar.model.Atendimento;
import trabalhoPratico.sistemaHospitalar.repository.AtendimentoRepository;
import trabalhoPratico.sistemaHospitalar.repository.PacienteRepository;
import trabalhoPratico.sistemaHospitalar.repository.ProfissionalSaudeRepository;
import trabalhoPratico.sistemaHospitalar.util.Consultas;
import trabalhoPratico.sistemaHospitalar.util.CriteriosAtendimento;

@Service
public class AtendimentoService {

    private final AtendimentoRepository atendimentoRepository;
    private final PacienteRepository pacienteRepository;
    private final ProfissionalSaudeRepository profissionalRepository;

    public AtendimentoService(
            AtendimentoRepository atendimentoRepository,
            PacienteRepository pacienteRepository,
            ProfissionalSaudeRepository profissionalRepository) {
        this.atendimentoRepository = atendimentoRepository;
        this.pacienteRepository = pacienteRepository;
        this.profissionalRepository = profissionalRepository;
    }

    // Todos os parametros são opcionais e, quando varios vem juntos, valem ao mesmo tempo
    @Transactional(readOnly = true)
    public List<AtendimentoResponse> listar(Long pacienteId, Long profissionalId, String situacao) {
        Predicate<Atendimento> criterio = atendimento -> true;

        if (pacienteId != null) {
            exigirPaciente(pacienteId);
            criterio = criterio.and(CriteriosAtendimento.doPaciente(pacienteId));
        }
        if (profissionalId != null) {
            exigirProfissional(profissionalId);
            criterio = criterio.and(CriteriosAtendimento.doProfissional(profissionalId));
        }
        if (situacao != null && !situacao.isBlank()) {
            criterio = criterio.and(CriteriosAtendimento.comSituacao(situacao));
        }

        List<Atendimento> filtrados = Consultas.filtrar(atendimentoRepository.findAll(), criterio);
        List<Atendimento> ordenados = Consultas.ordenar(filtrados, CriteriosAtendimento.MAIS_RECENTE_PRIMEIRO);
        return Consultas.transformar(ordenados, AtendimentoResponse::de);
    }

    private void exigirPaciente(Long id) {
        if (!pacienteRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Paciente não encontrado: " + id + ".");
        }
    }

    private void exigirProfissional(Long id) {
        if (!profissionalRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Profissional não encontrado: " + id + ".");
        }
    }
}