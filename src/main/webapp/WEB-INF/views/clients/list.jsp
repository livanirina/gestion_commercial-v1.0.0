<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Clients" />
<c:set var="breadcrumb" value="Gestion / Clients" />
<c:set var="activePage" value="clients" />
<c:set var="topbarActions">
    <button class="btn btn-primary" onclick="openModal('modalClient')">
        ➕ Nouveau client
    </button>
</c:set>
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<!-- SEARCH BAR -->
<div class="card mb-4">
    <div class="card-body" style="padding:14px 20px;">
        <div class="search-bar">
            <div class="search-input-wrapper">
                <span class="search-icon">🔍</span>
                <input type="text" id="searchInput" class="form-control search-input" placeholder="Rechercher par nom, prénom, email…">
            </div>
            <select id="filterActif" class="form-select" style="width:160px;">
                <option value="">Tous les clients</option>
                <option value="true" selected>Actifs seulement</option>
                <option value="false">Inactifs</option>
            </select>
            <button class="btn btn-secondary" onclick="loadClients()">🔍 Filtrer</button>
        </div>
    </div>
</div>

<!-- TABLE -->
<div class="card">
    <div class="card-header">
        <span>👥</span>
        <span class="card-title">Liste des clients</span>
        <span class="td-muted ml-auto" id="totalLabel"></span>
    </div>
    <div class="card-body" style="padding:0;">
        <div class="table-wrapper">
            <table>
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Nom / Prénom</th>
                        <th>Email</th>
                        <th>Téléphone</th>
                        <th>Ville</th>
                        <th>Commandes</th>
                        <th>Statut</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody id="clientsTable">
                    <tr><td colspan="8"><div class="empty-state"><div class="empty-icon">⏳</div><p>Chargement…</p></div></td></tr>
                </tbody>
            </table>
        </div>
        <div style="padding:16px 20px;display:flex;align-items:center;gap:12px;border-top:1px solid var(--gray-100);">
            <span class="page-info" id="pageInfo"></span>
            <div class="pagination ml-auto" id="pagination"></div>
        </div>
    </div>
</div>

<!-- MODAL CRÉER/MODIFIER CLIENT -->
<div class="modal-overlay" id="modalClient">
    <div class="modal">
        <div class="modal-header">
            <span>👤</span>
            <span class="modal-title" id="modalClientTitle">Nouveau client</span>
            <button class="modal-close" onclick="closeModal('modalClient')">✕</button>
        </div>
        <div class="modal-body">
            <form id="clientForm" class="form-grid">
                <input type="hidden" id="clientId">
                <div class="form-group">
                    <label for="cNom">Nom *</label>
                    <input type="text" id="cNom" class="form-control" required>
                </div>
                <div class="form-group">
                    <label for="cPrenom">Prénom *</label>
                    <input type="text" id="cPrenom" class="form-control" required>
                </div>
                <div class="form-group">
                    <label for="cEmail">Email *</label>
                    <input type="email" id="cEmail" class="form-control" required>
                </div>
                <div class="form-group">
                    <label for="cTel">Téléphone</label>
                    <input type="text" id="cTel" class="form-control" placeholder="+33600000000">
                </div>
                <div class="form-group full">
                    <label for="cAdresse">Adresse</label>
                    <input type="text" id="cAdresse" class="form-control">
                </div>
                <div class="form-group">
                    <label for="cVille">Ville</label>
                    <input type="text" id="cVille" class="form-control">
                </div>
                <div class="form-group">
                    <label for="cCp">Code postal</label>
                    <input type="text" id="cCp" class="form-control">
                </div>
                <div class="form-group">
                    <label for="cPays">Pays</label>
                    <input type="text" id="cPays" class="form-control" value="France">
                </div>
            </form>
        </div>
        <div class="modal-footer">
            <button class="btn btn-secondary" onclick="closeModal('modalClient')">Annuler</button>
            <button class="btn btn-primary" onclick="saveClient()" id="btnSaveClient">💾 Enregistrer</button>
        </div>
    </div>
</div>

<script>
let currentPage = 0;
const pageSize = 10;

async function loadClients(page = 0) {
    currentPage = page;
    const q = document.getElementById('searchInput').value.trim();
    const actif = document.getElementById('filterActif').value;

    let url;
    if (q) {
        url = `/clients/rechercher?q=${encodeURIComponent(q)}&page=${page}&size=${pageSize}&sort=nom,asc`;
    } else if (actif === 'true') {
        url = `/clients/actifs?page=${page}&size=${pageSize}&sort=nom,asc`;
    } else {
        url = `/clients?page=${page}&size=${pageSize}&sort=nom,asc`;
    }

    try {
        const data = await Api.get(url);
        renderTable(data);
        renderPagination(data);
    } catch (e) {
        showAlert('Erreur de chargement', 'danger');
    }
}

