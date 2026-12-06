package trabalhoPratico.sistemaHospitalar.service;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import trabalhoPratico.sistemaHospitalar.dto.AtendimentoResponse;
import trabalhoPratico.sistemaHospitalar.dto.ConsultasRealizadasResponse;
import trabalhoPratico.sistemaHospitalar.dto.ContagemResponse;
import trabalhoPratico.sistemaHospitalar.dto.QuartosIndicadorResponse;
import trabalhoPratico.sistemaHospitalar.exception.RegraDeNegocioException;
import trabalhoPratico.sistemaHospitalar.model.Atendimento;
import trabalhoPratico.sistemaHospitalar.model.Quarto;
import trabalhoPratico.sistemaHospitalar.repository.AtendimentoRepository;
import trabalhoPratico.sistemaHospitalar.repository.ConsultaRepository;
import trabalhoPratico.sistemaHospitalar.repository.QuartoRepository;
import trabalhoPratico.sistemaHospitalar.util.Consultas;
import trabalhoPratico.sistemaHospitalar.util.CriteriosAtendimento;

@Service
public class IndicadorService {

    private final AtendimentoRepository atendimentoRepository;
    private final ConsultaRepository consultaRepository;
    private final QuartoRepository quartoRepository;

    public IndicadorService(
            AtendimentoRepository atendimentoRepository,
            ConsultaRepository consultaRepository,
            QuartoRepository quartoRepository) {
        this.atendimentoRepository = atendimentoRepository;
        this.consultaRepository = consultaRepository;
        this.quartoRepository = quartoRepository;
    }

    // Consultas concluídas cuja data está dentro do período
    @Transactional(readOnly = true)
    public ConsultasRealizadasResponse consultasRealizadas(LocalDate inicio, LocalDate fim) {
        if (fim.isBefore(inicio)) {
            throw new RegraDeNegocioException("A data final não pode ser anterior à data inicial.");
        }
        long total = Consultas.contar(
                consultaRepository.findAll(),
                CriteriosAtendimento.consultaRealizadaNoPeriodo(inicio, fim));
        return new ConsultasRealizadasResponse(inicio, fim, total);
    }

    @Transactional(readOnly = true)
    public List<ContagemResponse> atendimentosPorModalidade() {
        return contagens(atendimentoRepository.findAll(), AtendimentoResponse::nomeDaModalidade);
    }

    // Emergências que ainda aguardam avaliação não têm profissional, então ficam de fora
    @Transactional(readOnly = true)
    public List<ContagemResponse> atendimentosPorProfissional() {
        List<Atendimento> comProfissional = Consultas.filtrar(
                atendimentoRepository.findAll(), CriteriosAtendimento.COM_PROFISSIONAL);
        return contagens(comProfissional, atendimento -> atendimento.getProfissional().getNome());
    }

    @Transactional(readOnly = true)
    public QuartosIndicadorResponse quartos() {
        List<Quarto> quartos = quartoRepository.findAll();
        Predicate<Quarto> comVaga = Quarto::temVaga;
        long disponiveis = Consultas.contar(quartos, comVaga);
        long ocupados = Consultas.contar(quartos, comVaga.negate());
        return new QuartosIndicadorResponse(quartos.size(), disponiveis, ocupados);
    }

    private static <T> List<ContagemResponse> contagens(Collection<T> itens, Function<T, String> chave) {
        List<ContagemResponse> contagens = Consultas.transformar(
                Consultas.contarPor(itens, chave).entrySet(),
                entrada -> new ContagemResponse(entrada.getKey(), entrada.getValue()));
        return Consultas.ordenar(contagens, Comparator.comparingLong(ContagemResponse::total).reversed());
    }
}