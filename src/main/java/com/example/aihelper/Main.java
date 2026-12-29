package com.example.aihelper;

import com.example.aihelper.client.AiClient;
import com.example.aihelper.io.FileManager;
import com.example.aihelper.model.ActionItem;
import com.example.aihelper.model.MeetingReport;
import com.example.aihelper.prompt.PromptBuilder;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("분석할 회의록 파일 경로를 입력하세요 (기본값: meeting.txt, 바로 엔터): ");
            String inputPath = scanner.nextLine().trim();
            if (inputPath.isEmpty()) {
                inputPath = "meeting.txt";
            }

            // 1. 회의록 텍스트 파일 읽기
            System.out.println("\n[1/3] 파일 읽는 중: " + inputPath);
            String meetingText = FileManager.readTextFile(inputPath);

            // 2. AI 분석 요청 및 JSON 파싱
            System.out.println("[2/3] AI가 회의록을 분석하는 중...");
            AiClient client = new AiClient();
            String prompt = PromptBuilder.buildMeetingAnalysisPrompt(meetingText);
            String jsonResult = client.ask(prompt);

            Gson gson = new Gson();
            MeetingReport report = gson.fromJson(jsonResult, MeetingReport.class);

            // 3. 콘솔 출력
            System.out.println("\n=== [핵심 요약] ===");
            for (int i = 0; i < report.getSummary().size(); i++) {
                System.out.println((i + 1) + ". " + report.getSummary().get(i));
            }

            System.out.println("\n=== [추출된 할 일 목록] ===");
            for (ActionItem item : report.getActionItems()) {
                System.out.println(item);
            }

            // 4. CSV 파일로 저장
            String outputPath = "output.csv";
            System.out.println("\n[3/3] 결과를 CSV 파일로 저장하는 중...");
            FileManager.saveActionItemsToCsv(report.getActionItems(), outputPath);

            System.out.println("완료! '" + outputPath + "' 파일이 생성되었습니다.");

        } catch (IOException e) {
            System.err.println("파일 처리 오류: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("오류 발생: " + e.getMessage());
        }
    }
}