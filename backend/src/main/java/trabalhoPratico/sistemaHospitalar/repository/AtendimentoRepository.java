package trabalhoPratico.sistemaHospitalar.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import trabalhoPratico.sistemaHospitalar.model.Atendimento;

public interface AtendimentoRepository extends JpaRepository<Atendimento, Long> {
    
}