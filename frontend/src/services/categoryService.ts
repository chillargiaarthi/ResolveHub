import api from './api';
import { ApiResponse } from '../types/auth';
import { Category, CreateCategoryInput } from '../types/category';

export const categoryService = {
  async getActiveCategories(): Promise<Category[]> {
    const res = await api.get<ApiResponse<Category[]>>('/categories/active');
    return res.data.data;
  },

  async getAllCategories(): Promise<Category[]> {
    const res = await api.get<ApiResponse<Category[]>>('/categories');
    return res.data.data;
  },

  async createCategory(data: CreateCategoryInput): Promise<Category> {
    const res = await api.post<ApiResponse<Category>>('/categories', data);
    return res.data.data;
  },

  async updateCategory(id: number, data: CreateCategoryInput): Promise<Category> {
    const res = await api.put<ApiResponse<Category>>(`/categories/${id}`, data);
    return res.data.data;
  },

  async toggleCategoryStatus(id: number): Promise<Category> {
    const res = await api.patch<ApiResponse<Category>>(`/categories/${id}/toggle`);
    return res.data.data;
  },
};
