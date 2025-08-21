// Form Validation for Register
const registerForm = document.getElementById('registerForm');
if (registerForm) {
    registerForm.addEventListener('submit', function(e) {
        const password = document.getElementById('password').value;
        const confirmPassword = document.getElementById('confirmPassword').value;

        // Only prevent submission if there are validation errors
        if (password !== confirmPassword) {
            e.preventDefault(); // Only prevent on error
            showError('Passwords do not match!');
            return;
        }

        // Validate telephone number
        const telephone = document.getElementById('telephone').value;
        if (!/^\d{10}$/.test(telephone)) {
            e.preventDefault(); // Only prevent on error
            showError('Please enter a valid 10-digit telephone number');
            return;
        }

        // If validation passes, let the form submit to RegisterServlet
        // DO NOT call e.preventDefault() here
        console.log('Form validation passed, submitting to RegisterServlet...');

        // Remove all the client-side simulation code
        // The server will handle registration and redirect to success page
    });
}

// Login Form Handling - Updated to work with LoginServlet
const loginForm = document.getElementById('loginForm');
if (loginForm) {
    loginForm.addEventListener('submit', function(e) {
        const email = document.getElementById('email').value;
        const password = document.getElementById('password').value;

        // Check for admin login (keep this client-side check)
        if (email === 'admin@gmail.com' && password === '1234') {
            e.preventDefault();
            document.getElementById('popupMessage').textContent = 'Successfully Logged In!';
            document.getElementById('successPopup').classList.add('active');

            // Redirect to admin panel after delay
            setTimeout(() => {
                window.location.href = 'admin-panel.html';
            }, 1500);
            return;
        }

        // For all other logins, let the form submit to LoginServlet
        console.log('Submitting login to LoginServlet...');
        // Don't prevent default here - let it submit to the server
    });
}

// Close popup handlers
const closePopupBtns = document.querySelectorAll('.btn-popup, #closePopup, #closeAccountPopup');
closePopupBtns.forEach(btn => {
    btn.addEventListener('click', function() {
        document.querySelectorAll('.popup').forEach(popup => {
            popup.classList.remove('active');
        });

        // Redirect after successful registration
        if (btn.id === 'closePopup' && registerForm) {
            window.location.href = 'login.html';
        }
    });
});

// Error message function
function showError(message) {
    // Create error element if it doesn't exist
    let errorEl = document.querySelector('.auth-error');
    if (!errorEl) {
        errorEl = document.createElement('div');
        errorEl.className = 'auth-error';
        document.querySelector('.auth-box').prepend(errorEl);
    }

    errorEl.textContent = message;
    errorEl.style.display = 'block';

    // Auto hide after 5 seconds
    setTimeout(() => {
        errorEl.style.display = 'none';
    }, 5000);
}

// Add this CSS for error messages
const errorStyles = document.createElement('style');
errorStyles.textContent = `
    .auth-error {
        display: none;
        background-color: #ffebee;
        color: var(--danger);
        padding: 12px 20px;
        border-radius: 8px;
        margin: 0 40px 20px;
        text-align: center;
        font-weight: 500;
        border-left: 4px solid var(--danger);
    }
    
    @media (max-width: 576px) {
        .auth-error {
            margin: 0 20px 15px;
        }
    }
`;
document.head.appendChild(errorStyles);

// Mobile Menu Toggle
document.addEventListener('DOMContentLoaded', function() {
    const mobileMenuBtn = document.getElementById('mobileMenu');
    const mainNav = document.getElementById('mainNav');
    const mainHeader = document.getElementById('mainHeader');

    if (mobileMenuBtn && mainNav) {
        mobileMenuBtn.addEventListener('click', function() {
            mainNav.classList.toggle('active');
            mobileMenuBtn.classList.toggle('active');
        });
    }

    // Sticky Header
    if (mainHeader) {
        window.addEventListener('scroll', function() {
            if (window.scrollY > 100) {
                mainHeader.classList.add('scrolled');
            } else {
                mainHeader.classList.remove('scrolled');
            }
        });
    }

    // Animation on scroll
    const animateOnScroll = function() {
        const elements = document.querySelectorAll('.feature-box, .book-card, .testimonial-card');

        elements.forEach(element => {
            const position = element.getBoundingClientRect();

            // If element is in viewport
            if(position.top < window.innerHeight - 100) {
                element.style.opacity = 1;
                element.style.transform = 'translateY(0)';
            }
        });
    };

    // Initialize elements for animation
    const animatedElements = document.querySelectorAll('.feature-box, .book-card, .testimonial-card');
    animatedElements.forEach(element => {
        element.style.opacity = 0;
        element.style.transform = 'translateY(20px)';
        element.style.transition = 'opacity 0.5s ease, transform 0.5s ease';
    });

    // Run on load and scroll
    window.addEventListener('load', animateOnScroll);
    window.addEventListener('scroll', animateOnScroll);

    // Newsletter form validation
    const newsletterForm = document.querySelector('.newsletter-form');
    if (newsletterForm) {
        newsletterForm.addEventListener('submit', function(e) {
            e.preventDefault();
            const emailInput = this.querySelector('input[type="email"]');

            if (emailInput.value && isValidEmail(emailInput.value)) {
                // Success message or API call would go here
                alert('Thank you for subscribing to our newsletter!');
                emailInput.value = '';
            } else {
                alert('Please enter a valid email address.');
            }
        });
    }

    // Email validation function
    function isValidEmail(email) {
        const re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return re.test(email);
    }
});
