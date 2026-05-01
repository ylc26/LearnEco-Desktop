package com.learneco.app.service;

import com.learneco.app.model.InstantaneStatistiques;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ServiceExportCsv {
    public Path exportStatistics(Path destination, List<InstantaneStatistiques> snapshots) {
        try {
            Files.createDirectories(destination.getParent());
            StringBuilder csv = new StringBuilder();
            csv.append("date,total_score,level,missions_completed,quizzes_completed,mini_games_played\n");
            for (InstantaneStatistiques snapshot : snapshots) {
                csv.append(nettoyer(snapshot.getDateInstantane() == null ? "" : snapshot.getDateInstantane().toString())).append(",");
                csv.append(snapshot.getScoreTotal()).append(",");
                csv.append(snapshot.getNiveau()).append(",");
                csv.append(snapshot.getMissionsTerminees()).append(",");
                csv.append(snapshot.getQuizTermines()).append(",");
                csv.append(snapshot.getMiniJeuxJoues()).append("\n");
            }
            Files.writeString(destination, csv.toString());
            return destination;
        } catch (IOException exception) {
            throw new ExceptionMetier("Impossible d'exporter le fichier CSV.");
        }
    }

    private String nettoyer(String valeur) {
        if (valeur.contains(",") || valeur.contains("\"")) {
            return "\"" + valeur.replace("\"", "\"\"") + "\"";
        }
        return valeur;
    }
}
