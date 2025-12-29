import { Component, OnInit, Input, OnChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MealService } from '../../services/meal.service';
import { DailyStats } from '../../models/meal.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class DashboardComponent implements OnInit, OnChanges {
  @Input() refreshTrigger: number = 0;

  stats: DailyStats = {
    totalCalories: 0,
    totalProteins: 0,
    totalCarbs: 0,
    totalFats: 0,
    mealCount: 0
  };

  calorieGoal = 2000;
  proteinGoal = 150;
  carbGoal = 250;
  fatGoal = 65;

  loading = true;
  error: string | null = null;

  constructor(private mealService: MealService) {}

  ngOnInit(): void {
    this.loadStats();
  }

  ngOnChanges(): void {
    if (this.refreshTrigger > 0) {
      this.loadStats();
    }
  }

  loadStats(): void {
    console.log('🔄 Chargement des stats...');
    this.loading = true;
    this.error = null;

    // Timeout de sécurité de 5 secondes
    const timeout = setTimeout(() => {
      console.log('⏱️ Timeout atteint, arrêt du loading');
      this.loading = false;
      if (this.stats.totalCalories === 0) {
        this.error = 'Délai d\'attente dépassé';
      }
    }, 5000);

    this.mealService.getDailyStats().subscribe({
      next: (data: DailyStats) => {
        console.log('✅ Stats reçues:', data);
        clearTimeout(timeout);
        this.stats = data;
        this.loading = false;
      },
      error: (err: unknown) => {
        console.error('❌ Erreur chargement stats:', err);
        clearTimeout(timeout);
        this.error = 'Impossible de charger les statistiques';
        this.loading = false;
      }
    });
  }

  getPercentage(value: number, goal: number): number {
    return Math.min((value / goal) * 100, 100);
  }

  getProgressColor(percentage: number): string {
    if (percentage < 50) return '#4ade80';
    if (percentage < 80) return '#fbbf24';
    if (percentage < 100) return '#fb923c';
    return '#ef4444';
  }

  refresh(): void {
    this.loadStats();
  }
}
