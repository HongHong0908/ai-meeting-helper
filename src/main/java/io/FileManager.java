package com.example.aihelper.io;

import com.example.aihelper.model.ActionItem;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class FileManager {

    // 1. 텍스트 파일(.txt) 읽기
    public static String readTextFile(String filePath) throws IOException {
        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            throw new IOException("파일을 찾을 수 없습니다: " + path.toAbsolutePath());
        }
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    // 2. 할 일 목록을 엑셀 호환 CSV 파일(.csv)로 저장
    public static void saveActionItemsToCsv(List<ActionItem> items, String outputPath) throws IOException {
        Path path = Path.of(outputPath);

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            // 엑셀에서 한글이 깨지지 않도록 UTF-8 BOM 추가
            writer.write('\uFEFF');

            // CSV 헤더 작성
            writer.write("담당자,업무 내용,기한");
            writer.newLine();

            // 데이터 행 작성
            if (items != null) {
                for (ActionItem item : items) {
                    String line = String.format("%s,%s,%s",
                            escapeCsv(item.getAssignee()),
                            escapeCsv(item.getTask()),
                            escapeCsv(item.getDueDate()));
                    writer.write(line);
                    writer.newLine();
                }
            }
        }
    }

    // CSV 내용 안에 쉼표(,)나 줄바꿈, 큰따옴표(")가 있어도 열이 밀리지 않게 처리
    private static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}