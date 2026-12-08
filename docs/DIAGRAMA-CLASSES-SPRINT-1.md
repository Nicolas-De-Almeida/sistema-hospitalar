# Diagrama de Classes — Sprint 1

O diagrama representa a modelagem inicial do domínio concebida na Sprint 1 do projeto.
As camadas de infraestrutura e persistência ainda não faziam parte desta etapa, e o
modelo concentrava-se nas entidades centrais de atendimento, internação e projeção de
histórico médico (`HistoricoMedico`).

```mermaid
classDiagram
direction LR

class Pessoa {
  <<abstract>>
  -Long id
  -String nome
  -String telefone
  -String email
}

class Paciente {
  -String cpf
  -LocalDate dataNascimento
  +idade() int
}

class Endereco {
  <<value object>>
  -String logradouro
  -String numero
  -String complemento
  -String bairro
  -String cidade
  -String uf
  -String cep
}

class ProfissionalSaude {
  -String registroProfissional
  -boolean ativo
  +disponivelEm(data, hora) boolean
}

class DisponibilidadeAtendimento {
  -Long id
  -DayOfWeek diaSemana
  -LocalTime horaInicio
  -LocalTime horaFim
  -int duracaoConsultaMin
}

class Atendimento {
  <<abstract>>
  -Long id
  -String observacoes
  -LocalDateTime criadoEm
}

class Consulta {
  -LocalDate data
  -LocalTime horario
  -String motivo
  +cancelar() void
  +remarcar(data, horario) void
  +realizar(obs) void
  +registrarFalta() void
}

class RegistroClinico {
  -Long id
  -LocalDateTime dataHora
  -String descricao
}

class Internacao {
  -Long id
  -LocalDate dataEntrada
  -LocalDate dataPrevistaAlta
  -LocalDate dataEfetivaAlta
  +darAlta(data) void
}

class Quarto {
  -Long id
  -String numero
  -int andar
  -int capacidadeMaxima
  +ocupacaoAtual() int
  +temVaga() boolean
  +situacao() SituacaoQuarto
}

class HistoricoMedico {
  <<DTO>>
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
Paciente "1" <-- "0..*" Atendimento : paciente
ProfissionalSaude "1" <-- "0..*" Atendimento : responsavel
ProfissionalSaude "1" *-- "0..*" DisponibilidadeAtendimento
Atendimento "1" *-- "0..*" RegistroClinico

Internacao "0..*" --> "1" Quarto

ProfissionalSaude --> Especialidade : especialidade
Consulta --> StatusConsulta : status
RegistroClinico --> TipoRegistro : tipo
Internacao --> StatusInternacao : status
Quarto ..> SituacaoQuarto : calcula

HistoricoMedico --> "1" Paciente : paciente
HistoricoMedico --> "0..*" Consulta : consultas
HistoricoMedico --> "0..*" Internacao : internacoes
HistoricoMedico --> "0..*" RegistroClinico : registros