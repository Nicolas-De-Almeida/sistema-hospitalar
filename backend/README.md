# Back-end — Sistema Hospitalar

API REST em **Spring Boot 4.1.1** (Java 25) com Spring Data JPA. Contém o modelo de domínio com as regras de negócio do hospital, os endpoints, a persistência e os testes automatizados.

## Requisitos

- JDK 25
- Maven (não precisa instalar: o projeto traz o Maven Wrapper `./mvnw`)
- MySQL 8 (opcional: sem ele, o perfil `dev` usa H2 em memória)

## Como rodar

```bash
cd backend

# Perfil dev (padrão): H2 em memória, nada para instalar. Os dados somem ao parar.
./mvnw spring-boot:run

# Perfil mysql: dados persistidos no MySQL local
DB_USER=root DB_PASSWORD=suasenha ./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

No PowerShell: `$env:DB_USER="root"; $env:DB_PASSWORD="suasenha"; .\mvnw spring-boot:run "-Dspring-boot.run.profiles=mysql"`.

O servidor sobe em `http://localhost:8080`. Ao iniciar, o `DataSeeder` cria o usuário `admin@hospital.com` / `admin123` se a tabela `usuarios` estiver vazia.

## Configuração

| Arquivo | Função |
|---|---|
| `application.properties` | nome da aplicação e perfil ativo (`dev`) |
| `application-dev.properties` | H2 em memória (`MODE=MySQL`), `ddl-auto=create-drop`, mostra o SQL no terminal, `app.seed-admin=true` |
| `application-mysql.properties` | MySQL em `localhost:3306/sistema_hospitalar` (criado se não existir), `ddl-auto=update`, `DB_USER` (padrão `root`) e `DB_PASSWORD` |

A senha do banco nunca fica no repositório: vem da variável de ambiente `DB_PASSWORD`.

## Estrutura (`src/main/java/trabalhoPratico/sistemaHospitalar`)

| Pacote | Conteúdo |
|---|---|
| `model` | Entidades JPA e **regras de domínio**: `Pessoa`, `Paciente`, `ProfissionalSaude` (+ `MedicoClinicoGeral`, `MedicoEspecialista`, `Cirurgiao`), `Atendimento` (+ `Consulta`, `ConsultaRotina`, `ConsultaEspecializada`, `AtendimentoEmergencia`, `ProcedimentoCirurgico`), `Internacao`, `Quarto`, `TransferenciaQuarto`, `RegistroClinico`, `DisponibilidadeAtendimento`, `Endereco`, `Usuario`, `Perfil` |
| `model/enums` | `StatusConsulta`, `StatusEmergencia`, `PrioridadeEmergencia`, `StatusProcedimento`, `StatusInternacao`, `TipoQuarto`, `SituacaoQuarto`, `SalaCirurgica`, `TipoCirurgia`, `TipoRegistro`, `Especialidade`, `CategoriaProfissional`, `ModalidadeConsulta` |
| `repository` | Interfaces Spring Data JPA (`PacienteRepository`, `AtendimentoRepository`, `QuartoRepository` com bloqueio pessimista, etc.) |
| `service` | Casos de uso e transações: `PacienteService`, `ProfissionalService`, `ConsultaService`, `EmergenciaService`, `ProcedimentoCirurgicoService`, `InternacaoService`, `QuartoService`, `AtendimentoService`, `IndicadorService`, `AuthService` |
| `controller` | Endpoints REST (um por recurso) |
| `dto` | Objetos de entrada (`*Request`, com validação) e de saída (`*Response`) |
| `exception` | `RegraDeNegocioException` e filhas, `ConflitoException`, `RecursoNaoEncontradoException`, `CredenciaisInvalidasException`, `GlobalExceptionHandler` |
| `util` | `Consultas` (filtrar, ordenar, transformar, contar com `Predicate`/`Comparator`/`Function`), `CriteriosAtendimento` (critérios reutilizáveis), `Validacao` |
| `config` | `PasswordConfig` (BCrypt), `DataSeeder` |

## Modelo de domínio em resumo

- **Herança:** `Pessoa → Paciente | ProfissionalSaude → (clínico geral, especialista, cirurgião)`; `Atendimento → Consulta (rotina, especializada) | Emergência | Procedimento cirúrgico`. Cada hierarquia vira uma tabela única (`SINGLE_TABLE`) com coluna discriminadora.
- **Polimorfismo:** `Atendimento` define `validarCondicoes()`, `ocupaAgenda()` e `getSituacao()`, que cada modalidade implementa do seu jeito (por exemplo, a emergência não ocupa a agenda).
- **Internação não é atendimento:** liga paciente, profissional e quarto e registra as transferências.
- **Regras no modelo:** conflito de horário (janela de 30 min), sala cirúrgica (120 min), vaga de quarto, ciclo de estados da consulta, validações de CPF, registro profissional, andar e data de nascimento.

Diagramas completos em [`../docs/`](../docs) e regras em [`../docs/REGRAS-DE-NEGOCIO.md`](../docs/REGRAS-DE-NEGOCIO.md).

## Respostas de erro

Sempre `{ "mensagem": "..." }`:

| Status | Quando |
|---|---|
| 400 | validação de campos (`@Valid`) |
| 401 | e-mail ou senha incorretos |
| 404 | recurso não encontrado |
| 409 | duplicidade (CPF, registro profissional, número de quarto) |
| 422 | regra de negócio violada |

## Endpoints

Resumo (todos sob `/api`). A tabela completa está no [README da raiz](../README.md#-endpoints-da-api).

`/auth` · `/pacientes` · `/profissionais` · `/consultas` · `/atendimentos` · `/emergencias` · `/procedimentos` · `/internacoes` · `/quartos` · `/indicadores`

## Testes

```bash
./mvnw clean test
```

234 testes, sempre sobre H2 (nunca tocam o MySQL):

- **model:** `RegrasDeDominioTest`, `StatusConsultaTest`
- **service:** um teste por service, com Mockito
- **controller:** `@WebMvcTest` + `@MockitoBean` por controller
- **util:** `ConsultasTest`, `CriteriosAtendimentoTest`
- **integration:** `ApiSprint2IntegrationTest` (fluxo completo)

Para rodar uma classe: `./mvnw test -Dtest=ConsultaServiceTest`.

## Roteiro de persistência

Com o perfil `mysql` ativo, `scripts/roteiro-persistencia.sh criar` e depois `conferir` que os dados e as regras continuam valendo no MySQL após reiniciar o servidor.
