# 🏥 Sistema Hospitalar

Projeto de sistema hospitalar desenvolvido como trabalho prático da disciplina de Programação Modular

---

## 💡 Objetivo

Desenvolver um Sistema de Informação Hospitalar para gerenciar as operações de um hospital, centralizando informações de pacientes, profissionais da saúde, consultas, internações e quartos.

O sistema será desenvolvido utilizando conceitos de Programação Orientada a Objetos (POO), arquitetura em camadas, API REST com Spring Boot, persistência de dados, tratamento de exceções e testes automatizados.

---

## 👥 Alunos Integrantes

- Nicolas De Almeida
- Diogo Gouvêa Bastos Braga
- Rafael Galileu Thales Oliveira
- Matheus Balsamão
- Matheus Nicoli Andrade Coelho

## 🌐 Tecnologias

- Java 25 e Spring Boot (API REST)
- Spring Data JPA
- MySQL 8 (banco do projeto) e H2 (perfil de desenvolvimento)
- Maven
- React, Vite, Tailwind, HTML, CSS e JavaScript (front-end)
- JUnit (testes automatizados)

---

## 🎯 Funcionalidades

- Gerenciamento de pacientes e profissionais da saúde
- Agendamento e controle de consultas (rotina e especializada)
- Atendimentos de emergência com fila por prioridade
- Procedimentos cirúrgicos com reserva de sala cirúrgica
- Controle de internações, quartos e trocas de quarto
- Controle de disponibilidade dos profissionais
- Histórico de atendimentos e internações do paciente
- Filtros de atendimentos por paciente, profissional e situação
- Indicadores gerenciais (consultas realizadas, atendimentos por modalidade e por profissional, quartos ocupados e disponíveis)
- Login de usuários

---

## ❗️ Regras de Negócio

1. Um paciente poderá possuir diversas consultas e internações ao longo do tempo.
2. Consultas deverão estar associadas a um profissional da saúde responsável e a um paciente.
3. Um profissional não poderá possuir dois atendimentos agendados para o mesmo horário.
4. Um paciente não poderá possuir dois atendimentos simultâneos.
5. Um procedimento cirúrgico não poderá ser agendado se a sala já estiver reservada no mesmo período.
6. Um atendimento especializado exige profissional com a especialidade solicitada.
7. Uma internação deverá estar associada a um paciente e a um quarto com vaga disponível.
8. Um quarto não poderá ultrapassar sua capacidade máxima, e a alta libera a vaga.
9. O sistema deverá manter o histórico de consultas e internações dos pacientes.

As decisões de cada regra (janela de 30 minutos, emergência fora da agenda, duração da cirurgia, exceções personalizadas) estão em [docs/REGRAS-DE-NEGOCIO.md](docs/REGRAS-DE-NEGOCIO.md).

---

## 🗄️ Banco de dados

O projeto usa MySQL. O motivo da escolha está em [docs/JUSTIFICATIVA-BANCO.md](docs/JUSTIFICATIVA-BANCO.md).

Há dois perfis do Spring:

| Perfil | Banco | Dados |
|---|---|---|
| `dev` (padrão) | H2 em memória, não precisa instalar nada | apagados quando o servidor para |
| `mysql` | MySQL 8 | continuam salvos após reiniciar |

O perfil de entrega do projeto é o `mysql`.

---

## ▶️ Como rodar

Requisitos: JDK 25, Node.js e Docker (ou um MySQL 8 instalado).

### 1. Banco de dados (MySQL com Docker)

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

Para rodar sem instalar banco, use o perfil padrão: `./mvnw spring-boot:run`.

### 3. Front-end

```bash
cd frontend
npm install
npm run dev
```

### 4. Login de teste

- E-mail: `admin@hospital.com`
- Senha: `admin123`

O usuário é criado automaticamente ao iniciar o back-end. O login protege as telas do front-end; a API ainda não exige token (limitação conhecida). Detalhes em [docs/GUIA-LOGIN.md](docs/GUIA-LOGIN.md).

### 5. Testes

```bash
cd backend
./mvnw test
```

### 6. Roteiro de persistência no MySQL

Com o back rodando no perfil `mysql`, use o Git Bash na raiz do projeto:

```bash
bash scripts/roteiro-persistencia.sh criar
# pare e suba o back de novo
bash scripts/roteiro-persistencia.sh conferir
```

---

## 🔌 Endpoints da API

Todos começam com `/api`.

| Recurso | Endpoints |
|---|---|
| `/auth` | `POST /login` |
| `/pacientes` | `POST`, `GET`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}`, `GET /{id}/historico` |
| `/profissionais` | `POST`, `GET`, `GET /disponiveis`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}`, `PATCH /{id}/status`, `POST /{id}/disponibilidades`, `DELETE /{id}/disponibilidades/{disponibilidadeId}` |
| `/consultas` | `POST`, `GET` (filtro `status`), `GET /profissional/{profissionalId}`, `GET /{id}`, `PATCH /{id}/confirmar`, `/iniciar`, `/concluir`, `/cancelar`, `/falta`, `/remarcar` |
| `/atendimentos` | `GET` (filtros `pacienteId`, `profissionalId`, `situacao`) |
| `/emergencias` | `POST`, `GET` (filtro `status`), `GET /fila`, `GET /{id}`, `PATCH /{id}/iniciar`, `/prioridade`, `/concluir` |
| `/procedimentos` | `POST`, `GET` (filtro `status`), `GET /{id}`, `PATCH /{id}/iniciar`, `/concluir`, `/cancelar` |
| `/internacoes` | `POST`, `GET`, `GET /{id}`, `PUT /{id}`, `GET /{id}/transferencias`, `PATCH /{id}/quarto`, `PATCH /{id}/alta` |
| `/quartos` | `POST`, `GET`, `GET /disponiveis`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}` |
| `/indicadores` | `GET /consultas-realizadas` (parâmetros `inicio` e `fim`), `GET /atendimentos-por-modalidade`, `GET /atendimentos-por-profissional`, `GET /quartos` |

Os erros de regra de negócio voltam como `{ "mensagem": "..." }` com status 422 (regra), 409 (conflito) ou 404 (não encontrado).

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

✅ Sprint 3 concluída: regras de negócio, filtros, indicadores, exceções personalizadas, testes e persistência em MySQL.
