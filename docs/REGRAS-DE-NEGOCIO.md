# Decisões das regras de negócio

Este documento registra como cada regra do enunciado foi implementada, onde ela vive no
código e as decisões que o grupo tomou quando o enunciado deixava margem. As regras de
domínio ficam nas classes de `model/` (não nos controllers), então valem em qualquer
caminho de entrada e são cobertas por testes unitários.

## Resumo

| # | Regra | Onde está | Erro |
|---|---|---|---|
| 1 | Profissional sem dois atendimentos no mesmo horário | `ProfissionalSaude.temConflitoEm` | 422 |
| 2 | Paciente sem atendimentos simultâneos | `Paciente.temConflitoEm` | 422 |
| 3 | Sala cirúrgica não reservada duas vezes | `ProcedimentoCirurgico.ocupaSala` | 422 |
| 4 | Consulta especializada exige a especialidade; cirurgia exige cirurgião | `ConsultaEspecializada`, `ProcedimentoCirurgico` | 422 |
| 5 | Internação só em quarto com vaga; um paciente, uma internação ativa | `Internacao`, `Quarto` | 422 |
| 6 | Quarto nunca passa da capacidade; alta libera a vaga | `Quarto.temVaga`, `Internacao.darAlta` | 422 |
| 7 | Histórico do paciente (consultas concluídas, internações, registros) | `HistoricoMedico` (projeção) | 404 se paciente não existe |
| 8 | Ciclo de estados da consulta | `StatusConsulta` | 422 |

## Duração dos atendimentos: janela de 30 minutos

Todo atendimento ocupa **30 minutos** (`Atendimento.DURACAO_MINUTOS`). Dois atendimentos
do mesmo profissional (ou do mesmo paciente), no mesmo dia, entram em conflito se os
horários de início tiverem **menos de 30 minutos de diferença**.

Exemplo: se há um atendimento às 09:00, o próximo pode ser às 09:30, mas não às 09:15.

## Ciclo de estados da consulta

| De | Para |
|---|---|
| `AGENDADA` | `CONFIRMADA`, `CANCELADA`, `NAO_COMPARECEU` |
| `CONFIRMADA` | `EM_ATENDIMENTO`, `CANCELADA`, `NAO_COMPARECEU` |
| `EM_ATENDIMENTO` | `CONCLUIDA` |
| `CONCLUIDA`, `CANCELADA`, `NAO_COMPARECEU` | (estados finais) |

**Decisão do grupo:** uma consulta agendada **não pode ser iniciada sem antes ser confirmada**
(`AGENDADA` não vai direto para `EM_ATENDIMENTO`). No front-end, o botão "Iniciar" só
aparece para consultas confirmadas. O histórico médico do paciente mostra apenas as consultas
`CONCLUIDA`.

## Profissional com horário ocupado

- Um profissional não pode ter dois atendimentos conflitantes.
- Atendimentos cancelados ou que não ocupam mais a agenda não contam.
- Profissional inativo ou fora do expediente também não pode ser agendado.
- Exceção lançada: `AtendimentoIndisponivelException`.

## Paciente sem atendimentos simultâneos

- O mesmo paciente não pode ter dois atendimentos conflitantes, mesmo com profissionais diferentes (usa a mesma janela de 30 minutos).
- Atendimentos cancelados não contam.
- Uma emergência ainda não concluída também bloqueia o paciente.
- Um paciente também **não pode ter duas emergências abertas** ao mesmo tempo (aguardando avaliação ou em atendimento).
- Exceção lançada: `AtendimentoIndisponivelException`.

## Emergência fora da agenda

**Decisão do grupo:** o atendimento de emergência **não ocupa a agenda** do profissional
nem a do paciente (`ocupaAgenda()` devolve `false`). Motivo: emergência não pode esperar
horário livre. Ela começa sem profissional (aguardando avaliação) e é ordenada na fila
por prioridade (`CRITICA`, `ALTA`, `MODERADA`, `BAIXA`) e, em caso de empate, por ordem de
chegada.

Para o **paciente**, porém, a emergência conta como atendimento em andamento até ser
concluída (`ocupaPaciente()`): enquanto isso, ele não pode ter uma consulta ou cirurgia
marcada no mesmo horário. A emergência só deixa de bloquear o paciente quando termina. Pelo mesmo motivo, um paciente
com emergência aberta não recebe uma segunda emergência (`Paciente.possuiEmergenciaEmAberto`,
exceção `AtendimentoIndisponivelException`).

## Validações de cadastro

| Campo | Regra |
|---|---|
| CPF | 11 números (a máscara é removida); único no sistema (409 se repetido) |
| Data de nascimento do paciente | não pode ser futura nem de mais de 120 anos atrás |
| E-mail | formato válido |
| Registro profissional | normalizado para `CRM-UF número` (por exemplo `CRM-MG 12345`); UF das 27 unidades da federação, 1 a 7 dígitos; único (409 se repetido). Aceita `CRM-MG 123`, `crm/mg 123`, `MG123` |
| Endereço | UF com 2 letras, CEP com 8 números |
| Quarto | número só com dígitos (1 a 5); andar de 0 a 99; capacidade de pelo menos 1 e limitada pelo tipo (enfermaria, apartamento, UTI, isolamento) |
| Expediente do profissional | não pode se sobrepor a outro expediente do mesmo dia |

## Compatibilidade entre profissional e atendimento

- Consulta especializada exige um profissional com a especialidade pedida.
- Procedimento cirúrgico exige um profissional cirurgião.
- Exceção lançada: `ProfissionalIncompativelException`.

## Sala cirúrgica

