# SSO 연동 모듈

Java/Spring 기반의 싱글 사인온(SSO) 연동 모듈입니다.  
실제 기업 환경에서 여러 인증 공급자(IdP)와 연동한 경험을 바탕으로 안전하고 효율적인 인증 기능을 제공합니다.

## 주요 기능 (Features)

- Keycloak SSO 연동
- Microsoft Azure AD 연동
- PKCE(Code Challenge / Verifier) 기반 인증으로 보안 강화
- CSRF 방지를 위한 state 적용
- OAuth 2.0 기반 표준 인증 체계 구축

## 기술 스택 (Tech Stack)

- **Back End**: Java, Spring Boot, REST API
- **인증/보안**: Keycloak, Microsoft Azure AD, OAuth 2.0 (PKCE)
- **개발 환경**:
    - 언어: Java 17
    - 프레임워크: Spring Boot 3.4.2
    - 빌드 툴: Gradle

## Error Handling

예외 발생 시 `SSOException`을 통해 공통 코드/메시지 구조를 반환

```json
{
  "code": "SSO-0000",
  "message": "SUCCESS",
  "data": {}
}
```

## 요구사항 (Requirements)

- JDK 17+
- Gradle 8.x
- 인증 공급자(IdP)와의 연동을 위한 인증 정보 사전 협의 필요

## run

```shell
git clone [프로젝트_레포지토리_주소]
cd [프로젝트_폴더명]
```

```shell
./gradlew bootRun
```

## keycloak 연동 프로세스

1️⃣ 클라이언트 → 서버에 로그인 URL 요청 (Return URL 포함) <br>
2️⃣ 서버에서 Keycloak 로그인 페이지로 리디렉션 <br>
3️⃣ 사용자가 Keycloak 로그인 페이지에서 로그인 또는 회원가입 진행 <br>
4️⃣ 로그인 성공 시 기존 도메인으로 OAuth 2.0 인증 정보 반환 <br>
5️⃣ 서버에서 반환된 OAuth 2.0 데이터로 토큰 요청 (Client ID, Secret 활용) <br>
6️⃣ 토큰 정보를 이용해 내부 DB 조회 및 신규 사용자 등록 <br>
7️⃣ 세션 처리 후 메인 페이지로 이동

## Azure AD OAuth 2.0 인증 프로세스 🌐

1️⃣ 클라이언트 → 서버에 로그인 URL 요청 (Return URL 포함) <br>
2️⃣ 서버에서 Azure AD 로그인 페이지로 리디렉션 <br>
3️⃣ 사용자가 Azure AD 로그인 페이지에서 인증 진행 <br>
4️⃣ 로그인 성공 시 기존 도메인으로 OAuth 2.0 인증 정보 반환 <br>
5️⃣ 서버에서 반환된 OAuth 2.0 데이터로 토큰 요청 (Client ID, Secret 활용) <br>
6️⃣ 토큰 정보를 이용해 내부 DB 조회 및 신규 사용자 등록 <br>
7️⃣ 세션 처리 후 메인 페이지로 이동


## 💡 Issues

## 📝 Posting

[[SSO Micro] Microsoft Azure AD(OAuth2.0) SSO 연동 도입기](https://sunghomong.github.io/posts/service-sso-java02/) <br>
[[SSO Keycloak] SSO 연동 도입기](https://sunghomong.github.io/posts/service-sso-java01/)

## 🖥 References

### git

[https://github.com/keycloak/keycloak](https://github.com/keycloak/keycloak)

### REST API

[https://learn.microsoft.com/ko-kr/azure/active-directory-b2c/openid-connect](https://learn.microsoft.com/ko-kr/azure/active-directory-b2c/openid-connect)
