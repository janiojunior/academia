# Autenticação e Autorização com JWT

## Visão Geral

A API Academia implementa autenticação baseada em **JWT (JSON Web Tokens)** e autorização com papéis/perfis. 

## Componentes Implementados

### 1. **Modelos**
- **Usuario**: Entidade que representa um usuário do sistema com login, senha (hash bcrypt) e perfil
- **Perfil**: Enum com os papéis disponíveis (ADM, PSICO, PACIENTE, ATENDENTE)

### 2. **Repositórios**
- **UsuarioRepository**: Acesso aos dados de usuários com busca por login

### 3. **Serviços**
- **TokenService**: Gera e valida tokens JWT (HS256)
- **UsuarioService**: Autentica usuários e gerencia operações relacionadas

### 4. **API**
- **AutenticacaoResource** (`/auth`):
  - `POST /auth/login`: Realiza login e retorna token JWT
  - `POST /auth/criar-usuario-teste`: Endpoint auxiliar para criar usuários em desenvolvimento

### 5. **DTOs**
- **LoginDTO**: Contém login e senha para autenticação
- **TokenResponseDTO**: Retorno com token JWT, login, perfil e ID do usuário

## Como Usar

### 1. Fazer Login

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "login": "admin",
    "senha": "admin"
  }'
```

**Resposta (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "login": "admin",
  "perfil": "ADM",
  "usuarioId": 1
}
```

### 2. Usar o Token para Acessar Endpoints Protegidos

```bash
curl -X GET http://localhost:8080/pacientes \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

## Configuração

### application.properties

```properties
# JWT Configuration for HMAC (HS256)
mp.jwt.verify.issuer=academia.unitins.br
mp.jwt.verify.algorithms=HS256
quarkus.smallrye-jwt.sign.algorithm=HS256
quarkus.smallrye-jwt.sign.key-id=academia-key
quarkus.smallrye-jwt.sign.secret=AcademiaSuperSecretKeyFor256BitHMACSignatureGenerationAndValidation
```

**⚠️ AVISO DE SEGURANÇA**: Em produção, a secret deve ser armazenada como variável de ambiente segura!

## Papéis/Perfis (Autorização)

| Perfil | Descrição | Endpoints |
|--------|-----------|-----------|
| ADM | Administrador com acesso total | Estados, Municípios, Pacientes, Psicólogos |
| PSICO | Psicólogo | Pacientes, Psicólogos |
| PACIENTE | Paciente do sistema | Pacientes (limitado) |
| ATENDENTE | Atendente | (a definir) |

## Endpoints Protegidos

Todos os endpoints de recursos (exceto `/auth/login`) requerem autenticação via JWT:

- `GET /pacientes` - Requer: ADM, PSICO, PACIENTE
- `POST /pacientes` - Requer: ADM, PSICO, PACIENTE
- `PUT /pacientes/{id}` - Requer: ADM, PSICO, PACIENTE
- `DELETE /pacientes/{id}` - Requer: ADM, PSICO, PACIENTE
- `GET /psicologos` - Requer: ADM, PSICO
- `POST /psicologos` - Requer: ADM, PSICO
- `PUT /psicologos/{id}` - Requer: ADM, PSICO
- `DELETE /psicologos/{id}` - Requer: ADM, PSICO
- `GET /estados` - Requer: ADM
- `POST /estados` - Requer: ADM
- `GET /municipios` - Requer: ADM
- `POST /municipios` - Requer: ADM

## Usuários de Teste (Desenvolvimento)

Endpoints de teste permitem criar usuários dinamicamente:

```bash
curl -X POST http://localhost:8080/auth/criar-usuario-teste \
  -H "Content-Type: application/json" \
  -d '{
    "login": "novo_usuario",
    "senha": "senha123"
  }'
```

**⚠️ AVISO**: Este endpoint deve ser removido ou protegido em produção!

## Testes

Execute os testes de autenticação:

```bash
./mvnw test -Dtest=AutenticacaoResourceTest
```

## Implementação Técnica

### Fluxo de Autenticação

1. Cliente envia `POST /auth/login` com login e senha
2. `AutenticacaoResource` valida as credenciais
3. `UsuarioService.autenticar()` verifica se o usuário existe e se a senha é válida
4. `TokenService.gerarToken()` gera um JWT com:
   - `upn`: login do usuário
   - `sub`: ID do usuário
   - `groups`: papéis/perfis do usuário
   - `exp`: expiração em 1 hora
   - Claims customizados: `aud` e `userId`
5. Retorna o token no corpo da resposta

### Fluxo de Autorização

1. Cliente inclui o token no header: `Authorization: Bearer <token>`
2. Quarkus Security intercepta a requisição
3. Valida a assinatura do token usando o secret
4. Extrai os `groups` do token
5. Verifica se o grupo está autorizado via `@RolesAllowed`
6. Se autorizado, processa a requisição
7. Se não autorizado, retorna 403 Forbidden

## Segurança

### Pontos Implementados

✅ Senhas com hash bcrypt (12 rounds)  
✅ Tokens JWT com assinatura HMAC  
✅ Expiração de token em 1 hora  
✅ Autorização baseada em papéis  

### Melhorias Futuras

- [ ] Refresh token para renovar sessão
- [ ] Rate limiting em `/auth/login`
- [ ] Logout/blacklist de tokens
- [ ] Auditoria de login/logout
- [ ] RSA (RS256) em produção em lugar de HMAC
- [ ] 2FA (autenticação de dois fatores)
- [ ] CORS apropriado para frontend

## Referências

- [SmallRye JWT](https://smallrye.io/smallrye-jwt/)
- [Quarkus Security](https://quarkus.io/guides/security)
- [JWT (json.org)](https://www.json.org/jwt.html)
- [bcrypt](https://github.com/patrickfav/bcrypt)
