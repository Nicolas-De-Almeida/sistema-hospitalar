# Justificativa técnica do banco de dados

O Sistema Hospitalar usa **MySQL 8** como banco de dados, acessado pelo Spring Data JPA.
Este documento explica por que o grupo escolheu um banco relacional e não um banco
NoSQL como o MongoDB.

## 1. Os dados são fortemente relacionados

Quase tudo no sistema depende de outro registro:

- um atendimento pertence a um paciente e a um profissional;
- uma internação liga um paciente, um profissional e um quarto;
- uma troca de quarto (`transferencias_quarto`) aponta para a internação e para os dois quartos;
- um registro clínico pertence a um atendimento.

No MySQL essas ligações são chaves estrangeiras. O banco não deixa existir uma internação
sem paciente ou um atendimento apontando para um profissional que não existe. No MongoDB
essa garantia teria que ser feita só pelo código Java.

## 2. As regras de negócio precisam de transações e de bloqueio

Várias regras do hospital dependem de ler e gravar ao mesmo tempo:

- o quarto não pode passar da capacidade máxima;
- o profissional e o paciente não podem ter dois atendimentos no mesmo horário;
- a sala cirúrgica não pode ser reservada duas vezes no mesmo período.

Se duas pessoas tentarem ocupar a última vaga de um quarto ao mesmo tempo, só uma pode
conseguir. O projeto resolve isso com transações e com bloqueio pessimista do JPA, que o
InnoDB (o motor do MySQL) suporta bem. O resultado é consistente mesmo com requisições
simultâneas.

## 3. O modelo de classes tem herança

`Atendimento` é uma classe abstrata com quatro modalidades: `ConsultaRotina`,
`ConsultaEspecializada`, `AtendimentoEmergencia` e `ProcedimentoCirurgico`. O mesmo vale
para `ProfissionalSaude`. O JPA mapeia essas hierarquias em uma tabela única
(`atendimentos` e `profissionais_saude`), o que facilita as consultas que misturam
modalidades, como "todos os atendimentos de um paciente" e "atendimentos por profissional".

## 4. Consultas e indicadores se encaixam bem em SQL

Os filtros e indicadores pedidos (atendimentos por paciente, por situação, por modalidade,
quartos ocupados e disponíveis) são consultas de filtro e contagem sobre dados
estruturados. Esse é o tipo de trabalho para o qual um banco relacional foi feito.

## 5. Ecossistema e facilidade de uso

O Spring Boot e o Spring Data JPA têm suporte maduro ao MySQL. Com o Docker, o banco sobe com um único comando (veja o
README), o que facilita rodar o projeto em qualquer máquina.

## Por que não o MongoDB

O MongoDB seria uma boa escolha para dados sem estrutura fixa ou com grande volume de
documentos independentes. Não é o caso aqui: os dados do hospital têm estrutura bem
definida e dependem uns dos outros. Usar MongoDB exigiria duplicar dados dentro de
documentos ou reimplementar no código as garantias de integridade que o MySQL já oferece.

## Como o banco foi validado

Foi feito um roteiro de persistência no MySQL (`scripts/roteiro-persistencia.sh`):

1. cadastra paciente, profissionais, quarto, consulta, internação, emergência e cirurgia;
2. confirma que as regras de conflito de horário, paciente simultâneo, quarto lotado e
   sala cirúrgica reservada continuam valendo no banco;
3. reinicia o servidor e confirma que todos os registros continuam lá.

Tabelas criadas: `atendimentos`, `disponibilidades_atendimento`, `internacoes`,
`pacientes`, `profissionais_saude`, `quartos`, `registros_clinicos`,
`transferencias_quarto` e `usuarios`. A sala cirúrgica não é uma tabela: é um valor fixo
(`SALA_1` a `SALA_4`) guardado na coluna `sala_cirurgica` da tabela `atendimentos`.
