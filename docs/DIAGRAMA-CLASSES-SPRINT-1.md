# Diagrama de Classes — Sprint 1

O diagrama representa a modelagem inicial do domínio concebida na Sprint 1 do projeto.
As camadas de infraestrutura e persistência ainda não faziam parte desta etapa, e o
modelo concentrava-se nas entidades centrais de atendimento, internação e projeção de
histórico médico (`HistoricoMedico`).

```mermaid
classDiagram
direction TB

class Pessoa {
  <<abstract>>
  -id : Long
  -nome : String
  -telefone : String
  -email : String
}

class Paciente {
  -cpf : String
  -dataNascimento : LocalDate
  +idade() int
}

class Endereco {
  <<value object>>
  -logradouro : String
  -numero : String
  -complemento : String
  -bairro : String
  -cidade : String
  -uf : String
  -cep : String
}

class ProfissionalSaude {
  -registroProfissional : String
  -especialidade : Especialidade
  -ativo : boolean
  +disponivelEm(data : LocalDate, hora : LocalTime) boolean
}

class DisponibilidadeAtendimento {
  -id : Long
  -diaSemana : DayOfWeek
  -horaInicio : LocalTime
  -horaFim : LocalTime
  -duracaoConsultaMin : int
}

class Atendimento {
  <<abstract>>
  -id : Long
  -observacoes : String
  -criadoEm : LocalDateTime
}

class Consulta {
  -data : LocalDate
  -horario : LocalTime
  -motivo : String
  -status : StatusConsulta
  +cancelar() void
  +remarcar(data : LocalDate, horario : LocalTime) void
  +realizar(obs : String) void
  +registrarFalta() void
}

class RegistroClinico {
  -id : Long
  -tipo : TipoRegistro
  -dataHora : LocalDateTime
  -descricao : String
}

class Internacao {
  -id : Long
  -dataEntrada : LocalDate
  -dataPrevistaAlta : LocalDate
  -dataEfetivaAlta : LocalDate
  -status : StatusInternacao
  +darAlta(data : LocalDate) void
}

class Quarto {
  -id : Long
  -numero : String
  -andar : int
  -capacidadeMaxima : int
  +ocupacaoAtual() int
  +temVaga() boolean
  +situacao() SituacaoQuarto
}

class HistoricoMedico {
  <<DTO>>
  -paciente : Paciente
  -consultas : List~Consulta~
  -internacoes : List~Internacao~
  -registros : List~RegistroClinico~
  +getPaciente() Paciente
  +getConsultas() List~Consulta~
  +getInternacoes() List~Internacao~
  +getRegistros() List~RegistroClinico~
}

class Especialidade {
  <<enumeration>>
  CLINICO_GERAL
  CARDIOLOGIA
  PEDIATRIA
  ORTOPEDIA
  OUTRA
}

class StatusConsulta {
  <<enumeration>>
  AGENDADA
  REALIZADA
  CANCELADA
  FALTOU
}

class TipoRegistro {
  <<enumeration>>
  EVOLUCAO
  DIAGNOSTICO
  PRESCRICAO
  OBSERVACAO
}

class StatusInternacao {
  <<enumeration>>
  ATIVA
  ENCERRADA
}

class SituacaoQuarto {
  <<enumeration>>
  DISPONIVEL
  OCUPADO
}

Pessoa <|-- Paciente
Pessoa <|-- ProfissionalSaude

Atendimento <|-- Consulta
Atendimento <|-- Internacao

Paciente "1" *-- "1" Endereco
Paciente "1" <-- "0..*" Atendimento
ProfissionalSaude "1" <-- "0..*" Atendimento
ProfissionalSaude "1" *-- "0..*" DisponibilidadeAtendimento
Atendimento "1" *-- "0..*" RegistroClinico

Internacao "0..*" --> "1" Quarto

ProfissionalSaude --> Especialidade
Consulta --> StatusConsulta
RegistroClinico --> TipoRegistro
Internacao --> StatusInternacao
Quarto ..> SituacaoQuarto

HistoricoMedico ..> Paciente
HistoricoMedico ..> Consulta
HistoricoMedico ..> Internacao
HistoricoMedico ..> RegistroClinico
```

> **Nota:** diagrama histórico da Sprint 1. Aqui `Internacao` ainda era um tipo de atendimento e os status de consulta tinham outros nomes (`REALIZADA`, `FALTOU`). O modelo final está em [DIAGRAMA-CLASSES-SPRINT-3.md](DIAGRAMA-CLASSES-SPRINT-3.md).