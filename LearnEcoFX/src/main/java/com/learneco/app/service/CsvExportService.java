package com.learneco.app.service;

import com.learneco.app.model.StatisticsSnapshot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class CsvExportService {
    public Path exportStatistics(Path destination, List<StatisticsSnapshot> snapshots) {
        try {
            Files.createDirectories(destination.getParent());
            StringBuilder csv = new StringBuilder();
            csv.append("date,total_score,level,missions_completed,quizzes_completed,mini_games_played\n");
            for (StatisticsSnapshot snapshot : snapshots) {
                csv.append(safe(snapshot.getSnapshotAt() == null ? "" : snapshot.getSnapshotAt().toString())).append(",");
                csv.append(snapshot.getTotalScore()).append(",");
                csv.append(snapshot.getLevel()).append(",");
                csv.append(snapshot.getMissionsCompleted()).append(",");
                csv.append(snapshot.getQuizzesCompleted()).append(",");
                csv.append(snapshot.getMiniGamesPlayed()).append("\n");
            }
            Files.writeString(destination, csv.toString());
            return destination;
        } catch (IOException exception) {
            throw new BusinessException("Impossible d'exporter le fichier CSV.");
        }
    }

    private String safe(String value) {
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
