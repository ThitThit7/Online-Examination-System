package com.example.examproject.admin;

import examModel.studentReportRowModel;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;

public class PdfReportService {

    private static final float MARGIN = 40f;
    private static final float LINE_HEIGHT = 18f;
    private static final SimpleDateFormat DF = new SimpleDateFormat("dd-MM-yyyy");

    private static final PDType1Font FONT_NORMAL =
            new PDType1Font(Standard14Fonts.FontName.HELVETICA);

    private static final PDType1Font FONT_BOLD =
            new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    public static File generateStudentReport(
            String studentName,
            String email,
            String department,
            String year,
            int totalExams,
            double averagePercent,
            String averageGrade,
            String overallRank,
            List<studentReportRowModel> rows
    ) throws Exception {

        File dir = new File("C:/StudentReports");
        if (!dir.exists()) dir.mkdirs();

        String safeName = studentName == null || studentName.isBlank()
                ? "student"
                : studentName.replaceAll("[^a-zA-Z0-9_-]", "_");

        File pdfFile = new File(dir,
                "Exam_report_" + safeName + "_" + System.currentTimeMillis() + ".pdf");

        PDRectangle landscape = new PDRectangle(
                PDRectangle.A4.getHeight(),
                PDRectangle.A4.getWidth()
        );

        try (PDDocument doc = new PDDocument()) {

            PDPage page = new PDPage(landscape);
            doc.addPage(page);

            PDPageContentStream cs = new PDPageContentStream(doc, page);

            float y = page.getMediaBox().getHeight() - MARGIN;

            // Title (center)
            y = writeCenteredText(cs, FONT_BOLD, 22, page, y,
                    "Student Performance Report");

            y -= 5;

            //Student Info Section
            y = writeText(cs, FONT_BOLD, 13, MARGIN, y, "Student Information");
            y = writeText(cs, FONT_NORMAL, 11, MARGIN, y, "Name: " + safe(studentName));
            y = writeText(cs, FONT_NORMAL, 11, MARGIN, y, "Email: " + safe(email));
            y = writeText(cs, FONT_NORMAL, 11, MARGIN, y, "Department: " + safe(department));
            y = writeText(cs, FONT_NORMAL, 11, MARGIN, y, "Year: " + safe(year));

            y -= 5;

            // Summary Section
            y = writeText(cs, FONT_BOLD, 13, MARGIN, y, "Summary");
            y = writeText(cs, FONT_NORMAL, 11, MARGIN, y, "Total Exams: " + totalExams);
            y = writeText(cs, FONT_NORMAL, 11, MARGIN, y,
                    "Average Percentage: " + String.format("%.1f%%", averagePercent));
            y = writeText(cs, FONT_NORMAL, 11, MARGIN, y,
                    "Average Grade: " + safe(averageGrade));
            y = writeText(cs, FONT_NORMAL, 11, MARGIN, y,
                    "Overall Rank: " + safe(overallRank));

            y -= 10;

            // Table
            float[] widths = {30, 150, 130, 70, 45, 50, 50, 60, 70, 50};
            String[] headers = {"#", "Exam Title", "Subject", "Date", "Mark", "Wrong", "Full", "Percentage", "Grade","Rank"};
            float rowHeight = 22f;

            drawRow(cs, MARGIN, y, widths, rowHeight, headers, true, 0);
            y -= rowHeight;

            int rowIndex = 0;

            for (studentReportRowModel r : rows) {

                if (y < 80) {
                    cs.close();
                    page = new PDPage(landscape);
                    doc.addPage(page);
                    cs = new PDPageContentStream(doc, page);
                    y = page.getMediaBox().getHeight() - MARGIN;

                    drawRow(cs, MARGIN, y, widths, rowHeight, headers, true, 0);
                    y -= rowHeight;
                }

                String[] rowData = {
                        String.valueOf(r.getNo()),
                        cut(r.getExamTitle(), 28),
                        cut(r.getSubject(), 22),
                        r.getDate() == null ? "-" : DF.format(r.getDate()),
                        String.valueOf(r.getMark()),
                        String.valueOf(r.getWrong()),
                        String.valueOf(r.getFullMark()),
                        r.getPercentageText(),
                        safe(r.getGrade()),
                        safe(r.getRank())
                };

                drawRow(cs, MARGIN, y, widths, rowHeight, rowData, false, rowIndex);
                y -= rowHeight;
                rowIndex++;
            }

            cs.close();
            doc.save(pdfFile);
        }

        return pdfFile;
    }

    private static float writeText(PDPageContentStream cs,
                                   PDType1Font font,
                                   int fontSize,
                                   float x,
                                   float y,
                                   String text) throws IOException {

        cs.beginText();
        cs.setFont(font, fontSize);
        cs.newLineAtOffset(x, y);
        cs.showText(text == null ? "-" : text);
        cs.endText();

        return y - LINE_HEIGHT;
    }

    private static float writeCenteredText(PDPageContentStream cs,
                                           PDType1Font font,
                                           int fontSize,
                                           PDPage page,
                                           float y,
                                           String text) throws IOException {

        float pageWidth = page.getMediaBox().getWidth();
        float textWidth = font.getStringWidth(text) / 1000 * fontSize;
        float x = (pageWidth - textWidth) / 2;

        cs.beginText();
        cs.setFont(font, fontSize);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();

        cs.setNonStrokingColor(new Color(0, 0, 0));
        return y - 25;
    }

    private static void drawRow(PDPageContentStream cs,
                                float startX,
                                float startY,
                                float[] widths,
                                float rowHeight,
                                String[] texts,
                                boolean header,
                                int rowIndex) throws IOException {

        float x = startX;

        for (int i = 0; i < widths.length; i++) {
            float w = widths[i];

            if (header) {
                cs.setNonStrokingColor(new Color(240, 240, 240));
                cs.addRect(x, startY - rowHeight, w, rowHeight);
                cs.fill();
            } else if (rowIndex % 2 == 0) {
                cs.setNonStrokingColor(new Color(240, 240, 240));
                cs.addRect(x, startY - rowHeight, w, rowHeight);
                cs.fill();
            }

            cs.setNonStrokingColor(new Color(0, 0, 0));
            cs.addRect(x, startY - rowHeight, w, rowHeight);
            cs.stroke();

            cs.beginText();
            cs.setFont(header ? FONT_BOLD : FONT_NORMAL, 10);
            cs.newLineAtOffset(x + 4, startY - 15);
            cs.showText(texts[i] == null ? "-" : texts[i]);
            cs.endText();

            x += w;
        }
    }

    private static String cut(String s, int max) {
        if (s == null || s.isBlank()) return "-";
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }

    private static String safe(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }
}