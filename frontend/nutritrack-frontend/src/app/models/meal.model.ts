export interface Meal {
  id?: number;
  name: string;
  description?: string;
  calories: number;
  proteins: number;
  carbohydrates: number;
  fats: number;
  mealType: MealType;
  dateTime: string;
  inputMethod: InputMethod;
  ocrText?: string;
  aiAnalysis?: string;
  createdAt?: string;
}

export enum MealType {
  BREAKFAST = 'BREAKFAST',
  LUNCH = 'LUNCH',
  DINNER = 'DINNER',
  SNACK = 'SNACK'
}

export enum InputMethod {
  MANUAL = 'MANUAL',
  OCR_PHOTO = 'OCR_PHOTO'
}

export interface DailyStats {
  totalCalories: number;
  totalProteins: number;
  totalCarbs: number;
  totalFats: number;
  mealCount: number;
}

export interface MealRequest {
  name: string;
  description?: string;
  calories: number;
  proteins: number;
  carbohydrates: number;
  fats: number;
  mealType: MealType;
  dateTime?: string;
}

export const MEAL_TYPE_LABELS: Record<MealType, string> = {
  [MealType.BREAKFAST]: 'Petit-dejeuner',
  [MealType.LUNCH]: 'Dejeuner',
  [MealType.DINNER]: 'Diner',
  [MealType.SNACK]: 'Collation'
};

export const MEAL_TYPE_EMOJIS: Record<MealType, string> = {
  [MealType.BREAKFAST]: '🌅',
  [MealType.LUNCH]: '🍽️',
  [MealType.DINNER]: '🌙',
  [MealType.SNACK]: '🍎'
};
