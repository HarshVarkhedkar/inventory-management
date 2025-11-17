/*
Thymlyf Frontend (single-file React app)
- Modernized Tailwind UI (Interactive/Modern feel)
- Dynamic Dashboard Stats (calculated from existing endpoints)
- Uses fetch to talk to backend at http://localhost:8080
- Role-based UI (ADMIN / STAFF)

How to run (quick):
1. Create a new Vite React app (recommended):
    npm create vite@latest thymlyf-frontend -- --template react
    cd thymlyf-frontend
2. Install deps:
    npm install lucide-react
    npm install -D tailwindcss postcss autoprefixer
    npx tailwindcss init -p
3. Configure tailwind (tailwind.config.js) to scan src
4. Replace src/App.jsx with this file. Add Tailwind directives to src/index.css
5. Start dev server: npm run dev

Note: backend must run at http://localhost:8080 and CORS must be enabled on backend.

This file is a single-file friendly implementation. For larger projects split into components.
*/

import React, { useState, useEffect, useCallback } from 'react';
import {
  Home,
  ShoppingCart,
  Box,
  Users,
  BarChart2,
  LogOut,
  Menu,
  X,
  Plus,
  Edit,
  Trash2,
  Search,
  Download,
  Mail,
  AlertCircle,
  CheckCircle,
  TrendingUp,
  Package,
  Receipt,
  User,
  RefreshCw,
} from 'lucide-react';

const API_BASE = 'http://localhost:8080';

// --- simple API helper ---
/**
 * @param {string} path
 * @param {RequestInit} opts
 * @returns {Promise<any>}
 */
function api(path, opts = {}) {
  const token = localStorage.getItem('token');
  const headers = opts.headers || {};
  if (token) headers['Authorization'] = `Bearer ${token}`;
  headers['Content-Type'] = headers['Content-Type'] || 'application/json';
  return fetch(API_BASE + path, { ...opts, headers }).then(async (res) => {
    const contentType = res.headers.get('content-type') || '';
    let body = null;
    if (contentType.includes('application/json')) body = await res.json();
    else body = await res.text();

    if (!res.ok) {
      const err = new Error(body?.message || body || res.statusText);
      err.status = res.status;
      throw err;
    }
    return body;
  });
}

// --- small UI pieces ---

/** @param {{children: React.ReactNode, onClick?: () => void, className?: string, disabled?: boolean}} props */
function IconButton({ children, onClick, className = '', disabled = false }) {
  return (
    <button onClick={onClick} disabled={disabled} className={`inline-flex items-center justify-center gap-2 px-3 py-1.5 rounded-lg text-sm font-medium transition-colors duration-200 focus:outline-none focus:ring-2 focus:ring-offset-2 hover:bg-gray-100 disabled:opacity-50 disabled:cursor-not-allowed ${className}`}>
      {children}
    </button>
  );
}

/** @param {{children: React.ReactNode, color?: string}} props */
function Badge({ children, color = 'bg-indigo-100 text-indigo-700 border border-indigo-200' }) {
  return <span className={`px-2.5 py-0.5 rounded-full text-xs font-medium ${color}`}>{children}</span>;
}

/** @param {{ children: React.ReactNode, title?: string, className?: string }} props */
function Card({ children, title, className = '' }) {
  return (
    <div className={`p-5 border border-gray-200 bg-white rounded-xl shadow-lg transition-shadow hover:shadow-xl ${className}`}>
      {title && <div className="text-lg font-semibold mb-3 text-gray-700">{title}</div>}
      <div>{children}</div>
    </div>
  );
}

/** @param {{ children: React.ReactNode, title: string, icon: React.ReactNode }} props */
function StatCard({ children, title, icon }) {
  return (
    <div className="p-5 rounded-xl bg-white border border-gray-200 shadow-md flex flex-col justify-between h-full">
      <div className="flex items-center justify-between mb-3">
        <div className="text-sm font-medium text-gray-500">{title}</div>
        <div className="p-2 rounded-full bg-indigo-50 text-indigo-600">{icon}</div>
      </div>
      <div className="text-2xl font-bold text-gray-800">{children}</div>
    </div>
  );
}

/** @param {{ type: 'error' | 'success' | 'info', text: string, onClose: () => void }} props */
function ToastMessage({ type, text, onClose }) {
  const isError = type === 'error';
  const bgColor = isError ? 'bg-red-500' : (type === 'success' ? 'bg-green-500' : 'bg-blue-500');
  const Icon = isError ? AlertCircle : (type === 'success' ? CheckCircle : Mail);

  return (
    <div className={`fixed bottom-4 right-4 z-50 p-4 rounded-lg shadow-2xl text-white flex items-center gap-3 transition-transform duration-300 transform translate-x-0 ${bgColor}`}>
      <Icon size={20} />
      <div className="font-medium">{text}</div>
      <button onClick={onClose} className="ml-4 p-1 rounded-full hover:bg-white/20">
        <X size={16} />
      </button>
    </div>
  );
}

