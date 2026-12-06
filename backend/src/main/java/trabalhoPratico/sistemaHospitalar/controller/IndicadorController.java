package trabalhoPratico.sistemaHospitalar.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import trabalhoPratico.sistemaHospitalar.dto.ConsultasRealizadasResponse;
import trabalhoPratico.sistemaHospitalar.dto.ContagemResponse;
import trabalhoPratico.sistemaHospitalar.dto.QuartosIndicadorResponse;
import trabalhoPratico.sistemaHospitalar.service.IndicadorService;

@RestController
@RequestMapping("/api/indicadores")
public class IndicadorController {

    private final IndicadorService indicadorService;

    public IndicadorController(IndicadorService indicadorService) {
        this.indicadorService = indicadorService;
    }

    @GetMapping("/consultas-realizadas")
    public ResponseEntity<ConsultasRealizadasResponse> consultasRealizadas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.ok(indicadorService.consultasRealizadas(inicio, fim));
    }

    @GetMapping("/atendimentos-por-modalidade")
    public ResponseEntity<List<ContagemResponse>> atendimentosPorModalidade() {
        return ResponseEntity.ok(indicadorService.atendimentosPorModalidade());
    }

    @GetMapping("/atendimentos-por-profissional")
    public ResponseEntity<List<ContagemResponse>> atendimentosPorProfissional() {
        return ResponseEntity.ok(indicadorService.atendimentosPorProfissional());
    }

    @GetMapping("/quartos")
    public ResponseEntity<QuartosIndicadorResponse> quartos() {
        return ResponseEntity.ok(indicadorService.quartos());
    }
}