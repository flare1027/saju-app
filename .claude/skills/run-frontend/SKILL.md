---
name: run-frontend
description: 사주 앱 프론트엔드(React + Vite) 개발 서버를 켜고 http://localhost:5173 이 응답하는지 확인한다. 사용자가 프론트엔드를 켜 달라고 하거나 /run-frontend 를 입력했을 때 사용.
---

# 프론트엔드 켜기

1. 이미 켜져 있는지 먼저 확인한다. 5173 포트가 열려 있으면 새로 켜지 말고 "이미 켜져 있어요"라고 알려 준다.
   ```powershell
   [bool](Get-NetTCPConnection -LocalPort 5173 -State Listen -ErrorAction SilentlyContinue)
   ```
2. `frontend` 폴더에 `node_modules`가 없으면 먼저 `npm install`을 실행한다.
3. `frontend` 폴더에서 `npm run dev`를 **백그라운드로** 실행한다 (서버는 계속 떠 있어야 하므로 끝날 때까지 기다리지 않는다).
4. 최대 30초 동안 http://localhost:5173 이 200으로 응답하는지 확인한다.
   - 응답하면: 주소와 함께 켜졌다고 알려 준다.
   - 응답하지 않으면: 백그라운드 출력의 마지막 부분을 읽고 오류를 설명한다.
5. `frontend/.env`가 없거나 `VITE_TOSS_CLIENT_KEY`가 비어 있으면 결제창이 뜨지 않는다고 알려 준다. 키 값을 채팅에 출력하지 않는다.
6. 마지막에 알려 줄 것:
   - 이 서버는 Claude 쪽에서 켠 것이라 VS Code 터미널 목록에는 보이지 않고, 대화를 끝내면 같이 꺼질 수 있다.
   - 결제까지 테스트하려면 백엔드(8080)도 켜져 있어야 한다 (`/run-backend`).

사용자는 개발 초보이고 한국어로 대화한다. 쉬운 말로 짧게 설명한다.
