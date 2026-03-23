// =============================================
// EduCourse - Main JavaScript
// =============================================

// === MOBILE NAV TOGGLE ===
document.addEventListener('DOMContentLoaded', function () {
    const navToggle = document.getElementById('navToggle');
    const navLinks = document.getElementById('navLinks');

    if (navToggle && navLinks) {
        navToggle.addEventListener('click', function () {
            navLinks.classList.toggle('open');
            const icon = navToggle.querySelector('i');
            if (navLinks.classList.contains('open')) {
                icon.className = 'fas fa-times';
            } else {
                icon.className = 'fas fa-bars';
            }
        });

        // Close on outside click
        document.addEventListener('click', function (e) {
            if (!navToggle.contains(e.target) && !navLinks.contains(e.target)) {
                navLinks.classList.remove('open');
                const icon = navToggle.querySelector('i');
                if (icon) icon.className = 'fas fa-bars';
            }
        });
    }

    // === AUTO DISMISS ALERTS ===
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(function (alert) {
        setTimeout(function () {
            alert.style.opacity = '0';
            alert.style.transform = 'translateY(-10px)';
            alert.style.transition = 'all 0.4s ease';
            setTimeout(function () { alert.remove(); }, 400);
        }, 4000);
    });

    // === SCROLL REVEAL ===
    const revealElements = document.querySelectorAll('.course-card, .my-course-card, .form-card');
    if ('IntersectionObserver' in window) {
        const observer = new IntersectionObserver(function (entries) {
            entries.forEach(function (entry) {
                if (entry.isIntersecting) {
                    entry.target.style.opacity = '1';
                    entry.target.style.transform = 'translateY(0)';
                    observer.unobserve(entry.target);
                }
            });
        }, { threshold: 0.1 });

        revealElements.forEach(function (el, i) {
            el.style.opacity = '0';
            el.style.transform = 'translateY(24px)';
            el.style.transition = 'opacity 0.5s ease ' + (i * 0.07) + 's, transform 0.5s ease ' + (i * 0.07) + 's';
            observer.observe(el);
        });
    }

    // === PASSWORD MATCH CHECK ===
    const passwordInput = document.getElementById('password');
    const confirmInput = document.getElementById('confirmPassword');
    const submitBtn = document.getElementById('submitBtn');
    const pwMsg = document.getElementById('pwMatchMsg');

    if (passwordInput && confirmInput && pwMsg) {
        function checkPasswordMatch() {
            const pw = passwordInput.value;
            const cpw = confirmInput.value;
            if (cpw.length === 0) {
                pwMsg.style.display = 'none';
                return;
            }
            pwMsg.style.display = 'block';
            if (pw === cpw) {
                pwMsg.textContent = '✓ Mật khẩu khớp';
                pwMsg.className = 'pw-match-msg success';
                if (submitBtn) submitBtn.disabled = false;
            } else {
                pwMsg.textContent = '✗ Mật khẩu không khớp';
                pwMsg.className = 'pw-match-msg error';
                if (submitBtn) submitBtn.disabled = true;
            }
        }

        confirmInput.addEventListener('input', checkPasswordMatch);
        passwordInput.addEventListener('input', checkPasswordMatch);

        // Prevent form submit if passwords don't match
        const registerForm = document.getElementById('registerForm');
        if (registerForm) {
            registerForm.addEventListener('submit', function (e) {
                if (passwordInput.value !== confirmInput.value) {
                    e.preventDefault();
                    pwMsg.style.display = 'block';
                    pwMsg.textContent = '✗ Mật khẩu không khớp!';
                    pwMsg.className = 'pw-match-msg error';
                    confirmInput.focus();
                }
            });
        }
    }

    // === NAVBAR SCROLL EFFECT ===
    const navbar = document.querySelector('.navbar');
    if (navbar) {
        window.addEventListener('scroll', function () {
            if (window.scrollY > 20) {
                navbar.style.background = 'rgba(15,15,26,0.98)';
                navbar.style.boxShadow = '0 4px 24px rgba(0,0,0,0.4)';
            } else {
                navbar.style.background = 'rgba(15,15,26,0.85)';
                navbar.style.boxShadow = 'none';
            }
        });
    }
});

// === PASSWORD TOGGLE ===
function togglePassword(inputId, btn) {
    const input = document.getElementById(inputId);
    if (!input) return;
    const icon = btn.querySelector('i');
    if (input.type === 'password') {
        input.type = 'text';
        icon.className = 'fas fa-eye-slash';
    } else {
        input.type = 'password';
        icon.className = 'fas fa-eye';
    }
}

// === IMAGE PREVIEW ===
function previewImage(input) {
    const previewWrap = document.getElementById('imagePreviewWrap');
    const preview = document.getElementById('imagePreview');
    if (input.files && input.files[0] && previewWrap && preview) {
        const reader = new FileReader();
        reader.onload = function (e) {
            preview.src = e.target.result;
            previewWrap.style.display = 'block';
            previewWrap.style.animation = 'slideIn 0.3s ease';
        };
        reader.readAsDataURL(input.files[0]);
    }
}

function clearImage() {
    const previewWrap = document.getElementById('imagePreviewWrap');
    const fileInput = document.getElementById('imageFile');
    if (previewWrap) previewWrap.style.display = 'none';
    if (fileInput) fileInput.value = '';
}
