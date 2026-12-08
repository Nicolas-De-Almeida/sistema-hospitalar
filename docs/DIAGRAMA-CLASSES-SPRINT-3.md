# Diagrama de Classes — Sprint 3

Este é o diagrama **final**: ele representa o modelo de domínio como está implementado no
backend (`backend/src/main/java/.../model`) e as classes utilitárias de `util`. As camadas de API
(`Controller`, `Service`, `Repository` e DTOs) não aparecem porque não fazem parte do modelo de domínio.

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
  +int IDADE_MAXIMA_ANOS$
  +idade() int
  +possuiInternacaoAtiva() boolean
  +possuiEmergenciaEmAberto() boolean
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
  +adicionarDisponibilidade(dia, inicio, fim, duracao) DisponibilidadeAtendimento
  +removerDisponibilidade(disponibilidade)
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
  +int DURACAO_MINUTOS$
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
  +isAguardandoAvaliacao() boolean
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
  +int ANDAR_MAXIMO$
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

class Validacao {
  <<utility>>
  +exigirTexto(valor, campo) String
  +exigir(valor, campo) T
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

MedicoClinicoGeral ..> ConsultaEspecializada : encaminha
Cirurgiao "1" <-- "0..*" ProcedimentoCirurgico : realiza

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
Pessoa ..> Validacao : valida campos
```

## O que mudou em relação à Sprint 2

- `Paciente.temConflitoEm` e `Atendimento.ocupaPaciente` impedem dois atendimentos simultâneos do mesmo paciente.
- `Paciente.possuiEmergenciaEmAberto` impede duas emergências abertas ao mesmo tempo para o mesmo paciente.
- `ProcedimentoCirurgico` passou a ter uma sala (`SalaCirurgica`) e a regra `ocupaSala`, que impede reserva dupla no mesmo período (janela `DURACAO_SALA_MINUTOS` = 120 min).
- Três exceções personalizadas (`AtendimentoIndisponivelException`, `ProfissionalIncompativelException`, `QuartoSemVagasException`) herdam de `RegraDeNegocioException`.
- As classes utilitárias `Consultas` e `CriteriosAtendimento` concentram as interfaces funcionais (`Predicate`, `Comparator`, `Function`) usadas nos filtros, ordenações e indicadores; `Validacao` concentra as checagens de campo obrigatório.
- Entram no diagrama `TransferenciaQuarto` (histórico de trocas de quarto) e `Usuario` (login).
- `StatusConsulta`: uma consulta só pode ser iniciada depois de **confirmada** (`AGENDADA` não vai direto para `EM_ATENDIMENTO`).
- `Quarto` valida o andar (0 a `ANDAR_MAXIMO` = 99) e `Paciente` valida a data de nascimento (não pode ser futura nem de mais de `IDADE_MAXIMA_ANOS` = 120 anos).

## Ciclo de vida de uma consulta

```mermaid
stateDiagram-v2
    [*] --> AGENDADA
    AGENDADA --> CONFIRMADA : confirmar
    AGENDADA --> CANCELADA : cancelar
    AGENDADA --> NAO_COMPARECEU : registrarFalta
    CONFIRMADA --> EM_ATENDIMENTO : iniciar
    CONFIRMADA --> CANCELADA : cancelar
    CONFIRMADA --> NAO_COMPARECEU : registrarFalta
    EM_ATENDIMENTO --> CONCLUIDA : concluir
    CONCLUIDA --> [*]
    CANCELADA --> [*]
    NAO_COMPARECEU --> [*]
```

`remarcar` só é permitido enquanto a consulta não estiver em atendimento nem finalizada, e mantém o status.

## Regras representadas

- As modalidades de atendimento reutilizam atributos e comportamentos de `Atendimento`.
- Consultas de rotina e especializadas compartilham o ciclo de estados de `Consulta`.
- Cada categoria concreta de profissional possui responsabilidades próprias: o clínico geral encaminha, o especialista atende a sua especialidade e o cirurgião realiza procedimentos.
- Uma emergência pode aguardar avaliação sem profissional e não ocupa a agenda de ninguém; os outros atendimentos exigem responsável.
- Uma internação **não é** um atendimento: ela associa paciente, profissional e quarto, ocupa uma vaga enquanto estiver ativa e registra as trocas de quarto.
- Endereço pertence ao paciente e registro clínico pertence ao atendimento.
- Sala cirúrgica é um valor fixo (enum) do procedimento, não uma tabela.
- `HistoricoMedico` não é uma entidade: é uma projeção (DTO) montada a partir do paciente, e por isso só aparecia no diagrama da Sprint 1.