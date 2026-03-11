<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Factures" />
<c:set var="breadcrumb" value="Gestion / Factures" />
<c:set var="activePage" value="factures" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<!-- FILTERS -->
<div class="card mb-4">
    <div class="card-body" style="padding:14px 20px;">
        <div class="search-bar">
            <select id="filterStatut" class="form-select" style="width:200px;">
                <option value="">Tous les statuts</option>
                <option value="BROUILLON">📝 Brouillon</option>
                <option value="EMISE">📤 Émise</option>
                <option value="ENVOYEE">✉️ Envoyée</option>
                <option value="PAYEE">💚 Payée</option>
                <option value="EN_RETARD">🚨 En retard</option>
                <option value="ANNULEE">❌ Annulée</option>
            </select>
            <button class="btn btn-secondary" onclick="loadFactures()">🔍 Filtrer</button>
            <button class="btn btn-danger btn-sm" onclick="loadEnRetard()">🚨 En retard</button>
        </div>
    </div>
</div>

<!-- TABLE -->
<div class="card">
    <div class="card-header">
        <span>🧾</span>
        <span class="card-title">Liste des factures</span>
        <span class="td-muted ml-auto" id="totalLabel"></span>
    </div>
    <div class="card-body" style="padding:0;">
        <div class="table-wrapper">
            <table>
                <thead>
                    <tr>
                        <th>Numéro</th>
                        <th>Commande</th>
                        <th>Client</th>
                        <th>Date facture</th>
                        <th>Échéance</th>
                        <th>Montant TTC</th>
                        <th>Payé</th>
                        <th>Restant</th>
                        <th>Statut</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody id="facturesTable">
                    <tr><td colspan="10"><div class="empty-state"><div class="empty-icon">⏳</div></div></td></tr>
                </tbody>
            </table>
        </div>
        <div style="padding:16px 20px;display:flex;align-items:center;gap:12px;border-top:1px solid var(--gray-100);">
            <span class="page-info" id="pageInfo"></span>
            <div class="pagination ml-auto" id="pagination"></div>
        </div>
    </div>
</div>

<!-- MODAL PAIEMENT -->
<div class="modal-overlay" id="modalPaiement">
    <div class="modal" style="max-width:440px;">
        <div class="modal-header">
            <span>💳</span>
            <span class="modal-title">Enregistrer un paiement</span>
            <button class="modal-close" onclick="closeModal('modalPaiement')">✕</button>
        </div>
        <div class="modal-body">
            <div id="paiementInfo" style="margin-bottom:18px;padding:12px;background:var(--gray-50);border-radius:8px;font-size:.875rem;"></div>
            <div class="form-grid">
                <input type="hidden" id="paiementFactureId">
                <div class="form-group">
                    <label>Montant (€) *</label>
                    <input type="number" id="pMontant" class="form-control" step="0.01" min="0.01" required>
                </div>
                <div class="form-group">
                    <label>Mode de paiement *</label>
                    <select id="pMode" class="form-select">
                        <option value="VIREMENT">Virement bancaire</option>
                        <option value="CHEQUE">Chèque</option>
                        <option value="CARTE">Carte bancaire</option>
                        <option value="ESPECES">Espèces</option>
                        <option value="PAYPAL">PayPal</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>Date de paiement</label>
                    <input type="date" id="pDate" class="form-control">
                </div>
            </div>
        </div>
        <div class="modal-footer">
            <button class="btn btn-secondary" onclick="closeModal('modalPaiement')">Annuler</button>
            <button class="btn btn-success" onclick="savePaiement()" id="btnSavePaiement">💚 Confirmer le paiement</button>
        </div>
    </div>
</div>

<!-- MODAL DÉTAIL FACTURE -->
<div class="modal-overlay" id="modalDetailFacture">
    <div class="modal" style="max-width:600px;">
        <div class="modal-header">
            <span>🧾</span>
            <span class="modal-title" id="detailFactureTitle">Détail facture</span>
            <button class="modal-close" onclick="closeModal('modalDetailFacture')">✕</button>
        </div>
        <div class="modal-body" id="detailFactureBody"></div>
        <div class="modal-footer" id="detailFactureActions"></div>
    </div>
</div>

<script>
let currentPage = 0;

async function loadFactures(page = 0) {
    currentPage = page;
    const statut = document.getElementById('filterStatut').value;
    let url = statut ? `/factures/statut/${statut}?page=${page}&size=10&sort=createdAt,desc`
                     : `/factures?page=${page}&size=10&sort=createdAt,desc`;
    try {
        const data = await Api.get(url);
        renderTable(data.content, data.totalElements);
        renderPagination(data);
    } catch (e) { showAlert('Erreur', 'danger'); }
}

