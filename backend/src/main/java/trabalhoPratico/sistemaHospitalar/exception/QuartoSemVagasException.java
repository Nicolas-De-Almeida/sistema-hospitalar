package trabalhoPratico.sistemaHospitalar.exception;

// Lançada quando o quarto não tem vaga para receber mais um paciente.
// Herda de RegraDeNegocioException
public class QuartoSemVagasException extends RegraDeNegocioException {

    public QuartoSemVagasException(String mensagem) {
        super(mensagem);
    }
}