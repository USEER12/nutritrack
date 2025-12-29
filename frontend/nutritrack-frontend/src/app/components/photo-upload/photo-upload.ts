import { Component, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MealService } from '../../services/meal.service';
import { MealType, MEAL_TYPE_LABELS, Meal } from '../../models/meal.model';

@Component({
  selector: 'app-photo-upload',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './photo-upload.html',
  styleUrls: ['./photo-upload.css']
})
export class PhotoUploadComponent {
  @Output() mealAdded = new EventEmitter<void>();

  mealTypes = Object.values(MealType);
  mealTypeLabels = MEAL_TYPE_LABELS;

  selectedFile: File | null = null;
  selectedMealType: MealType = MealType.LUNCH;
  previewUrl: string | null = null;

  loading = false;
  error: string | null = null;
  result: Meal | null = null;

  step: 'select' | 'processing' | 'success' = 'select';

  constructor(private mealService: MealService) {}

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;

    if (input.files && input.files[0]) {
      const file = input.files[0];

      if (!file.type.match(/image\/(jpeg|jpg|png|bmp)/)) {
        this.error = 'Format de fichier invalide. Utilisez JPG, PNG ou BMP.';
        return;
      }

      if (file.size > 10 * 1024 * 1024) {
        this.error = 'Le fichier est trop volumineux (max 10MB)';
        return;
      }

      this.selectedFile = file;
      this.error = null;

      const reader = new FileReader();
      reader.onload = (e) => {
        this.previewUrl = e.target?.result as string;
      };
      reader.readAsDataURL(file);
    }
  }

  onUpload(): void {
    if (!this.selectedFile) {
      this.error = 'Veuillez selectionner une photo';
      return;
    }

    this.loading = true;
    this.error = null;
    this.step = 'processing';

    this.mealService.createMealFromPhoto(this.selectedFile, this.selectedMealType).subscribe({
      next: (meal: Meal) => {
        console.log('Repas cree via photo:', meal);
        this.result = meal;
        this.loading = false;
        this.step = 'success';
        this.mealAdded.emit();
      },
      error: (err: unknown) => {
        console.error('Erreur upload photo:', err);
        this.error = 'Impossible d\'analyser la photo. Verifiez qu\'elle contient du texte lisible.';
        this.loading = false;
        this.step = 'select';
      }
    });
  }

  reset(): void {
    this.selectedFile = null;
    this.previewUrl = null;
    this.result = null;
    this.error = null;
    this.step = 'select';
    this.selectedMealType = MealType.LUNCH;
  }

  triggerFileInput(): void {
    const fileInput = document.getElementById('fileInput') as HTMLInputElement;
    fileInput?.click();
  }
}
