<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${pageTitle} – Gestion Commerciale</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<div class="layout">
    <!-- SIDEBAR -->
    <aside class="sidebar">
        <div class="sidebar-header">
            <div class="sidebar-brand">
                <div class="brand-icon">🏢</div>
                <div>
                    <div class="brand-text">GestCom</div>
                    <div class="brand-sub">v1.0</div>
                </div>
            </div>
        </div>

        <nav class="sidebar-nav">
            <div class="nav-section">
                <div class="nav-section-label">Principal</div>
            </div>
            <div class="nav-item">
                <a href="/dashboard" class="nav-link ${activePage == 'dashboard' ? 'active' : ''}">
                    <span class="nav-icon">📊</span> Tableau de bord
                </a>
            </div>

            <div class="nav-section" style="margin-top:8px;">
                <div class="nav-section-label">Gestion</div>
            </div>
            <div class="nav-item">
                <a href="/clients" class="nav-link ${activePage == 'clients' ? 'active' : ''}">
                    <span class="nav-icon">👥</span> Clients
                </a>
            </div>
            <div class="nav-item">
                <a href="/produits" class="nav-link ${activePage == 'produits' ? 'active' : ''}">
                    <span class="nav-icon">📦</span> Produits
                </a>
            </div>
            <div class="nav-item">
                <a href="/commandes" class="nav-link ${activePage == 'commandes' ? 'active' : ''}">
                    <span class="nav-icon">🛒</span> Commandes
                </a>
            </div>
            <div class="nav-item">
                <a href="/factures" class="nav-link ${activePage == 'factures' ? 'active' : ''}">
                    <span class="nav-icon">🧾</span> Factures
                </a>
            </div>

            <div class="nav-section admin-only" style="margin-top:8px;display:none;">
                <div class="nav-section-label">Administration</div>
            </div>
            <div class="nav-item admin-only" style="display:none;">
                <a href="/admin/utilisateurs" class="nav-link ${activePage == 'utilisateurs' ? 'active' : ''}">
                    <span class="nav-icon">🔐</span> Utilisateurs
                </a>
            </div>
            <div class="nav-item admin-only" style="display:none;">
                <a href="/admin/historique" class="nav-link ${activePage == 'historique' ? 'active' : ''}">
                    <span class="nav-icon">📜</span> Historique
                </a>
            </div>
        </nav>

        <div class="sidebar-footer">
            <div class="user-info">
                <div class="user-avatar" id="sidebar-avatar">U</div>
                <div>
                    <div class="user-name" id="sidebar-username">Utilisateur</div>
                    <div class="user-role" id="sidebar-role">USER</div>
                </div>
                <button class="btn-logout" onclick="logout()" title="Déconnexion">⏏</button>
            </div>
        </div>
    </aside>

    <!-- MAIN CONTENT -->
    <div class="main-content">
        <!-- TOP BAR -->
        <header class="topbar">
            <div>
                <div class="topbar-title">${pageTitle}</div>
                <div class="topbar-breadcrumb">${breadcrumb}</div>
            </div>
            <div class="topbar-actions">
                ${topbarActions}
            </div>
        </header>

        <main class="page-content">
            <div class="alert-container mb-4"></div>
