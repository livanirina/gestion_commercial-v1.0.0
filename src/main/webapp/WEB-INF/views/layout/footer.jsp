        </main>
    </div><!-- end main-content -->
</div><!-- end layout -->

<script src="/js/app.js"></script>
<script>
function logout() {
    if (confirm('Se déconnecter ?')) {
        Auth.clear();
        window.location.href = '/login';
    }
}
</script>
