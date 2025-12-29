package com.kenza.nutritrack.controller;

import com.kenza.nutritrack.model.Meal;
import com.kenza.nutritrack.model.MealType;
import com.kenza.nutritrack.service.DailyStats;
import com.kenza.nutritrack.service.MealRequest;
import com.kenza.nutritrack.service.MealService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/meals")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class MealController {

    private final MealService mealService;

    @PostMapping("/manual")
    public ResponseEntity<Meal> createManualMeal(@RequestBody MealRequest request) {
        try {
            Meal meal = mealService.createManualMeal(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(meal);
        } catch (Exception e) {
            log.error("Erreur creation repas manuel: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PostMapping("/photo")
    public ResponseEntity<Meal> createMealFromPhoto(
            @RequestParam("photo") MultipartFile photo,
            @RequestParam("mealType") MealType mealType
    ) {
        try {
            Meal meal = mealService.createMealFromPhoto(photo, mealType);
            return ResponseEntity.status(HttpStatus.CREATED).body(meal);
        } catch (IllegalArgumentException e) {
            log.error("Format invalide: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            log.error("Erreur creation repas photo: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<Meal>> getAllMeals() {
        List<Meal> meals = mealService.getAllMeals();
        return ResponseEntity.ok(meals);
    }

    @GetMapping("/today")
    public ResponseEntity<List<Meal>> getTodaysMeals() {
        List<Meal> meals = mealService.getTodaysMeals();
        return ResponseEntity.ok(meals);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Meal> getMealById(@PathVariable Long id) {
        try {
            Meal meal = mealService.getMealById(id);
            return ResponseEntity.ok(meal);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMeal(@PathVariable Long id) {
        try {
            mealService.deleteMeal(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/stats/daily")
    public ResponseEntity<DailyStats> getDailyStats() {
        DailyStats stats = mealService.getDailyStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("NutriTrack API is running!");
    }
}