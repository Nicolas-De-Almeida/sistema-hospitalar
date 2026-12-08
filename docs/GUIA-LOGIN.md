# Guia do login

Este documento explica como funciona o login do Sistema Hospitalar: o que foi criado, como o
fluxo acontece, como testar e quais são as limitações.

## 1. Como funciona

1. O usuário abre o sistema e, sem sessão salva, é levado para `/login`.
2. Digita e-mail e senha e clica em **Entrar**.
3. O React envia os dados para `POST /api/auth/login`.
4. O Spring Boot busca o usuário pelo e-mail, compara a senha com o hash guardado no banco e responde.
5. Se der certo, o front guarda o usuário (`id`, `nome`, `email`, `perfil`) no `localStorage` e abre o painel. Se der errado, mostra a mensagem de erro.

**Usuário de teste:** `admin@hospital.com` / `admin123`. Ele é criado pelo `DataSeeder` quando a tabela `usuarios` está vazia.

**Por que às vezes o sistema abre direto, sem pedir login?** Depois do primeiro login a sessão fica salva no navegador. Para ver a tela de login de novo, clique em **Sair** na barra superior.

## 2. Arquivos

### Back-end (`backend/src/main/java/trabalhoPratico/sistemaHospitalar/`)

| Arquivo | Função |
|---|---|
| `model/Usuario.java` | entidade da tabela `usuarios` (guarda `senhaHash`, nunca a senha) |
| `model/Perfil.java` | `ADMINISTRADOR`, `PROFISSIONAL_SAUDE`, `RECEPCIONISTA` |
| `repository/UsuarioRepository.java` | `findByEmail` |
| `dto/LoginRequest.java` | entrada: e-mail e senha, com validação (`@NotBlank`, `@Email`) |
| `dto/LoginResponse.java` | saída: id, nome, e-mail e perfil (sem a senha) |
| `service/AuthService.java` | regra do login |
| `controller/AuthController.java` | endpoint `POST /api/auth/login` |
| `exception/CredenciaisInvalidasException.java` | "e-mail ou senha inválidos" |
| `exception/GlobalExceptionHandler.java` | traduz exceções em respostas HTTP |
| `config/PasswordConfig.java` | bean do `BCryptPasswordEncoder` |
| `config/DataSeeder.java` | cria o administrador de teste (`app.seed-admin=true`) |

Teste: `backend/src/test/.../service/AuthServiceTest.java` (login correto, senha errada e e-mail inexistente, com Mockito).

### Front-end (`frontend/src/`)

| Arquivo | Função |
|---|---|
| `pages/Login.jsx` | tela de login |
| `services/authService.js` | chama a API e guarda/lê/apaga o usuário no `localStorage` |
| `components/RotaProtegida.jsx` | redireciona para `/login` quem não está logado |
| `App.jsx` | `/login` fora do layout; as demais rotas dentro de `RotaProtegida` e `Layout` |
| `components/topbar.jsx` | mostra o usuário logado e o botão **Sair** |
| `vite.config.js` | proxy de `/api` para `http://localhost:8080` |

## 3. Decisões técnicas

- **Senha com hash BCrypt.** O banco guarda só o hash; se vazar, as senhas não aparecem. O BCrypt usa "sal" aleatório, por isso a conferência é feita com `passwordEncoder.matches(...)`, nunca com `equals`.
- **Só `spring-security-crypto`.** Usamos apenas o BCrypt, sem o Spring Security completo, que bloquearia todas as rotas e exigiria configuração extra.
- **Mesma mensagem para e-mail e senha errados** (401, `{"mensagem": "E-mail ou senha inválidos."}`), para não revelar quais e-mails existem.
- **DTO em vez da entidade.** A resposta nunca expõe o `senhaHash`.
- **Camadas.** O controller só recebe e repassa; a regra está no service; o acesso ao banco está no repository.
- **Respostas de erro.** Falha de validação devolve 400; credenciais erradas, 401; ambas no formato `{ "mensagem": "..." }`.

## 4. Como testar

Com o back-end rodando (`cd backend && ./mvnw spring-boot:run`):

```bash
# 200 com id, nome, e-mail e perfil
curl -i -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" \
  -d '{"email":"admin@hospital.com","senha":"admin123"}'

# 401: senha errada
curl -i -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" \
  -d '{"email":"admin@hospital.com","senha":"errada"}'

# 400: e-mail vazio
curl -i -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" \
  -d '{"email":"","senha":"123"}'
```

Depois, no front (`cd frontend && npm run dev`), abra `http://localhost:5173`.

Para rodar os testes automáticos: `cd backend && ./mvnw test`.

## 5. Erros comuns

| Sintoma | Causa provável |
|---|---|
| "Não foi possível conectar ao servidor" | back-end desligado, ou `npm run dev` não foi reiniciado após mudar o `vite.config.js` |
| 401 com e-mail e senha certos | o MySQL já tinha um usuário com outra senha (o seeder só cria se a tabela estiver vazia) |
| Sistema abre sem pedir login | sessão salva no navegador; use **Sair** |
| Dados sumiram ao reiniciar | perfil `dev` (H2 em memória); use o perfil `mysql` para persistir |
| `Port 8080 was already in use` | outra execução do back-end ainda aberta |

