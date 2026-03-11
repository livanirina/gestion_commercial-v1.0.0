<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Commandes" />
<c:set var="breadcrumb" value="Gestion / Commandes" />
<c:set var="activePage" value="commandes" />
<c:set var="topbarActions">
    <button class="btn btn-primary" onclick="openCreateCommande()">➕ Nouvelle commande</button>
</c:set>
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<!-- FILTERS -->
<div class="card mb-4">
    <div class="card-body" style="padding:14px 20px;">
        <div class="search-bar">
            <select id="filterStatut" class="form-select" style="width:200px;">
                <option value="">Tous les statuts</option>
                <option value="EN_ATTENTE">⏳ En attente</option>
                <option value="EN_COURS">🔄 En cours</option>
                <option value="VALIDEE">✅ Validée</option>
                <option value="EXPEDIEE">📦 Expédiée</option>
                <option value="LIVREE">🏠 Livrée</option>
                <option value="ANNULEE">❌ Annulée</option>
            </select>
            <button class="btn btn-secondary" onclick="loadCommandes()">🔍 Filtrer</button>
        </div>
    </div>
</div>

<!-- TABLE -->
<div class="card">
    <div class="card-header">
        <span>🛒</span>
        <span class="card-title">Liste des commandes</span>
        <span class="td-muted ml-auto" id="totalLabel"></span>
    </div>
    <div class="card-body" style="padding:0;">
        <div class="table-wrapper">
            <table>
                <thead>
                    <tr>
                        <th>Numéro</th>
                        <th>Client</th>
                        <th>Date</th>
                        <th>Livraison prévue</th>
                        <th>Montant TTC</th>
                        <th>Statut</th>
                        <th>Validé par</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody id="commandesTable">
                    <tr><td colspan="8"><div class="empty-state"><div class="empty-icon">⏳</div></div></td></tr>
                </tbody>
            </table>
        </div>
        <div style="padding:16px 20px;display:flex;align-items:center;gap:12px;border-top:1px solid var(--gray-100);">
            <span class="page-info" id="pageInfo"></span>
            <div class="pagination ml-auto" id="pagination"></div>
        </div>
    </div>
</div>

<!-- MODAL CRÉER COMMANDE -->
<div class="modal-overlay" id="modalCommande" style="align-items:flex-start;padding-top:40px;">
    <div class="modal" style="max-width:720px;">
        <div class="modal-header">
            <span>🛒</span>
            <span class="modal-title">Nouvelle commande</span>
            <button class="modal-close" onclick="closeModal('modalCommande')">✕</button>
        </div>
        <div class="modal-body">
            <div class="form-grid" style="margin-bottom:20px;">
                <div class="form-group">
                    <label>Client *</label>
                    <select id="cmdClient" class="form-select" required></select>
                </div>
                <div class="form-group">
                    <label>Livraison prévue</label>
                    <input type="date" id="cmdLivraison" class="form-control">
                </div>
                <div class="form-group full">
                    <label>Commentaire</label>
                    <textarea id="cmdComment" class="form-control" rows="2"></textarea>
                </div>
            </div>

            <div style="display:flex;align-items:center;justify-content:space-between;margin-bottom:12px;">
                <strong>Lignes de commande</strong>
                <button class="btn btn-secondary btn-sm" onclick="addLigne()">➕ Ajouter ligne</button>
            </div>
            <div id="lignesContainer">
                <!-- lignes dynamiques -->
            </div>
            <div id="totalCmd" style="text-align:right;margin-top:12px;font-size:.9rem;"></div>
        </div>
        <div class="modal-footer">
            <button class="btn btn-secondary" onclick="closeModal('modalCommande')">Annuler</button>
            <button class="btn btn-primary" onclick="saveCommande()" id="btnSaveCmd">💾 Créer la commande</button>
        </div>
    </div>
</div>

<!-- MODAL DÉTAIL COMMANDE -->
<div class="modal-overlay" id="modalDetail">
    <div class="modal" style="max-width:700px;">
        <div class="modal-header">
            <span>📋</span>
            <span class="modal-title" id="detailTitle">Détail commande</span>
            <button class="modal-close" onclick="closeModal('modalDetail')">✕</button>
        </div>
        <div class="modal-body" id="detailBody"></div>
        <div class="modal-footer" id="detailActions"></div>
    </div>
</div>

