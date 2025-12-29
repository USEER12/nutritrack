import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Meal, DailyStats, MealRequest, MealType } from '../models/meal.model';

@Injectable({
  providedIn: 'root'
})
export class MealService {
  private apiUrl = 'http://localhost:8080/api/meals';

  constructor(private http: HttpClient) {}

  createManualMeal(meal: MealRequest): Observable<Meal> {
    return this.http.post<Meal>(`${this.apiUrl}/manual`, meal);
  }

  createMealFromPhoto(photo: File, mealType: MealType): Observable<Meal> {
    const formData = new FormData();
    formData.append('photo', photo);
    formData.append('mealType', mealType);
    return this.http.post<Meal>(`${this.apiUrl}/photo`, formData);
  }

  getAllMeals(): Observable<Meal[]> {
    return this.http.get<Meal[]>(this.apiUrl);
  }

  getTodaysMeals(): Observable<Meal[]> {
    return this.http.get<Meal[]>(`${this.apiUrl}/today`);
  }

  getMealById(id: number): Observable<Meal> {
    return this.http.get<Meal>(`${this.apiUrl}/${id}`);
  }

  deleteMeal(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  getDailyStats(): Observable<DailyStats> {
    return this.http.get<DailyStats>(`${this.apiUrl}/stats/daily`);
  }

  healthCheck(): Observable<string> {
    return this.http.get(`${this.apiUrl}/health`, { responseType: 'text' });
  }
}
