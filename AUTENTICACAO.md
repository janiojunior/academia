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
- **TokenService**: Gera JWTs assinados com RS256
- **UsuarioService**: Autentica usuários e gerencia operações relacionadas

### 4. **API**
- **AutenticacaoResource** (`/auth`):
  - `POST /auth/login`: Realiza login e retorna token JWT
  - `GET /auth/me`: Retorna os dados do usuário autenticado
  - `PUT /auth/alterar-senha`: Altera a senha do usuário autenticado
  - `POST /auth/usuarios`: Cria um usuário (somente ADM)

### 5. **DTOs**
- **LoginDTO**: Contém login e senha para autenticação
- **TokenResponseDTO**: Retorno com token JWT, login, todos os perfis e ID do usuário
- **CriarUsuarioDTO**: Dados para criar usuário e selecionar os perfis/vínculos
- **AlterarSenhaDTO** e **UsuarioResponseDTO**: Alteração de senha e dados do usuário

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
  "perfis": [
    { "id": 1, "nome": "Administrador" }
  ],
  "usuarioId": 1
}
```

### 2. Usar o Token para Acessar Endpoints Protegidos

```bash
curl -X GET http://localhost:8080/pacientes \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

### 3. Criar um usuário

Somente um usuário com perfil `ADM` pode criar contas. Informe uma pessoa existente,
um ou mais perfis e o vínculo existente de paciente e/ou psicólogo quando esses perfis
forem selecionados. Os registros de paciente/psicólogo precisam pertencer à pessoa
informada. O banco precisa ter ao menos um usuário ADM previamente provisionado para
autorizar essa operação; não há cadastro público de administradores.

```bash
curl -X POST http://localhost:8080/auth/usuarios \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token-adm>" \
  -d '{
    "login": "novo_usuario",
    "senha": "senha123",
    "pessoaId": 1,
    "perfis": ["PACIENTE", "ATENDENTE"],
    "pacienteId": 1
  }'
```

`perfis` aceita qualquer combinação de `ADM`, `PSICO`, `PACIENTE` e `ATENDENTE`.
Quando `PACIENTE` for informado, `pacienteId` é obrigatório; para `PSICO`, informe
`psicologoId`. Os perfis `ADM` e `ATENDENTE` não possuem entidades próprias no modelo
atual e ficam registrados no conjunto de perfis do usuário.

## Configuração

### application.properties

```properties
# JWT Configuration (RS256)
mp.jwt.verify.issuer=academia.unitins.br
mp.jwt.verify.publickey.algorithm=RS256
smallrye.jwt.new-token.signature-algorithm=RS256
%dev.mp.jwt.verify.publickey.location=jwt-public.pem
%dev.smallrye.jwt.sign.key.location=jwt-private.pem
%prod.mp.jwt.verify.publickey.location=classpath:jwt-public.pem
%prod.smallrye.jwt.sign.key.location=${JWT_PRIVATE_KEY_LOCATION:jwt-private.pem}
```

No perfil `dev`, as chaves são carregadas da raiz do projeto. No perfil `prod`, a
chave pública é distribuída no pacote e a chave privada permanece externa. Configure
`JWT_PRIVATE_KEY_LOCATION` para apontar para a chave privada quando ela não estiver
no diretório de trabalho:

```bash
JWT_PRIVATE_KEY_LOCATION=/caminho/seguro/jwt-private.pem \
  java -jar target/quarkus-app/quarkus-run.jar
```

No perfil `test`, o Quarkus gera um par RSA efêmero. Para gerar o par local:

```bash
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:3072 -out jwt-private.pem
openssl pkey -in jwt-private.pem -pubout -out jwt-public.pem
```

Nunca compartilhe nem versione `jwt-private.pem`. Em produção, guarde-a em um local
seguro e informe seu caminho por `JWT_PRIVATE_KEY_LOCATION`. Distribua somente a
chave pública para os serviços que precisam validar os tokens.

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
3. Valida a assinatura do token usando a chave pública RSA
4. Extrai os `groups` do token
5. Verifica se o grupo está autorizado via `@RolesAllowed`
6. Se autorizado, processa a requisição
7. Se não autorizado, retorna 403 Forbidden

## Segurança

### Pontos Implementados

✅ Senhas com hash bcrypt (12 rounds)  
✅ Tokens JWT com assinatura RSA (RS256)
✅ Expiração de token em 1 hora  
✅ Autorização baseada em papéis  

### Melhorias Futuras

- [ ] Refresh token para renovar sessão
- [ ] Rate limiting em `/auth/login`
- [ ] Logout/blacklist de tokens
- [ ] Auditoria de login/logout
- [ ] 2FA (autenticação de dois fatores)
- [ ] CORS apropriado para frontend

## Referências

- [SmallRye JWT](https://smallrye.io/smallrye-jwt/)
- [Quarkus Security](https://quarkus.io/guides/security)
- [JWT (json.org)](https://www.json.org/jwt.html)
- [bcrypt](https://github.com/patrickfav/bcrypt)
