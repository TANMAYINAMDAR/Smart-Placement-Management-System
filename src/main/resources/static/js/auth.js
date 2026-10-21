// Authentication Handler: Login, Registration, and Pre-filled Demo Logins

document.addEventListener('DOMContentLoaded', () => {
    const loginForm = document.getElementById('loginForm');
    const registerForm = document.getElementById('registerForm');
    const roleSelect = document.getElementById('role');

    // Toggle conditional fields on register page
    if (roleSelect) {
        roleSelect.addEventListener('change', (e) => {
            const role = e.target.value;
            const studentFields = document.getElementById('studentFields');
            const recruiterFields = document.getElementById('recruiterFields');
            if (studentFields && recruiterFields) {
                if (role === 'STUDENT') {
                    studentFields.style.display = 'block';
                    recruiterFields.style.display = 'none';
                } else if (role === 'RECRUITER') {
                    studentFields.style.display = 'none';
                    recruiterFields.style.display = 'block';
                } else {
                    studentFields.style.display = 'none';
                    recruiterFields.style.display = 'none';
                }
            }
        });
    }

    // Handle Login
    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const email = document.getElementById('email').value.trim();
            const password = document.getElementById('password').value;
            const role = document.getElementById('role') ? document.getElementById('role').value : null;

            try {
                const response = await fetch('/api/auth/login', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ email, password, role })
                });

                const data = await response.json();
                if (!response.ok) {
                    throw new Error(data.message || 'Login failed');
                }

                App.setCurrentUser(data);
                App.showToast('Login successful! Redirecting...', 'success');
                setTimeout(() => {
                    App.redirectByRole(data.role);
                }, 700);

            } catch (err) {
                App.showToast(err.message, 'danger');
            }
        });
    }

    // Handle Registration
    if (registerForm) {
        registerForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const role = document.getElementById('role').value;
            const payload = {
                name: document.getElementById('name').value.trim(),
                email: document.getElementById('email').value.trim(),
                password: document.getElementById('password').value,
                phone: document.getElementById('phone').value.trim(),
                role: role
            };

            if (role === 'STUDENT') {
                payload.branch = document.getElementById('branch').value;
                payload.cgpa = parseFloat(document.getElementById('cgpa').value) || 7.0;
                payload.rollNumber = document.getElementById('rollNumber').value.trim();
                payload.skills = document.getElementById('skills').value.trim();
                payload.graduationYear = parseInt(document.getElementById('graduationYear').value) || 2026;
            } else if (role === 'RECRUITER') {
                payload.companyName = document.getElementById('companyName').value.trim();
                payload.industry = document.getElementById('industry').value.trim();
                payload.location = document.getElementById('location').value.trim();
                payload.website = document.getElementById('website').value.trim();
            }

            try {
                const response = await fetch('/api/auth/register', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(payload)
                });

                const data = await response.json();
                if (!response.ok) {
                    throw new Error(data.message || 'Registration failed');
                }

                App.setCurrentUser(data);
                App.showToast('Registration successful! Redirecting...', 'success');
                setTimeout(() => {
                    App.redirectByRole(data.role);
                }, 800);

            } catch (err) {
                App.showToast(err.message, 'danger');
            }
        });
    }
});

// Quick demo filler helper
function fillDemo(email, password, role) {
    const emailField = document.getElementById('email');
    const passField = document.getElementById('password');
    const roleField = document.getElementById('role');

    if (emailField) emailField.value = email;
    if (passField) passField.value = password;
    if (roleField) roleField.value = role;

    App.showToast(`Selected demo profile: ${email} (${role})`, 'info');
}

window.fillDemo = fillDemo;
