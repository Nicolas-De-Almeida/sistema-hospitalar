# Justificativa técnica do banco de dados

O Sistema Hospitalar usa **MySQL 8** como banco de dados, acessado pelo Spring Data JPA
(Hibernate). Este documento explica por que o grupo escolheu um banco relacional e não um
banco NoSQL como o MongoDB, e como o banco é configurado.

## Resumo da decisão

| Critério | MySQL (escolhido) | MongoDB |
|---|---|---|
| Relacionamentos (paciente, profissional, quarto, atendimento) | chaves estrangeiras garantidas pelo banco | referências mantidas só pelo código |
| Regras de capacidade e conflito de horário | transações e bloqueio | exigiria cuidado extra para consistência |
| Herança de classes | mapeada em tabela única pelo JPA | documentos duplicados ou polimórficos |
| Filtros e contagens dos indicadores | SQL / JPQL | agregações, sem ganho para este caso |
| Integração com Spring | Spring Data JPA, maduro | Spring Data MongoDB, outro modelo de acesso |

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

O Spring Boot e o Spring Data JPA têm suporte maduro ao MySQL. O banco pode ser instalado
direto na máquina (por exemplo, `brew install mysql` no Mac) ou subir com Docker em um único
comando (veja o README). Para quem não quer instalar nada, existe o perfil `dev` com H2 em memória.

## Perfis de configuração

| Perfil | Arquivo | Banco | `ddl-auto` | Dados |
|---|---|---|---|---|
| `dev` (padrão) | `application-dev.properties` | H2 em memória (`MODE=MySQL`) | `create-drop` | apagados ao parar |
| `mysql` | `application-mysql.properties` | MySQL 8 em `localhost:3306`, banco `sistema_hospitalar` | `update` | continuam salvos |

- O usuário e a senha do MySQL vêm das variáveis de ambiente `DB_USER` (padrão `root`) e `DB_PASSWORD`; **a senha não fica no repositório**.
- `createDatabaseIfNotExist=true` cria o banco `sistema_hospitalar` na primeira execução.
- Cada máquina tem o seu próprio MySQL: os dados de um integrante não aparecem para os outros. Para o grupo compartilhar dados seria preciso um servidor de banco comum.
- Os **testes automatizados sempre usam H2**, nunca o MySQL, então rodam em qualquer máquina e não alteram dados reais.

## Modelo de tabelas

- `pacientes` e `profissionais_saude` (herança de `Pessoa`; `profissionais_saude` guarda médicos clínicos, especialistas e cirurgiões);
- `atendimentos` (tabela única com a coluna discriminadora `modalidade`: consulta de rotina, consulta especializada, emergência e procedimento cirúrgico);
- `disponibilidades_atendimento` (expediente dos profissionais);
- `registros_clinicos` (anotações de cada atendimento);
- `internacoes`, `quartos` e `transferencias_quarto`;
- `usuarios` (login, senha guardada como hash BCrypt).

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
`transferencias_quarto` e `usuarios`. O endereço do paciente é um objeto embutido
(`@Embeddable`), por isso não tem tabela própria. A sala cirúrgica não é uma tabela: é um valor fixo
(`SALA_1` a `SALA_4`) guardado na coluna `sala_cirurgica` da tabela `atendimentos`.