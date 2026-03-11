// ===========================
// TOKEN MANAGEMENT
// ===========================
const Auth = {
    getToken: () => localStorage.getItem('jwt_token'),
    setToken: (token) => localStorage.setItem('jwt_token', token),
    getUser: () => JSON.parse(localStorage.getItem('user_info') || '{}'),
    setUser: (user) => localStorage.setItem('user_info', JSON.stringify(user)),
    clear: () => { localStorage.removeItem('jwt_token'); localStorage.removeItem('user_info'); },
    isLoggedIn: () => !!localStorage.getItem('jwt_token'),
    isAdmin: () => {
        const u = Auth.getUser();
        return u.role === 'ROLE_ADMIN';
    },
    isAdminOrManager: () => {
        const u = Auth.getUser();
        return u.role === 'ROLE_ADMIN' || u.role === 'ROLE_MANAGER';
    }
};

// ===========================
// API CLIENT
// ===========================
const Api = {
    base: '/api',

    headers() {
        const h = { 'Content-Type': 'application/json' };
        const token = Auth.getToken();
        if (token) h['Authorization'] = 'Bearer ' + token;
        return h;
    },

    async request(method, path, body = null) {
        const opts = { method, headers: this.headers() };
        if (body) opts.body = JSON.stringify(body);
        const res = await fetch(this.base + path, opts);
        if (res.status === 401) { Auth.clear(); window.location.href = '/login'; return; }
        if (res.status === 204) return null;
        const data = await res.json();
        if (!res.ok) throw data;
        return data;
    },

    get: (path) => Api.request('GET', path),
    post: (path, body) => Api.request('POST', path, body),
    put: (path, body) => Api.request('PUT', path, body),
    patch: (path, body = null) => Api.request('PATCH', path, body),
    delete: (path) => Api.request('DELETE', path),
};

// ===========================
// UI HELPERS
// ===========================
function showAlert(msg, type = 'success', container = '.alert-container') {
    const icons = { success: '✅', danger: '❌', warning: '⚠️', info: 'ℹ️' };
    const el = document.querySelector(container);
    if (!el) return;
    el.innerHTML = `<div class="alert alert-${type}"><span>${icons[type]}</span><span>${msg}</span></div>`;
    if (type === 'success') setTimeout(() => el.innerHTML = '', 4000);
}

function openModal(id) {
    document.getElementById(id).classList.add('show');
    document.body.style.overflow = 'hidden';
}

function closeModal(id) {
    document.getElementById(id).classList.remove('show');
    document.body.style.overflow = '';
}

function confirmAction(msg) {
    return confirm(msg);
}

function formatMoney(n) {
    if (n == null) return '—';
    return new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'EUR' }).format(n);
}

function formatDate(d) {
    if (!d) return '—';
    return new Date(d).toLocaleDateString('fr-FR');
}

function badgeStatutCommande(statut) {
    const map = {
        EN_ATTENTE: ['secondary', '⏳'],
        EN_COURS: ['info', '🔄'],
        VALIDEE: ['success', '✅'],
        EXPEDIEE: ['warning', '📦'],
        LIVREE: ['primary', '🏠'],
        ANNULEE: ['danger', '❌'],
        RETOURNEE: ['danger', '↩️'],
    };
    const [cls, icon] = map[statut] || ['secondary', '?'];
    return `<span class="badge badge-${cls}">${icon} ${statut}</span>`;
}

function badgeStatutFacture(statut) {
    const map = {
        BROUILLON: ['secondary', '📝'],
        EMISE: ['info', '📤'],
        ENVOYEE: ['primary', '✉️'],
        PAYEE: ['success', '💚'],
        EN_RETARD: ['danger', '🚨'],
        ANNULEE: ['danger', '❌'],
    };
    const [cls, icon] = map[statut] || ['secondary', '?'];
    return `<span class="badge badge-${cls}">${icon} ${statut}</span>`;
}

// Close modal on overlay click
document.addEventListener('click', e => {
    if (e.target.classList.contains('modal-overlay')) {
        e.target.classList.remove('show');
        document.body.style.overflow = '';
    }
});

// Init: check auth on protected pages
document.addEventListener('DOMContentLoaded', () => {
    const isAuthPage = document.body.classList.contains('auth-page');
    if (!isAuthPage && !Auth.isLoggedIn()) {
        window.location.href = '/login';
        return;
    }
    if (!isAuthPage) {
        // Populate user info in sidebar
        const user = Auth.getUser();
        const nameEl = document.getElementById('sidebar-username');
        const roleEl = document.getElementById('sidebar-role');
        const avatarEl = document.getElementById('sidebar-avatar');
        if (nameEl) nameEl.textContent = user.username || 'Utilisateur';
        if (roleEl) roleEl.textContent = (user.role || '').replace('ROLE_', '');
        if (avatarEl) avatarEl.textContent = (user.username || 'U')[0].toUpperCase();

        // Show/hide admin elements
        if (Auth.isAdmin()) {
            document.querySelectorAll('.admin-only').forEach(el => el.style.display = '');
        }
        if (Auth.isAdminOrManager()) {
            document.querySelectorAll('.manager-only').forEach(el => el.style.display = '');
        }
    }
});
