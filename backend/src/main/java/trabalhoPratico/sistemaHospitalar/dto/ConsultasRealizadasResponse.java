package trabalhoPratico.sistemaHospitalar.dto;

import java.time.LocalDate;

public record ConsultasRealizadasResponse(LocalDate inicio, LocalDate fim, long total) {


    
}