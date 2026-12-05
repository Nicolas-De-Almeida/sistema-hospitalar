package trabalhoPratico.sistemaHospitalar.exception;

// Lançada quando o profissional não tem a categoria ou a especialidade exigida pelo atendimento
// Herda de RegraDeNegocioException
public class ProfissionalIncompativelException extends RegraDeNegocioException {

    public ProfissionalIncompativelException(String mensagem) {
        super(mensagem);
    }
}