import { Component, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MealService } from '../../services/meal.service';
import { MealType, MealRequest, MEAL_TYPE_LABELS, Meal } from '../../models/meal.model';

@Component({
  selector: 'app-meal-form',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './meal-form.html',
  styleUrls: ['./meal-form.css']
})
export class MealFormComponent {
  @Output() mealAdded = new EventEmitter<void>();

  mealTypes = Object.values(MealType);
  mealTypeLabels = MEAL_TYPE_LABELS;

  formData: MealRequest = {
    name: '',
    description: '',
    calories: 0,
    proteins: 0,
    carbohydrates: 0,
    fats: 0,
    mealType: MealType.LUNCH
  };

  loading = false;
  error: string | null = null;
  success = false;

  constructor(private mealService: MealService) {}

  onSubmit(): void {
    if (!this.validateForm()) {
      return;
    }

    this.loading = true;
    this.error = null;
    this.success = false;

    this.mealService.createManualMeal(this.formData).subscribe({
      next: (meal: Meal) => {
        console.log('Repas cree:', meal);
        this.success = true;
        this.loading = false;
        this.resetForm();
        this.mealAdded.emit();

        setTimeout(() => {
          this.success = false;
        }, 3000);
      },
      error: (err: unknown) => {
        console.error('Erreur creation repas:', err);
        this.error = 'Impossible de creer le repas. Verifiez les donnees.';
        this.loading = false;
      }
    });
  }

  validateForm(): boolean {
    if (!this.formData.name.trim()) {
      this.error = 'Le nom du repas est requis';
      return false;
    }

    if (this.formData.calories <= 0) {
      this.error = 'Les calories doivent etre superieures a 0';
      return false;
    }

    if (this.formData.proteins < 0 || this.formData.carbohydrates < 0 || this.formData.fats < 0) {
      this.error = 'Les macros ne peuvent pas etre negatives';
      return false;
    }

    return true;
  }

  resetForm(): void {
    this.formData = {
      name: '',
      description: '',
      calories: 0,
      proteins: 0,
      carbohydrates: 0,
      fats: 0,
      mealType: MealType.LUNCH
    };
  }

  calculateCaloriesFromMacros(): void {
    const proteinCal = this.formData.proteins * 4;
    const carbCal = this.formData.carbohydrates * 4;
    const fatCal = this.formData.fats * 9;
    this.formData.calories = Math.round(proteinCal + carbCal + fatCal);
  }
}
