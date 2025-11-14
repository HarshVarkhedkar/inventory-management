export interface InventoryStock {
  productId: number;
  productName: string;
  modelname: string | null;
  pricePerQuantity: number;
  unit: number;
  totalPrice: number;
  status: string | null;
  createdDate: string;
  updatedDate: string;
}

export interface Order {
  orderId: number;
  productName: string;
  modelName: string | null;
  quantityOrdered: number;
  pricePerUnit: number;
  totalAmount: number;
  orderStatus: string;
  customerEmail: string;
  customerName: string;
  orderDate: string;
  remarks: string | null;
}

export interface Staff {
  id: number;
  name: string;
  email: string;
  designation: string | null;
  department: string | null;
  rights: string | null;
  phoneNumber: string | null;
  status: string;
  createdDate: string;
  updatedDate: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  type: string;
  email: string;
  name: string;
  role: string;
  message: string;
}

export interface OrderRequest {
  productName: string;
  modelName: string | null;
  quantityOrdered: number;
  customerEmail: string;
  customerName: string;
}
