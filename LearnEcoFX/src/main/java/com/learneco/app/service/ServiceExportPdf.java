package com.learneco.app.service;

import com.learneco.app.model.InstantaneStatistiques;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ServiceExportPdf {
    public Path exportStatistics(Path destination, String titre, List<InstantaneStatistiques> snapshots) {
        try (PDDocument document = new PDDocument()) {
            Files.createDirectories(destination.getParent());

            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream contenu = new PDPageContentStream(document, page)) {
                float y = 800;
                contenu.beginText();
                contenu.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16);
                contenu.newLineAtOffset(50, y);
                contenu.showText(titre);
                contenu.endText();

                y -= 30;
                contenu.beginText();
                contenu.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                contenu.newLineAtOffset(50, y);
                contenu.showText("Date | Score | Niveau | Missions | Quiz | Mini-jeux");
                contenu.endText();

                y -= 15;
                for (InstantaneStatistiques snapshot : snapshots) {
                    if (y < 60) {
                        break;
                    }
                    String line = (snapshot.getDateInstantane() == null ? "-" : snapshot.getDateInstantane().toString()) +
                        " | " + snapshot.getScoreTotal() +
                        " | " + snapshot.getNiveau() +
                        " | " + snapshot.getMissionsTerminees() +
                        " | " + snapshot.getQuizTermines() +
                        " | " + snapshot.getMiniJeuxJoues();
                    contenu.beginText();
                    contenu.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 9);
                    contenu.newLineAtOffset(50, y);
                    contenu.showText(line.length() > 115 ? line.substring(0, 115) : line);
                    contenu.endText();
                    y -= 13;
                }
            }

            document.save(destination.toFile());
            return destination;
        } catch (Exception exception) {
            throw new ExceptionMetier("Impossible d'exporter le fichier PDF.");
        }
    }
}
