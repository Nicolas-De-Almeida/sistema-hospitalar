# Diagrama de Classes — Sprint 3

O diagrama representa o modelo de domínio implementado no backend. As camadas de API
(`Controller`, `Service`, `Repository` e DTOs) não aparecem porque não fazem parte do
modelo de domínio.

```mermaid
classDiagram
direction LR

class Pessoa {
  <<abstract>>
  -Long id
  -String nome
  -String telefone
  -String email
  +setNome(nome)
  +setTelefone(telefone)
  +setEmail(email)
}

class Paciente {
  -String cpf
  -LocalDate dataNascimento
  -Endereco endereco
  +idade() int
  +possuiInternacaoAtiva() boolean
  +temConflitoEm(data, hora, ignorar) boolean
  +getConsultas() List~Consulta~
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
  <<abstract>>
  -String registroProfissional
  -Especialidade especialidade
  -boolean ativo
  +temExpedienteEm(data, hora) boolean
  +temConflitoEm(data, hora, ignorar) boolean
  +disponivelEm(data, hora) boolean
  +adicionarDisponibilidade(dia, inicio, fim, duracao)
}

class MedicoClinicoGeral {
  +encaminhar(paciente, especialista, data, horario, motivo) ConsultaEspecializada
}

class MedicoEspecialista {
  +setEspecialidade(especialidade)
}

class Cirurgiao {
  -String areaCirurgica
  +getProcedimentosRealizados() List~ProcedimentoCirurgico~
}

class DisponibilidadeAtendimento {
  -Long id
  -DayOfWeek diaSemana
  -LocalTime horaInicio
  -LocalTime horaFim
  -int duracaoConsultaMin
  +cobre(data, hora) boolean
}

class Atendimento {
  <<abstract>>
  -Long id
  -LocalDate data
  -LocalTime horario
  -String observacoes
  -LocalDateTime criadoEm
  +validarCondicoes()*
  +ocupaAgenda()* boolean
  +getSituacao()* String
  +validarAgendamento()
  +ocupaPaciente() boolean
  +conflitaCom(outro) boolean
  +horariosSeSobrepoem(um, outro) boolean
  +registrar(tipo, descricao) RegistroClinico
}

class Consulta {
  <<abstract>>
  -String motivo
  -StatusConsulta status
  +confirmar()
  +iniciar()
  +concluir(observacoes)
  +cancelar()
  +registrarFalta()
  +remarcar(data, horario)
}

class ConsultaRotina

class ConsultaEspecializada {
  -Especialidade especialidade
  +validarCondicoes()
}

class AtendimentoEmergencia {
  -PrioridadeEmergencia prioridade
  -StatusEmergencia status
  -String queixaPrincipal
  +iniciarAvaliacao(profissional)
  +setPrioridade(prioridade)
  +concluir(observacoes)
}

class ProcedimentoCirurgico {
  +int DURACAO_SALA_MINUTOS$
  -String descricao
  -TipoCirurgia tipoCirurgia
  -SalaCirurgica salaCirurgica
  -String observacoesPreOperatorias
  -String observacoesPosOperatorias
  -StatusProcedimento status
  -LocalDate dataEfetiva
  -LocalTime horarioEfetivo
  +iniciar()
  +concluir(observacoes)
  +cancelar()
  +ocupaSala(sala, data, horario) boolean
}

class RegistroClinico {
  -Long id
  -TipoRegistro tipo
  -LocalDateTime dataHora
  -String descricao
}

class Internacao {
  -Long id
  -LocalDate dataEntrada
  -LocalDate dataPrevistaAlta
  -LocalDate dataEfetivaAlta
  -String observacoes
  -StatusInternacao status
  +darAlta(dataAlta)
  +estaAtiva() boolean
  +transferirPara(novoQuarto)
}

class TransferenciaQuarto {
  -Long id
  -LocalDateTime dataHora
}

class Usuario {
  -Long id
  -String nome
  -String email
  -String senhaHash
  -Perfil perfil
}

class Quarto {
  -Long id
  -String numero
  -int andar
  -int capacidadeMaxima
  -TipoQuarto tipo
  +ocupacaoAtual() int
  +temVaga() boolean
  +situacao() SituacaoQuarto
  +atualizarCaracteristicas(numero, andar, capacidade, tipo)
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
  +filtrar(itens, Predicate) List
  +ordenar(itens, Comparator) List
  +transformar(itens, Function) List
  +contar(itens, Predicate) long
  +contarPor(itens, Function) Map
}

class CriteriosAtendimento {
  <<utility>>
  +doPaciente(id) Predicate
  +doProfissional(id) Predicate
  +comSituacao(situacao) Predicate
  +consultaRealizadaNoPeriodo(inicio, fim) Predicate
  +PRIORIDADE_E_CHEGADA Comparator
  +MAIS_RECENTE_PRIMEIRO Comparator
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
Paciente "1" <-- "0..*" Atendimento : paciente
ProfissionalSaude "0..1" <-- "0..*" Atendimento : responsavel
ProfissionalSaude "1" *-- "0..*" DisponibilidadeAtendimento
Atendimento "1" *-- "0..*" RegistroClinico

Paciente "1" <-- "0..*" Internacao
ProfissionalSaude "1" <-- "0..*" Internacao
Quarto "1" <-- "0..*" Internacao

Internacao "1" *-- "0..*" TransferenciaQuarto
TransferenciaQuarto "0..*" --> "1" Quarto : origem
TransferenciaQuarto "0..*" --> "1" Quarto : destino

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
Quarto ..> SituacaoQuarto : calcula

RegraDeNegocioException <|-- AtendimentoIndisponivelException
RegraDeNegocioException <|-- ProfissionalIncompativelException
RegraDeNegocioException <|-- QuartoSemVagasException

Atendimento ..> AtendimentoIndisponivelException : lança
ConsultaEspecializada ..> ProfissionalIncompativelException : lança
ProcedimentoCirurgico ..> ProfissionalIncompativelException : lança
Internacao ..> QuartoSemVagasException : lança

CriteriosAtendimento ..> Atendimento : critérios sobre
CriteriosAtendimento ..> Consulta : filtra período
CriteriosAtendimento ..> AtendimentoEmergencia : ordena fila
Consultas ..> CriteriosAtendimento : aplica critérios
```