function renderTable(data) {
    const tbody = document.getElementById('clientsTable');
    document.getElementById('totalLabel').textContent = data.totalElements + ' client(s)';

    if (data.content.length === 0) {
        tbody.innerHTML = '<tr><td colspan="8"><div class="empty-state"><div class="empty-icon">👥</div><p>Aucun client trouvé</p></div></td></tr>';
        return;
    }
    tbody.innerHTML = data.content.map(c => `
        <tr>
            <td class="td-muted">#${c.id}</td>
            <td><strong>${c.nom} ${c.prenom}</strong></td>
            <td>${c.email}</td>
            <td class="td-muted">${c.telephone || '—'}</td>
            <td class="td-muted">${c.ville || '—'}</td>
            <td><span class="badge badge-info">${c.nombreCommandes}</span></td>
            <td>${c.actif
                ? '<span class="badge badge-success">✅ Actif</span>'
                : '<span class="badge badge-secondary">⛔ Inactif</span>'}</td>
            <td>
                <div class="actions">
                    <button class="btn btn-secondary btn-sm btn-icon" onclick="editClient(${c.id})" title="Modifier">✏️</button>
                    <button class="btn btn-warning btn-sm btn-icon" onclick="desactiverClient(${c.id})" title="Désactiver" ${!c.actif ? 'disabled' : ''}>🚫</button>
                    <button class="btn btn-danger btn-sm btn-icon admin-only" style="display:none" onclick="deleteClient(${c.id})" title="Supprimer">🗑️</button>
                </div>
            </td>
        </tr>`).join('');

    if (Auth.isAdmin()) {
        document.querySelectorAll('.admin-only').forEach(el => el.style.display = '');
    }
}

function renderPagination(data) {
    document.getElementById('pageInfo').textContent =
        `Page ${data.number + 1} sur ${data.totalPages} (${data.totalElements} résultats)`;
    const pg = document.getElementById('pagination');
    let html = '';
    html += `<button class="page-link ${data.first ? 'disabled' : ''}" onclick="loadClients(${data.number - 1})">‹</button>`;
    for (let i = 0; i < data.totalPages; i++) {
        if (data.totalPages <= 7 || Math.abs(i - data.number) <= 2) {
            html += `<button class="page-link ${i === data.number ? 'active' : ''}" onclick="loadClients(${i})">${i + 1}</button>`;
        }
    }
    html += `<button class="page-link ${data.last ? 'disabled' : ''}" onclick="loadClients(${data.number + 1})">›</button>`;
    pg.innerHTML = html;
}

function openCreateModal() {
    document.getElementById('clientId').value = '';
    document.getElementById('clientForm').reset();
    document.getElementById('cPays').value = 'France';
    document.getElementById('modalClientTitle').textContent = 'Nouveau client';
    openModal('modalClient');
}

async function editClient(id) {
    try {
        const c = await Api.get('/clients/' + id);
        document.getElementById('clientId').value = c.id;
        document.getElementById('cNom').value = c.nom;
        document.getElementById('cPrenom').value = c.prenom;
        document.getElementById('cEmail').value = c.email;
        document.getElementById('cTel').value = c.telephone || '';
        document.getElementById('cAdresse').value = c.adresse || '';
        document.getElementById('cVille').value = c.ville || '';
        document.getElementById('cCp').value = c.codePostal || '';
        document.getElementById('cPays').value = c.pays || 'France';
        document.getElementById('modalClientTitle').textContent = 'Modifier le client';
        openModal('modalClient');
    } catch (e) { showAlert('Erreur de chargement', 'danger'); }
}

async function saveClient() {
    const id = document.getElementById('clientId').value;
    const body = {
        nom: document.getElementById('cNom').value,
        prenom: document.getElementById('cPrenom').value,
        email: document.getElementById('cEmail').value,
        telephone: document.getElementById('cTel').value,
        adresse: document.getElementById('cAdresse').value,
        ville: document.getElementById('cVille').value,
        codePostal: document.getElementById('cCp').value,
        pays: document.getElementById('cPays').value,
    };
    const btn = document.getElementById('btnSaveClient');
    btn.disabled = true;
    try {
        if (id) {
            await Api.put('/clients/' + id, body);
            showAlert('Client modifié avec succès', 'success');
        } else {
            await Api.post('/clients', body);
            showAlert('Client créé avec succès', 'success');
        }
        closeModal('modalClient');
        loadClients(currentPage);
    } catch (e) {
        showAlert(e.message || JSON.stringify(e.errors) || 'Erreur', 'danger');
    } finally { btn.disabled = false; }
}

async function desactiverClient(id) {
    if (!confirmAction('Désactiver ce client ?')) return;
    try {
        await Api.patch('/clients/' + id + '/desactiver');
        showAlert('Client désactivé', 'warning');
        loadClients(currentPage);
    } catch (e) { showAlert(e.message || 'Erreur', 'danger'); }
}

async function deleteClient(id) {
    if (!confirmAction('Supprimer définitivement ce client ? Cette action est irréversible.')) return;
    try {
        await Api.delete('/clients/' + id);
        showAlert('Client supprimé', 'success');
        loadClients(currentPage);
    } catch (e) { showAlert(e.message || 'Erreur', 'danger'); }
}

// Search on enter
document.getElementById('searchInput').addEventListener('keyup', e => {
    if (e.key === 'Enter') loadClients();
});

// Init
loadClients();
</script>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