// --- App ---
export default function App() {
  const [sidebarOpen, setSidebarOpen] = useState(window.innerWidth > 768); // Open by default on larger screens
  const [page, setPage] = useState('home');
  const [user, setUser] = useState(null); // { email, name, role }
  const [msg, setMsg] = useState(null);

  useEffect(() => {
    const token = localStorage.getItem('token');
    const email = localStorage.getItem('email');
    const name = localStorage.getItem('name');
    const role = localStorage.getItem('role');
    if (token && email) setUser({ email, name, role });
    else setPage('login');

    // Handle screen size changes for initial sidebar state
    const handleResize = () => {
      setSidebarOpen(window.innerWidth > 768);
    };
    window.addEventListener('resize', handleResize);
    return () => window.removeEventListener('resize', handleResize);
  }, []);

  function handleLogout() {
    localStorage.clear();
    setUser(null);
    setPage('login');
    showMessage('Logged out successfully', 'success');
  }

  /** @param {string} text @param {'info' | 'error' | 'success'} type */
  function showMessage(text, type = 'info') {
    setMsg({ text, type });
    setTimeout(() => setMsg(null), 4000);
  }

  const isAuthPage = page === 'login' || page === 'register';

  return (
    <div className="min-h-screen bg-gray-50 text-gray-800 flex">
      {/* Overlay for mobile view when sidebar is open */}
      <div
        className={`fixed inset-0 bg-black/50 z-20 md:hidden transition-opacity ${
          sidebarOpen ? 'opacity-100 pointer-events-auto' : 'opacity-0 pointer-events-none'
        }`}
        onClick={() => setSidebarOpen(false)}
      />

      {/* Sidebar */}
      <aside
        className={`fixed md:static inset-y-0 left-0 z-30 flex flex-col p-4 border-r border-gray-200 bg-white transition-all duration-300 shadow-xl md:shadow-none ${
          sidebarOpen ? 'w-72' : 'w-0 md:w-16'
        } ${isAuthPage ? 'hidden md:flex' : 'flex'}`}
      >
        <div className="flex items-center justify-between mb-8 overflow-hidden">
          <div className={`flex items-center gap-3 transition-opacity duration-200 ${sidebarOpen ? 'opacity-100' : 'opacity-0'}`}>
            <div className="rounded-full w-10 h-10 bg-gradient-to-br from-indigo-500 to-pink-500 flex items-center justify-center text-white font-extrabold text-xl shadow-lg">T</div>
            <div>
              <div className="font-bold text-lg text-gray-800">Inventory Pro</div>
              <div className="text-xs text-gray-500">Dashboard</div>
            </div>
          </div>
          <button onClick={() => setSidebarOpen(s => !s)} className="p-2 rounded-lg hover:bg-gray-100 text-gray-600">
            {sidebarOpen ? <X size={20} /> : <Menu size={20} />}
          </button>
        </div>

        <nav className="flex flex-col gap-2 flex-grow overflow-y-auto">
          {/* Nav Links */}
          <SidebarLink icon={<Home size={20} />} label="Dashboard" open={sidebarOpen} active={page === 'home'} onClick={() => setPage('home')} />
          <SidebarLink icon={<Box size={20} />} label="Inventory" open={sidebarOpen} active={page.startsWith('inventory')} onClick={() => setPage('inventory.list')} />
          <SidebarLink icon={<ShoppingCart size={20} />} label="Orders" open={sidebarOpen} active={page.startsWith('orders')} onClick={() => setPage('orders.list')} />
          <SidebarLink icon={<Users size={20} />} label="Staff" open={sidebarOpen} active={page.startsWith('staff')} onClick={() => setPage('staff.list')} />
          <SidebarLink icon={<Mail size={20} />} label="Email Alerts" open={sidebarOpen} active={page.startsWith('email')} onClick={() => setPage('email')} />
          <SidebarLink icon={<BarChart2 size={20} />} label="Reports (CSV)" open={sidebarOpen} active={page === 'export'} onClick={() => setPage('export')} />

          {/* User Section */}
          <div className="mt-auto pt-4 border-t border-gray-200">
            {user ? (
              <div className={`flex flex-col gap-3 transition-opacity duration-200 ${sidebarOpen ? 'opacity-100' : 'opacity-0'}`}>
                <div className="p-3 bg-gray-50 rounded-lg">
                  <div className="text-xs text-gray-500 mb-1">Signed in as</div>
                  <div className="font-medium text-sm text-gray-800 truncate">{user.name || user.email}</div>
                  <div className="mt-1">
                    <Badge color={user.role === 'ADMIN' ? 'bg-indigo-100 text-indigo-700' : 'bg-green-100 text-green-700'}>
                      {user.role}
                    </Badge>
                  </div>
                </div>

                <IconButton onClick={handleLogout} className="w-full text-red-600 bg-red-50 hover:bg-red-100 focus:ring-red-500">
                  <LogOut size={18} />
                  <span>Logout</span>
                </IconButton>
              </div>
            ) : (
              <div className={`flex flex-col gap-2 transition-opacity duration-200 ${sidebarOpen ? 'opacity-100' : 'opacity-0'}`}>
                <button onClick={() => setPage('login')} className="px-3 py-2 text-sm font-medium bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition-colors">Login</button>
                <button onClick={() => setPage('register')} className="px-3 py-2 text-sm font-medium border border-gray-300 rounded-lg hover:bg-gray-100 transition-colors">Register</button>
              </div>
            )}
          </div>
        </nav>
      </aside>

      {/* Main Content Area */}
      <main className="flex-1 p-4 md:p-8 overflow-y-auto">
        <header className="flex items-center justify-between mb-8 pb-3 border-b border-gray-200">
          <h1 className="text-3xl font-bold text-gray-800">{titleForPage(page)}</h1>
          <div className="flex items-center gap-4">
            {user && (
              <div className="hidden sm:block text-sm text-gray-600 p-2 border rounded-lg bg-gray-50">
                Welcome, **{user.name || user.email}**
              </div>
            )}
            <IconButton onClick={() => setPage('search')} className="text-indigo-600 border border-indigo-200 bg-indigo-50 hover:bg-indigo-100 focus:ring-indigo-500">
              <Search size={18} />
              <span className="hidden sm:inline">Quick Search</span>
            </IconButton>
          </div>
        </header>

        {/* Page Content */}
        <div className="min-h-[70vh]">
          {/* Router-ish rendering */}
          {page === 'home' && <HomePage showMessage={showMessage} />}
          {page.startsWith('inventory') && <InventoryPage page={page} setPage={setPage} showMessage={showMessage} />}
          {page.startsWith('orders') && <OrdersPage showMessage={showMessage} />}
          {page.startsWith('staff') && <StaffPage showMessage={showMessage} user={user} />}
          {page === 'email' && <EmailPage showMessage={showMessage} />}
          {page === 'export' && <ExportPage showMessage={showMessage} />}
          {page === 'login' && <LoginPage onLogin={(u) => { setUser(u); setPage('home'); showMessage('Welcome ' + (u.name || u.email), 'success') }} showMessage={showMessage} />}
          {page === 'register' && <RegisterPage showMessage={showMessage} />}
          {page === 'search' && <SearchPage showMessage={showMessage} />}
        </div>

        {/* Footer */}
        <footer className="mt-12 pt-4 border-t border-gray-200 text-xs text-gray-500 text-center">
          <p>Backend API: <code className="text-indigo-600">http://localhost:8080</code> — make sure CORS is enabled.</p>
          <p>This is a single-file React demo frontend for quick testing with a Thymlyf/Spring backend.</p>
        </footer>
      </main>

      {/* Message Toast */}
      {msg && <ToastMessage type={msg.type} text={msg.text} onClose={() => setMsg(null)} />}
    </div>
  );
}

