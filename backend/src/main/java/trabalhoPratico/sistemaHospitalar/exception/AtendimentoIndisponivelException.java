package trabalhoPratico.sistemaHospitalar.exception;

// Lançada quando o atendimento não pode acontecer por falta de disponibilidade (profissional ocupado, fora do expediente, inativo ou paciente já ocupado).
// Herda de RegraDeNegocioException.
public class AtendimentoIndisponivelException extends RegraDeNegocioException {

    public AtendimentoIndisponivelException(String mensagem) {
        super(mensagem);
    }
}