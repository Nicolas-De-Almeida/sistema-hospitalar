# Decisões das regras de negócio

Este documento registra como cada regra foi implementada e as decisões que o
grupo tomou.

## Duração dos atendimentos: janela de 30 minutos

Todo atendimento ocupa **30 minutos** (`Atendimento.DURACAO_MINUTOS`). Dois atendimentos
do mesmo profissional (ou do mesmo paciente), no mesmo dia, entram em conflito se os
horários de início tiverem **menos de 30 minutos de diferença**.

Exemplo: se há um atendimento às 09:00, o próximo pode ser às 09:30, mas não às 09:15.

## Profissional com horário ocupado

- Um profissional não pode ter dois atendimentos conflitantes.
- Atendimentos cancelados ou que não ocupam mais a agenda não contam.
- Profissional inativo ou fora do expediente também não pode ser agendado.
- Exceção lançada: `AtendimentoIndisponivelException`.

## Paciente sem atendimentos simultâneos

- O mesmo paciente não pode ter dois atendimentos conflitantes, mesmo com profissionais diferentes (usa a mesma janela de 30 minutos).
- Atendimentos cancelados não contam.
- Uma emergência ainda não concluída também bloqueia o paciente.
- Exceção lançada: `AtendimentoIndisponivelException`.

## Emergência fora da agenda

**Decisão do grupo:** o atendimento de emergência **não ocupa a agenda** do profissional
nem a do paciente (`ocupaAgenda()` devolve `false`). Motivo: emergência não pode esperar
horário livre. Ela começa sem profissional (aguardando avaliação) e é ordenada na fila
por prioridade (`CRITICA`, `ALTA`, `MODERADA`, `BAIXA`) e, em caso de empate, por ordem de
chegada.

Para o **paciente**, porém, a emergência conta como atendimento em andamento até ser
concluída (`ocupaPaciente()`): enquanto isso, ele não pode ter uma consulta ou cirurgia
marcada no mesmo horário. A emergência só deixa de bloquear o paciente quando termina.

## Compatibilidade entre profissional e atendimento

- Consulta especializada exige um profissional com a especialidade pedida.
- Procedimento cirúrgico exige um profissional cirurgião.
- Exceção lançada: `ProfissionalIncompativelException`.

## Sala cirúrgica

- Cada procedimento escolhe uma sala (`SALA_1` a `SALA_4`).
- **Decisão do grupo:** uma cirurgia mantém a sala reservada por **120 minutos** (`ProcedimentoCirurgico.DURACAO_SALA_MINUTOS`).
- Um novo procedimento não pode ser agendado na mesma sala em um horário com menos de 120 minutos de diferença de outro procedimento na mesma sala, no mesmo dia.
- Procedimento cancelado libera a sala.
- A sala é um enum, não uma tabela. O grupo preferiu essa solução por ser mais simples e suficiente para a regra pedida.
- Exceção lançada: `AtendimentoIndisponivelException`.

## Internações e quartos

- Não é possível internar em quarto sem vaga, e a ocupação nunca passa da capacidade máxima. Exceção lançada: `QuartoSemVagasException`.
- Um paciente com internação ativa não pode ser internado de novo.
- A alta encerra a internação e libera a vaga do quarto.
- O histórico guarda as datas de entrada e saída e as trocas de quarto (`transferencias_quarto`).

## Filtros e consultas

| Consulta | Endpoint | Observação |
|---|---|---|
| Atendimentos por paciente, profissional e situação | `GET /api/atendimentos?pacienteId=&profissionalId=&situacao=` | Os filtros são opcionais e podem ser combinados. A situação ignora maiúsculas e minúsculas. Paciente ou profissional inexistente devolve 404. |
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