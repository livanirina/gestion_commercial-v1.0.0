<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Connexion – Gestion Commerciale</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body class="auth-page">
<div class="auth-wrapper">
    <div class="auth-card">
        <div class="auth-logo">
            <div class="logo-icon">🏢</div>
            <h1>Gestion Commerciale</h1>
            <p>Connectez-vous à votre espace</p>
        </div>

        <div class="alert-container"></div>

        <form id="loginForm">
            <div class="form-group mb-4">
                <label for="username">Nom d'utilisateur</label>
                <input type="text" id="username" class="form-control" placeholder="admin" autocomplete="username" required>
            </div>
            <div class="form-group mb-4">
                <label for="password">Mot de passe</label>
                <input type="password" id="password" class="form-control" placeholder="••••••••" autocomplete="current-password" required>
            </div>
            <button type="submit" class="btn btn-primary" style="width:100%;justify-content:center;padding:11px;" id="btnLogin">
                Se connecter
            </button>
        </form>

        <p style="text-align:center;margin-top:20px;font-size:.8rem;color:#64748b;">
            Comptes test : <strong>admin/admin123</strong> · <strong>user/user123</strong>
        </p>
    </div>
</div>

<script src="/js/app.js"></script>
<script>
document.getElementById('loginForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const btn = document.getElementById('btnLogin');
    btn.disabled = true;
    btn.textContent = 'Connexion…';

    try {
        const data = await Api.post('/auth/login', {
            username: document.getElementById('username').value,
            password: document.getElementById('password').value
        });
        Auth.setToken(data.token);
        Auth.setUser({ username: data.username, role: data.role, userId: data.userId });
        window.location.href = '/dashboard';
    } catch (err) {
        showAlert(err.message || 'Identifiants incorrects', 'danger');
        btn.disabled = false;
        btn.textContent = 'Se connecter';
    }
});
</script>
</body>
</html>
