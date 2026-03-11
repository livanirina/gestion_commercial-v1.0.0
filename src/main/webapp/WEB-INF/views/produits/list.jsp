<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Produits" />
<c:set var="breadcrumb" value="Gestion / Produits" />
<c:set var="activePage" value="produits" />
<c:set var="topbarActions">
    <button class="btn btn-primary manager-only" style="display:none" onclick="openModal('modalProduit')">
        ➕ Nouveau produit
    </button>
</c:set>
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<!-- SEARCH -->
<div class="card mb-4">
    <div class="card-body" style="padding:14px 20px;">
        <div class="search-bar">
            <div class="search-input-wrapper">
                <span class="search-icon">🔍</span>
                <input type="text" id="searchInput" class="form-control search-input" placeholder="Référence, nom…">
            </div>
            <select id="filterActif" class="form-select" style="width:160px;">
                <option value="actifs" selected>Actifs</option>
                <option value="">Tous</option>
            </select>
            <button class="btn btn-secondary" onclick="loadProduits()">🔍 Filtrer</button>
            <button class="btn btn-warning btn-sm" onclick="loadStockBas()">⚠️ Stock bas</button>
        </div>
    </div>
</div>

<!-- TABLE -->
<div class="card">
    <div class="card-header">
        <span>📦</span>
        <span class="card-title">Liste des produits</span>
        <span class="td-muted ml-auto" id="totalLabel"></span>
    </div>
    <div class="card-body" style="padding:0;">
        <div class="table-wrapper">
            <table>
                <thead>
                    <tr>
                        <th>Référence</th>
                        <th>Nom</th>
                        <th>Catégorie</th>
                        <th>Prix HT</th>
                        <th>TVA</th>
                        <th>Stock</th>
                        <th>Statut</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody id="produitsTable">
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

<!-- MODAL PRODUIT -->
<div class="modal-overlay" id="modalProduit">
    <div class="modal">
        <div class="modal-header">
            <span>📦</span>
            <span class="modal-title" id="modalProduitTitle">Nouveau produit</span>
            <button class="modal-close" onclick="closeModal('modalProduit')">✕</button>
        </div>
        <div class="modal-body">
            <form id="produitForm" class="form-grid">
                <input type="hidden" id="produitId">
                <div class="form-group">
                    <label>Référence *</label>
                    <input type="text" id="pRef" class="form-control" required placeholder="PRD-001">
                </div>
                <div class="form-group">
                    <label>Catégorie</label>
                    <input type="text" id="pCat" class="form-control" placeholder="Informatique">
                </div>
                <div class="form-group full">
                    <label>Nom *</label>
                    <input type="text" id="pNom" class="form-control" required>
                </div>
                <div class="form-group full">
                    <label>Description</label>
                    <textarea id="pDesc" class="form-control"></textarea>
                </div>
                <div class="form-group">
                    <label>Prix HT (€) *</label>
                    <input type="number" id="pPrix" class="form-control" step="0.01" min="0.01" required>
                </div>
                <div class="form-group">
                    <label>TVA (%)</label>
                    <input type="number" id="pTva" class="form-control" step="0.01" value="20" min="0" max="100">
                </div>
                <div class="form-group">
                    <label>Stock disponible *</label>
                    <input type="number" id="pStock" class="form-control" min="0" required>
                </div>
                <div class="form-group">
                    <label>Stock minimum</label>
                    <input type="number" id="pStockMin" class="form-control" min="0" value="0">
                </div>
            </form>
        </div>
        <div class="modal-footer">
            <button class="btn btn-secondary" onclick="closeModal('modalProduit')">Annuler</button>
            <button class="btn btn-primary" onclick="saveProduit()" id="btnSaveProduit">💾 Enregistrer</button>
        </div>
    </div>
</div>

<script>
let currentPage = 0;
const pageSize = 10;

async function loadProduits(page = 0) {
    currentPage = page;
    const q = document.getElementById('searchInput').value.trim();
    const actif = document.getElementById('filterActif').value;
    let url;
    if (q) url = `/produits/rechercher?q=${encodeURIComponent(q)}&page=${page}&size=${pageSize}`;
    else if (actif === 'actifs') url = `/produits/actifs?page=${page}&size=${pageSize}&sort=nom,asc`;
    else url = `/produits?page=${page}&size=${pageSize}&sort=nom,asc`;

    try {
        const data = await Api.get(url);
        renderTable(data.content || data, data.totalElements);
        if (data.totalPages !== undefined) renderPagination(data);
    } catch (e) { showAlert('Erreur de chargement', 'danger'); }
}

async function loadStockBas() {
    try {
        const data = await Api.get('/produits/stock-bas');
        renderTable(data, data.length);
        document.getElementById('pagination').innerHTML = '';
        document.getElementById('pageInfo').textContent = '';
    } catch (e) { showAlert('Erreur', 'danger'); }
}

