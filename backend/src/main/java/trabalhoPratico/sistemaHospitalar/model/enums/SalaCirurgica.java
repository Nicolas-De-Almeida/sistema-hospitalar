package trabalhoPratico.sistemaHospitalar.model.enums;

public enum SalaCirurgica {
    SALA_1("Sala 1"),
    SALA_2("Sala 2"),
    SALA_3("Sala 3"),
    SALA_4("Sala 4");

    private final String descricao;

    SalaCirurgica(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}