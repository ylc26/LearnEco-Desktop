package com.learneco.app.service;

import com.learneco.app.model.StatisticsSnapshot;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class PdfExportService {
    public Path exportStatistics(Path destination, String title, List<StatisticsSnapshot> snapshots) {
        try (PDDocument document = new PDDocument()) {
            Files.createDirectories(destination.getParent());

            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                float y = 800;
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16);
                content.newLineAtOffset(50, y);
                content.showText(title);
                content.endText();

                y -= 30;
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                content.newLineAtOffset(50, y);
                content.showText("Date | Score | Niveau | Missions | Quiz | Mini-jeux");
                content.endText();

                y -= 15;
                for (StatisticsSnapshot snapshot : snapshots) {
                    if (y < 60) {
                        break;
                    }
                    String line = (snapshot.getSnapshotAt() == null ? "-" : snapshot.getSnapshotAt().toString()) +
                        " | " + snapshot.getTotalScore() +
                        " | " + snapshot.getLevel() +
                        " | " + snapshot.getMissionsCompleted() +
                        " | " + snapshot.getQuizzesCompleted() +
                        " | " + snapshot.getMiniGamesPlayed();
                    content.beginText();
                    content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 9);
                    content.newLineAtOffset(50, y);
                    content.showText(line.length() > 115 ? line.substring(0, 115) : line);
                    content.endText();
                    y -= 13;
                }
            }

            document.save(destination.toFile());
            return destination;
        } catch (Exception exception) {
            throw new BusinessException("Impossible d'exporter le fichier PDF.");
        }
    }
}
