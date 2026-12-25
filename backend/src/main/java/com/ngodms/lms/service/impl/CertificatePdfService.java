package com.ngodms.lms.service.impl;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfWriter;
import com.ngodms.common.exception.ResourceNotFoundException;
import com.ngodms.lms.model.Certificate;
import com.ngodms.lms.repository.CertificateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;

/**
 * Generates a PDF certificate document for download.
 *
 * Uses OpenPDF (open-source fork of iText 2) — no license cost.
 * The PDF is built in memory and returned as a byte array so nothing
 * is written to disk — the bytes stream directly to the HTTP response.
 */
@Service
@RequiredArgsConstructor
public class CertificatePdfService {

    private final CertificateRepository certificateRepository;

    /**
     * Generates and returns the PDF bytes for one certificate.
     * Throws ResourceNotFoundException if the serial number is unknown.
     */
    public byte[] generatePdf(Long certificateId) {
        Certificate cert = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new ResourceNotFoundException("Certificate", certificateId));
        return buildPdf(cert);
    }

    private byte[] buildPdf(Certificate cert) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Landscape A4 — wider than tall, typical for certificates.
        Document doc = new Document(PageSize.A4.rotate(), 60, 60, 60, 60);
        try {
            PdfWriter writer = PdfWriter.getInstance(doc, out);
            doc.open();

            // ── Decorative border ────────────────────────────
            PdfContentByte canvas = writer.getDirectContent();
            canvas.setColorStroke(new Color(26, 86, 150));
            canvas.setLineWidth(4f);
            canvas.rectangle(30, 30, doc.getPageSize().getWidth() - 60, doc.getPageSize().getHeight() - 60);
            canvas.stroke();

            // ── Fonts ────────────────────────────────────────
            Font titleFont   = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 32, new Color(26, 86, 150));
            Font bodyFont    = FontFactory.getFont(FontFactory.HELVETICA, 16, Color.DARK_GRAY);
            Font nameFont    = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24, Color.BLACK);
            Font smallFont   = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.GRAY);

            // ── Content ──────────────────────────────────────
            addParagraph(doc, "CERTIFICATE OF COMPLETION", titleFont, Element.ALIGN_CENTER, 60);
            addParagraph(doc, "This certifies that", bodyFont, Element.ALIGN_CENTER, 20);
            addParagraph(doc, cert.getUser().getFullName(), nameFont, Element.ALIGN_CENTER, 10);
            addParagraph(doc, "has successfully completed the course", bodyFont, Element.ALIGN_CENTER, 10);
            addParagraph(doc, cert.getCourse().getTitle(), nameFont, Element.ALIGN_CENTER, 10);

            if (cert.getScore() != null) {
                addParagraph(doc,
                        "with a score of " + cert.getScore().stripTrailingZeros().toPlainString(),
                        bodyFont, Element.ALIGN_CENTER, 10);
            }

            String issuedDate = cert.getIssuedAt().toLocalDate().toString();
            addParagraph(doc, "Issued on " + issuedDate, bodyFont, Element.ALIGN_CENTER, 30);
            addParagraph(doc, "Serial: " + cert.getSerialNumber(), smallFont, Element.ALIGN_CENTER, 0);

            if (cert.getDescription() != null && !cert.getDescription().isBlank()) {
                addParagraph(doc, cert.getDescription(), smallFont, Element.ALIGN_CENTER, 10);
            }

        } finally {
            doc.close();
        }
        return out.toByteArray();
    }

    private void addParagraph(Document doc, String text, Font font, int alignment, float spacingBefore) {
        try {
            Paragraph p = new Paragraph(new Phrase(text, font));
            p.setAlignment(alignment);
            p.setSpacingBefore(spacingBefore);
            doc.add(p);
        } catch (Exception e) {
            throw new IllegalStateException("PDF generation failed: " + e.getMessage(), e);
        }
    }
}
