// Shared application utilities and session management

const App = {
    API_BASE: '',

    getCurrentUser() {
        const u = localStorage.getItem('placement_user');
        return u ? JSON.parse(u) : null;
    },

    setCurrentUser(user) {
        localStorage.setItem('placement_user', JSON.stringify(user));
    },

    logout() {
        localStorage.removeItem('placement_user');
        window.location.href = 'login.html';
    },

    requireRole(expectedRole) {
        const user = this.getCurrentUser();
        if (!user) {
            window.location.href = 'login.html';
            return null;
        }
        if (expectedRole && user.role !== expectedRole) {
            alert(`Access restricted. Requires ${expectedRole} role.`);
            this.redirectByRole(user.role);
            return null;
        }
        return user;
    },

    redirectByRole(role) {
        if (role === 'STUDENT') window.location.href = 'student-dashboard.html';
        else if (role === 'RECRUITER') window.location.href = 'recruiter-dashboard.html';
        else if (role === 'ADMIN') window.location.href = 'admin-dashboard.html';
        else window.location.href = 'index.html';
    },

    showToast(message, type = 'info') {
        let container = document.getElementById('toast-container');
        if (!container) {
            container = document.createElement('div');
            container.id = 'toast-container';
            document.body.appendChild(container);
        }
        const toast = document.createElement('div');
        toast.className = `toast ${type}`;
        if (type === 'success') toast.style.backgroundColor = '#059669';
        else if (type === 'danger') toast.style.backgroundColor = '#dc2626';
        else toast.style.backgroundColor = '#1e293b';

        toast.innerText = message;
        container.appendChild(toast);
        setTimeout(() => {
            toast.remove();
        }, 4000);
    },

    openModal(id) {
        const m = document.getElementById(id);
        if (m) m.classList.add('open');
    },

    closeModal(id) {
        const m = document.getElementById(id);
        if (m) m.classList.remove('open');
    },

    setupHeader(activeTab) {
        const user = this.getCurrentUser();
        const navContainer = document.getElementById('user-nav-placeholder');
        if (!navContainer) return;

        if (user) {
            navContainer.innerHTML = `
                <div class="user-badge">
                    <span>${user.name}</span>
                    <span class="role-tag">${user.role}</span>
                </div>
                <button onclick="App.logout()" class="btn btn-secondary btn-sm">Logout</button>
            `;
        } else {
            navContainer.innerHTML = `
                <a href="login.html" class="btn btn-primary btn-sm">Sign In</a>
            `;
        }
    }
};

window.App = App;
