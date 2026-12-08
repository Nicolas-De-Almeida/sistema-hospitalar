package trabalhoPratico.sistemaHospitalar.service;

import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Comparator;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import trabalhoPratico.sistemaHospitalar.dto.DisponibilidadeRequest;
import trabalhoPratico.sistemaHospitalar.dto.DisponibilidadeResponse;
import trabalhoPratico.sistemaHospitalar.dto.ProfissionalRequest;
import trabalhoPratico.sistemaHospitalar.dto.ProfissionalResponse;
import trabalhoPratico.sistemaHospitalar.dto.StatusProfissionalRequest;
import trabalhoPratico.sistemaHospitalar.exception.ConflitoException;
import trabalhoPratico.sistemaHospitalar.exception.RecursoNaoEncontradoException;
import trabalhoPratico.sistemaHospitalar.exception.RegraDeNegocioException;
import trabalhoPratico.sistemaHospitalar.model.Cirurgiao;
import trabalhoPratico.sistemaHospitalar.model.DisponibilidadeAtendimento;
import trabalhoPratico.sistemaHospitalar.model.MedicoClinicoGeral;
import trabalhoPratico.sistemaHospitalar.model.MedicoEspecialista;
import trabalhoPratico.sistemaHospitalar.model.ProfissionalSaude;
import trabalhoPratico.sistemaHospitalar.model.enums.CategoriaProfissional;
import trabalhoPratico.sistemaHospitalar.model.enums.Especialidade;
import trabalhoPratico.sistemaHospitalar.repository.DisponibilidadeAtendimentoRepository;
import trabalhoPratico.sistemaHospitalar.repository.ProfissionalSaudeRepository;
import trabalhoPratico.sistemaHospitalar.dto.ProcedimentoCirurgicoResponse;
import trabalhoPratico.sistemaHospitalar.exception.ProfissionalIncompativelException;
import trabalhoPratico.sistemaHospitalar.model.ProcedimentoCirurgico;
import trabalhoPratico.sistemaHospitalar.util.Consultas;

@Service
public class ProfissionalService {
    // Formato do registro: CRM, UF e número (aceita "CRM-MG 123", "crm/mg 123", "CRM MG 123")
    private static final Pattern PADRAO_REGISTRO = Pattern.compile("^CRM[\\s/-]*([A-Z]{2})[\\s/-]*(\\d{1,7})$");
    private static final Set<String> UFS_VALIDAS = Set.of(
            "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS", "MG", "PA",
            "PB", "PR", "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO");

    private final ProfissionalSaudeRepository profissionalRepository;
    private final DisponibilidadeAtendimentoRepository disponibilidadeRepository;

    public ProfissionalService(
            ProfissionalSaudeRepository profissionalRepository,
            DisponibilidadeAtendimentoRepository disponibilidadeRepository) {
        this.profissionalRepository = profissionalRepository;
        this.disponibilidadeRepository = disponibilidadeRepository;
    }

    @Transactional
    public ProfissionalResponse cadastrar(ProfissionalRequest request) {
        String registro = normalizarRegistro(request.registroProfissional());
        validarRegistroDisponivel(registro, null);
        ProfissionalSaude profissional = criarProfissional(request, registro);
        return ProfissionalResponse.de(profissionalRepository.saveAndFlush(profissional));
    }

