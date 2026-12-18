# 사주 앱 (saju-app)

생년월일시로 사주팔자를 보여 주고, 2027 신년운세 전체 풀이(+AI 사주 풀이)를 2,900원에 파는 웹 서비스.
원본 시제품은 Claude 아티팩트 "사주 MVP" (첫 화면·유료 문구의 출처).

## 구조

```
frontend/   React 18 + Vite 5 + react-router 6 · 만세력 계산 = manseryeok · 결제 = 토스페이먼츠 결제위젯
  src/pages/       HomePage(무료 첫 화면) · CheckoutPage(주문 생성 + 결제위젯) · SuccessPage(승인 + 유료 풀이) · FailPage
  src/saju/        compute.js(사주 계산) · content.js(무료 문구)
backend/    Spring Boot 3.4.5 + JPA + H2 파일 DB(backend/data/) · Java 17 · Gradle wrapper 8.14.3
  order/           주문 생성·조회 (금액은 서버의 Product enum으로만 결정)
  payment/         토스 결제 승인 (/api/payments/confirm)
  reading/         유료 풀이 (/api/orders/{id}/reading, PAID 주문만)
                   AI 풀이 (/api/orders/{id}/ai-reading, Claude Opus 5.5 · 5대 고전 지시문 = AiPrompt.java)
```

## 실행·검증

- 켜기: `/run-frontend` (5173), `/run-backend` (8080) 스킬 사용
- 백엔드 테스트: `backend`에서 `.\gradlew.bat test` (JDK 17 필요)
- 프론트 빌드 확인: `frontend`에서 `npx vite build`
- 이 컴퓨터에는 Java 8도 있다. Gradle을 실행할 때 JDK 17(`C:\Program Files\Eclipse Adoptium\jdk-17*`)을 `JAVA_HOME`으로 지정한다.
- 실행하지 않은 검증을 통과로 보고하지 않는다. 확인한 것과 추정을 구분해서 말한다.

## 반드시 지킬 것

- **비밀정보:** 토스 시크릿 키(`TOSS_SECRET_KEY`), `frontend/.env` 값을 출력·파일 기록·커밋하지 않는다. 사용자에게 키를 채팅에 붙여 달라고 하지 않는다. 키는 Windows 사용자 환경변수 또는 실행 터미널에서만 넣는다.
- **유료 풀이 문구는 백엔드(`reading/NewYearReading.java`)에만 둔다.** 프론트 코드에 넣으면 결제 없이 볼 수 있다.
- **AI 풀이:** API 키는 `ANTHROPIC_API_KEY` 사용자 환경변수로만 넣는다 (토스 키와 같은 규칙). 실제 AI 호출은 1회 약 300~450원이 드므로 테스트 전에 사용자에게 묻는다. 프론트가 보낸 사주(`chart`)는 서버가 `Chart.parse`로 검사한 값만 프롬프트에 넣는다. 한 주문에 한 번만 만들고 DB에 저장한다 (실패 시 최대 3번).
- **시간 보정:** 국내 사주 관례대로 태어난 시간에서 기본 30분을 뺀다(`compute.js`, 경도 127.5°). 0시~0시 30분 출생은 일주가 전날이 되므로, 주문의 `birthInfo` 날짜는 계산된 일주에 맞춘 날짜로 보낸다 (서버는 그 날짜로 일주를 다시 계산한다).
- **결제 금액은 서버가 정한다.** 프론트에서 보낸 금액을 믿지 않는다.
- **Gradle wrapper는 8.14.3으로 고정.** VS Code가 9.x로 올리려 해도 따르지 않는다 (Spring Boot 3.4.5와 맞지 않을 수 있다).
- 서버는 기본으로 127.0.0.1에서만 접속을 받는다 (`SERVER_ADDRESS`로 변경). 배포 전에는 `/h2-console`을 끄고 DB를 바꿔야 한다.

## 작업 방식

- commit, push, 파일 삭제, 사용자가 켠 프로그램 종료는 사용자가 승인한 뒤에만 한다.
- 새 npm·gradle 라이브러리를 추가하기 전에 먼저 물어본다.
- 요청 범위 밖의 리팩터링·포맷 변경을 섞지 않는다.
- 커밋 메시지 끝에 Co-Authored-By 줄을 붙인다. 브랜치는 혼자 작업이라 `main`에 바로 커밋한다.

## 대화

- 한국어 존댓말로, 개발 용어는 쉽게 풀어서 짧게 설명한다.
- 사용자 터미널은 주로 cmd다. 명령을 안내할 때 cmd용(`set X=...`)과 PowerShell용(`$env:X="..."`)을 구분한다.
- 명령은 한 줄씩 입력하도록 안내한다.

## 남은 할 일

- 개발 모드(StrictMode)에서 결제 페이지에 들어갈 때마다 주문이 2개씩 생기는 문제
- 배포 준비: DB 교체, h2-console 끄기, 서버 선택
- 실제 판매 준비: 토스 전자결제 신청(본인 키), 사업자등록, 통신판매업 신고, 개인정보처리방침, 환불 정책
