# Diagrama de Classes — Sprint 2

O diagrama representa o modelo de domínio implementado no backend durante a Sprint 2.
As camadas de API (`Controller`, `Service`, `Repository` e DTOs) não aparecem porque não
fazem parte do modelo de domínio.

```mermaid
classDiagram
direction TB

class Pessoa {
  <<abstract>>
  -id : Long
  -nome : String
  -telefone : String
  -email : String
  +setNome(nome : String) void
  +setTelefone(telefone : String) void
  +setEmail(email : String) void
}

class Paciente {
  -cpf : String
  -dataNascimento : LocalDate
  -endereco : Endereco
  +idade() int
  +possuiInternacaoAtiva() boolean
  +getConsultas() List~Consulta~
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
  <<abstract>>
  -registroProfissional : String
  -especialidade : Especialidade
  -ativo : boolean
  +temExpedienteEm(data : LocalDate, hora : LocalTime) boolean
  +temConflitoEm(data : LocalDate, hora : LocalTime, ignorar : Atendimento) boolean
  +disponivelEm(data : LocalDate, hora : LocalTime) boolean
  +adicionarDisponibilidade(dia : DayOfWeek, inicio : LocalTime, fim : LocalTime, duracao : int) void
}

class MedicoClinicoGeral {
  +encaminhar(paciente : Paciente, especialista : MedicoEspecialista, data : LocalDate, horario : LocalTime, motivo : String) ConsultaEspecializada
}

class MedicoEspecialista {
  +setEspecialidade(especialidade : Especialidade) void
}

class Cirurgiao {
  -areaCirurgica : String
  +getProcedimentosRealizados() List~ProcedimentoCirurgico~
}

class DisponibilidadeAtendimento {
  -id : Long
  -diaSemana : DayOfWeek
  -horaInicio : LocalTime
  -horaFim : LocalTime
  -duracaoConsultaMin : int
  +cobre(data : LocalDate, hora : LocalTime) boolean
}

class Atendimento {
  <<abstract>>
  -id : Long
  -data : LocalDate
  -horario : LocalTime
  -observacoes : String
  -criadoEm : LocalDateTime
  +validarCondicoes()* void
  +ocupaAgenda()* boolean
  +getSituacao()* String
  +validarAgendamento() void
  +registrar(tipo : TipoRegistro, descricao : String) RegistroClinico
}

class Consulta {
  <<abstract>>
  -motivo : String
  -status : StatusConsulta
  +confirmar() void
  +iniciar() void
  +concluir(observacoes : String) void
  +cancelar() void
  +registrarFalta() void
  +remarcar(data : LocalDate, horario : LocalTime) void
}

class ConsultaRotina

class ConsultaEspecializada {
  -especialidade : Especialidade
  +validarCondicoes() void
}

class AtendimentoEmergencia {
  -prioridade : PrioridadeEmergencia
  -status : StatusEmergencia
  -queixaPrincipal : String
  +iniciarAvaliacao(profissional : ProfissionalSaude) void
  +setPrioridade(prioridade : PrioridadeEmergencia) void
  +concluir(observacoes : String) void
}

class ProcedimentoCirurgico {
  -descricao : String
  -tipoCirurgia : TipoCirurgia
  -observacoesPreOperatorias : String
  -observacoesPosOperatorias : String
  -status : StatusProcedimento
  -dataEfetiva : LocalDate
  -horarioEfetivo : LocalTime
  +iniciar() void
  +concluir(observacoes : String) void
  +cancelar() void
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
  -observacoes : String
  -status : StatusInternacao
  +darAlta(dataAlta : LocalDate) void
  +estaAtiva() boolean
}

class Quarto {
  -id : Long
  -numero : String
  -andar : int
  -capacidadeMaxima : int
  -tipo : TipoQuarto
  +ocupacaoAtual() int
  +temVaga() boolean
  +situacao() SituacaoQuarto
  +atualizarCaracteristicas(numero : String, andar : int, capacidade : int, tipo : TipoQuarto) void
}

class StatusConsulta {
  <<enumeration>>
  AGENDADA
  CONFIRMADA
  EM_ATENDIMENTO
  CONCLUIDA
  CANCELADA
  NAO_COMPARECEU
}

class StatusEmergencia {
  <<enumeration>>
  AGUARDANDO_AVALIACAO
  EM_ATENDIMENTO
  CONCLUIDO
}

class PrioridadeEmergencia {
  <<enumeration>>
  BAIXA
  MODERADA
  ALTA
  CRITICA
}

class StatusProcedimento {
  <<enumeration>>
  AGENDADO
  EM_ANDAMENTO
  CONCLUIDO
  CANCELADO
}

class StatusInternacao {
  <<enumeration>>
  ATIVA
  ENCERRADA
}

class TipoQuarto {
  <<enumeration>>
  ENFERMARIA
  APARTAMENTO
  UTI
  ISOLAMENTO
}

class SituacaoQuarto {
  <<enumeration>>
  DISPONIVEL
  OCUPADO
}

class Especialidade {
  <<enumeration>>
  CLINICO_GERAL
  CARDIOLOGIA
  NEUROLOGIA
  ORTOPEDIA
  PEDIATRIA
  CIRURGIA_GERAL
  OUTRA
}

class TipoCirurgia {
  <<enumeration>>
  ELETIVA
  URGENCIA
  EMERGENCIA
}

class TipoRegistro {
  <<enumeration>>
  EVOLUCAO
  DIAGNOSTICO
  PRESCRICAO
  OBSERVACAO
}

Pessoa <|-- Paciente
Pessoa <|-- ProfissionalSaude
ProfissionalSaude <|-- MedicoClinicoGeral
ProfissionalSaude <|-- MedicoEspecialista
ProfissionalSaude <|-- Cirurgiao

Atendimento <|-- Consulta
Consulta <|-- ConsultaRotina
Consulta <|-- ConsultaEspecializada
Atendimento <|-- AtendimentoEmergencia
Atendimento <|-- ProcedimentoCirurgico

Paciente "1" *-- "1" Endereco
Paciente "1" <-- "0..*" Atendimento
ProfissionalSaude "0..1" <-- "0..*" Atendimento
ProfissionalSaude "1" *-- "0..*" DisponibilidadeAtendimento
Atendimento "1" *-- "0..*" RegistroClinico

Paciente "1" <-- "0..*" Internacao
ProfissionalSaude "1" <-- "0..*" Internacao
Quarto "1" <-- "0..*" Internacao

Consulta --> StatusConsulta
ConsultaEspecializada --> Especialidade
ProfissionalSaude --> Especialidade
AtendimentoEmergencia --> PrioridadeEmergencia
AtendimentoEmergencia --> StatusEmergencia
ProcedimentoCirurgico --> TipoCirurgia
ProcedimentoCirurgico --> StatusProcedimento
RegistroClinico --> TipoRegistro
Internacao --> StatusInternacao
Quarto --> TipoQuarto
Quarto ..> SituacaoQuarto
```

## Regras representadas

- As modalidades de atendimento reutilizam atributos e comportamentos de `Atendimento`.
- Consultas de rotina e especializadas compartilham o ciclo de estados de `Consulta`.
- Cada categoria concreta de profissional possui responsabilidades próprias.
- Uma emergência pode aguardar avaliação sem profissional; os outros atendimentos exigem responsável.
- Uma internação associa paciente, profissional e quarto e ocupa uma vaga enquanto estiver ativa.
- Endereço pertence ao paciente e registro clínico pertence ao atendimento.

> **Nota:** o modelo evoluiu na Sprint 3 (sala cirúrgica, exceções personalizadas, transferência de quarto, usuário). Veja [DIAGRAMA-CLASSES-SPRINT-3.md](DIAGRAMA-CLASSES-SPRINT-3.md).