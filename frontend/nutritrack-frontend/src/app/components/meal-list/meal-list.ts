import { Component, OnInit, Input, OnChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MealService } from '../../services/meal.service';
import { Meal, MEAL_TYPE_LABELS, MEAL_TYPE_EMOJIS } from '../../models/meal.model';
import {FormsModule} from '@angular/forms';
@Component({
  selector: 'app-meal-list',
  standalone: true,
  imports: [CommonModule,
    FormsModule],
  templateUrl: './meal-list.html',
  styleUrls: ['./meal-list.css']
})
export class MealListComponent implements OnInit, OnChanges {
  @Input() refreshTrigger: number = 0;

  meals: Meal[] = [];
  loading = true;
  error: string | null = null;

  mealTypeLabels = MEAL_TYPE_LABELS;
  mealTypeEmojis = MEAL_TYPE_EMOJIS;

  constructor(private mealService: MealService) {}

  ngOnInit(): void {
    this.loadMeals();
  }

  ngOnChanges(): void {
    this.loadMeals();
  }

  loadMeals(): void {
    this.loading = true;
    this.error = null;

    this.mealService.getTodaysMeals().subscribe({
      next: (data: Meal[]) => {
        this.meals = data;
        this.loading = false;
      },
      error: (err: unknown) => {
        console.error('Erreur chargement repas:', err);
        this.error = 'Impossible de charger les repas';
        this.loading = false;
      }
    });
  }

  deleteMeal(id: number | undefined): void {
    if (!id) return;

    if (!confirm('Etes-vous sur de vouloir supprimer ce repas ?')) {
      return;
    }

    this.mealService.deleteMeal(id).subscribe({
      next: () => {
        console.log('Repas supprime');
        this.loadMeals();
      },
      error: (err: unknown) => {
        console.error('Erreur suppression:', err);
        alert('Impossible de supprimer le repas');
      }
    });
  }

  formatDate(dateString: string): string {
    const date = new Date(dateString);
    return date.toLocaleTimeString('fr-FR', {
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  getInputMethodLabel(method: string): string {
    return method === 'MANUAL' ? 'Manuel' : 'Photo (OCR+IA)';
  }

  getTotalCalories(): number {
    return this.meals.reduce((sum, meal) => sum + meal.calories, 0);
  }
}
