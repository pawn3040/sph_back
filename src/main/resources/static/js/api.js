// ==========================================
// API Helper Module
// ==========================================

const API_BASE = '/api';

function getToken() {
    return localStorage.getItem('sph_token');
}

function getAuthHeaders() {
    const token = getToken();
    return {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : ''
    };
}

async function apiCall(method, endpoint, body = null) {
    const options = {
        method,
        headers: getAuthHeaders()
    };
    if (body) {
        options.body = JSON.stringify(body);
    }
    try {
        const response = await fetch(`${API_BASE}${endpoint}`, options);
        const data = await response.json();
        if (!response.ok) {
            throw new Error(data.message || 'Request failed');
        }
        return data;
    } catch (error) {
        if (error.message.includes('401') || error.message.includes('Unauthorized')) {
            handleLogout();
        }
        throw error;
    }
}

const api = {
    // Auth
    register: (data) => apiCall('POST', '/auth/register', data),
    login: (data) => apiCall('POST', '/auth/login', data),

    // Users
    getCurrentUser: () => apiCall('GET', '/users/me'),
    getUsers: () => apiCall('GET', '/users'),
    createUser: (data) => apiCall('POST', '/users', data),
    updateUser: (id, data) => apiCall('PUT', `/users/${id}`, data),
    deleteUser: (id) => apiCall('DELETE', `/users/${id}`),

    // Items
    getAllItems: () => apiCall('GET', '/items/all'),
    createItem: (data) => apiCall('POST', '/items', data),
    updateItem: (id, data) => apiCall('PUT', `/items/${id}`, data),
    deleteItem: (id) => apiCall('DELETE', `/items/${id}`),

    // Company Items
    getCompanyItems: () => apiCall('GET', '/items/company'),
    addCompanyItem: (data) => apiCall('POST', '/items/company', data),
    updateCompanyItem: (id, data) => apiCall('PUT', `/items/company/${id}`, data),
    deleteCompanyItem: (id) => apiCall('DELETE', `/items/company/${id}`),

    // Jobs
    getJobs: () => apiCall('GET', '/jobs'),
    getJob: (id) => apiCall('GET', `/jobs/${id}`),
    createJob: (data) => apiCall('POST', '/jobs', data),
    updateJob: (id, data) => apiCall('PUT', `/jobs/${id}`, data),
    deleteJob: (id) => apiCall('DELETE', `/jobs/${id}`),
    addJobItem: (jobId, data) => apiCall('POST', `/jobs/${jobId}/items`, data),
    assignItem: (data) => apiCall('POST', '/jobs/assign', data),
    updateProgress: (assignmentId, data) => apiCall('POST', `/jobs/assignments/${assignmentId}/progress`, data),
    completeAssignment: (assignmentId) => apiCall('POST', `/jobs/assignments/${assignmentId}/complete`),

    // Sub Contractors
    getSubContractors: () => apiCall('GET', '/sub-contractors'),
    getSubContractor: (id) => apiCall('GET', `/sub-contractors/${id}`),
    createSubContractor: (data) => apiCall('POST', '/sub-contractors', data),
    updateSubContractor: (id, data) => apiCall('PUT', `/sub-contractors/${id}`, data),
    deleteSubContractor: (id) => apiCall('DELETE', `/sub-contractors/${id}`),
    addAdvance: (data) => apiCall('POST', '/sub-contractors/advance', data),
    getAdvances: (scId) => apiCall('GET', `/sub-contractors/${scId}/advances`),

    // Sub Bills
    previewBill: (scId, endDate) => {
        let url = `/sub-bills/preview?subContractorId=${scId}`;
        if (endDate) url += `&endDate=${endDate}`;
        return apiCall('GET', url);
    },
    finalizeBill: (scId, endDate, partialPayment) => {
        let url = `/sub-bills/finalize?subContractorId=${scId}`;
        if (endDate) url += `&endDate=${endDate}`;
        if (partialPayment) url += `&partialPayment=${partialPayment}`;
        return apiCall('POST', url);
    },
    getBillHistory: (scId) => apiCall('GET', `/sub-bills/history/${scId}`),
    getBill: (id) => apiCall('GET', `/sub-bills/${id}`)
};
