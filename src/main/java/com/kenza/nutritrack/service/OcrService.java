package com.kenza.nutritrack.service;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import lombok.extern.slf4j.Slf4j;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

@Service
@Slf4j
public class OcrService {

    @Value("${tesseract.datapath:./tessdata}")
    private String tesseractDataPath;

    @Value("${tesseract.language:fra}")
    private String tesseractLanguage;

    public String extractTextFromImage(MultipartFile file) throws IOException, TesseractException {
        log.info("Debut extraction OCR pour fichier: {}", file.getOriginalFilename());

        BufferedImage image = ImageIO.read(file.getInputStream());

        if (image == null) {
            throw new IOException("Impossible de lire l'image");
        }

        Tesseract tesseract = new Tesseract();
        tesseract.setDatapath(tesseractDataPath);
        tesseract.setLanguage(tesseractLanguage);
        tesseract.setPageSegMode(3);
        tesseract.setOcrEngineMode(1);

        String extractedText = tesseract.doOCR(image);

        log.info("Texte BRUT détecté : [{}]", extractedText);
        return cleanOcrText(extractedText);
    }

    private String cleanOcrText(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }

        return text
                .replaceAll("[^\\p{L}\\p{N}\\s\\.,;:!?%€$-]", "")
                .replaceAll("\\s+", " ")
                .trim();
    }

    public boolean isValidImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return false;
        }

        String contentType = file.getContentType();
        return contentType != null && (
                contentType.equals("image/jpeg") ||
                        contentType.equals("image/png") ||
                        contentType.equals("image/jpg") ||
                        contentType.equals("image/bmp")
        );
    }
}