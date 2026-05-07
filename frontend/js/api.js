/**
 * Pharmacy Inventory Management System
 * API Service Module
 */

const API_BASE_URL = '/api';

// 过滤掉undefined、null和空字符串的参数
const cleanParams = (params) => {
    const cleaned = {};
    for (const [key, value] of Object.entries(params)) {
        if (value !== undefined && value !== null && value !== '') {
            cleaned[key] = value;
        }
    }
    return cleaned;
};

// HTTP Request utility
const request = async (url, options = {}) => {
    const token = localStorage.getItem('token');
    
    const defaultHeaders = {
        'Content-Type': 'application/json'
    };
    
    if (token) {
        defaultHeaders['Authorization'] = `Bearer ${token}`;
    }
    
    const config = {
        ...options,
        headers: {
            ...defaultHeaders,
            ...options.headers
        }
    };
    
    try {
        const response = await fetch(`${API_BASE_URL}${url}`, config);
        const data = await response.json();
        
        if (response.status === 401) {
            // Token expired or invalid
            localStorage.removeItem('token');
            localStorage.removeItem('user');
            window.location.href = '/index.html';
            return;
        }
        
        if (data.code !== 200) {
            throw new Error(data.message || 'Request failed');
        }
        
        return data;
    } catch (error) {
        console.error('API Error:', error);
        throw error;
    }
};

// API Methods
const api = {
    // Auth
    login: (data) => request('/auth/login', { method: 'POST', body: JSON.stringify(data) }),
    register: (data) => request('/auth/register', { method: 'POST', body: JSON.stringify(data) }),
    
    // User
    getProfile: () => request('/user/profile'),
    updateProfile: (data) => request('/user/profile', { method: 'PUT', body: JSON.stringify(data) }),
    changePassword: (data) => request('/user/password', { method: 'PUT', body: JSON.stringify(data) }),
    getUserList: (params) => request(`/user/list?${new URLSearchParams(cleanParams(params))}`),
    updateUserStatus: (id, status) => request(`/user/${id}/status?status=${status}`, { method: 'PUT' }),
    updateUser: (id, data) => request(`/user/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    
    // Category
    getAllCategories: () => request('/category/all'),
    getCategoryList: (params) => request(`/category?${new URLSearchParams(cleanParams(params))}`),
    createCategory: (data) => request('/category', { method: 'POST', body: JSON.stringify(data) }),
    updateCategory: (id, data) => request(`/category/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    deleteCategory: (id) => request(`/category/${id}`, { method: 'DELETE' }),
    
    // Medicine
    getAllMedicines: () => request('/medicine/all'),
    getMedicineList: (params) => request(`/medicine?${new URLSearchParams(cleanParams(params))}`),
    getMedicine: (id) => request(`/medicine/${id}`),
    createMedicine: (data) => request('/medicine', { method: 'POST', body: JSON.stringify(data) }),
    updateMedicine: (id, data) => request(`/medicine/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    deleteMedicine: (id) => request(`/medicine/${id}`, { method: 'DELETE' }),
    
    // Supplier
    getAllSuppliers: () => request('/supplier/all'),
    getSupplierList: (params) => request(`/supplier?${new URLSearchParams(cleanParams(params))}`),
    createSupplier: (data) => request('/supplier', { method: 'POST', body: JSON.stringify(data) }),
    updateSupplier: (id, data) => request(`/supplier/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    deleteSupplier: (id) => request(`/supplier/${id}`, { method: 'DELETE' }),
    
    // Purchase
    getPurchaseList: (params) => request(`/purchase?${new URLSearchParams(cleanParams(params))}`),
    getPurchase: (id) => request(`/purchase/${id}`),
    createPurchase: (data) => request('/purchase', { method: 'POST', body: JSON.stringify(data) }),
    confirmPurchase: (id) => request(`/purchase/${id}/confirm`, { method: 'PUT' }),
    cancelPurchase: (id) => request(`/purchase/${id}/cancel`, { method: 'PUT' }),
    
    // Sale
    getSaleList: (params) => request(`/sale?${new URLSearchParams(cleanParams(params))}`),
    getSale: (id) => request(`/sale/${id}`),
    createSale: (data) => request('/sale', { method: 'POST', body: JSON.stringify(data) }),
    confirmSale: (id) => request(`/sale/${id}/confirm`, { method: 'PUT' }),
    cancelSale: (id) => request(`/sale/${id}/cancel`, { method: 'PUT' }),
    
    // Inventory
    getInventoryList: (params) => request(`/inventory?${new URLSearchParams(cleanParams(params))}`),
    getWarningList: () => request('/inventory/warning'),
    
    // Dashboard
    getStats: () => request('/dashboard/stats'),
    getPurchaseTrend: () => request('/dashboard/purchase-trend'),
    getSaleTrend: () => request('/dashboard/sale-trend'),
    getTopMedicines: () => request('/dashboard/top-medicines')
};
