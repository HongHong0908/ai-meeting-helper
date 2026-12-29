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