<script>
let currentPage = 0;
let produitsCache = [];
let clientsCache = [];

async function loadCommandes(page = 0) {
    currentPage = page;
    const statut = document.getElementById('filterStatut').value;
    let url = statut ? `/commandes/statut/${statut}?page=${page}&size=10&sort=createdAt,desc`
                     : `/commandes?page=${page}&size=10&sort=createdAt,desc`;
    try {
        const data = await Api.get(url);
        renderTable(data);
        renderPagination(data);
    } catch (e) { showAlert('Erreur', 'danger'); }
}

function renderTable(data) {
    document.getElementById('totalLabel').textContent = data.totalElements + ' commande(s)';
    const tbody = document.getElementById('commandesTable');
    if (!data.content.length) {
        tbody.innerHTML = '<tr><td colspan="8"><div class="empty-state"><div class="empty-icon">🛒</div><p>Aucune commande</p></div></td></tr>';
        return;
    }
    tbody.innerHTML = data.content.map(c => `
        <tr>
            <td><a href="#" onclick="showDetail(${c.id});return false;" style="color:var(--primary);font-weight:700;">${c.numero}</a></td>
            <td>${c.client.nom} ${c.client.prenom}</td>
            <td class="td-muted">${formatDate(c.dateCommande)}</td>
            <td class="td-muted">${formatDate(c.dateLivraisonPrevue)}</td>
            <td class="fw-bold">${formatMoney(c.montantTTC)}</td>
            <td>${badgeStatutCommande(c.statut)}</td>
            <td class="td-muted">${c.validePar || '—'}</td>
            <td>
                <div class="actions">
                    <button class="btn btn-secondary btn-sm btn-icon" onclick="showDetail(${c.id})" title="Voir détail">👁</button>
                    ${c.statut === 'EN_ATTENTE' || c.statut === 'EN_COURS'
                        ? `<button class="btn btn-success btn-sm btn-icon manager-only" style="display:none" onclick="validerCmd(${c.id})" title="Valider">✅</button>` : ''}
                    ${c.statut !== 'LIVREE' && c.statut !== 'ANNULEE'
                        ? `<button class="btn btn-danger btn-sm btn-icon" onclick="annulerCmd(${c.id})" title="Annuler">❌</button>` : ''}
                </div>
            </td>
        </tr>`).join('');
    if (Auth.isAdminOrManager()) document.querySelectorAll('.manager-only').forEach(el => el.style.display = '');
}

function renderPagination(data) {
    document.getElementById('pageInfo').textContent = `Page ${data.number + 1} / ${data.totalPages}`;
    const pg = document.getElementById('pagination');
    let html = `<button class="page-link ${data.first ? 'disabled' : ''}" onclick="loadCommandes(${data.number - 1})">‹</button>`;
    for (let i = 0; i < Math.min(data.totalPages, 8); i++)
        html += `<button class="page-link ${i === data.number ? 'active' : ''}" onclick="loadCommandes(${i})">${i + 1}</button>`;
    html += `<button class="page-link ${data.last ? 'disabled' : ''}" onclick="loadCommandes(${data.number + 1})">›</button>`;
    pg.innerHTML = html;
}

async function openCreateCommande() {
    // Load clients and produits
    if (!clientsCache.length) {
        const d = await Api.get('/clients/actifs?size=200&sort=nom,asc');
        clientsCache = d.content;
    }
    if (!produitsCache.length) {
        const d = await Api.get('/produits/actifs?size=200&sort=nom,asc');
        produitsCache = d.content;
    }
    // Populate client select
    const sel = document.getElementById('cmdClient');
    sel.innerHTML = '<option value="">-- Sélectionner un client --</option>' +
        clientsCache.map(c => `<option value="${c.id}">${c.nom} ${c.prenom} (${c.email})</option>`).join('');
    document.getElementById('lignesContainer').innerHTML = '';
    document.getElementById('cmdComment').value = '';
    document.getElementById('cmdLivraison').value = '';
    addLigne();
    openModal('modalCommande');
}

