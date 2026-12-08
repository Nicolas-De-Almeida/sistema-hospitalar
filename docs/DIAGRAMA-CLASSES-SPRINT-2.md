# Diagrama de Classes — Sprint 2

O diagrama representa o modelo de domínio implementado no backend. As camadas de API
(`Controller`, `Service`, `Repository` e DTOs) não aparecem porque não fazem parte do
modelo de domínio.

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
'@ | Set-Content -Encoding UTF8 docs\DIAGRAMA-CLASSES-SPRINT-2.md

# 3. Grava docs/DIAGRAMA-CLASSES-SPRINT-3.md
@'
# Diagrama de Classes — Sprint 3

O diagrama representa o modelo de domínio completo implementado no backend, incluindo
entidades, objetos de valor, enumerações, exceções personalizadas de domínio e utilitários
de processamento funcional. As camadas de API (`Controller`, `Service`, `Repository` e DTOs)
não aparecem porque não fazem parte do modelo de domínio.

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
  +temConflitoEm(data : LocalDate, hora : LocalTime, ignorar : Atendimento) boolean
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
  +ocupaPaciente() boolean
  +conflitaCom(outro : Atendimento) boolean
  +horariosSeSobrepoem(um : Atendimento, outro : Atendimento) boolean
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
  +DURACAO_SALA_MINUTOS : int$
  -descricao : String
  -tipoCirurgia : TipoCirurgia
  -salaCirurgica : SalaCirurgica
  -observacoesPreOperatorias : String
  -observacoesPosOperatorias : String
  -status : StatusProcedimento
  -dataEfetiva : LocalDate
  -horarioEfetivo : LocalTime
  +iniciar() void
  +concluir(observacoes : String) void
  +cancelar() void
  +ocupaSala(sala : SalaCirurgica, data : LocalDate, horario : LocalTime) boolean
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
  +transferirPara(novoQuarto : Quarto) void
}

class TransferenciaQuarto {
  -id : Long
  -dataHora : LocalDateTime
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

class Usuario {
  -id : Long
  -nome : String
  -email : String
  -senhaHash : String
  -perfil : Perfil
}

class Perfil {
  <<enumeration>>
  ADMINISTRADOR
  PROFISSIONAL_SAUDE
  RECEPCIONISTA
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

class SalaCirurgica {
  <<enumeration>>
  SALA_1
  SALA_2
  SALA_3
  SALA_4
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

class RegraDeNegocioException {
  <<exception>>
}

class AtendimentoIndisponivelException {
  <<exception>>
}

class ProfissionalIncompativelException {
  <<exception>>
}

class QuartoSemVagasException {
  <<exception>>
}

class Consultas {
  <<utility>>
  +filtrar(itens : List~T~, criterio : Predicate~T~)$ List~T~
  +ordenar(itens : List~T~, comparador : Comparator~T~)$ List~T~
  +transformar(itens : List~T~, mapeador : Function~T,R~)$ List~R~
  +contar(itens : List~T~, criterio : Predicate~T~)$ long
  +contarPor(itens : List~T~, classificador : Function~T,K~)$ Map~K,Long~
}

class CriteriosAtendimento {
  <<utility>>
  +PRIORIDADE_E_CHEGADA : Comparator~AtendimentoEmergencia~$
  +MAIS_RECENTE_PRIMEIRO : Comparator~Atendimento~$
  +doPaciente(id : Long)$ Predicate~Atendimento~
  +doProfissional(id : Long)$ Predicate~Atendimento~
  +comSituacao(situacao : String)$ Predicate~Atendimento~
  +consultaRealizadaNoPeriodo(inicio : LocalDate, fim : LocalDate)$ Predicate~Consulta~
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

Internacao "1" *-- "0..*" TransferenciaQuarto
TransferenciaQuarto "0..*" --> "1" Quarto

Usuario --> Perfil
Consulta --> StatusConsulta
ConsultaEspecializada --> Especialidade
ProfissionalSaude --> Especialidade
AtendimentoEmergencia --> PrioridadeEmergencia
AtendimentoEmergencia --> StatusEmergencia
ProcedimentoCirurgico --> TipoCirurgia
ProcedimentoCirurgico --> StatusProcedimento
ProcedimentoCirurgico --> SalaCirurgica
RegistroClinico --> TipoRegistro
Internacao --> StatusInternacao
Quarto --> TipoQuarto
Quarto ..> SituacaoQuarto

RegraDeNegocioException <|-- AtendimentoIndisponivelException
RegraDeNegocioException <|-- ProfissionalIncompativelException
RegraDeNegocioException <|-- QuartoSemVagasException

Atendimento ..> AtendimentoIndisponivelException
ConsultaEspecializada ..> ProfissionalIncompativelException
ProcedimentoCirurgico ..> ProfissionalIncompativelException
Internacao ..> QuartoSemVagasException

CriteriosAtendimento ..> Atendimento
CriteriosAtendimento ..> Consulta
CriteriosAtendimento ..> AtendimentoEmergencia
Consultas ..> CriteriosAtendimento
'@ | Set-Content -Encoding UTF8 docs\DIAGRAMA-CLASSES-SPRINT-3.md

```

## Regras representadas

- As modalidades de atendimento reutilizam atributos e comportamentos de `Atendimento`.
- Consultas de rotina e especializadas compartilham o ciclo de estados de `Consulta`.
- Cada categoria concreta de profissional possui responsabilidades próprias.
- Uma emergência pode aguardar avaliação sem profissional; os outros atendimentos exigem responsável.
- Uma internação associa paciente, profissional e quarto e ocupa uma vaga enquanto estiver ativa.
- Endereço pertence ao paciente e registro clínico pertence ao atendimento.
