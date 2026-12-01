export interface Category {
  id: number;
  name: string;
  description?: string;
  defaultSlaHours: number;
  isActive: boolean;
  createdAt: string;
}

export interface CreateCategoryInput {
  name: string;
  description?: string;
  defaultSlaHours: number;
}
