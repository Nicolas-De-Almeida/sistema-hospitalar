# 🏥 Sistema Hospitalar

Sistema de informação hospitalar desenvolvido como trabalho prático da disciplina de **Programação Modular** (PUC Minas): API REST em Spring Boot e interface web em React.

| | |
|---|---|
| Back-end | Spring Boot 4.1.1, Java 25, Spring Data JPA, Maven |
| Front-end | React 19, Vite, Tailwind CSS v4 |
| Banco | MySQL 8 (entrega) · H2 em memória (desenvolvimento e testes) |
| Testes | 234 testes automatizados (JUnit 5, Mockito, `@WebMvcTest`, teste de integração) |

---

## 📑 Sumário

1. [Objetivo](#-objetivo) · 2. [Integrantes](#-alunos-integrantes) · 3. [Tecnologias](#-tecnologias) · 4. [Estrutura do repositório](#-estrutura-do-repositório)
5. [Funcionalidades](#-funcionalidades) · 6. [Telas do sistema](#-telas-do-sistema) · 7. [Regras de negócio](#-regras-de-negócio) · 8. [Arquitetura](#-arquitetura) · 9. [Banco de dados](#-banco-de-dados)
10. [Como rodar](#-como-rodar) · 11. [Endpoints](#-endpoints-da-api) · 12. [Testes](#-testes) · 13. [Documentação](#-documentação) · 14. [Requisitos, diagramas e CRC](#-características-e-requisitos-do-sistema) · 15. [Status](#-status)

---

## 💡 Objetivo

Gerenciar as operações de um hospital, centralizando pacientes, profissionais da saúde, consultas, atendimentos de emergência, procedimentos cirúrgicos, internações e quartos.

O projeto aplica programação orientada a objetos (herança, polimorfismo, encapsulamento, classes abstratas), arquitetura em camadas, API REST, persistência com JPA, exceções personalizadas, interfaces funcionais (`Predicate`, `Comparator`, `Function`) e testes automatizados.

---

## 👥 Alunos Integrantes

- Nicolas De Almeida
- Diogo Gouvêa Bastos Braga
- Rafael Galileu Thales Oliveira
- Matheus Balsamão
- Matheus Nicoli Andrade Coelho

---

## 🌐 Tecnologias

**Back-end:** Java 25, Spring Boot 4.1.1 (`webmvc`, `data-jpa`, `validation`), Hibernate 7, `spring-security-crypto` (somente BCrypt para o hash de senha), Maven Wrapper.
**Banco:** MySQL 8 (driver `mysql-connector-j`) e H2.
**Front-end:** React 19, Vite, Tailwind CSS v4, React Router 7, lucide-react (ícones).
**Testes:** JUnit 5, Mockito, Spring Test (`@WebMvcTest`, `@MockitoBean`).

---

## 🗂️ Estrutura do repositório

```
sistema-hospitalar/
├── backend/                 API Spring Boot (veja backend/README.md)
│   └── src/main/java/trabalhoPratico/sistemaHospitalar/
│       ├── model/           entidades e regras de domínio (+ enums)
│       ├── service/         casos de uso
│       ├── controller/      endpoints REST
│       ├── repository/      Spring Data JPA
│       ├── dto/             objetos de entrada e saída da API
│       ├── exception/       exceções personalizadas e GlobalExceptionHandler
│       ├── util/            Consultas, CriteriosAtendimento, Validacao
│       └── config/          PasswordConfig, DataSeeder
├── frontend/                interface React (veja frontend/README.md)
├── docs/                    diagramas de classes, regras de negócio, banco e guia do login
├── screenshots/             prints das telas usados neste README
├── scripts/                 roteiro-persistencia.sh (teste de persistência no MySQL)
└── assets/                  imagem do diagrama UML
```

---

## 🎯 Funcionalidades

**Cadastros**
- Pacientes (CPF, data de nascimento, endereço, contato) com busca por nome ou CPF e prontuário/histórico médico.
- Profissionais da saúde: clínico geral, especialista e cirurgião; ativar/inativar; expediente semanal por dia da semana.
- Quartos (enfermaria, apartamento, UTI, isolamento) com capacidade por tipo e histórico de pacientes.

**Atendimentos**
- Consultas de rotina e especializadas, com ciclo de estados: agendar, confirmar, iniciar, concluir, cancelar, registrar falta e remarcar.
- Emergências com fila por prioridade (crítica, alta, moderada, baixa) e ordem de chegada, fora da agenda dos profissionais.
- Procedimentos cirúrgicos com reserva de sala cirúrgica (4 salas) e fases pré/pós-operatórias.
- Registros clínicos (evolução, diagnóstico, prescrição, observação) em cada atendimento.

**Internações**
- Internação em quarto com vaga, edição, transferência entre quartos (com histórico) e alta, que libera a vaga.

**Consultas e relatórios**
- Atendimentos filtrados por paciente, profissional e situação.
- Quartos disponíveis; fila de emergências; procedimentos de um cirurgião.
- Indicadores: consultas realizadas em um período, atendimentos por modalidade, atendimentos por profissional, quartos disponíveis e ocupados.

**Acesso**
- Login de usuários (senha com hash BCrypt) e telas protegidas no front-end.

**Interface**
- Painéis para cada área, formulários com máscaras (CPF, telefone, CEP, registro profissional) e validação com mensagens em português, avisos de erro vindos da API e estados de carregamento.

---

## 🖥️ Telas do sistema

Prints da interface em funcionamento.

### Início

![Tela de Início](screenshots/inicio.webp)

### Pacientes

![Tela de Pacientes](screenshots/pacientes.webp)

### Profissionais

![Tela de Profissionais](screenshots/profissionais.webp)

### Consultas

![Tela de Consultas](screenshots/consultas.webp)

### Internações

![Tela de Internações](screenshots/internacoes.webp)

### Quartos

![Tela de Quartos](screenshots/quartos.webp)

### Emergências

![Tela de Emergências](screenshots/emergencias.webp)

### Cirurgias

![Tela de Cirurgias](screenshots/cirurgias.webp)

### Atendimentos

![Tela de Atendimentos](screenshots/atendimentos.webp)

### Indicadores

![Tela de Indicadores](screenshots/indicadores.webp)

---

## ❗️ Regras de Negócio

Regras do enunciado:

1. Um paciente poderá possuir diversas consultas e internações ao longo do tempo.
2. Consultas deverão estar associadas a um profissional da saúde responsável e a um paciente.
3. Um profissional não poderá possuir dois atendimentos agendados para o mesmo horário.
4. Um paciente não poderá possuir dois atendimentos simultâneos.
5. Um procedimento cirúrgico não poderá ser agendado se a sala já estiver reservada no mesmo período.
6. Um atendimento especializado exige profissional com a especialidade solicitada.
7. Uma internação deverá estar associada a um paciente e a um quarto com vaga disponível.
8. Um quarto não poderá ultrapassar sua capacidade máxima, e a alta libera a vaga.
9. O sistema deverá manter o histórico de consultas e internações dos pacientes.

Decisões e detalhes adotados pelo grupo (a lista completa está em [docs/REGRAS-DE-NEGOCIO.md](docs/REGRAS-DE-NEGOCIO.md)):

- **Janela de 30 minutos:** todo atendimento ocupa 30 minutos; dois atendimentos do mesmo profissional ou paciente conflitam se começarem com menos de 30 minutos de diferença.
- **Consulta:** precisa ser *confirmada* antes de ser *iniciada*. Estados finais: concluída, cancelada, não compareceu.
- **Emergência:** não ocupa a agenda do profissional, começa sem profissional (aguardando avaliação) e entra numa fila por prioridade. Enquanto aberta, bloqueia outros atendimentos do paciente, e o paciente não pode ter duas emergências abertas.
- **Cirurgia:** só cirurgião; a sala fica reservada por 120 minutos; cancelar libera a sala.
- **Internação:** um paciente só pode ter uma internação ativa; quarto lotado recusa a internação; transferências ficam registradas.
- **Cadastro:** CPF com 11 números e único; nascimento não pode ser futuro nem de mais de 120 anos; registro profissional no formato `CRM-UF número` e único; quarto com número numérico e andar de 0 a 99.
- **Erros:** sempre `{ "mensagem": "..." }` com status 400 (validação), 401 (login), 404 (não encontrado), 409 (duplicado) ou 422 (regra de negócio).

---

## 🧱 Arquitetura

```
React (front)  ──HTTP/JSON──▶  Controller ──▶ Service ──▶ Repository ──▶ Banco (MySQL/H2)
                                    │             │
                                    DTOs      Model (regras de domínio)
```

- **Controller:** recebe a requisição, valida o DTO (`@Valid`) e devolve a resposta; sem regra de negócio.
- **Service:** orquestra o caso de uso e controla transações.
- **Model:** entidades JPA com as regras (conflito de horário, vaga, transição de estado). Herança: `Pessoa → Paciente / ProfissionalSaude → (MedicoClinicoGeral, MedicoEspecialista, Cirurgiao)` e `Atendimento → Consulta (Rotina, Especializada) / AtendimentoEmergencia / ProcedimentoCirurgico`. `Internacao` não é um atendimento.
- **Exceções:** `RegraDeNegocioException` e suas filhas (`AtendimentoIndisponivelException`, `ProfissionalIncompativelException`, `QuartoSemVagasException`), traduzidas pelo `GlobalExceptionHandler`.
- **Interfaces funcionais:** `util/Consultas` (filtrar, ordenar, transformar, contar) e `util/CriteriosAtendimento` (critérios reutilizáveis).
- **Front-end:** páginas por área, serviços de API, hooks de carregamento de dados e componentes reutilizáveis (veja `frontend/README.md`).

---

## 🗄️ Banco de dados

O projeto usa **MySQL 8**. O motivo da escolha está em [docs/JUSTIFICATIVA-BANCO.md](docs/JUSTIFICATIVA-BANCO.md).

| Perfil | Banco | Dados |
|---|---|---|
| `dev` (padrão) | H2 em memória, não precisa instalar nada | apagados quando o servidor para |
| `mysql` | MySQL 8 em `localhost:3306`, banco `sistema_hospitalar` (criado automaticamente) | continuam salvos após reiniciar |

O perfil de entrega do projeto é o `mysql`. Cada máquina usa o seu próprio MySQL. Os testes sempre usam H2.

---

## ▶️ Como rodar

Requisitos: **JDK 25**, **Node.js** (com npm) e um **MySQL 8** (instalado ou via Docker). Para só experimentar, dispensa o MySQL (veja o perfil `dev`).

### 1. Banco de dados

**Opção A: MySQL instalado (Mac, com Homebrew)**

```bash
brew install mysql
brew services start mysql
```

O usuário `root` costuma vir sem senha; nesse caso não é preciso informar `DB_PASSWORD`.

**Opção B: Docker**

```bash
docker run --name mysql-hospital -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=sistema_hospitalar -p 3306:3306 -v mysql-hospital-data:/var/lib/mysql -d mysql:8
```

Nas próximas vezes, basta `docker start mysql-hospital`. O volume mantém os dados.

### 2. Back-end (porta 8080)

Linux, Mac ou Git Bash:

```bash
cd backend
DB_USER=root DB_PASSWORD=root ./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

PowerShell:

```powershell
cd backend
$env:DB_USER="root"
$env:DB_PASSWORD="root"
.\mvnw spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

Para rodar **sem instalar banco**, use o perfil padrão (H2): `./mvnw spring-boot:run`. Nesse modo os dados somem ao parar o servidor.

### 3. Front-end (porta 5173)

```bash
cd frontend
npm install
npm run dev
```

Abra `http://localhost:5173`. O Vite repassa tudo que começa com `/api` para `http://localhost:8080`, então o back-end precisa estar no ar.

### 4. Login de teste

- E-mail: `admin@hospital.com`
- Senha: `admin123`

O usuário é criado automaticamente na primeira inicialização do back-end. Se o sistema abrir direto no painel, é porque a sessão ficou salva no navegador: use **Sair** na barra superior. O login protege as telas do front-end; a API ainda não exige token (limitação conhecida). Detalhes em [docs/GUIA-LOGIN.md](docs/GUIA-LOGIN.md).

### 5. Roteiro de persistência no MySQL

Com o back rodando no perfil `mysql` (Terminal no Mac/Linux ou Git Bash no Windows), na raiz do projeto:

```bash
bash scripts/roteiro-persistencia.sh criar
# pare o back-end e suba de novo
bash scripts/roteiro-persistencia.sh conferir
```

O `criar` cadastra paciente, profissionais, quarto, consulta, internação, emergência e cirurgia, e confere que as regras de conflito continuam valendo no banco. O `conferir` confirma que tudo continua lá depois do reinício.

---

## 🧪 Testes

```bash
cd backend
./mvnw clean test
```

São **234 testes**, sem depender de MySQL (usam H2) nem do front-end:

| Tipo | O que cobre |
|---|---|
| Modelo (`model/`) | regras de domínio, transições de `StatusConsulta`, limites de quarto, idade do paciente |
| Serviço (`service/`) | casos de uso com Mockito (conflitos, vagas, indicadores, login) |
| Controller (`controller/`) | contratos HTTP com `@WebMvcTest`: status, JSON e mensagens de erro |
| Util (`util/`) | `Consultas` e `CriteriosAtendimento` (interfaces funcionais) |
| Integração (`integration/`) | fluxo completo da API sobre H2 |

---

## 🔌 Endpoints da API

Todos começam com `/api`.

| Recurso | Endpoints |
|---|---|
| `/auth` | `POST /login` |
| `/pacientes` | `POST`, `GET`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}`, `GET /{id}/historico` |
| `/profissionais` | `POST`, `GET`, `GET /disponiveis`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}`, `PATCH /{id}/status`, `POST /{id}/disponibilidades`, `DELETE /{id}/disponibilidades/{disponibilidadeId}`, `GET /{id}/procedimentos` |
| `/consultas` | `POST`, `GET` (filtro `status`), `GET /profissional/{profissionalId}`, `GET /{id}`, `PATCH /{id}/confirmar`, `/iniciar`, `/concluir`, `/cancelar`, `/falta`, `/remarcar` |
| `/atendimentos` | `GET` (filtros `pacienteId`, `profissionalId`, `situacao`) |
| `/emergencias` | `POST`, `GET` (filtro `status`), `GET /fila`, `GET /{id}`, `PATCH /{id}/iniciar`, `/prioridade`, `/concluir` |
| `/procedimentos` | `POST`, `GET` (filtro `status`), `GET /{id}`, `PATCH /{id}/iniciar`, `/concluir`, `/cancelar` |
| `/internacoes` | `POST`, `GET`, `GET /{id}`, `PUT /{id}`, `GET /{id}/transferencias`, `PATCH /{id}/quarto`, `PATCH /{id}/alta` |
| `/quartos` | `POST`, `GET`, `GET /disponiveis`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}` |
| `/indicadores` | `GET /consultas-realizadas` (parâmetros `inicio` e `fim`), `GET /atendimentos-por-modalidade`, `GET /atendimentos-por-profissional`, `GET /quartos` |

Exemplo de login:

```bash
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" \
  -d '{"email":"admin@hospital.com","senha":"admin123"}'
```

Erros voltam como `{ "mensagem": "..." }` com status 400, 401, 404, 409 ou 422.

---

## 📚 Documentação

| Documento | Conteúdo |
|---|---|
| [backend/README.md](backend/README.md) | Detalhes do back-end: pacotes, perfis, testes, convenções |
| [frontend/README.md](frontend/README.md) | Detalhes do front-end: telas, hooks, componentes, validação |
| [docs/REGRAS-DE-NEGOCIO.md](docs/REGRAS-DE-NEGOCIO.md) | Como cada regra foi implementada e decisões do grupo |
| [docs/JUSTIFICATIVA-BANCO.md](docs/JUSTIFICATIVA-BANCO.md) | Por que MySQL, perfis e tabelas |
| [docs/GUIA-LOGIN.md](docs/GUIA-LOGIN.md) | Passo a passo do login, limitações e próximos passos |
| docs/DIAGRAMA-CLASSES-SPRINT-1/2/3.md | Diagramas de classes (Mermaid) |

---

## 🎯 Características e Requisitos do Sistema

### Paciente

O sistema deverá armazenar:

- Nome
- CPF
- Data de nascimento
- Telefone
- Endereço
- E-mail para contato

### Profissional da Saúde

O sistema deverá armazenar:

- Nome
- Registro profissional
- Especialidade
- Telefone
- E-mail para contato

### Consulta

Uma consulta deverá possuir:

- Paciente
- Profissional responsável
- Data
- Horário
- Motivo da consulta
- Observações médicas

### Internação

Uma internação deverá possuir:

- Paciente
- Profissional responsável
- Quarto
- Data de entrada
- Data prevista de alta
- Data efetiva de alta
- Observações

### Quarto

Um quarto deverá possuir:

- Número de identificação
- Andar
- Capacidade máxima de pacientes
- Situação atual (disponível ou ocupado)

### Histórico Médico

O sistema deverá permitir consultar o histórico de um paciente contendo:

- Consultas realizadas
- Internações realizadas
- Informações relevantes registradas durante os atendimentos

---

## 📊 Diagrama de Classes

Abaixo encontra-se o diagrama de classes UML com a modelação estrutural do sistema:

### Diagrama original — Sprint 1

[Visualizar o Diagrama de Classes da Sprint 1](docs/DIAGRAMA-CLASSES-SPRINT-1.md)

### Diagrama da Sprint 2

[Visualizar o Diagrama de Classes da Sprint 2](docs/DIAGRAMA-CLASSES-SPRINT-2.md)

### Diagrama atualizado — Sprint 3

[Visualizar o Diagrama de Classes atualizado da Sprint 3](docs/DIAGRAMA-CLASSES-SPRINT-3.md)

Os diagramas das Sprints são mantidos em Mermaid, permitindo sua visualização diretamente no GitHub e sua atualização junto ao código-fonte.

---

## Cartões CRC

Os cartões CRC (Classe – Responsabilidade – Colaboração) mostram, de forma simples, o que cada classe do sistema faz e com quais outras classes ela precisa trabalhar.

## Caso de Uso: Gerenciar Pacientes

### Paciente

| Responsabilidades | Colaborações |
|---|---|
| 1. Conhecer seu nome<br>2. Conhecer seu CPF<br>3. Conhecer sua data de nascimento<br>4. Conhecer seu telefone<br>5. Conhecer seu endereço<br>6. Conhecer seu e-mail de contato<br>7. Conhecer suas consultas<br>8. Conhecer suas internações<br>9. Conhecer seu histórico médico | Consulta<br>Internação<br>Histórico Médico |

## Caso de Uso: Gerenciar Profissionais da Saúde

### Profissional da Saúde

| Responsabilidades | Colaborações |
|---|---|
| 1. Conhecer seu nome<br>2. Conhecer seu registro profissional<br>3. Conhecer sua especialidade<br>4. Conhecer seu telefone<br>5. Conhecer seu e-mail de contato<br>6. Conhecer suas consultas agendadas<br>7. Conhecer as internações sob sua responsabilidade<br>8. Verificar se está disponível em um horário | Consulta<br>Internação |

## Caso de Uso: Agendar Consulta

### Consulta

| Responsabilidades | Colaborações |
|---|---|
| 1. Conhecer seu paciente<br>2. Conhecer seu profissional responsável<br>3. Conhecer sua data<br>4. Conhecer seu horário<br>5. Conhecer o motivo da consulta<br>6. Conhecer suas observações médicas<br>7. Registrar observações médicas<br>8. Verificar se o profissional está disponível no horário | Paciente<br>Profissional da Saúde |

## Caso de Uso: Controlar Internação

### Internação

| Responsabilidades | Colaborações |
|---|---|
| 1. Conhecer seu paciente<br>2. Conhecer seu profissional responsável<br>3. Conhecer seu quarto<br>4. Conhecer sua data de entrada<br>5. Conhecer sua data prevista de alta<br>6. Conhecer sua data efetiva de alta<br>7. Conhecer suas observações<br>8. Verificar se o quarto tem vaga antes de internar<br>9. Registrar a alta do paciente | Paciente<br>Profissional da Saúde<br>Quarto |

### Quarto

| Responsabilidades | Colaborações |
|---|---|
| 1. Conhecer seu número de identificação<br>2. Conhecer seu andar<br>3. Conhecer sua capacidade máxima de pacientes<br>4. Conhecer sua situação atual (disponível ou ocupado)<br>5. Conhecer a quantidade de pacientes internados nele<br>6. Verificar se há vaga disponível<br>7. Atualizar sua situação conforme a ocupação | Internação |


## Caso de Uso: Consultar Histórico Médico

### Histórico Médico

| Responsabilidades | Colaborações |
|---|---|
| 1. Conhecer seu paciente<br>2. Conhecer as consultas realizadas do paciente<br>3. Conhecer as internações realizadas do paciente<br>4. Conhecer as informações relevantes registradas nos atendimentos<br>5. Fornecer o histórico completo do paciente | Paciente<br>Consulta<br>Internação |

---


## 🚦 Status

✅ Sprint 3 concluída: regras de negócio, filtros, indicadores, exceções personalizadas, testes (234 passando) e persistência em MySQL.

### Limitações conhecidas

- A API não exige token: o login protege as telas do front-end, mas os endpoints não verificam quem chama (JWT/Spring Security ficam como evolução; veja [docs/GUIA-LOGIN.md](docs/GUIA-LOGIN.md)).
- Não há cadastro de usuários: existe só o administrador criado pelo `DataSeeder`.
- O perfil (`Perfil`) existe, mas ainda não restringe funcionalidades.
- Cada máquina usa o seu próprio MySQL local; os dados não são compartilhados entre os integrantes.