function addLigne() {
    const id = Date.now();
    const container = document.getElementById('lignesContainer');
    const div = document.createElement('div');
    div.id = 'ligne_' + id;
    div.style.cssText = 'display:grid;grid-template-columns:2fr 1fr 1fr auto;gap:8px;margin-bottom:10px;align-items:end;';
    div.innerHTML = `
        <div class="form-group" style="margin:0;">
            <label style="font-size:.75rem;">Produit *</label>
            <select class="form-select ligne-produit" onchange="updateLignePrix(this)">
                <option value="">-- Produit --</option>
                ${produitsCache.map(p => `<option value="${p.id}" data-prix="${p.prixUnitaire}" data-stock="${p.stockDisponible}">${p.nom} (Stock: ${p.stockDisponible})</option>`).join('')}
            </select>
        </div>
        <div class="form-group" style="margin:0;">
            <label style="font-size:.75rem;">Quantité *</label>
            <input type="number" class="form-control ligne-qte" value="1" min="1" onchange="updateTotal()">
        </div>
        <div class="form-group" style="margin:0;">
            <label style="font-size:.75rem;">Remise (%)</label>
            <input type="number" class="form-control ligne-remise" value="0" min="0" max="100" onchange="updateTotal()">
        </div>
        <button class="btn btn-danger btn-sm btn-icon" onclick="document.getElementById('ligne_${id}').remove();updateTotal();" style="margin-bottom:1px;">✕</button>
    `;
    container.appendChild(div);
}

function updateLignePrix(sel) { updateTotal(); }

function updateTotal() {
    let total = 0;
    document.querySelectorAll('#lignesContainer > div').forEach(row => {
        const sel = row.querySelector('.ligne-produit');
        const qte = parseFloat(row.querySelector('.ligne-qte').value) || 0;
        const remise = parseFloat(row.querySelector('.ligne-remise').value) || 0;
        if (sel.value) {
            const prix = parseFloat(sel.options[sel.selectedIndex].dataset.prix) || 0;
            total += prix * qte * (1 - remise / 100) * 1.2; // TTC avec TVA 20%
        }
    });
    document.getElementById('totalCmd').innerHTML = `<strong>Total TTC estimé : ${formatMoney(total)}</strong>`;
}

async function saveCommande() {
    const clientId = document.getElementById('cmdClient').value;
    if (!clientId) { showAlert('Sélectionnez un client', 'warning'); return; }

    const lignes = [];
    let valid = true;
    document.querySelectorAll('#lignesContainer > div').forEach(row => {
        const produitId = row.querySelector('.ligne-produit').value;
        const quantite = parseInt(row.querySelector('.ligne-qte').value);
        const remise = parseFloat(row.querySelector('.ligne-remise').value) || 0;
        if (!produitId || !quantite) { valid = false; return; }
        lignes.push({ produitId: parseInt(produitId), quantite, remise });
    });

    if (!valid || !lignes.length) { showAlert('Renseignez au moins une ligne valide', 'warning'); return; }

    const btn = document.getElementById('btnSaveCmd');
    btn.disabled = true;
    try {
        await Api.post('/commandes', {
            clientId: parseInt(clientId),
            dateLivraisonPrevue: document.getElementById('cmdLivraison').value || null,
            commentaire: document.getElementById('cmdComment').value,
            lignes
        });
        showAlert('Commande créée avec succès ✅', 'success');
        closeModal('modalCommande');
        loadCommandes();
    } catch (e) { showAlert(e.message || 'Erreur', 'danger'); }
    finally { btn.disabled = false; }
}