    @Transactional(readOnly = true)
    public List<ProfissionalResponse> listar(Especialidade especialidade) {
        List<ProfissionalSaude> profissionais = especialidade == null
                ? profissionalRepository.findAll()
                : profissionalRepository.findByEspecialidade(especialidade);
        return profissionais.stream().map(ProfissionalResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<ProfissionalResponse> listarDisponiveis(Especialidade especialidade, LocalDate data, LocalTime horario) {
        return profissionalRepository.findByEspecialidade(especialidade).stream()
                .filter(profissional -> profissional.disponivelEm(data, horario))
                .map(ProfissionalResponse::de)
                .toList();
    }
    @Transactional(readOnly = true)
    public ProfissionalResponse buscarPorId(Long id) {
        return ProfissionalResponse.de(buscarEntidade(id));
    }

    // Procedimentos já concluídos pelo cirurgião (data, paciente e descrição), do mais antigo para o mais recente
    @Transactional(readOnly = true)
    public List<ProcedimentoCirurgicoResponse> listarProcedimentosRealizados(Long id) {
        if (!(buscarEntidade(id) instanceof Cirurgiao cirurgiao)) {
            throw new ProfissionalIncompativelException("Somente cirurgiões realizam procedimentos cirúrgicos.");
        }
        List<ProcedimentoCirurgico> realizados = Consultas.ordenar(
                cirurgiao.getProcedimentosRealizados(),
                Comparator.comparing(ProcedimentoCirurgico::getDataEfetiva)
                        .thenComparing(ProcedimentoCirurgico::getHorarioEfetivo));
        return Consultas.transformar(realizados, ProcedimentoCirurgicoResponse::de);
    }

    @Transactional
    public ProfissionalResponse atualizar(Long id, ProfissionalRequest request) {
        ProfissionalSaude profissional = buscarEntidade(id);
        validarCategoria(profissional, request.categoria());

        String registro = normalizarRegistro(request.registroProfissional());
        validarRegistroDisponivel(registro, id);
        profissional.setNome(request.nome());
        profissional.setTelefone(request.telefone());
        profissional.setEmail(request.email());
        profissional.setRegistroProfissional(registro);

        if (profissional instanceof MedicoEspecialista especialista) {
            especialista.setEspecialidade(request.especialidade());
        } else if (profissional instanceof Cirurgiao cirurgiao) {
            cirurgiao.setAreaCirurgica(request.areaCirurgica());
        }

        return ProfissionalResponse.de(profissionalRepository.saveAndFlush(profissional));
    }

    @Transactional
    public ProfissionalResponse alterarStatus(Long id, StatusProfissionalRequest request) {
        ProfissionalSaude profissional = buscarEntidade(id);
        profissional.setAtivo(request.ativo());
        return ProfissionalResponse.de(profissionalRepository.saveAndFlush(profissional));
    }

    // Regra: o histórico não pode ser perdido. Só dá para excluir quem nunca teve atendimento nem internação.
    // Para quem tem algo, o caminho é desativar.
    @Transactional
    public void excluir(Long id) {
        ProfissionalSaude profissional = buscarEntidade(id);
        if (!profissional.getAtendimentos().isEmpty() || profissionalRepository.possuiInternacoes(id)) {
            throw new ConflitoException(
                    "Não é possível excluir um profissional que já possui atendimentos ou internações registrados. Desative-o em vez de excluir.");
        }
        profissionalRepository.delete(profissional);
    }

    @Transactional
    public DisponibilidadeResponse adicionarDisponibilidade(Long id, DisponibilidadeRequest request) {
        ProfissionalSaude profissional = buscarEntidade(id);
        DisponibilidadeAtendimento disponibilidade = profissional.adicionarDisponibilidade(
                request.diaSemana(), request.horaInicio(), request.horaFim(), request.duracaoConsultaMin());
        DisponibilidadeAtendimento disponibilidadeSalva = disponibilidadeRepository.saveAndFlush(disponibilidade);
        return DisponibilidadeResponse.de(disponibilidadeSalva);
    }

    @Transactional
    public void removerDisponibilidade(Long id, Long disponibilidadeId) {
        ProfissionalSaude profissional = buscarEntidade(id);
        DisponibilidadeAtendimento disponibilidade = profissional.getDisponibilidades().stream()
                .filter(item -> disponibilidadeId.equals(item.getId()))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Disponibilidade não encontrada para o profissional informado."));
        profissional.removerDisponibilidade(disponibilidade);
        profissionalRepository.saveAndFlush(profissional);
    }

    private ProfissionalSaude buscarEntidade(Long id) {
        return profissionalRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Profissional não encontrado: " + id + "."));
    }

    private ProfissionalSaude criarProfissional(ProfissionalRequest request, String registro) {
        return switch (request.categoria()) {
            case CLINICO_GERAL -> new MedicoClinicoGeral(
                    request.nome(), request.telefone(), request.email(), registro);
            case ESPECIALISTA -> new MedicoEspecialista(
                    request.nome(), request.telefone(), request.email(), registro, request.especialidade());
            case CIRURGIAO -> new Cirurgiao(
                    request.nome(), request.telefone(), request.email(), registro, request.areaCirurgica());
        };
    }

    private void validarCategoria(ProfissionalSaude profissional, CategoriaProfissional categoriaSolicitada) {
        boolean corresponde = switch (categoriaSolicitada) {
            case CLINICO_GERAL -> profissional instanceof MedicoClinicoGeral;
            case ESPECIALISTA -> profissional instanceof MedicoEspecialista;
            case CIRURGIAO -> profissional instanceof Cirurgiao;
        };
        if (!corresponde) {
            throw new RegraDeNegocioException("Não é permitido alterar a categoria de um profissional cadastrado.");
        }
    }

    private void validarRegistroDisponivel(String registro, Long idAtual) {
        boolean duplicado = idAtual == null
                ? profissionalRepository.existsByRegistroProfissional(registro)
                : profissionalRepository.existsByRegistroProfissionalAndIdNot(registro, idAtual);
        if (duplicado) {
            throw new ConflitoException("Já existe um profissional cadastrado com este registro profissional.");
        }
    }

    // Devolve o registro no formato padrão (CRM-MG 12345) ou recusa se não seguir o formato
    private static String normalizarRegistro(String registro) {
        Matcher partes = PADRAO_REGISTRO.matcher(registro.trim().toUpperCase());
        if (!partes.matches() || !UFS_VALIDAS.contains(partes.group(1))) {
            throw new RegraDeNegocioException(
                    "Registro profissional inválido. Use o formato CRM-UF número, por exemplo: CRM-MG 12345.");
        }
        return "CRM-" + partes.group(1) + " " + partes.group(2);
    }

}
