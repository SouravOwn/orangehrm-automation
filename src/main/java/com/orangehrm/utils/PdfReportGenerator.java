package com.orangehrm.utils;

import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * PdfReportGenerator - Converts the ExtentReports HTML to PDF using iText html2pdf.
 * Called after all tests complete and the HTML report is flushed.
 */
public class PdfReportGenerator {

    private static final Logger log = LogManager.getLogger(PdfReportGenerator.class);

    private PdfReportGenerator() {
        // Utility class
    }

    /**
     * Converts the HTML Extent Report to a PDF file.
     *
     * @param htmlReportPath source HTML file path
     * @param pdfOutputPath  destination PDF file path
     */
    public static void convertHtmlToPdf(String htmlReportPath, String pdfOutputPath) {
        log.info("Starting PDF conversion: {} -> {}", htmlReportPath, pdfOutputPath);

        File htmlFile = new File(htmlReportPath);
        if (!htmlFile.exists()) {
            log.error("HTML report not found at: {}. Skipping PDF generation.", htmlReportPath);
            return;
        }

        try {
            Files.createDirectories(Paths.get(pdfOutputPath).getParent());

            try (InputStream htmlStream = new FileInputStream(htmlFile);
                 OutputStream pdfStream = new FileOutputStream(pdfOutputPath)) {

                ConverterProperties properties = new ConverterProperties();
                properties.setBaseUri(htmlFile.getParent());
                HtmlConverter.convertToPdf(htmlStream, pdfStream, properties);

                log.info("PDF report generated successfully at: {}", pdfOutputPath);
            }

        } catch (IOException e) {
            log.error("Failed to convert HTML report to PDF: {}", e.getMessage(), e);
            // Fallback: generate a simple summary PDF
            generateFallbackPdf(pdfOutputPath);
        }
    }

    /**
     * Generates a fallback minimal PDF when HTML-to-PDF conversion fails.
     */
    private static void generateFallbackPdf(String pdfOutputPath) {
        log.info("Attempting fallback PDF generation at: {}", pdfOutputPath);
        String fallbackHtml = "<html><body>"
                + "<h1>OrangeHRM Test Automation Report</h1>"
                + "<p>PDF generated from test execution summary.</p>"
                + "<p>Please refer to the HTML Extent Report for detailed results.</p>"
                + "<p>HTML Report: " + ConfigReader.getExtentReportPath() + "</p>"
                + "</body></html>";

        try (InputStream htmlStream = new ByteArrayInputStream(
                fallbackHtml.getBytes(StandardCharsets.UTF_8));
             OutputStream pdfStream = new FileOutputStream(pdfOutputPath)) {

            HtmlConverter.convertToPdf(htmlStream, pdfStream);
            log.info("Fallback PDF generated at: {}", pdfOutputPath);

        } catch (IOException ex) {
            log.error("Fallback PDF generation also failed: {}", ex.getMessage(), ex);
        }
    }

    /**
     * Generates the PDF report using paths from config.
     */
    public static void generateReport() {
        String htmlPath = ConfigReader.getExtentReportPath();
        String pdfPath = ConfigReader.getPdfReportPath();
        convertHtmlToPdf(htmlPath, pdfPath);
    }
}