## O que mudou em relação à Sprint 2

- `Paciente.temConflitoEm` e `Atendimento.ocupaPaciente` impedem dois atendimentos simultâneos do mesmo paciente.
- `ProcedimentoCirurgico` passou a ter uma sala (`SalaCirurgica`) e a regra `ocupaSala`, que impede reserva dupla no mesmo período.
- Três exceções personalizadas (`AtendimentoIndisponivelException`, `ProfissionalIncompativelException`, `QuartoSemVagasException`) herdam de `RegraDeNegocioException`.
- As classes utilitárias `Consultas` e `CriteriosAtendimento` concentram as interfaces funcionais (`Predicate`, `Comparator`, `Function`) usadas nos filtros, ordenações e indicadores.
- Entram no diagrama `TransferenciaQuarto` (histórico de trocas de quarto) e `Usuario` (login).

## Regras representadas

- As modalidades de atendimento reutilizam atributos e comportamentos de `Atendimento`.
- Consultas de rotina e especializadas compartilham o ciclo de estados de `Consulta`.
- Cada categoria concreta de profissional possui responsabilidades próprias.
- Uma emergência pode aguardar avaliação sem profissional e não ocupa a agenda de ninguém; os outros atendimentos exigem responsável.
- Uma internação associa paciente, profissional e quarto e ocupa uma vaga enquanto estiver ativa.
- Endereço pertence ao paciente e registro clínico pertence ao atendimento.
- Sala cirúrgica é um valor fixo (enum) do procedimento, não uma tabela.