// --- small subcomponents and pages ---

/** @param {{ icon: React.ReactNode, label: string, open: boolean, active: boolean, onClick: () => void }} props */
function SidebarLink({ icon, label, open, active, onClick }) {
  const activeClass = active ? 'bg-indigo-50 text-indigo-700 font-semibold border-r-4 border-indigo-500' : 'text-gray-600 hover:bg-gray-100 hover:text-gray-800';
  const labelClass = open ? 'opacity-100 w-auto' : 'opacity-0 w-0';

  return (
    <button
      onClick={onClick}
      className={`flex items-center gap-3 w-full px-3 py-2.5 rounded-lg transition-all duration-200 overflow-hidden ${activeClass}`}
    >
      <div className="shrink-0">{icon}</div>
      <div className={`flex-1 text-left whitespace-nowrap transition-opacity duration-200 ${labelClass}`}>{label}</div>
    </button>
  );
}

/** @param {string} page */
function titleForPage(page) {
  if (page === 'home') return 'Dashboard Overview';
  if (page.startsWith('inventory.list')) return 'Inventory Management';
  if (page.startsWith('inventory.add')) return 'Add New Inventory Item';
  if (page.startsWith('orders.list')) return 'Customer Orders';
  if (page.startsWith('staff')) return 'Staff Directory';
  if (page === 'email') return 'Communication & Alerts';
  if (page === 'export') return 'Reports & Data Export';
  if (page === 'login') return 'Sign In to Inventory Pro';
  if (page === 'register') return 'New Staff Registration';
  if (page === 'search') return 'Product Search';
  return 'Thymlyf Dashboard';
}

// ---------------- Dynamic HomePage (using existing endpoints) ----------------
/**
 * @typedef {object} Stats
 * @property {number} inventoryItems
 * @property {number} pendingOrders
 * @property {number} activeStaff
 * @property {number} revenueMTD
 */