async function loadEnRetard() {
    try {
        const data = await Api.get('/factures/en-retard');
        renderTable(data, data.length);
        document.getElementById('pagination').innerHTML = '';
        document.getElementById('pageInfo').textContent = '';
    } catch (e) { showAlert('Erreur', 'danger'); }
}

function renderTable(items, total) {
    document.getElementById('totalLabel').textContent = (total || items.length) + ' facture(s)';
    const tbody = document.getElementById('facturesTable');
    if (!items.length) {
        tbody.innerHTML = '<tr><td colspan="10"><div class="empty-state"><div class="empty-icon">🧾</div><p>Aucune facture</p></div></td></tr>';
        return;
    }
    tbody.innerHTML = items.map(f => {
        const enRetard = f.statut !== 'PAYEE' && f.statut !== 'ANNULEE' && new Date(f.dateEcheance) < new Date();
        return `<tr ${enRetard ? 'style="background:#fff5f5;"' : ''}>
            <td><a href="#" onclick="showDetailFacture(${f.id});return false;" style="color:var(--primary);font-weight:700;">${f.numero}</a></td>
            <td class="td-muted">${f.commande.numero}</td>
            <td>${f.commande.clientNom}</td>
            <td class="td-muted">${formatDate(f.dateFacture)}</td>
            <td class="${enRetard ? 'text-danger fw-bold' : 'td-muted'}">${formatDate(f.dateEcheance)}</td>
            <td class="fw-bold">${formatMoney(f.montantTTC)}</td>
            <td class="text-success">${formatMoney(f.montantPaye)}</td>
            <td class="${f.montantRestant > 0 ? 'text-danger fw-bold' : 'text-success'}">${formatMoney(f.montantRestant)}</td>
            <td>${badgeStatutFacture(f.statut)}</td>
            <td>
                <div class="actions">
                    <button class="btn btn-secondary btn-sm btn-icon" onclick="showDetailFacture(${f.id})" title="Détail">👁</button>
                    ${f.statut === 'BROUILLON' ? `<button class="btn btn-primary btn-sm btn-icon manager-only" style="display:none" onclick="emettre(${f.id})" title="Émettre">📤</button>` : ''}
                    ${f.statut !== 'PAYEE' && f.statut !== 'ANNULEE' ? `<button class="btn btn-success btn-sm btn-icon" onclick="openPaiement(${f.id})" title="Paiement">💳</button>` : ''}
                    ${f.statut !== 'PAYEE' ? `<button class="btn btn-danger btn-sm btn-icon manager-only" style="display:none" onclick="annulerFacture(${f.id})" title="Annuler">❌</button>` : ''}
                </div>
            </td>
        </tr>`;
    }).join('');
    if (Auth.isAdminOrManager()) document.querySelectorAll('.manager-only').forEach(el => el.style.display = '');
}

function renderPagination(data) {
    document.getElementById('pageInfo').textContent = `Page ${data.number + 1} / ${data.totalPages}`;
    const pg = document.getElementById('pagination');
    let html = `<button class="page-link ${data.first ? 'disabled' : ''}" onclick="loadFactures(${data.number - 1})">‹</button>`;
    for (let i = 0; i < Math.min(data.totalPages, 8); i++)
        html += `<button class="page-link ${i === data.number ? 'active' : ''}" onclick="loadFactures(${i})">${i + 1}</button>`;
    html += `<button class="page-link ${data.last ? 'disabled' : ''}" onclick="loadFactures(${data.number + 1})">›</button>`;
    pg.innerHTML = html;
}

