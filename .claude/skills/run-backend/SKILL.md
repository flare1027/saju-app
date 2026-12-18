---
name: run-backend
description: 사주 앱 백엔드(Spring Boot) 서버를 JDK 17로 켜고 http://localhost:8080 이 응답하는지 확인한다. 사용자가 백엔드를 켜 달라고 하거나 /run-backend 를 입력했을 때 사용.
---

# 백엔드 켜기

## 시크릿 키 규칙 (가장 중요)
- 토스 시크릿 키(`TOSS_SECRET_KEY`)를 채팅에 붙여 달라고 하지 않는다. 사용자가 채팅에 붙이면 쓰지 말고, 금고에 다시 넣고 아래 방법으로 등록하라고 안내한다.
- 키 값을 출력하거나 파일에 적거나 커밋하지 않는다. 있는지 없는지만 확인한다.

## 순서
1. 이미 켜져 있는지 확인한다. 8080 포트가 열려 있으면 새로 켜지 말고 "이미 켜져 있어요"라고 알려 준다.
   ```powershell
   [bool](Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue)
   ```
2. 시크릿 키가 Windows 사용자 환경변수에 등록돼 있는지 **값은 보지 않고** 확인한다.
   ```powershell
   [bool][Environment]::GetEnvironmentVariable("TOSS_SECRET_KEY","User")
   ```
   - `False`이면 서버를 켜지 말고 멈춘다. 사용자에게 두 가지 방법을 안내한다.
     - **한 번만 등록 (추천):** 새 PowerShell 터미널에서 직접 실행. 등록 후 VS Code를 다시 켜야 적용된다.
       `[Environment]::SetEnvironmentVariable("TOSS_SECRET_KEY", "test_gsk_실제키", "User")`
     - **직접 켜기:** cmd 터미널에서 `cd C:\workspace\saju-app\backend` → `set TOSS_SECRET_KEY=test_gsk_실제키` → `gradlew.bat bootRun`
   - AI 풀이용 `ANTHROPIC_API_KEY`도 같은 방법으로 **있는지만** 확인한다. 없어도 서버는 켠다. 다만 AI 풀이가 "만들지 못했어요"로 나온다고 알려 주고, 같은 방법(사용자 환경변수 등록)으로 넣으라고 안내한다.
3. JDK 17 경로를 찾는다. 이 컴퓨터에는 Java 8도 설치돼 있어서, 명시하지 않으면 Gradle이 Java 8로 실행되어 실패할 수 있다.
   ```powershell
   (Get-ChildItem "C:\Program Files\Eclipse Adoptium" -Directory | Where-Object Name -like 'jdk-17*' | Select-Object -First 1).FullName
   ```
4. `backend` 폴더에서 백그라운드로 실행한다. 같은 명령 안에서 `JAVA_HOME`과 사용자 환경변수의 키를 넣는다 (키 값을 명령에 직접 쓰지 않는다).
   ```powershell
   $env:JAVA_HOME = "<3번에서 찾은 경로>"
   $env:Path = "$env:JAVA_HOME\bin;$env:Path"
   $env:TOSS_SECRET_KEY = [Environment]::GetEnvironmentVariable("TOSS_SECRET_KEY","User")
   $env:ANTHROPIC_API_KEY = [Environment]::GetEnvironmentVariable("ANTHROPIC_API_KEY","User")
   .\gradlew.bat bootRun --console=plain
   ```
5. 최대 3분 동안 출력에서 `Started SajuApplication` 또는 실패(`APPLICATION FAILED`, `BUILD FAILED`, `Exception`)를 기다린다.
   - 성공: 켜졌다고 알려 준다.
   - `Database may be already in use`: 다른 백엔드가 이미 DB를 쓰고 있다는 뜻. 이미 켜져 있는 서버가 있는지 확인하라고 안내한다.
   - 그 밖의 실패: 오류 부분을 쉬운 말로 설명한다.
6. 마지막에 알려 줄 것:
   - 이 서버는 Claude 쪽에서 켠 것이라 VS Code 터미널 목록에는 보이지 않고, 대화를 끝내면 같이 꺼질 수 있다.
   - 화면을 보려면 프론트엔드(5173)도 켜져 있어야 한다 (`/run-frontend`).

## 참고
- Gradle wrapper는 8.14.3으로 고정돼 있다. VS Code가 9.x로 올리라고 해도 따르지 않는다 (Spring Boot 3.4.5와 맞지 않을 수 있다).
- 서버는 기본으로 127.0.0.1(내 컴퓨터)에서만 접속을 받는다.

사용자는 개발 초보이고 한국어로 대화한다. 쉬운 말로 짧게 설명한다.
