# AI Meeting Helper (Java & Gemini API 기반 회의록 분석 CLI)

비정형 텍스트 회의록(`.txt`)을 입력받아 **핵심 요약(3줄)**을 출력하고, 추출된 **할 일(Action Item) 목록을 엑셀 호환 CSV 파일(`.csv`)로 자동 변환**해 주는 자바 기반 업무 자동화 CLI 툴입니다.

---

## 1. 기획 의도 및 AI 활용 차별점

일반 사용자가 웹 채팅창에서 AI를 단순 검색·질의응답 도구로 사용하는 것과 달리, **개발자이자 AI 전공자 관점에서 AI를 '하나의 소프트웨어 부품(모듈)'으로 시스템에 통합하는 것**에 초점을 맞췄습니다.

* **출력 포맷 강제 (Structured Output):** 단순 프롬프트 지시에만 의존하지 않고, API 요청 시 `responseMimeType: "application/json"`과 낮은 `temperature(0.2)` 값을 설정해 일관된 JSON 응답을 유도했습니다.
* **데이터 파이프라인화:** AI의 비정형 텍스트 응답을 `Gson`으로 자바 객체(`MeetingReport`, `ActionItem`)에 매핑하고, 후처리(CSV 이스케이프 및 UTF-8 BOM)를 거쳐 실무에서 바로 쓸 수 있는 파일로 변환합니다.
* **보안 및 예외 처리:** API 키는 소스 코드에 하드코딩하지 않고 환경변수(`System.getenv`)로 분리했으며, 네트워크 오류·HTTP 상태코드·파일 입출력 예외를 각각 처리해 비정상 종료를 방지했습니다.

---

## 2. 기술 스택

* **Language:** Java 21
* **Build Tool:** Gradle (Groovy)
* **HTTP Client:** `java.net.http.HttpClient` (Java 표준 내장 라이브러리)
* **JSON Parsing:** Google Gson (`2.11.0`)
* **AI API:** Google Gemini API (`gemini-3.5-flash-lite`)

---

## 3. 프로젝트 구조 (객체지향 설계)

단일 책임 원칙(SRP)을 고려하여 통신, 프롬프트 관리, 파일 입출력, 데이터 모델의 역할을 패키지와 클래스로 분리했습니다.

```text
src/main/java/com/example/aihelper/
├── Main.java               # 프로그램 진입점, 사용자 입력(Scanner) 및 전체 실행 흐름 제어
├── client/
│   └── AiClient.java       # HttpClient 기반 Gemini API 통신, JSON 모드 설정 및 예외 처리
├── prompt/
│   └── PromptBuilder.java  # 시스템 프롬프트 및 JSON 출력 스키마 지시문 관리
├── io/
│   └── FileManager.java    # .txt 파일 읽기 및 엑셀 호환 .csv 저장 (UTF-8 BOM, 이스케이프 처리)
└── model/
    ├── MeetingReport.java  # 전체 분석 결과 모델 (핵심 요약 리스트 + 할 일 리스트)
    └── ActionItem.java     # 개별 할 일 모델 (담당자, 업무 내용, 기한)
 ```   
    

## 4. 실행 방법 및 출력 예시

