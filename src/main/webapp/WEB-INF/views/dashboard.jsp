<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Tableau de bord" />
<c:set var="breadcrumb" value="Accueil / Tableau de bord" />
<c:set var="activePage" value="dashboard" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<!-- STATS GRID -->
<div class="stats-grid" id="statsGrid">
    <div class="stat-card">
        <div class="stat-icon blue">👥</div>
        <div><div class="stat-value" id="nb-clients">—</div><div class="stat-label">Clients actifs</div></div>
    </div>
    <div class="stat-card">
        <div class="stat-icon green">📦</div>
        <div><div class="stat-value" id="nb-produits">—</div><div class="stat-label">Produits actifs</div></div>
    </div>
    <div class="stat-card">
        <div class="stat-icon orange">🛒</div>
        <div><div class="stat-value" id="nb-commandes">—</div><div class="stat-label">Commandes en cours</div></div>
    </div>
    <div class="stat-card">
        <div class="stat-icon cyan">🧾</div>
        <div><div class="stat-value" id="nb-factures">—</div><div class="stat-label">Factures émises</div></div>
    </div>
    <div class="stat-card">
        <div class="stat-icon red">🚨</div>
        <div><div class="stat-value" id="nb-retard">—</div><div class="stat-label">Factures en retard</div></div>
    </div>
</div>

<div style="display:grid;grid-template-columns:1fr 1fr;gap:20px;margin-bottom:24px;">
    <!-- Dernières commandes -->
    <div class="card">
        <div class="card-header">
            <span>🛒</span>
            <span class="card-title">Dernières commandes</span>
            <div class="card-actions">
                <a href="/commandes" class="btn btn-secondary btn-sm">Voir tout</a>
            </div>
        </div>
        <div class="card-body" style="padding:0;">
            <div class="table-wrapper">
                <table>
                    <thead>
                        <tr>
                            <th>Numéro</th>
                            <th>Client</th>
                            <th>Montant TTC</th>
                            <th>Statut</th>
                        </tr>
                    </thead>
                    <tbody id="lastCommandes">
                        <tr><td colspan="4" class="empty-state"><div class="empty-icon">⏳</div><p>Chargement…</p></td></tr>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <!-- Stock bas -->
    <div class="card">
        <div class="card-header">
            <span>⚠️</span>
            <span class="card-title">Alertes stock bas</span>
            <div class="card-actions">
                <a href="/produits" class="btn btn-secondary btn-sm">Voir tout</a>
            </div>
        </div>
        <div class="card-body" style="padding:0;">
            <div class="table-wrapper">
                <table>
                    <thead>
                        <tr><th>Référence</th><th>Produit</th><th>Stock</th><th>Min</th></tr>
                    </thead>
                    <tbody id="stockBas">
                        <tr><td colspan="4" class="empty-state"><div class="empty-icon">⏳</div><p>Chargement…</p></td></tr>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<!-- Factures en retard -->
<div class="card">
    <div class="card-header">
        <span>🚨</span>
        <span class="card-title">Factures en retard de paiement</span>
    </div>
    <div class="card-body" style="padding:0;">
        <div class="table-wrapper">
            <table>
                <thead>
                    <tr><th>Numéro</th><th>Commande</th><th>Client</th><th>Montant TTC</th><th>Échéance</th><th>Restant</th></tr>
                </thead>
                <tbody id="facturesRetard">
                    <tr><td colspan="6" class="empty-state"><div class="empty-icon">⏳</div><p>Chargement…</p></td></tr>
                </tbody>
            </table>
        </div>
    </div>
</div>

<script>
async function loadDashboard() {
    try {
        const [clients, produits, commandes, factures, stockBas, retard] = await Promise.all([
            Api.get('/clients/actifs?size=1'),
            Api.get('/produits/actifs?size=1'),
            Api.get('/commandes/statut/EN_COURS?size=1'),
            Api.get('/factures/statut/EMISE?size=1'),
            Api.get('/produits/stock-bas'),
            Api.get('/factures/en-retard'),
        ]);

        document.getElementById('nb-clients').textContent = clients.totalElements;
        document.getElementById('nb-produits').textContent = produits.totalElements;
        document.getElementById('nb-commandes').textContent = commandes.totalElements;
        document.getElementById('nb-factures').textContent = factures.totalElements;
        document.getElementById('nb-retard').textContent = retard.length;

        // Dernières commandes
        const lastCmd = await Api.get('/commandes?size=5&sort=createdAt,desc');
        const cmdBody = document.getElementById('lastCommandes');
        if (lastCmd.content.length === 0) {
            cmdBody.innerHTML = '<tr><td colspan="4"><div class="empty-state"><div class="empty-icon">📭</div><p>Aucune commande</p></div></td></tr>';
        } else {
            cmdBody.innerHTML = lastCmd.content.map(c => `
                <tr>
                    <td><a href="/commandes/${c.id}" style="color:var(--primary);font-weight:600;">${c.numero}</a></td>
                    <td>${c.client.nom} ${c.client.prenom}</td>
                    <td class="fw-bold">${formatMoney(c.montantTTC)}</td>
                    <td>${badgeStatutCommande(c.statut)}</td>
                </tr>`).join('');
        }

        // Stock bas
        const stockBody = document.getElementById('stockBas');
        if (stockBas.length === 0) {
            stockBody.innerHTML = '<tr><td colspan="4"><div class="empty-state"><div class="empty-icon">✅</div><p>Aucune alerte</p></div></td></tr>';
        } else {
            stockBody.innerHTML = stockBas.map(p => `
                <tr>
                    <td class="td-muted">${p.reference}</td>
                    <td>${p.nom}</td>
                    <td class="text-danger fw-bold">${p.stockDisponible}</td>
                    <td class="td-muted">${p.stockMinimum}</td>
                </tr>`).join('');
        }

        // Factures en retard
        const retardBody = document.getElementById('facturesRetard');
        if (retard.length === 0) {
            retardBody.innerHTML = '<tr><td colspan="6"><div class="empty-state"><div class="empty-icon">🎉</div><p>Aucune facture en retard</p></div></td></tr>';
        } else {
            retardBody.innerHTML = retard.map(f => `
                <tr>
                    <td><strong>${f.numero}</strong></td>
                    <td>${f.commande.numero}</td>
                    <td>${f.commande.clientNom}</td>
                    <td>${formatMoney(f.montantTTC)}</td>
                    <td class="text-danger">${formatDate(f.dateEcheance)}</td>
                    <td class="text-danger fw-bold">${formatMoney(f.montantRestant)}</td>
                </tr>`).join('');
        }

    } catch (e) {
        showAlert('Erreur lors du chargement des données', 'danger');
    }
}
loadDashboard();
</script>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
