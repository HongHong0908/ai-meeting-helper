package com.example.aihelper.prompt;

public class PromptBuilder {

    public static String buildMeetingAnalysisPrompt(String meetingText) {
        return """
                너는 회의록을 분석해 핵심 요약과 할 일(Action Item)을 추출하는 업무 자동화 어시스턴트다.
                아래 회의록을 읽고 반드시 지정된 JSON 형식으로만 응답하라.
                마크다운 코드블록(```json)이나 부가 설명은 절대 포함하지 마라.

                [출력 JSON 형식]
                {
                  "summary": [
                    "핵심 요약 1",
                    "핵심 요약 2",
                    "핵심 요약 3"
                  ],
                  "actionItems": [
                    {
                      "assignee": "담당자 이름 (불명확하면 '미정')",
                      "task": "구체적인 할 일 내용",
                      "dueDate": "기한 (언급이 없으면 '미정')"
                    }
                  ]
                }

                [회의록 원문]
                """ + meetingText;
    }
}