### 사전 설정
1. [Google AI Studio](https://aistudio.google.com/)에서 Gemini API 키를 발급받습니다.
2. 실행 환경에 환경변수를 등록합니다.
   ```text
   GEMINI_API_KEY=발급받은_API_키
   ```
3. `Main.java`를 실행하고 분석할 `.txt` 파일 경로를 입력합니다. (바로 엔터를 누르면 기본 샘플 `meeting.txt`가 분석됩니다.)

### 실행 결과 예시 (콘솔)
```text
분석할 회의록 파일 경로를 입력하세요 (기본값: meeting.txt, 바로 엔터): 

[1/3] 파일 읽는 중: meeting.txt
[2/3] AI가 회의록을 분석하는 중...

=== [핵심 요약] ===
1. 다음 주 수요일(1/14) 신규 서비스 베타 오픈 전 남은 작업 점검
2. 메인 배너 시안 및 결제 모듈 예외 처리·로그 저장 기능 완료 일정 확정
3. 오픈 당일 서버 트래픽 모니터링 담당자 및 고객센터 FAQ 문서 작성자 추후 결정 예정

=== [추출된 할 일 목록] ===
- [정디자인] 메인 배너 시안 3종 피그마 업로드 (기한: 1/7 오후 3시)
- [한개발] 결제 모듈 예외 처리 및 로그 저장 기능 테스트 완료 (기한: 1/9)
- [미정] 오픈 당일 서버 트래픽 모니터링 담당자 결정 (기한: 이번 주 안)
- [미정] 고객센터 FAQ 문서 초안 작성 (기한: 미정)

[3/3] 결과를 CSV 파일로 저장하는 중...
완료! 'output.csv' 파일이 생성되었습니다.
```

---

## 5. 트러블슈팅 (Troubleshooting)

개발 및 테스트 과정에서 마주한 환경 설정·API·인코딩 문제를 해결한 기록입니다.

### ① `JAVA_HOME` 환경변수 큰따옴표 오류
* **문제:** IntelliJ에서 Gradle 프로젝트 모듈 추가 시 `Illegal char "> at index 0: "C:\Program Files\Java\..."` 오류 발생.
* **원인:** Windows 시스템 환경변수 `JAVA_HOME` 경로 앞뒤에 큰따옴표(`"`)가 포함되어 IDE가 경로를 정상 파싱하지 못함.
* **해결:** 환경변수 값에서 큰따옴표를 제거하고, Gradle 호환성이 안정적인 OpenJDK 21로 프로젝트 SDK 및 Gradle JVM을 통일하여 해결.

### ② Windows Gradle 실행 시 콘솔 한글 깨짐 및 환경변수 미인식
* **문제:** Gradle 태스크로 `Main`을 실행할 때 콘솔의 한글 로그가 깨지고, 실행 구성에 등록한 `GEMINI_API_KEY`가 인식되지 않음.
* **원인:** Windows 기본 인코딩과 Gradle 데몬 실행 환경 간의 설정 충돌.
* **해결:** IntelliJ 설정(`Build Tools > Gradle`)에서 `Build and run using`을 `Gradle`에서 `IntelliJ IDEA`로 변경하여 UTF-8 인코딩 출력과 환경변수 주입 문제를 동시에 해결.

### ③ Gemini API `HTTP 404 NOT_FOUND` 오류
* **문제:** API 호출 시 `models/gemini-2.5-flash is no longer available to new users` 메시지와 함께 404 에러 발생.
* **원인:** 기존 모델의 신규 사용자 지원 종료.
* **해결:** 응답 에러 메시지의 안내에 따라 엔드포인트 모델을 최신 경량 모델인 `gemini-3.5-flash-lite`로 마이그레이션하여 정상 응답 확인.

### ④ Excel에서 생성된 CSV 파일의 한글 깨짐 및 열 밀림 현상
* **문제:** 자바에서 UTF-8로 저장한 `.csv` 파일을 Windows Excel에서 열면 한글이 깨지거나, 업무 내용에 쉼표(`,`)가 포함된 경우 셀이 밀림.
* **원인:** Excel은 BOM(Byte Order Mark)이 없는 UTF-8 CSV를 ANSI 인코딩으로 오인하며, 데이터 내부의 쉼표를 구분자로 처리함.
* **해결:** `FileManager`에서 파일 작성 시 맨 앞에 UTF-8 BOM(`\uFEFF`)을 추가하고, 쉼표·큰따옴표·줄바꿈이 포함된 필드를 큰따옴표로 감싸는 `escapeCsv()` 메서드를 구현하여 해결.