async function showDetailFacture(id) {
    const f = await Api.get('/factures/' + id);
    document.getElementById('detailFactureTitle').textContent = 'Facture ' + f.numero;
    const enRetard = f.statut !== 'PAYEE' && f.statut !== 'ANNULEE' && new Date(f.dateEcheance) < new Date();
    document.getElementById('detailFactureBody').innerHTML = `
        <div style="display:grid;grid-template-columns:1fr 1fr;gap:12px;margin-bottom:18px;">
            <div><div class="td-muted" style="font-size:.75rem;">CLIENT</div><strong>${f.commande.clientNom}</strong></div>
            <div><div class="td-muted" style="font-size:.75rem;">STATUT</div>${badgeStatutFacture(f.statut)}${enRetard ? ' <span class="badge badge-danger">🚨 EN RETARD</span>' : ''}</div>
            <div><div class="td-muted" style="font-size:.75rem;">COMMANDE</div>${f.commande.numero}</div>
            <div><div class="td-muted" style="font-size:.75rem;">DATE FACTURE</div>${formatDate(f.dateFacture)}</div>
            <div><div class="td-muted" style="font-size:.75rem;">ÉCHÉANCE</div><span class="${enRetard ? 'text-danger fw-bold' : ''}">${formatDate(f.dateEcheance)}</span></div>
            ${f.datePaiement ? `<div><div class="td-muted" style="font-size:.75rem;">DATE PAIEMENT</div>${formatDate(f.datePaiement)}</div>` : ''}
            ${f.modePaiement ? `<div><div class="td-muted" style="font-size:.75rem;">MODE PAIEMENT</div>${f.modePaiement}</div>` : ''}
            ${f.notes ? `<div style="grid-column:1/-1;"><div class="td-muted" style="font-size:.75rem;">NOTES</div>${f.notes}</div>` : ''}
        </div>
        <div style="background:var(--gray-50);border-radius:8px;padding:16px;display:grid;grid-template-columns:1fr 1fr 1fr;gap:8px;text-align:center;">
            <div><div class="td-muted" style="font-size:.72rem;">MONTANT HT</div><strong>${formatMoney(f.montantHT)}</strong></div>
            <div><div class="td-muted" style="font-size:.72rem;">TVA</div><strong>${formatMoney(f.montantTVA)}</strong></div>
            <div><div class="td-muted" style="font-size:.72rem;">MONTANT TTC</div><strong style="color:var(--primary);font-size:1.1rem;">${formatMoney(f.montantTTC)}</strong></div>
            <div><div class="td-muted" style="font-size:.72rem;">PAYÉ</div><strong class="text-success">${formatMoney(f.montantPaye)}</strong></div>
            <div><div class="td-muted" style="font-size:.72rem;">RESTANT</div><strong class="${f.montantRestant > 0 ? 'text-danger' : 'text-success'}">${formatMoney(f.montantRestant)}</strong></div>
        </div>`;

    let actions = `<button class="btn btn-secondary" onclick="closeModal('modalDetailFacture')">Fermer</button>`;
    if (f.statut === 'BROUILLON' && Auth.isAdminOrManager())
        actions += `<button class="btn btn-primary" onclick="emettre(${f.id});closeModal('modalDetailFacture');">📤 Émettre</button>`;
    if (f.statut !== 'PAYEE' && f.statut !== 'ANNULEE')
        actions += `<button class="btn btn-success" onclick="openPaiement(${f.id});closeModal('modalDetailFacture');">💳 Paiement</button>`;
    document.getElementById('detailFactureActions').innerHTML = actions;
    openModal('modalDetailFacture');
}

async function openPaiement(id) {
    const f = await Api.get('/factures/' + id);
    document.getElementById('paiementFactureId').value = id;
    document.getElementById('pMontant').value = f.montantRestant;
    document.getElementById('pDate').value = new Date().toISOString().split('T')[0];
    document.getElementById('paiementInfo').innerHTML = `
        <strong>${f.numero}</strong> — ${f.commande.clientNom}<br>
        Total TTC: <strong>${formatMoney(f.montantTTC)}</strong> |
        Payé: <strong class="text-success">${formatMoney(f.montantPaye)}</strong> |
        Restant: <strong class="text-danger">${formatMoney(f.montantRestant)}</strong>`;
    openModal('modalPaiement');
}

async function savePaiement() {
    const id = document.getElementById('paiementFactureId').value;
    const btn = document.getElementById('btnSavePaiement');
    btn.disabled = true;
    try {
        await Api.patch('/factures/' + id + '/paiement', {
            montant: parseFloat(document.getElementById('pMontant').value),
            modePaiement: document.getElementById('pMode').value,
            datePaiement: document.getElementById('pDate').value
        });
        showAlert('Paiement enregistré ✅', 'success');
        closeModal('modalPaiement');
        loadFactures(currentPage);
    } catch (e) { showAlert(e.message || 'Erreur', 'danger'); }
    finally { btn.disabled = false; }
}

async function emettre(id) {
    if (!confirmAction('Émettre cette facture ?')) return;
    try {
        await Api.patch('/factures/' + id + '/emettre');
        showAlert('Facture émise ✅', 'success');
        loadFactures(currentPage);
    } catch (e) { showAlert(e.message || 'Erreur', 'danger'); }
}

async function annulerFacture(id) {
    if (!confirmAction('Annuler cette facture ?')) return;
    try {
        await Api.patch('/factures/' + id + '/annuler');
        showAlert('Facture annulée', 'warning');
        loadFactures(currentPage);
    } catch (e) { showAlert(e.message || 'Erreur', 'danger'); }
}

document.getElementById('filterStatut').addEventListener('change', () => loadFactures());
loadFactures();
</script>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
