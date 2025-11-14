import type { InventoryStock, Order, Staff, LoginRequest, LoginResponse, OrderRequest } from '../types';

const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

const getAuthHeaders = () => {
  const token = localStorage.getItem('token');
  return {
    'Content-Type': 'application/json',
    ...(token && { Authorization: `Bearer ${token}` }),
  };
};

export const authApi = {
  login: async (credentials: LoginRequest): Promise<LoginResponse> => {
    const response = await fetch(`${API_BASE}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(credentials),
    });
    if (!response.ok) throw new Error('Login failed');
    return response.json();
  },

  register: async (data: any) => {
    const response = await fetch(`${API_BASE}/auth/register`, {
      method: 'POST',
      headers: getAuthHeaders(),
      body: JSON.stringify(data),
    });
    if (!response.ok) throw new Error('Registration failed');
    return response.json();
  },
};

export const inventoryApi = {
  getAll: async (): Promise<InventoryStock[]> => {
    const response = await fetch(`${API_BASE}/inventory/getAllItem`, {
      headers: getAuthHeaders(),
    });
    if (!response.ok) throw new Error('Failed to fetch inventory');
    return response.json();
  },

  add: async (item: Partial<InventoryStock>) => {
    const response = await fetch(`${API_BASE}/admin/inventory/add`, {
      method: 'POST',
      headers: getAuthHeaders(),
      body: JSON.stringify(item),
    });
    if (!response.ok) throw new Error('Failed to add item');
    return response.json();
  },

  update: async (id: number, item: Partial<InventoryStock>) => {
    const response = await fetch(`${API_BASE}/admin/inventory/update/${id}`, {
      method: 'PUT',
      headers: getAuthHeaders(),
      body: JSON.stringify(item),
    });
    if (!response.ok) throw new Error('Failed to update item');
    return response.json();
  },

  delete: async (id: number) => {
    const response = await fetch(`${API_BASE}/admin/inventory/delete/${id}`, {
      method: 'DELETE',
      headers: getAuthHeaders(),
    });
    if (!response.ok) throw new Error('Failed to delete item');
    return response.text();
  },

  exportCsv: async () => {
    const response = await fetch(`${API_BASE}/inventory/export/csv`, {
      headers: getAuthHeaders(),
    });
    if (!response.ok) throw new Error('Failed to export CSV');
    return response.blob();
  },
};

export const orderApi = {
  getAll: async (): Promise<Order[]> => {
    const response = await fetch(`${API_BASE}/admin/orders/all`, {
      headers: getAuthHeaders(),
    });
    if (!response.ok) throw new Error('Failed to fetch orders');
    return response.json();
  },

  place: async (order: OrderRequest) => {
    const response = await fetch(`${API_BASE}/orders/place`, {
      method: 'POST',
      headers: getAuthHeaders(),
      body: JSON.stringify(order),
    });
    if (!response.ok) throw new Error('Failed to place order');
    return response.json();
  },
};

export const staffApi = {
  getAll: async (): Promise<Staff[]> => {
    const response = await fetch(`${API_BASE}/admin/staff/all`, {
      headers: getAuthHeaders(),
    });
    if (!response.ok) throw new Error('Failed to fetch staff');
    return response.json();
  },

  update: async (id: number, data: Partial<Staff>) => {
    const response = await fetch(`${API_BASE}/admin/staff/update/${id}`, {
      method: 'PUT',
      headers: getAuthHeaders(),
      body: JSON.stringify(data),
    });
    if (!response.ok) throw new Error('Failed to update staff');
    return response.json();
  },

  delete: async (id: number) => {
    const response = await fetch(`${API_BASE}/admin/staff/delete/${id}`, {
      method: 'DELETE',
      headers: getAuthHeaders(),
    });
    if (!response.ok) throw new Error('Failed to delete staff');
    return response.text();
  },
};