- Cada procedimento escolhe uma sala (`SALA_1` a `SALA_4`).
- **Decisão do grupo:** uma cirurgia mantém a sala reservada por **120 minutos** (`ProcedimentoCirurgico.DURACAO_SALA_MINUTOS`).
- Um novo procedimento não pode ser agendado na mesma sala em um horário com menos de 120 minutos de diferença de outro procedimento na mesma sala, no mesmo dia.
- A cirurgia só pode ser agendada para um cirurgião ativo, dentro do expediente dele (a agenda do cirurgião usa a janela de 30 minutos; a sala usa 120 minutos).
- Status do procedimento: `AGENDADO`, `EM_ANDAMENTO`, `CONCLUIDO`, `CANCELADO`.
- Procedimento cancelado libera a sala.
- A sala é um enum, não uma tabela. O grupo preferiu essa solução por ser mais simples e suficiente para a regra pedida.
- Exceção lançada: `AtendimentoIndisponivelException`.

## Internações e quartos

- Não é possível internar em quarto sem vaga, e a ocupação nunca passa da capacidade máxima. Exceção lançada: `QuartoSemVagasException`.
- Um paciente com internação ativa não pode ser internado de novo.
- A alta encerra a internação e libera a vaga do quarto.
- A internação exige profissional ativo e a data prevista de alta não pode ser anterior à data de entrada.
- Uma internação encerrada não pode ser alterada nem transferida.
- O histórico guarda as datas de entrada e saída e as trocas de quarto (`transferencias_quarto`).

## Filtros e consultas

| Consulta | Endpoint | Observação |
|---|---|---|
| Atendimentos por paciente, profissional e situação | `GET /api/atendimentos?pacienteId=&profissionalId=&situacao=` | Os filtros são opcionais e podem ser combinados. A situação ignora maiúsculas, minúsculas, acentos e gênero (`concluida` e `CONCLUÍDO` encontram o mesmo resultado). Paciente ou profissional inexistente devolve 404. |
| Procedimentos realizados por um cirurgião | `GET /api/profissionais/{id}/procedimentos` | Lista os procedimentos concluídos do cirurgião. Profissional inexistente devolve 404. |
| Profissionais disponíveis | `GET /api/profissionais/disponiveis` | Só profissionais ativos. |
| Consultas de um profissional | `GET /api/consultas/profissional/{profissionalId}` | Profissional inexistente devolve 404. |
| Quartos disponíveis | `GET /api/quartos/disponiveis` | Só quartos com pelo menos uma vaga. |
| Fila de emergências por prioridade | `GET /api/emergencias/fila` | Maior prioridade primeiro; em caso de empate, quem chegou antes. |

No front-end, as telas de Atendimentos, Consultas, Quartos e Emergências usam esses
filtros.

## Indicadores

Os indicadores ficam em `/api/indicadores` e aparecem na tela **Indicadores**. Onde o
enunciado deixava margem, o grupo adotou estas definições:

| Indicador | Endpoint | Definição |
|---|---|---|
| Consultas realizadas em um período | `GET /consultas-realizadas?inicio=&fim=` | Conta as consultas com status **concluída** cuja data está entre `inicio` e `fim`, **incluindo os dois extremos**. Se `fim` for anterior a `inicio`, a API recusa com 422. |
| Atendimentos por modalidade | `GET /atendimentos-por-modalidade` | Conta todos os atendimentos agrupados por modalidade (consulta de rotina, consulta especializada, emergência, procedimento cirúrgico), do maior grupo para o menor. |
| Atendimentos por profissional | `GET /atendimentos-por-profissional` | Conta os atendimentos de cada profissional, do maior para o menor. Emergências que ainda aguardam avaliação **não entram**, porque ainda não têm profissional. |
| Quartos disponíveis e ocupados | `GET /quartos` | **Disponível** é o quarto com pelo menos uma vaga. **Ocupado** é o quarto lotado. Os dois somam o total de quartos. |

## Exceções personalizadas e respostas da API

| Exceção | Quando acontece | Resposta HTTP |
|---|---|---|
| `AtendimentoIndisponivelException` | horário já ocupado (profissional ou paciente), profissional inativo ou sala cirúrgica reservada | 422 |
| `ProfissionalIncompativelException` | especialidade ou cirurgião incompatível com o atendimento | 422 |
| `QuartoSemVagasException` | internação ou troca para quarto lotado | 422 |
| `RegraDeNegocioException` | outras regras violadas (as três acima herdam dela) | 422 |
| `CredenciaisInvalidasException` | e-mail ou senha incorretos no login | 401 |
| Erro de validação (`@Valid`) | campo obrigatório vazio ou formato inválido | 400 |
| `ConflitoException` | registro duplicado (por exemplo, CPF já cadastrado) | 409 |
| `RecursoNaoEncontradoException` | id inexistente | 404 |

O corpo do erro é sempre um JSON com a mensagem: `{ "mensagem": "..." }`.

## Interfaces funcionais

Os filtros, ordenações e contagens não têm um método para cada critério. A classe
`util/Consultas` oferece operações genéricas que recebem o comportamento como parâmetro:

| Método | Interface funcional |
|---|---|
| `filtrar(itens, criterio)` | `Predicate` |
| `ordenar(itens, ordem)` | `Comparator` |
| `transformar(itens, conversor)` | `Function` |
| `contar(itens, criterio)` | `Predicate` |
| `contarPor(itens, chave)` | `Function` |

Os critérios reutilizáveis ficam em `util/CriteriosAtendimento` (por exemplo `doPaciente`,
`doProfissional`, `comSituacao`, `consultaRealizadaNoPeriodo` e o comparador
`PRIORIDADE_E_CHEGADA`).