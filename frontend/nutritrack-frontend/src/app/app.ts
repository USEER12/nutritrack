import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DashboardComponent } from './components/dashboard/dashboard';
import { MealFormComponent } from './components/meal-form/meal-form';
import { PhotoUploadComponent } from './components/photo-upload/photo-upload';
import { MealListComponent } from './components/meal-list/meal-list';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    CommonModule,
    DashboardComponent,
    MealFormComponent,
    PhotoUploadComponent,
    MealListComponent
  ],
  templateUrl: './app.html',
  styleUrls: ['./app.css']
})
export class AppComponent {
  title = 'NutriTrack';
  activeTab: 'dashboard' | 'manual' | 'photo' | 'list' = 'dashboard';
  refreshTrigger = 0;

  selectTab(tab: 'dashboard' | 'manual' | 'photo' | 'list'): void {
    this.activeTab = tab;
  }

  onMealAdded(): void {
    this.refreshTrigger++;
    this.activeTab = 'dashboard';
  }
}
