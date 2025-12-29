package com.kenza.nutritrack.service;

import com.kenza.nutritrack.model.InputMethod;
import com.kenza.nutritrack.model.Meal;
import com.kenza.nutritrack.model.MealType;
import com.kenza.nutritrack.repository.MealRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MealService {

    private final MealRepository mealRepository;
    private final OcrService ocrService;
    private final AiService aiService;

    @Transactional
    public Meal createManualMeal(MealRequest request) {
        log.info("Creation repas manuel: {}", request.getName());

        Meal meal = new Meal();
        meal.setName(request.getName());
        meal.setDescription(request.getDescription());
        meal.setCalories(request.getCalories());
        meal.setProteins(request.getProteins());
        meal.setCarbohydrates(request.getCarbohydrates());
        meal.setFats(request.getFats());
        meal.setMealType(request.getMealType());
        meal.setDateTime(request.getDateTime() != null ? request.getDateTime() : LocalDateTime.now());
        meal.setInputMethod(InputMethod.MANUAL);

        return mealRepository.save(meal);
    }

    @Transactional
    public Meal createMealFromPhoto(MultipartFile photo, MealType mealType) throws Exception {
        log.info("Creation repas depuis photo, type: {}", mealType);

        if (!ocrService.isValidImageFile(photo)) {
            throw new IllegalArgumentException("Format d'image invalide");
        }

        String ocrText = ocrService.extractTextFromImage(photo);

        if (ocrText.isEmpty()) {
            throw new IllegalStateException("Aucun texte detecte dans l'image");
        }

        NutritionalAnalysis analysis = aiService.analyzeOcrText(ocrText);

        Meal meal = new Meal();
        meal.setName(analysis.getName());
        meal.setDescription(analysis.getDescription());
        meal.setCalories(analysis.getCalories());
        meal.setProteins(analysis.getProteins());
        meal.setCarbohydrates(analysis.getCarbohydrates());
        meal.setFats(analysis.getFats());
        meal.setMealType(mealType);
        meal.setDateTime(LocalDateTime.now());
        meal.setInputMethod(InputMethod.OCR_PHOTO);
        meal.setOcrText(ocrText);
        meal.setAiAnalysis(String.format("Analyse IA: %s", analysis.getDescription()));

        return mealRepository.save(meal);
    }

    public List<Meal> getAllMeals() {
        return mealRepository.findAll();
    }

    public List<Meal> getTodaysMeals() {
        return mealRepository.findTodaysMeals();
    }

    public Meal getMealById(Long id) {
        return mealRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Repas non trouve"));
    }

    @Transactional
    public void deleteMeal(Long id) {
        mealRepository.deleteById(id);
    }

    public DailyStats getDailyStats() {
        DailyStats stats = new DailyStats();
        stats.setTotalCalories(mealRepository.getTodayTotalCalories());
        stats.setTotalProteins(mealRepository.getTodayTotalProteins());
        stats.setTotalCarbs(mealRepository.getTodayTotalCarbs());
        stats.setTotalFats(mealRepository.getTodayTotalFats());
        stats.setMealCount(mealRepository.findTodaysMeals().size());

        return stats;
    }
}