function renderTable(items, total) {
    const tbody = document.getElementById('produitsTable');
    document.getElementById('totalLabel').textContent = (total || items.length) + ' produit(s)';
    if (!items.length) {
        tbody.innerHTML = '<tr><td colspan="8"><div class="empty-state"><div class="empty-icon">📦</div><p>Aucun produit</p></div></td></tr>';
        return;
    }
    tbody.innerHTML = items.map(p => `
        <tr>
            <td><span class="badge badge-secondary">${p.reference}</span></td>
            <td><strong>${p.nom}</strong>${p.description ? `<div class="td-muted">${p.description.substring(0,40)}…</div>` : ''}</td>
            <td class="td-muted">${p.categorie || '—'}</td>
            <td class="fw-bold">${formatMoney(p.prixUnitaire)}</td>
            <td class="td-muted">${p.tauxTva}%</td>
            <td>${p.stockBas
                ? `<span class="text-danger fw-bold">⚠️ ${p.stockDisponible}</span>`
                : `<span class="text-success fw-bold">${p.stockDisponible}</span>`}</td>
            <td>${p.actif
                ? '<span class="badge badge-success">✅ Actif</span>'
                : '<span class="badge badge-secondary">⛔ Inactif</span>'}</td>
            <td>
                <div class="actions">
                    <button class="btn btn-secondary btn-sm btn-icon manager-only" style="display:none" onclick="editProduit(${p.id})" title="Modifier">✏️</button>
                    <button class="btn btn-warning btn-sm btn-icon manager-only" style="display:none" onclick="desactiverProduit(${p.id})" title="Désactiver" ${!p.actif ? 'disabled' : ''}>🚫</button>
                    <button class="btn btn-danger btn-sm btn-icon admin-only" style="display:none" onclick="deleteProduit(${p.id})" title="Supprimer">🗑️</button>
                </div>
            </td>
        </tr>`).join('');

    if (Auth.isAdminOrManager()) document.querySelectorAll('.manager-only').forEach(el => el.style.display = '');
    if (Auth.isAdmin()) document.querySelectorAll('.admin-only').forEach(el => el.style.display = '');
}

function renderPagination(data) {
    document.getElementById('pageInfo').textContent = `Page ${data.number + 1} sur ${data.totalPages}`;
    const pg = document.getElementById('pagination');
    let html = `<button class="page-link ${data.first ? 'disabled' : ''}" onclick="loadProduits(${data.number - 1})">‹</button>`;
    for (let i = 0; i < Math.min(data.totalPages, 10); i++) {
        html += `<button class="page-link ${i === data.number ? 'active' : ''}" onclick="loadProduits(${i})">${i + 1}</button>`;
    }
    html += `<button class="page-link ${data.last ? 'disabled' : ''}" onclick="loadProduits(${data.number + 1})">›</button>`;
    pg.innerHTML = html;
}

async function editProduit(id) {
    const p = await Api.get('/produits/' + id);
    document.getElementById('produitId').value = p.id;
    document.getElementById('pRef').value = p.reference;
    document.getElementById('pNom').value = p.nom;
    document.getElementById('pDesc').value = p.description || '';
    document.getElementById('pCat').value = p.categorie || '';
    document.getElementById('pPrix').value = p.prixUnitaire;
    document.getElementById('pTva').value = p.tauxTva;
    document.getElementById('pStock').value = p.stockDisponible;
    document.getElementById('pStockMin').value = p.stockMinimum;
    document.getElementById('modalProduitTitle').textContent = 'Modifier le produit';
    openModal('modalProduit');
}

async function saveProduit() {
    const id = document.getElementById('produitId').value;
    const body = {
        reference: document.getElementById('pRef').value,
        nom: document.getElementById('pNom').value,
        description: document.getElementById('pDesc').value,
        categorie: document.getElementById('pCat').value,
        prixUnitaire: parseFloat(document.getElementById('pPrix').value),
        tauxTva: parseFloat(document.getElementById('pTva').value),
        stockDisponible: parseInt(document.getElementById('pStock').value),
        stockMinimum: parseInt(document.getElementById('pStockMin').value),
    };
    const btn = document.getElementById('btnSaveProduit');
    btn.disabled = true;
    try {
        if (id) { await Api.put('/produits/' + id, body); showAlert('Produit modifié', 'success'); }
        else { await Api.post('/produits', body); showAlert('Produit créé', 'success'); }
        closeModal('modalProduit');
        loadProduits(currentPage);
    } catch (e) { showAlert(e.message || 'Erreur', 'danger'); }
    finally { btn.disabled = false; }
}

async function desactiverProduit(id) {
    if (!confirmAction('Désactiver ce produit ?')) return;
    try { await Api.patch('/produits/' + id + '/desactiver'); showAlert('Produit désactivé', 'warning'); loadProduits(currentPage); }
    catch (e) { showAlert(e.message || 'Erreur', 'danger'); }
}

async function deleteProduit(id) {
    if (!confirmAction('Supprimer ce produit ?')) return;
    try { await Api.delete('/produits/' + id); showAlert('Produit supprimé', 'success'); loadProduits(currentPage); }
    catch (e) { showAlert(e.message || 'Erreur', 'danger'); }
}

document.getElementById('searchInput').addEventListener('keyup', e => { if (e.key === 'Enter') loadProduits(); });
loadProduits();
</script>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
