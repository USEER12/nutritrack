package com.kenza.nutritrack.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class AiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public AiService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    public NutritionalAnalysis analyzeOcrText(String ocrText) {
        log.info("Tentative d'analyse avec Google Gemini (Mode Gratuit)...");

        if (apiKey == null || apiKey.trim().isEmpty()) {
            log.warn("Clé API Gemini manquante");
            return createDemoAnalysis(ocrText);
        }

        try {
            String prompt = buildAnalysisPrompt(ocrText);

            // Structure de requête spécifique à Gemini
            Map<String, Object> requestBody = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(Map.of("text", prompt)))
                    )
            );

            log.info("Envoi du texte à Gemini...");
            String response = webClient.post()
                    .uri(apiUrl + "?key=" + apiKey) // La clé passe en paramètre d'URL pour Gemini
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.info("RÉPONSE BRUTE GEMINI : {}", response);
            return parseGeminiResponse(response);

        } catch (Exception e) {
            log.error("ÉCHEC APPEL GEMINI : {}", e.getMessage());
            return createDemoAnalysis(ocrText);
        }
    }

    private String buildAnalysisPrompt(String ocrText) {
        return String.format("""
            Analyse ce texte de menu ou d'etiquette alimentaire:
            "%s"
            
            Extraits les informations nutritionnelles et reponds UNIQUEMENT avec un objet JSON valide:
            {
              "name": "nom du plat",
              "calories": nombre,
              "proteins": nombre,
              "carbohydrates": nombre,
              "fats": nombre,
              "description": "description courte",
              "aiAnalysis": "ton analyse detaillee"
            }
            """, ocrText);
    }

    private NutritionalAnalysis parseGeminiResponse(String response) throws Exception {
        JsonNode root = objectMapper.readTree(response);
        // Chemin JSON spécifique à la réponse Google Gemini
        String content = root.at("/candidates/0/content/parts/0/text").asText();

        // Nettoyage des balises Markdown ```json ... ``` que Gemini ajoute souvent
        String cleanJson =content.trim();
        if (cleanJson.contains("```json")) {
            cleanJson = cleanJson.substring(cleanJson.indexOf("```json") + 7);
        }
        if (cleanJson.contains("```")) {
            cleanJson = cleanJson.substring(0, cleanJson.lastIndexOf("```"));
        }

        log.info("JSON NETTOYÉ : {}", cleanJson.trim());
        return objectMapper.readValue(cleanJson.trim(), NutritionalAnalysis.class);

    }

    private NutritionalAnalysis createDemoAnalysis(String ocrText) {
        NutritionalAnalysis analysis = new NutritionalAnalysis();
        analysis.setName("Analyse de secours");
        analysis.setCalories(0.0);
        return analysis;
    }
}