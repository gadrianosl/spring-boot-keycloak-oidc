# Spring Boot + Keycloak + OpenID Connect

Terceiro exercício da série de autenticação: depois de Session Based e JWT com emissão própria, este projeto desloca a autenticação e a emissão dos tokens para um provedor de identidade externo (Keycloak).

## O que este projeto demonstra

- OpenID Connect (OIDC) para login do usuário no navegador.
- OAuth 2.0 Authorization Code Flow.
- Keycloak como Identity Provider / Authorization Server.
- Spring Boot como OAuth2 Client (`oauth2Login`).
- Spring Boot como OAuth2 Resource Server para validar Access Tokens JWT.
- Conversão de `realm_access.roles` em `ROLE_*`.
- Separação entre a cadeia web (login OIDC com sessão local) e a cadeia `/api/**` (Bearer JWT stateless).

> Importante: OAuth 2.0 é um framework de autorização. OIDC acrescenta uma camada padronizada de autenticação e identidade. JWT é o formato do token, não um protocolo de login.

## Requisitos

- JDK 26
- Maven 3.9+
- Docker e Docker Compose

## Executar

Na raiz do projeto:

```bash
docker compose up -d
./mvnw spring-boot:run
```

Se não houver Maven Wrapper no diretório, use:

```bash
mvn spring-boot:run
```

- Keycloak: http://localhost:8180
- Console administrativo: http://localhost:8180/admin (admin / admin)
- Spring Boot: http://localhost:8082

O realm `demo` é importado automaticamente pelo Keycloak na primeira inicialização do container.

## Usuários didáticos

| Usuário | Senha | Roles |
|---|---|---|
| aluno | aluno123 | user |
| admin | admin123 | user, admin |

Essas credenciais são exclusivamente para laboratório. Não reutilize em produção.

## Demonstração do login OIDC no navegador

1. Abra http://localhost:8082/.
2. Acesse http://localhost:8082/oauth2/authorization/keycloak.
3. O navegador será redirecionado ao Keycloak.
4. Entre com `aluno` / `aluno123`.
5. Após o consentimento/login, o Keycloak redireciona para `/login/oauth2/code/keycloak`.
6. Acesse http://localhost:8082/web/profile para inspecionar os dados do usuário autenticado.

O Spring atua como OAuth2 Client. Ele inicia o Authorization Code Flow, recebe o código de autorização e troca esse código por tokens no canal de back-end.

## Demonstração da API Resource Server

A API `/api/**` não usa a sessão web para autenticar chamadas. Ela exige um Access Token Bearer.

Obtenha um token pelo fluxo OIDC (aba Network do navegador ou ferramenta de desenvolvimento) e use-o apenas localmente. Não cole tokens reais em sites externos.

```bash
curl -i http://localhost:8082/api/public
curl -i http://localhost:8082/api/me
curl -i http://localhost:8082/api/admin
```

Com o Access Token obtido no fluxo OIDC:

```bash
export TOKEN='cole-aqui-o-access-token-de-laboratorio'
curl -i http://localhost:8082/api/me -H "Authorization: Bearer $TOKEN"
curl -i http://localhost:8082/api/admin -H "Authorization: Bearer $TOKEN"
unset TOKEN
```

Resultados esperados:
- `/api/public`: 200 sem token.
- `/api/me`: 401 sem token; 200 com token válido.
- `/api/admin`: 403 para `aluno`; 200 para `admin`.

O conversor em `SecurityConfig` lê `realm_access.roles` do Access Token e transforma, por exemplo, `admin` em `ROLE_admin`.

## Arquitetura: compare com seu projeto jwt_based

| `jwt_based` | Este projeto |
|---|---|
| `AuthController` recebe usuário/senha | Keycloak apresenta a tela de login |
| `AuthenticationManager` valida credenciais | Keycloak autentica o usuário |
| `TokenService` emite JWT | Keycloak emite tokens OIDC/OAuth |
| A aplicação mantém as chaves RSA | Keycloak publica metadados e chaves via discovery/JWKS |
| API valida o token emitido pela própria aplicação | Resource Server valida token emitido pelo Keycloak |
| Login próprio | Authorization Code Flow |

## Onde colocar breakpoints no IntelliJ

1. `SecurityConfig.webSecurity`: configuração da cadeia web.
2. `SecurityConfig.apiSecurity`: configuração da API stateless.
3. `JwtAuthenticationConverter`: conversão de roles do realm.
4. `WebController.profile`: usuário OIDC já autenticado.
5. `ApiController.me`: claims do JWT já validadas.

No código interno do Spring Security, acompanhe:
- `OAuth2AuthorizationRequestRedirectFilter`: inicia o redirecionamento ao provedor.
- `OAuth2LoginAuthenticationFilter`: processa o callback e o authorization code.
- `OidcAuthorizationCodeAuthenticationProvider`: troca o código e valida a resposta OIDC.
- `BearerTokenAuthenticationFilter`: extrai o Bearer Token das chamadas à API.
- `JwtAuthenticationProvider`: coordena a autenticação JWT.
- `NimbusJwtDecoder`: valida assinatura e claims do token.

Os nomes internos podem variar entre versões do Spring Security.

## Duas cadeias de segurança: por que existem?

- A cadeia web usa `oauth2Login()` e uma sessão local para manter o usuário autenticado no navegador.
- A cadeia da API usa `SessionCreationPolicy.STATELESS` e autenticação Bearer.
- Essa separação é intencional: o cookie de sessão do login web não deve autenticar automaticamente a API.

## Segurança e limitações do laboratório

- O segredo do cliente e as senhas são valores públicos de laboratório. Troque-os antes de qualquer ambiente compartilhado.
- O Keycloak está em `start-dev`, sem TLS. Use apenas localmente.
- O projeto não implementa refresh token manual, revogação própria nem cadastro de usuários.
- O logout local do Spring não deve ser confundido com logout global no provedor de identidade.
- Para produção, configure HTTPS, secrets externos, rotação/gestão de chaves, políticas de sessão, logout OIDC quando necessário, CORS/CSRF conforme o cliente e validação de audiência adequada.

## Próximas evoluções

1. Configurar audience e validar `aud` explicitamente no Resource Server.
2. Implementar logout OIDC com end-session endpoint.
3. Adicionar client credentials para comunicação serviço-a-serviço.
4. Mapear roles de client e grupos.
5. Subir Keycloak com banco persistente e configuração segura.

## Referências

- Spring Security OAuth2 Client: https://docs.spring.io/spring-security/reference/servlet/oauth2/client/index.html
- Spring Security Resource Server JWT: https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html
- Keycloak Server Administration Guide: https://www.keycloak.org/documentation
- OpenID Connect Core: https://openid.net/specs/openid-connect-core-1_0.html
- OAuth 2.0 Authorization Framework (RFC 6749): https://www.rfc-editor.org/rfc/rfc6749
