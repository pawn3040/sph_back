// ==========================================
// Main App Logic
// ==========================================

let currentUser = null;
let currentPage = 'dashboard';

// ==========================================
// Initialization
// ==========================================
document.addEventListener('DOMContentLoaded', () => {
    const token = getToken();
    if (token) {
        loadCurrentUser();
    }
});

async function loadCurrentUser() {
    try {
        const res = await api.getCurrentUser();
        currentUser = res.data;
        showApp();
    } catch (e) {
        handleLogout();
    }
}

function showApp() {
    document.getElementById('auth-screen').classList.add('hidden');
    document.getElementById('app').classList.remove('hidden');

    // Update sidebar user info
    document.getElementById('sidebar-user-name').textContent = currentUser.name;
    document.getElementById('sidebar-user-role').textContent = currentUser.admin ? 'Admin' : currentUser.designation || 'User';
    document.querySelector('.user-avatar').textContent = currentUser.name.charAt(0).toUpperCase();

    const stored = JSON.parse(localStorage.getItem('sph_auth') || '{}');
    document.getElementById('company-name-badge').textContent = stored.companyName || 'Company';

    // Hide nav items based on permissions
    updateNavVisibility();

    navigateTo('dashboard');
}

function updateNavVisibility() {
    if (!currentUser) return;
    const perms = currentUser.permissions || [];
    const permMap = {};
    perms.forEach(p => { permMap[p.resource] = p; });

    const navMap = {
        'nav-jobs': 'JOBS',
        'nav-sub-contractors': 'SUB_CONTRACTORS',
        'nav-items': 'ITEMS',
        'nav-sub-bills': 'SUB_BILL',
        'nav-users': 'USERS'
    };

    for (const [navId, resource] of Object.entries(navMap)) {
        const el = document.getElementById(navId);
        if (!el) continue;
        if (currentUser.admin) {
            el.classList.remove('hidden');
        } else {
            const perm = permMap[resource];
            if (!perm || !perm.canShow) {
                el.classList.add('hidden');
            } else {
                el.classList.remove('hidden');
            }
        }
    }
}

function hasPermission(resource, action) {
    if (!currentUser) return false;
    if (currentUser.admin) return true;
    const perms = currentUser.permissions || [];
    const perm = perms.find(p => p.resource === resource);
    if (!perm || !perm.canShow) return false;
    switch (action) {
        case 'add': return perm.canAdd;
        case 'edit': return perm.canEdit;
        case 'delete': return perm.canDelete;
        case 'show': return true;
        default: return false;
    }
}

// ==========================================
// Auth Handlers
// ==========================================
function showLogin() {
    document.getElementById('login-form').classList.remove('hidden');
    document.getElementById('register-form').classList.add('hidden');
}

function showRegister() {
    document.getElementById('login-form').classList.add('hidden');
    document.getElementById('register-form').classList.remove('hidden');
}

async function handleLogin() {
    const email = document.getElementById('login-email').value;
    const password = document.getElementById('login-password').value;

    if (!email || !password) {
        showToast('Please fill all fields', 'error');
        return;
    }

    try {
        const res = await api.login({ email, password });
        const data = res.data;
        localStorage.setItem('sph_token', data.token);
        localStorage.setItem('sph_auth', JSON.stringify(data));
        showToast('Login successful!', 'success');
        loadCurrentUser();
    } catch (e) {
        showToast(e.message, 'error');
    }
}

async function handleRegister() {
    const data = {
        companyName: document.getElementById('reg-company-name').value,
        companyAddress: document.getElementById('reg-company-address').value,
        companyPhone: document.getElementById('reg-company-phone').value,
        companyEmail: document.getElementById('reg-company-email').value,
        companyRegistrationNo: document.getElementById('reg-company-reg').value,
        userName: document.getElementById('reg-user-name').value,
        userEmail: document.getElementById('reg-email').value,
        password: document.getElementById('reg-password').value,
        designation: document.getElementById('reg-designation').value
    };

    if (!data.companyName || !data.userName || !data.userEmail || !data.password) {
        showToast('Please fill required fields', 'error');
        return;
    }

    try {
        const res = await api.register(data);
        const authData = res.data;
        localStorage.setItem('sph_token', authData.token);
        localStorage.setItem('sph_auth', JSON.stringify(authData));
        showToast('Registration successful!', 'success');
        loadCurrentUser();
    } catch (e) {
        showToast(e.message, 'error');
    }
}

function handleLogout() {
    localStorage.removeItem('sph_token');
    localStorage.removeItem('sph_auth');
    currentUser = null;
    document.getElementById('auth-screen').classList.remove('hidden');
    document.getElementById('app').classList.add('hidden');
    showLogin();
}

// ==========================================
// Navigation
// ==========================================
function navigateTo(page) {
    currentPage = page;
    document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));
    const navItem = document.querySelector(`.nav-item[data-page="${page}"]`);
    if (navItem) navItem.classList.add('active');

    const titles = {
        'dashboard': 'Dashboard',
        'jobs': 'Jobs',
        'sub-contractors': 'Sub Contractors',
        'items': 'Items',
        'sub-bills': 'Sub Bills',
        'users': 'Users'
    };
    document.getElementById('page-title').textContent = titles[page] || page;

    renderPage(page);

    // Close mobile sidebar
    document.getElementById('sidebar').classList.remove('mobile-open');
}

function toggleSidebar() {
    const sidebar = document.getElementById('sidebar');
    if (window.innerWidth <= 768) {
        sidebar.classList.toggle('mobile-open');
    } else {
        sidebar.classList.toggle('collapsed');
    }
}

// ==========================================
// Toast
// ==========================================
function showToast(message, type = 'info') {
    const container = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    const icons = {
        success: 'check_circle',
        error: 'error',
        warning: 'warning',
        info: 'info'
    };
    toast.innerHTML = `
        <span class="material-icons-outlined">${icons[type] || 'info'}</span>
        <span>${message}</span>
    `;
    container.appendChild(toast);
    setTimeout(() => {
        toast.style.animation = 'slideOut 0.3s ease';
        setTimeout(() => toast.remove(), 300);
    }, 3000);
}

// ==========================================
// Modal
// ==========================================
function openModal(title, bodyHtml) {
    document.getElementById('modal-title').textContent = title;
    document.getElementById('modal-body').innerHTML = bodyHtml;
    document.getElementById('modal-overlay').classList.remove('hidden');
}

function closeModal(event) {
    if (event && event.target !== event.currentTarget) return;
    document.getElementById('modal-overlay').classList.add('hidden');
}

// ==========================================
// Utilities
// ==========================================
function formatAmount(amount) {
    if (amount === null || amount === undefined) return 'Rs. 0.00';
    return 'Rs. ' + parseFloat(amount).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function formatDate(dateStr) {
    if (!dateStr) return '-';
    const d = new Date(dateStr);
    return d.toLocaleDateString('en-GB', { day: '2-digit', month: 'short', year: 'numeric' });
}
