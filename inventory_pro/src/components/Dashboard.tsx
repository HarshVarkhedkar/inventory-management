import { useState, useEffect } from 'react';
import { Package, ShoppingCart, Users, TrendingUp, LogOut } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { InventoryList } from './InventoryList';
import { OrderList } from './OrderList';
import { StaffList } from './StaffList';
import { inventoryApi, orderApi, staffApi } from '../services/api';
import type { InventoryStock, Order, Staff } from '../types';

export function Dashboard() {
  const { user, logout, isAdmin } = useAuth();
  const [activeTab, setActiveTab] = useState('inventory');
  const [inventory, setInventory] = useState<InventoryStock[]>([]);
  const [orders, setOrders] = useState<Order[]>([]);
  const [staff, setStaff] = useState<Staff[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const [inv, ord] = await Promise.all([
        inventoryApi.getAll(),
        orderApi.getAll(),
      ]);
      setInventory(inv);
      setOrders(ord);

      if (isAdmin) {
        const stf = await staffApi.getAll();
        setStaff(stf);
      }
    } catch (error) {
      console.error('Failed to load data:', error);
    } finally {
      setLoading(false);
    }
  };

  const stats = [
    {
      label: 'Total Products',
      value: inventory.length,
      icon: Package,
      color: 'bg-blue-500',
    },
    {
      label: 'Total Orders',
      value: orders.length,
      icon: ShoppingCart,
      color: 'bg-green-500',
    },
    {
      label: 'Low Stock Items',
      value: inventory.filter(i => i.unit <= 2).length,
      icon: TrendingUp,
      color: 'bg-orange-500',
    },
    ...(isAdmin ? [{
      label: 'Staff Members',
      value: staff.length,
      icon: Users,
      color: 'bg-purple-500',
    }] : []),
  ];

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-4 border-blue-500 border-t-transparent"></div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="bg-white shadow-sm border-b">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <div className="flex justify-between items-center">
            <div>
              <h1 className="text-2xl font-bold text-gray-900">Inventory Management</h1>
              <p className="text-sm text-gray-600">Welcome, {user?.name}</p>
            </div>
            <button
              onClick={logout}
              className="flex items-center gap-2 px-4 py-2 bg-red-600 text-white rounded-lg hover:bg-red-700 transition"
            >
              <LogOut className="w-4 h-4" />
              Logout
            </button>
          </div>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
          {stats.map((stat, index) => (
            <div key={index} className="bg-white rounded-xl shadow-sm p-6 hover:shadow-md transition">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm font-medium text-gray-600">{stat.label}</p>
                  <p className="text-3xl font-bold text-gray-900 mt-2">{stat.value}</p>
                </div>
                <div className={`${stat.color} p-3 rounded-lg`}>
                  <stat.icon className="w-6 h-6 text-white" />
                </div>
              </div>
            </div>
          ))}
        </div>

        <div className="bg-white rounded-xl shadow-sm">
          <div className="border-b">
            <nav className="flex space-x-8 px-6">
              <button
                onClick={() => setActiveTab('inventory')}
                className={`py-4 px-1 border-b-2 font-medium text-sm transition ${
                  activeTab === 'inventory'
                    ? 'border-blue-500 text-blue-600'
                    : 'border-transparent text-gray-500 hover:text-gray-700'
                }`}
              >
                Inventory
              </button>
              <button
                onClick={() => setActiveTab('orders')}
                className={`py-4 px-1 border-b-2 font-medium text-sm transition ${
                  activeTab === 'orders'
                    ? 'border-blue-500 text-blue-600'
                    : 'border-transparent text-gray-500 hover:text-gray-700'
                }`}
              >
                Orders
              </button>
              {isAdmin && (
                <button
                  onClick={() => setActiveTab('staff')}
                  className={`py-4 px-1 border-b-2 font-medium text-sm transition ${
                    activeTab === 'staff'
                      ? 'border-blue-500 text-blue-600'
                      : 'border-transparent text-gray-500 hover:text-gray-700'
                  }`}
                >
                  Staff
                </button>
              )}
            </nav>
          </div>

          <div className="p-6">
            {activeTab === 'inventory' && (
              <InventoryList inventory={inventory} onRefresh={loadData} isAdmin={isAdmin} />
            )}
            {activeTab === 'orders' && <OrderList orders={orders} onRefresh={loadData} />}
            {activeTab === 'staff' && isAdmin && (
              <StaffList staff={staff} onRefresh={loadData} />
            )}
          </div>
        </div>
      </main>
    </div>
  );
}
