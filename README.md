# 사주 서비스 (결제 연동 1단계)

Spring Boot(백엔드) + React(프론트) + 토스페이먼츠 결제위젯으로 만든
"2027 신년운세 2,900원" 결제 흐름의 뼈대입니다.

## 결제 흐름

1. 프론트: 사주 보기 → "2,900원으로 전체 풀이 보기" 클릭
2. 프론트 → 서버 `POST /api/orders` : 주문 생성 (금액은 서버의 `Product` 가격으로 고정)
3. 프론트: 토스 결제위젯 표시 → `requestPayment()` → 토스 결제창
4. 토스 → `/payment/success?paymentKey=...&orderId=...&amount=...` 로 돌아옴
5. 프론트 → 서버 `POST /api/payments/confirm`
6. 서버: 주문 금액과 비교 → 토스 승인 API 호출 → 주문 상태 `PAID`
7. 프론트: 결제 완료 화면 (여기에 유료 풀이를 붙일 예정)

> 승인(6번)을 하지 않으면 결제가 확정되지 않습니다. 반드시 서버에서 해야 합니다.

## 준비물

1. **토스페이먼츠 개발자센터** 가입 → API 키 메뉴에서 **"결제위젯 연동 키"** 확인
   - 클라이언트 키: `test_gck_...` → 프론트 `.env`
   - 시크릿 키: `test_gsk_...` → 백엔드 환경변수 (절대 프론트나 Git에 넣지 말 것)
2. JDK 17 이상, Node.js 18 이상

## 실행

### 백엔드
```bash
cd backend
# Gradle Wrapper가 없으면 한 번만 생성 (Gradle이 설치돼 있어야 함)
gradle wrapper
# 시크릿 키를 환경변수로 넣고 실행
export TOSS_SECRET_KEY=test_gsk_본인키     # Windows PowerShell: $env:TOSS_SECRET_KEY="test_gsk_본인키"
./gradlew bootRun
```
- DB는 H2 파일 DB(`backend/data/`)를 씁니다. Oracle 호환 모드라 나중에 Oracle/PostgreSQL로 바꾸기 쉬워요.
- H2 콘솔: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:file:./data/saju`)

### 프론트엔드
```bash
cd frontend
cp .env.example .env    # 클라이언트 키 입력
npm install
npm run dev             # http://localhost:5173
```

## 테스트 결제

테스트 키로 결제하면 실제 돈이 빠져나가지 않습니다. 결제창에서 아무 카드나 선택해 진행하면 되고,
결과는 개발자센터의 테스트 결제 내역에서 확인할 수 있어요.

## 다음 할 일

- [ ] 시제품 페이지(사주 MVP)의 계산·풀이 화면을 `HomePage.jsx`로 옮기기
- [ ] 결제 완료 화면(`SuccessPage.jsx`)에 2027 신년운세 전체 풀이 표시 (`getOrder`로 PAID 확인 후)
- [ ] 회원 기능을 붙이면 `ANONYMOUS` 대신 회원별 `customerKey` 사용
- [ ] 실제 판매 전: 사업자등록, 통신판매업 신고, 토스페이먼츠 가맹 심사, 개인정보처리방침, 환불 정책
