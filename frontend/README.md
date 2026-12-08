# Front-end — Sistema Hospitalar

Interface web em **React 19** com **Vite**, **Tailwind CSS v4** e **React Router**. Consome a API do back-end (`/api`).

## Requisitos

- Node.js e npm
- Back-end rodando em `http://localhost:8080` (veja [`../backend/README.md`](../backend/README.md))

## Como rodar

```bash
cd frontend
npm install
npm run dev
```

Abra `http://localhost:5173`. Login de teste: `admin@hospital.com` / `admin123`.

| Comando | O que faz |
|---|---|
| `npm run dev` | servidor de desenvolvimento com recarga automática |
| `npm run build` | gera a versão de produção em `dist/` |
| `npm run preview` | serve o build localmente |
| `npm run lint` | roda o ESLint |

O `vite.config.js` tem um **proxy**: tudo que o front pede em `/api` é repassado para `http://localhost:8080`, evitando problemas de CORS. Reinicie o `npm run dev` se mudar esse arquivo.

## Telas

| Rota | Tela | O que faz |
|---|---|---|
| `/login` | Login | autenticação (fora do layout) |
| `/` | Início | resumo geral |
| `/pacientes` | Pacientes | cadastro, busca por nome ou CPF, prontuário (histórico médico) |
| `/profissionais` | Profissionais | cadastro por categoria, ativar/inativar, expediente semanal |
| `/consultas` | Consultas | agendar, confirmar, iniciar, concluir, cancelar, falta, remarcar |
| `/internacoes` | Internações | nova internação, edição, transferência de quarto, alta |
| `/quartos` | Quartos | cadastro, vagas, pacientes e histórico do quarto |
| `/emergencias` | Emergências | registrar, fila por prioridade, iniciar avaliação, concluir |
| `/procedimentos` | Cirurgias | agendar com sala, iniciar, concluir, cancelar |
| `/atendimentos` | Atendimentos | lista com filtros de paciente, profissional e situação |
| `/indicadores` | Indicadores | consultas por período, por modalidade, por profissional e quartos |

Todas as rotas, exceto `/login`, passam por `RotaProtegida` (exige usuário logado) e pelo `Layout` (menu lateral e barra superior com o botão **Sair**).

## Estrutura (`src/`)

| Pasta | Conteúdo |
|---|---|
| `pages/` | uma página por área (`PainelPacientes`, `PainelConsultas`, ..., `Login`) |
| `components/` | peças reutilizáveis: `layout`, `sidebar`, `topbar`, `RotaProtegida`, `AbasFiltro`, `CampoFiltro`, `BarrasContagem`, `AvisoErro`, `BadgeStatus`, `BotaoAcao`, `LinhaEstado` |
| `components/modals/` | formulários e confirmações em janela (paciente, profissional, consulta, internação, quarto, emergência, procedimento, prontuário, etc.) |
| `hooks/` | `useDados` (carrega dados da API), `useDadosAoAbrir` (carrega ao abrir um modal), `useAcao` (executa ação e recarrega a lista, guardando o erro) |
| `services/` | `api.js` (função única de chamada ao back), `hospitalService.js` (funções por endpoint), `authService.js` (login e sessão), `localidades.js` |
| `utils/` | `mascaras.js` (CPF, telefone, CEP, registro profissional), `validacaoFormulario.js`, `rotulos.js` (textos dos enums), `Calendario.js`, `primeiraLetraMaiuscula.js` |

## Como a comunicação com a API funciona

1. Uma página chama uma função de `services/hospitalService.js`.
2. Ela usa `api()` de `services/api.js`, que faz o `fetch` em `/api/...` e converte erros do back (`{ "mensagem": "..." }`) em `Error` com a mensagem em português.
3. O hook (`useDados`/`useAcao`) guarda os dados, o estado de carregamento e o erro; a página mostra `LinhaEstado` ou `AvisoErro` conforme o caso.

## Formulários e validação

- Os formulários usam `noValidate` e a função `validando(...)` de `utils/validacaoFormulario.js`, para mostrar mensagens em português em vez das do navegador.
- Máscaras: CPF, telefone, CEP e registro profissional (`CRM-UF número`, aceita digitar `MG123`).
- As regras de negócio **não** são duplicadas no front: se o back recusar (por exemplo, horário ocupado), a mensagem aparece em um aviso na tela.
- Ações indisponíveis ficam escondidas: o botão "Iniciar" só aparece em consultas confirmadas.

## Login e sessão

`authService.js` chama `POST /api/auth/login` e guarda o usuário em `localStorage` (`usuarioLogado`). `RotaProtegida` redireciona para `/login` quando não há usuário. É uma proteção apenas visual: a API ainda não exige token (veja [`../docs/GUIA-LOGIN.md`](../docs/GUIA-LOGIN.md)).

## Dados de exemplo

`src/data/` guarda JSONs de teste usados durante o desenvolvimento das telas.