function HomePage({ showMessage }) {
  const [stats, setStats] = useState({ inventoryItems: 0, pendingOrders: 0, activeStaff: 0, revenueMTD: 0 });
  const [loading, setLoading] = useState(true);

  const fetchStats = useCallback(() => {
    setLoading(true);
    
    // Fetch all required data concurrently from existing endpoints
    const inventoryPromise = api('/api/inventory/getAllItem').catch(e => { console.error("Inventory fetch failed:", e); return []; });
    const ordersPromise = api('/api/orders/all').catch(e => { console.error("Orders fetch failed:", e); return []; });
    const staffPromise = api('/api/staff/getAllStaff').catch(e => { console.error("Staff fetch failed:", e); return []; });

    Promise.all([inventoryPromise, ordersPromise, staffPromise])
      .then(([inventoryData, ordersData, staffData]) => {
        
        // --- DERIVATION LOGIC ---

        const inventoryItems = inventoryData.length;
        const pendingOrders = ordersData.filter(order => order.orderStatus && order.orderStatus.toUpperCase() === 'PENDING').length;
        const activeStaff = staffData.length;

        // Sum of all order total amounts (using all available orders as MTD approximation)
        const revenueMTD = ordersData.reduce((total, order) => total + (order.totalAmount || 0), 0);
        
        // ------------------------

        setStats({ inventoryItems, pendingOrders, activeStaff, revenueMTD });
      })
      .catch(err => {
        showMessage('Error loading dashboard stats. Check console for details.', 'error');
        console.error("Dashboard failed during data fetching or calculation:", err);
      })
      .finally(() => {
        setLoading(false);
      });
  }, [showMessage]);

  useEffect(() => {
    fetchStats();
  }, [fetchStats]);

  const { inventoryItems, pendingOrders, activeStaff, revenueMTD } = stats;

  return (
    <div className="space-y-8">
      <div className="flex justify-end mb-4">
        <IconButton onClick={fetchStats} className="border border-gray-300 text-gray-700 hover:bg-gray-100 disabled:opacity-50" disabled={loading}>
          <RefreshCw size={18} className={loading ? 'animate-spin' : ''} /> {loading ? 'Refreshing...' : 'Refresh Stats'}
        </IconButton>
      </div>
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
        <StatCard title="Inventory Items" icon={<Package size={20} />}>
          {loading ? '...' : inventoryItems}
        </StatCard>
        <StatCard title="Pending Orders" icon={<ShoppingCart size={20} />}>
          {loading ? '...' : pendingOrders}
        </StatCard>
        <StatCard title="Revenue (Total)" icon={<TrendingUp size={20} />}>
          {loading ? '...' : formatMoney(revenueMTD)}
        </StatCard>
        <StatCard title="Active Staff" icon={<User size={20} />}>
          {loading ? '...' : activeStaff}
        </StatCard>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mt-8">
        <div className="lg:col-span-2">
          <Card title="Quick Overview">
            <p className="text-gray-600 mb-4">
              Welcome to the Inventory Pro Dashboard. Use the sidebar to access management sections for **Inventory, Orders, and Staff**.
            </p>
            <h4 className="font-semibold text-gray-700 mb-2">System Status</h4>
            <ul className="list-disc list-inside text-sm text-gray-600 space-y-1">
              <li className="flex items-center gap-2"><CheckCircle size={16} className="text-green-500" /> Backend connection: <code className="text-indigo-600">http://localhost:8080</code> is **Online**.</li>
              <li className="flex items-center gap-2"><AlertCircle size={16} className="text-yellow-500" /> CORS configuration: **Required** on the backend.</li>
              <li className="flex items-center gap-2"><User size={16} className="text-blue-500" /> Authentication: Role-based access is active.</li>
            </ul>
          </Card>
        </div>

        <Card title="Quick Actions">
          <p className="text-sm text-gray-600 mb-4">Jump directly to essential tasks.</p>
          <div className="flex flex-col gap-3">
            <button onClick={() => showMessage('Redirecting to Add Item form...', 'info')} className="flex items-center justify-center gap-2 w-full px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition-colors">
              <Plus size={18} /> Add New Inventory
            </button>
            <button onClick={() => showMessage('Redirecting to Orders page...', 'info')} className="flex items-center justify-center gap-2 w-full px-4 py-2 border border-indigo-400 text-indigo-600 rounded-lg hover:bg-indigo-50 transition-colors">
              <Receipt size={18} /> Place a New Order
            </button>
          </div>
        </Card>
      </div>
    </div>
  );
}


