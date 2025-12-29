package com.kenza.nutritrack.repository;

import com.kenza.nutritrack.model.Meal;
import com.kenza.nutritrack.model.MealType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MealRepository extends JpaRepository<Meal, Long> {

    List<Meal> findByDateTimeBetweenOrderByDateTimeDesc(
            LocalDateTime start,
            LocalDateTime end
    );

    @Query("SELECT m FROM Meal m WHERE CAST(m.dateTime AS date) = CAST(CURRENT_TIMESTAMP AS date) ORDER BY m.dateTime DESC")
    List<Meal> findTodaysMeals();

    List<Meal> findByMealTypeOrderByDateTimeDesc(MealType mealType);

    @Query("SELECT COALESCE(SUM(m.calories), 0.0) FROM Meal m WHERE CAST(m.dateTime AS date) = CAST(CURRENT_TIMESTAMP AS date)")
    Double getTodayTotalCalories();

    @Query("SELECT COALESCE(SUM(m.proteins), 0.0) FROM Meal m WHERE CAST(m.dateTime AS date) = CAST(CURRENT_TIMESTAMP AS date)")
    Double getTodayTotalProteins();

    @Query("SELECT COALESCE(SUM(m.carbohydrates), 0.0) FROM Meal m WHERE CAST(m.dateTime AS date) = CAST(CURRENT_TIMESTAMP AS date)")
    Double getTodayTotalCarbs();

    @Query("SELECT COALESCE(SUM(m.fats), 0.0) FROM Meal m WHERE CAST(m.dateTime AS date) = CAST(CURRENT_TIMESTAMP AS date)")
    Double getTodayTotalFats();
}