async function showDetail(id) {
    try {
        const c = await Api.get('/commandes/' + id);
        document.getElementById('detailTitle').textContent = 'Commande ' + c.numero;
        document.getElementById('detailBody').innerHTML = `
            <div style="display:grid;grid-template-columns:1fr 1fr;gap:12px;margin-bottom:18px;">
                <div><div class="td-muted" style="font-size:.75rem;">CLIENT</div><strong>${c.client.nom} ${c.client.prenom}</strong></div>
                <div><div class="td-muted" style="font-size:.75rem;">STATUT</div>${badgeStatutCommande(c.statut)}</div>
                <div><div class="td-muted" style="font-size:.75rem;">DATE COMMANDE</div>${formatDate(c.dateCommande)}</div>
                <div><div class="td-muted" style="font-size:.75rem;">LIVRAISON PRÉVUE</div>${formatDate(c.dateLivraisonPrevue)}</div>
                ${c.validePar ? `<div><div class="td-muted" style="font-size:.75rem;">VALIDÉ PAR</div>${c.validePar}</div>` : ''}
                ${c.commentaire ? `<div class="full"><div class="td-muted" style="font-size:.75rem;">COMMENTAIRE</div>${c.commentaire}</div>` : ''}
            </div>
            <table style="width:100%;font-size:.875rem;border-collapse:collapse;">
                <thead><tr style="background:var(--gray-50);">
                    <th style="padding:8px 10px;text-align:left;font-weight:600;">Produit</th>
                    <th style="padding:8px 10px;text-align:right;">Qté</th>
                    <th style="padding:8px 10px;text-align:right;">PU HT</th>
                    <th style="padding:8px 10px;text-align:right;">Remise</th>
                    <th style="padding:8px 10px;text-align:right;">Total HT</th>
                    <th style="padding:8px 10px;text-align:right;">Total TTC</th>
                </tr></thead>
                <tbody>${c.lignes.map(l => `<tr style="border-top:1px solid var(--gray-100);">
                    <td style="padding:8px 10px;">${l.produit.nom}</td>
                    <td style="padding:8px 10px;text-align:right;">${l.quantite}</td>
                    <td style="padding:8px 10px;text-align:right;">${formatMoney(l.prixUnitaire)}</td>
                    <td style="padding:8px 10px;text-align:right;">${l.remise}%</td>
                    <td style="padding:8px 10px;text-align:right;">${formatMoney(l.montantHT)}</td>
                    <td style="padding:8px 10px;text-align:right;font-weight:700;">${formatMoney(l.montantTTC)}</td>
                </tr>`).join('')}</tbody>
                <tfoot><tr style="border-top:2px solid var(--gray-200);background:var(--gray-50);">
                    <td colspan="4" style="padding:10px;text-align:right;font-weight:700;">TOTAL</td>
                    <td style="padding:10px;text-align:right;font-weight:700;">${formatMoney(c.montantHT)}</td>
                    <td style="padding:10px;text-align:right;font-weight:700;color:var(--primary);">${formatMoney(c.montantTTC)}</td>
                </tr></tfoot>
            </table>`;

        // Actions disponibles selon le statut
        let actions = `<button class="btn btn-secondary" onclick="closeModal('modalDetail')">Fermer</button>`;
        if ((c.statut === 'EN_ATTENTE' || c.statut === 'EN_COURS') && Auth.isAdminOrManager())
            actions += `<button class="btn btn-success" onclick="validerCmd(${c.id});closeModal('modalDetail');">✅ Valider</button>`;
        if (c.statut === 'VALIDEE' && Auth.isAdminOrManager())
            actions += `<button class="btn btn-warning" onclick="generateFacture(${c.id});">🧾 Générer facture</button>`;
        if (c.statut !== 'LIVREE' && c.statut !== 'ANNULEE')
            actions += `<button class="btn btn-danger" onclick="annulerCmd(${c.id});closeModal('modalDetail');">❌ Annuler</button>`;
        document.getElementById('detailActions').innerHTML = actions;

        openModal('modalDetail');
    } catch (e) { showAlert('Erreur de chargement', 'danger'); }
}

async function validerCmd(id) {
    if (!confirmAction('Valider cette commande ? Le stock sera décrémenté.')) return;
    try {
        await Api.patch('/commandes/' + id + '/valider');
        showAlert('Commande validée ✅', 'success');
        loadCommandes(currentPage);
    } catch (e) { showAlert(e.message || 'Erreur', 'danger'); }
}

async function annulerCmd(id) {
    const raison = prompt('Raison de l\'annulation :');
    if (raison === null) return;
    try {
        await Api.patch('/commandes/' + id + '/annuler?raison=' + encodeURIComponent(raison || 'Non précisée'));
        showAlert('Commande annulée', 'warning');
        loadCommandes(currentPage);
    } catch (e) { showAlert(e.message || 'Erreur', 'danger'); }
}

async function generateFacture(commandeId) {
    const echeance = prompt('Date d\'échéance (YYYY-MM-DD) :', new Date(Date.now() + 30*86400000).toISOString().split('T')[0]);
    if (!echeance) return;
    try {
        await Api.post('/factures', { commandeId, dateEcheance: echeance });
        showAlert('Facture générée ✅', 'success');
    } catch (e) { showAlert(e.message || 'Erreur', 'danger'); }
}

document.getElementById('filterStatut').addEventListener('change', () => loadCommandes());
loadCommandes();
</script>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