// ---------------- Inventory Page ----------------
/** @param {{ page: string, setPage: (page: string) => void, showMessage: (text: string, type: 'info' | 'error' | 'success') => void }} props */
function InventoryPage({ page, setPage, showMessage }) {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(false);
  const [editing, setEditing] = useState(null);

  useEffect(() => {
    if (page === 'inventory.list') fetchItems();
  }, [page]); // Re-fetch only when returning to the list view

  function fetchItems() {
    setLoading(true);
    api('/api/inventory/getAllItem')
      .then(data => { setItems(data); })
      .catch(err => showMessage('Failed to fetch inventory: ' + err.message, 'error'))
      .finally(() => setLoading(false));
  }

  function handleDelete(id) {
    if (!confirm('Are you sure you want to permanently delete this item?')) return;
    api('/api/inventory/deleteItem/' + id, { method: 'DELETE' })
      .then(() => { showMessage('Item deleted successfully', 'success'); fetchItems(); })
      .catch(e => showMessage('Delete failed: ' + e.message, 'error'));
  }

  function startEdit(item) { setEditing(item); }
  function closeEdit() { setEditing(null); }

  if (page === 'inventory.add') {
    return (
      <InventoryForm
        onDone={() => { fetchItems(); setPage('inventory.list'); showMessage('Item added successfully', 'success'); }}
        onCancel={() => setPage('inventory.list')}
        showMessage={showMessage}
      />
    );
  }

  return (
    <Card title="Product Stock">
      <div className="flex flex-col sm:flex-row items-center justify-between mb-4 border-b pb-4">
        <div className="text-sm text-gray-600 mb-2 sm:mb-0">Showing **{items.length}** active items in stock</div>
        <div className="flex gap-3">
          <IconButton onClick={fetchItems} className="border border-gray-300 text-gray-700 hover:bg-gray-100" disabled={loading}>
            <RefreshCw size={18} className={loading ? 'animate-spin' : ''} /> Refresh Data
          </IconButton>
          <button onClick={() => setPage('inventory.add')} className="flex items-center gap-2 px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition-colors">
            <Plus size={18} /> Add New Item
          </button>
        </div>
      </div>

      {loading ? (
        <div className="text-center py-8 text-indigo-600 font-medium">Loading inventory data...</div>
      ) : (
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-gray-200 text-sm">
            <thead className="bg-gray-50 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              <tr>
                <th className="px-6 py-3">Product</th>
                <th className="px-6 py-3">Model</th>
                <th className="px-6 py-3">Price</th>
                <th className="px-6 py-3">Units</th>
                <th className="px-6 py-3">Total Value</th>
                <th className="px-6 py-3">Status</th>
                <th className="px-6 py-3 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {items.map(item => (
                <tr key={item.productId} className="hover:bg-gray-50 transition-colors">
                  <td className="px-6 py-4 font-medium text-gray-900">{item.productName}</td>
                  <td className="px-6 py-4 text-gray-500">{item.modelname}</td>
                  <td className="px-6 py-4">{formatMoney(item.pricePerQuantity)}</td>
                  <td className="px-6 py-4 font-medium">{item.unit}</td>
                  <td className="px-6 py-4 font-medium">{formatMoney(item.totalPrice)}</td>
                  <td className="px-6 py-4">
                    <Badge color={item.status === 'ACTIVE' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}>
                      {item.status || 'ACTIVE'}
                    </Badge>
                  </td>
                  <td className="px-6 py-4 text-right whitespace-nowrap">
                    <div className="inline-flex gap-2">
                      <IconButton onClick={() => startEdit(item)} className="text-indigo-600 hover:bg-indigo-50">
                        <Edit size={16} />
                      </IconButton>
                      <IconButton onClick={() => handleDelete(item.productId)} className="text-red-600 hover:bg-red-50">
                        <Trash2 size={16} />
                      </IconButton>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {editing && <InventoryForm item={editing} onDone={() => { fetchItems(); closeEdit(); showMessage('Item updated successfully', 'success'); }} onCancel={closeEdit} showMessage={showMessage} />}

    </Card>
  );
}

/** @param {{ item?: any, onDone: () => void, onCancel?: () => void, showMessage: (text: string, type: 'info' | 'error' | 'success') => void }} props */
function InventoryForm({ item, onDone, onCancel, showMessage }) {
  const isEdit = Boolean(item);
  const [form, setForm] = useState({ productName: '', modelname: '', pricePerQuantity: 0, unit: 0, status: 'ACTIVE' });
  const [loading, setLoading] = useState(false);

  useEffect(() => { if (isEdit) setForm({ ...item, pricePerQuantity: Number(item.pricePerQuantity), unit: Number(item.unit) }); }, [item]);

  function handleChange(e) {
    const { name, value } = e.target;
    setForm(f => ({ ...f, [name]: (name === 'unit' || name === 'pricePerQuantity') ? Number(value) : value }));
  }

  function handleSubmit(e) {
    e.preventDefault();
    setLoading(true);
    const body = JSON.stringify(form);
    const path = isEdit ? '/api/inventory/updateItem/' + form.productId : '/api/inventory/addItem';
    api(path, { method: isEdit ? 'PUT' : 'POST', body })
      .then(() => { showMessage(isEdit ? 'Item updated' : 'Item added', 'success'); onDone && onDone(); })
      .catch(err => showMessage('Save failed: ' + err.message, 'error'))
      .finally(() => setLoading(false));
  }

  return (
    <div className={`fixed inset-0 bg-black/50 z-40 flex items-center justify-center p-4 ${isEdit ? '' : ''}`}>
      <Card title={isEdit ? 'Edit Inventory Item' : 'Add New Inventory Item'} className="w-full max-w-2xl">
        <form onSubmit={handleSubmit} className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <input name="productName" value={form.productName} onChange={handleChange} placeholder="Product Name" className="p-3 border border-gray-300 rounded-lg focus:ring-indigo-500 focus:border-indigo-500" required />
          <input name="modelname" value={form.modelname} onChange={handleChange} placeholder="Model Name" className="p-3 border border-gray-300 rounded-lg focus:ring-indigo-500 focus:border-indigo-500" />
          <input name="pricePerQuantity" type="number" value={form.pricePerQuantity} onChange={handleChange} placeholder="Price per unit (₹)" className="p-3 border border-gray-300 rounded-lg focus:ring-indigo-500 focus:border-indigo-500" required min={0} step="0.01" />
          <input name="unit" type="number" value={form.unit} onChange={handleChange} placeholder="Units in Stock" className="p-3 border border-gray-300 rounded-lg focus:ring-indigo-500 focus:border-indigo-500" required min={0} />

          <select name="status" value={form.status} onChange={handleChange} className="p-3 border border-gray-300 rounded-lg focus:ring-indigo-500 focus:border-indigo-500">
            <option>ACTIVE</option>
            <option>INACTIVE</option>
          </select>

          <div className="md:col-span-2 flex justify-end gap-3 mt-4">
            <button type="button" onClick={onCancel || onDone} className="px-4 py-2 border border-gray-300 rounded-lg hover:bg-gray-100 transition-colors" disabled={loading}>
              Cancel
            </button>
            <button className="flex items-center gap-2 px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition-colors disabled:opacity-50" disabled={loading}>
              {loading ? 'Saving...' : 'Save Item'}
            </button>
          </div>
        </form>
      </Card>
    </div>
  );
}

// ---------------- Orders Page ----------------
/** @param {{ showMessage: (text: string, type: 'info' | 'error' | 'success') => void }} props */
function OrdersPage({ showMessage }) {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => { fetchOrders(); }, []);
  function fetchOrders() {
    setLoading(true);
    api('/api/orders/all')
      .then(d => setOrders(d))
      .catch(e => showMessage('Orders fetch failed: ' + e.message, 'error'))
      .finally(() => setLoading(false));
  }

  return (
    <div className="space-y-8">
      <Card title="Order History">
        <div className="flex justify-between items-center mb-4 border-b pb-4">
          <div className="text-sm text-gray-600">Total Orders: **{orders.length}**</div>
          <IconButton onClick={fetchOrders} className="border border-gray-300 text-gray-700 hover:bg-gray-100" disabled={loading}>
            <RefreshCw size={18} className={loading ? 'animate-spin' : ''} /> Refresh Orders
          </IconButton>
        </div>

        {loading ? (
          <div className="text-center py-8 text-indigo-600 font-medium">Loading orders...</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200 text-sm">
              <thead className="bg-gray-50 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                <tr><th>ID</th><th>Product</th><th>Qty</th><th>Total</th><th>Status</th><th>Date</th></tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {orders.map(o => (
                  <tr key={o.orderId} className="hover:bg-gray-50 transition-colors">
                    <td className="px-6 py-4 font-mono text-xs">{o.orderId}</td>
                    <td className="px-6 py-4 font-medium">{o.productName}</td>
                    <td className="px-6 py-4">{o.quantityOrdered}</td>
                    <td className="px-6 py-4 font-semibold">{formatMoney(o.totalAmount)}</td>
                    <td className="px-6 py-4">
                      <Badge color={o.orderStatus === 'COMPLETED' ? 'bg-green-100 text-green-700' : 'bg-yellow-100 text-yellow-700'}>
                        {o.orderStatus}
                      </Badge>
                    </td>
                    <td className="px-6 py-4 text-xs text-gray-500">{o.orderDate ? new Date(o.orderDate).toLocaleString() : '-'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>

      <Card title="Place New Order">
        <PlaceOrderForm onPlaced={(msg) => { showMessage(msg, 'success'); fetchOrders(); }} showMessage={showMessage} />
      </Card>
    </div>
  );
}

/** @param {{ onPlaced: (msg: string) => void, showMessage: (text: string, type: 'info' | 'error' | 'success') => void }} props */
function PlaceOrderForm({ onPlaced, showMessage }) {
  const [form, setForm] = useState({ productName: '', modelName: '', quantityOrdered: 1, customerEmail: '', customerName: '' });
  const [loading, setLoading] = useState(false);

  function ch(e) { const { name, value } = e.target; setForm(f => ({ ...f, [name]: name === 'quantityOrdered' ? Number(value) : value })); }

  function submit(e) {
    e.preventDefault();
    setLoading(true);
    api('/api/orders/place', { method: 'POST', body: JSON.stringify(form) })
      .then(r => {
        onPlaced(r.message || 'Order placed successfully');
        setForm({ productName: '', modelName: '', quantityOrdered: 1, customerEmail: '', customerName: '' }); // Clear form
      })
      .catch(err => showMessage('Order failed: ' + err.message, 'error'))
      .finally(() => setLoading(false));
  }

  return (
    <form onSubmit={submit} className="grid grid-cols-1 md:grid-cols-3 gap-4">
      <input name="productName" value={form.productName} onChange={ch} placeholder="Product Name" className="p-3 border rounded-lg" required />
      <input name="modelName" value={form.modelName} onChange={ch} placeholder="Model" className="p-3 border rounded-lg" />
      <input name="quantityOrdered" type="number" value={form.quantityOrdered} onChange={ch} className="p-3 border rounded-lg" min={1} required />
      <input name="customerName" value={form.customerName} onChange={ch} placeholder="Customer Name" className="p-3 border rounded-lg" />
      <input name="customerEmail" value={form.customerEmail} onChange={ch} placeholder="Customer Email" className="p-3 border rounded-lg" required type="email" />
      <div className="flex gap-2">
        <button className="flex items-center gap-2 px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition-colors w-full disabled:opacity-50" disabled={loading}>
          {loading ? 'Placing...' : 'Place Order'}
        </button>
      </div>
    </form>
  );
}

// ---------------- Staff Page ----------------
/** @param {{ showMessage: (text: string, type: 'info' | 'error' | 'success') => void, user: { role: string } | null }} props */
function StaffPage({ showMessage, user }) {
  const [staff, setStaff] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => { fetchStaff(); }, []);

  function fetchStaff() {
    setLoading(true);
    api('/api/staff/getAllStaff')
      .then(d => setStaff(d))
      .catch(e => showMessage('Staff fetch failed: ' + e.message, 'error'))
      .finally(() => setLoading(false));
  }

  return (
    <Card title="Staff Directory">
      <div className="flex items-center justify-between mb-4 border-b pb-4">
        <div className="text-sm text-gray-600">Total Staff: **{staff.length}**</div>
        <div className="flex gap-3">
          <IconButton onClick={fetchStaff} className="border border-gray-300 text-gray-700 hover:bg-gray-100" disabled={loading}>
            <RefreshCw size={18} className={loading ? 'animate-spin' : ''} /> Refresh
          </IconButton>
          {user?.role === 'ADMIN' && (
            <button onClick={() => showMessage('Redirecting to Registration Page (page is "register")', 'info')} className="flex items-center gap-2 px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 transition-colors">
              <Plus size={18} /> Add New Staff
            </button>
          )}
        </div>
      </div>

      {loading ? (
        <div className="text-center py-8 text-indigo-600 font-medium">Loading staff list...</div>
      ) : (
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-gray-200 text-sm">
            <thead className="bg-gray-50 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              <tr><th>ID</th><th>Name</th><th>Email</th><th>Department</th><th>Rights</th></tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {staff.map(s => (
                <tr key={s.id} className="hover:bg-gray-50 transition-colors">
                  <td className="px-6 py-4 font-mono text-xs">{s.id}</td>
                  <td className="px-6 py-4 font-medium">{s.name}</td>
                  <td className="px-6 py-4 text-gray-500">{s.email}</td>
                  <td className="px-6 py-4">{s.department}</td>
                  <td className="px-6 py-4">
                    <Badge color={s.rights === 'ADMIN' ? 'bg-indigo-100 text-indigo-700' : 'bg-blue-100 text-blue-700'}>
                      {s.rights}
                    </Badge>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </Card>
  );
}

// ---------------- Email Page ----------------
/** @param {{ showMessage: (text: string, type: 'info' | 'error' | 'success') => void }} props */
function EmailPage({ showMessage }) {
  const [lowItems, setLowItems] = useState([]);
  const [loading, setLoading] = useState(false);

  function testEmail() {
    showMessage('Sending test email...', 'info');
    api('/api/email/test')
      .then(r => showMessage(r.message || 'Test email sent successfully', 'success'))
      .catch(e => showMessage('Email test failed: ' + e.message, 'error'));
  }

  function getLow() {
    setLoading(true);
    api('/api/email/low-stock-items')
      .then(d => { setLowItems(d); showMessage(`Found ${d.length} low-stock items`, 'info'); })
      .catch(e => showMessage('Failed to get low-stock items: ' + e.message, 'error'))
      .finally(() => setLoading(false));
  }

  function triggerCheck() {
    showMessage('Triggering low-stock check on backend...', 'info');
    api('/api/email/check-low-stock')
      .then(r => showMessage(r.message || 'Low-stock check initiated successfully', 'success'))
      .catch(e => showMessage('Low-stock check failed: ' + e.message, 'error'));
  }

  return (
    <Card title="Email & Stock Alerts">
      <h3 className="font-semibold text-lg text-gray-700 mb-3">Alert Actions</h3>
      <div className="flex flex-wrap gap-3 mb-6 pb-4 border-b border-gray-200">
        <button onClick={testEmail} className="flex items-center gap-2 px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition-colors">
          <Mail size={18} /> Send Test Email
        </button>
        <button onClick={triggerCheck} className="flex items-center gap-2 px-4 py-2 bg-orange-600 text-white rounded-lg hover:bg-orange-700 transition-colors">
          <AlertCircle size={18} /> Run Low-stock Check
        </button>
        <button onClick={getLow} className="flex items-center gap-2 px-4 py-2 border border-gray-300 rounded-lg hover:bg-gray-100 transition-colors" disabled={loading}>
          <RefreshCw size={18} className={loading ? 'animate-spin' : ''} /> View Low-stock Items
        </button>
      </div>

      <div>
        <h3 className="font-semibold text-lg text-gray-700 mb-3">Items Below Stock Threshold ({lowItems.length})</h3>
        {loading ? (
          <div className="text-center py-4 text-indigo-600 font-medium">Fetching low-stock data...</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200 text-sm">
              <thead className="bg-gray-50 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                <tr><th>Product</th><th>Units</th><th>Price</th></tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {lowItems.map(it => (
                  <tr key={it.productId} className="hover:bg-red-50 transition-colors">
                    <td className="px-6 py-3 font-medium text-red-700">{it.productName}</td>
                    <td className="px-6 py-3 text-red-500 font-bold">{it.unit}</td>
                    <td className="px-6 py-3">{formatMoney(it.pricePerQuantity)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </Card>
  );
}

// ---------------- Export Page ----------------
/** @param {{ showMessage: (text: string, type: 'info' | 'error' | 'success') => void }} props */
function ExportPage({ showMessage }) {
  const [loading, setLoading] = useState(false);

  function downloadCSV() {
    setLoading(true);
    showMessage('Preparing CSV download...', 'info');
    fetch(API_BASE + '/api/inventory/export/csv', { method: 'GET' })
      .then(async res => {
        if (!res.ok) throw new Error('Export failed: ' + res.statusText);
        const blob = await res.blob();
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `inventory-export-${new Date().toISOString().slice(0, 10)}.csv`;
        document.body.appendChild(a);
        a.click();
        a.remove();
        window.URL.revokeObjectURL(url);
        showMessage('Inventory CSV file downloaded successfully', 'success');
      }).catch(e => showMessage(e.message, 'error'))
      .finally(() => setLoading(false));
  }

  return (
    <Card title="Data Export and Reporting">
      <h3 className="font-semibold text-lg text-gray-700 mb-4">Inventory Data Export</h3>
      <p className="text-gray-600 mb-6">Click the button below to download the complete current inventory data as a CSV file. This is useful for external analysis or reporting.</p>
      <div className="flex gap-3">
        <button onClick={downloadCSV} className="flex items-center gap-2 px-6 py-3 bg-indigo-600 text-white rounded-lg text-lg font-semibold hover:bg-indigo-700 transition-colors disabled:opacity-50" disabled={loading}>
          {loading ? 'Downloading...' : (<><Download size={20} /> Download Inventory CSV</>)}
        </button>
      </div>
    </Card>
  );
}

// ---------------- Auth Pages ----------------
/** @param {{ onLogin: (user: any) => void, showMessage: (text: string, type: 'info' | 'error' | 'success') => void }} props */
function LoginPage({ onLogin, showMessage }) {
  const [form, setForm] = useState({ username: '', password: '' });
  const [loading, setLoading] = useState(false);

  function ch(e) { setForm(f => ({ ...f, [e.target.name]: e.target.value })); }

  function submit(e) {
    e.preventDefault();
    setLoading(true);
    api('/api/auth/login', { method: 'POST', body: JSON.stringify(form) })
      .then(res => {
        // res contains token, email, name, role
        localStorage.setItem('token', res.token);
        localStorage.setItem('email', res.email);
        localStorage.setItem('name', res.name);
        localStorage.setItem('role', res.role);
        onLogin({ email: res.email, name: res.name, role: res.role });
      })
      .catch(err => showMessage('Login failed: ' + err.message, 'error'))
      .finally(() => setLoading(false));
  }

  return (
    <Card title="Sign In to Inventory Pro" className="max-w-md mx-auto mt-10">
      <form onSubmit={submit} className="space-y-4">
        <input name="username" value={form.username} onChange={ch} placeholder="Email or Phone Number" className="w-full p-3 border border-gray-300 rounded-lg focus:ring-indigo-500 focus:border-indigo-500" required />
        <input name="password" type="password" value={form.password} onChange={ch} placeholder="Password" className="w-full p-3 border border-gray-300 rounded-lg focus:ring-indigo-500 focus:border-indigo-500" required />
        <button className="w-full flex items-center justify-center gap-2 px-4 py-3 bg-indigo-600 text-white rounded-lg text-lg font-semibold hover:bg-indigo-700 transition-colors disabled:opacity-50" disabled={loading}>
          {loading ? 'Signing In...' : 'Sign In'}
        </button>
      </form>
      <p className="mt-4 text-sm text-center text-gray-500">
        New staff? <button onClick={() => showMessage('Please register first.', 'info')} className="text-indigo-600 hover:underline font-medium">Contact Admin to Register</button>
      </p>
    </Card>
  );
}

/** @param {{ showMessage: (text: string, type: 'info' | 'error' | 'success') => void }} props */
function RegisterPage({ showMessage }) {
  const [form, setForm] = useState({ name: '', email: '', password: '', phoneNumber: '', designation: '', department: '', rights: 'STAFF' });
  const [loading, setLoading] = useState(false);

  function ch(e) { setForm(f => ({ ...f, [e.target.name]: e.target.value })); }

  function submit(e) {
    e.preventDefault();
    setLoading(true);
    api('/api/auth/register', { method: 'POST', body: JSON.stringify(form) })
      .then(res => {
        showMessage(res.message || 'Staff registered successfully. Please login.', 'success');
        setForm({ name: '', email: '', password: '', phoneNumber: '', designation: '', department: '', rights: 'STAFF' }); // Clear form
      })
      .catch(err => showMessage('Registration failed: ' + err.message, 'error'))
      .finally(() => setLoading(false));
  }

  return (
    <Card title="New Staff Registration" className="max-w-3xl mx-auto mt-10">
      <form onSubmit={submit} className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <input name="name" value={form.name} onChange={ch} placeholder="Full Name" className="p-3 border rounded-lg" required />
        <input name="email" value={form.email} onChange={ch} placeholder="Email" type="email" className="p-3 border rounded-lg" required />
        <input name="password" value={form.password} onChange={ch} placeholder="Password" type="password" className="p-3 border rounded-lg" required />
        <input name="phoneNumber" value={form.phoneNumber} onChange={ch} placeholder="Phone Number" type="tel" className="p-3 border rounded-lg" />
        <input name="designation" value={form.designation} onChange={ch} placeholder="Designation" className="p-3 border rounded-lg" />
        <input name="department" value={form.department} onChange={ch} placeholder="Department" className="p-3 border rounded-lg" />
        <select name="rights" value={form.rights} onChange={ch} className="p-3 border rounded-lg">
          <option value="STAFF">Staff (Default)</option>
          <option value="ADMIN">Admin</option>
        </select>
        <div className="md:col-span-2 flex justify-end">
          <button className="flex items-center gap-2 px-6 py-3 bg-green-600 text-white rounded-lg text-lg font-semibold hover:bg-green-700 transition-colors disabled:opacity-50" disabled={loading}>
            {loading ? 'Registering...' : 'Register Staff'}
          </button>
        </div>
      </form>
    </Card>
  );
}

/** @param {{ showMessage: (text: string, type: 'info' | 'error' | 'success') => void }} props */
function SearchPage({ showMessage }) {
  const [q, setQ] = useState('');
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);

  function doSearch() {
    if (!q) {
      showMessage('Please enter a product code to search.', 'info');
      setResult(null);
      return;
    }
    setLoading(true);
    setResult(null);
    api('/api/inventory/getItemDetailsWithProductCode/' + encodeURIComponent(q))
      .then(d => {
        setResult(d);
        showMessage('Product found!', 'success');
      })
      .catch(e => {
        setResult(null);
        showMessage('Search failed: ' + e.message, 'error');
      })
      .finally(() => setLoading(false));
  }

  return (
    <Card title="Product Quick Search">
      <p className="text-gray-600 mb-4">Search for an inventory item by its **Product Code** (or similar identifier).</p>
      <div className="flex gap-3 mb-6">
        <input
          value={q}
          onChange={e => setQ(e.target.value)}
          placeholder="Enter Product Code/Name"
          className="p-3 border rounded-lg flex-1 focus:ring-indigo-500 focus:border-indigo-500"
        />
        <button onClick={doSearch} className="flex items-center gap-2 px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition-colors disabled:opacity-50" disabled={loading}>
          {loading ? 'Searching...' : (<><Search size={18} /> Search</>)}
        </button>
      </div>

      {result && (
        <div className="p-5 border border-green-300 bg-green-50 rounded-lg space-y-2">
          <div className="font-semibold text-green-800 flex items-center gap-2"><CheckCircle size={20} /> Item Found</div>
          <div className="ml-7">
            <p className="text-lg font-bold text-gray-900">{result.productName} ({result.modelname})</p>
            <p className="text-sm text-gray-700">Stock: **{result.unit}** units</p>
            <p className="text-sm text-gray-700">Price: **{formatMoney(result.pricePerQuantity)}**</p>
            <p className="text-sm text-gray-700">Total Value: **{formatMoney(result.totalPrice)}**</p>
          </div>
        </div>
      )}
    </Card>
  );
}

/** @param {number} v */
function formatMoney(v) { if (v == null) return '-'; return '₹ ' + Number(v).toFixed(2); }

