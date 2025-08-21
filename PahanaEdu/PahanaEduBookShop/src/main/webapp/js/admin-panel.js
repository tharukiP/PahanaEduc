document.addEventListener('DOMContentLoaded', function() {
    // Navigation
    const navItems = document.querySelectorAll('.nav-item');
    const sections = document.querySelectorAll('.admin-section');
    const sectionTitle = document.getElementById('section-title');

    navItems.forEach(item => {
        if (item.id !== 'logout-btn') {
            item.addEventListener('click', function(e) {
                e.preventDefault();
                const targetSection = this.getAttribute('data-section');

                // Update navigation
                navItems.forEach(nav => nav.classList.remove('active'));
                this.classList.add('active');

                // Update sections
                sections.forEach(section => {
                    section.classList.remove('active');
                    if (section.id === targetSection) {
                        section.classList.add('active');
                        sectionTitle.textContent = this.textContent.trim();
                    }
                });
            });
        }
    });

    // Logout functionality
    document.getElementById('logout-btn').addEventListener('click', function(e) {
        e.preventDefault();
        if (confirm('Are you sure you want to logout?')) {
            window.location.href = 'login.html';
        }
    });

    // Load categories dropdown
    loadCategories();

    // Load products table
    loadProducts();

    // Load customers table
    loadCustomers();

    // Load billings table
    loadBillings();

    // Add Product Form
    document.getElementById('add-product-form').addEventListener('submit', function(e) {
        e.preventDefault();
        addProduct();
    });

    // Update Product Button
    document.getElementById('update-product-btn').addEventListener('click', function() {
        updateProduct();
    });

    // Add Category Form
    document.getElementById('add-category-form').addEventListener('submit', function(e) {
        e.preventDefault();
        addCategory();
    });

    // Add Customer Form
    document.getElementById('add-customer-form').addEventListener('submit', function(e) {
        e.preventDefault();
        addCustomer();
    });

    // Popup handlers
    document.getElementById('closePopup').addEventListener('click', function() {
        document.getElementById('successPopup').classList.remove('active');
    });

    document.getElementById('cancelDelete').addEventListener('click', function() {
        document.getElementById('confirmPopup').classList.remove('active');
    });
});

// Load Categories
function loadCategories() {
    fetch('AdminServlet?action=getCategories')
        .then(response => response.json())
        .then(categories => {
            const categorySelect = document.getElementById('category');
            categorySelect.innerHTML = '<option value="">Select Category</option>';

            categories.forEach(category => {
                const option = document.createElement('option');
                option.value = category.id;
                option.textContent = category.name;
                categorySelect.appendChild(option);
            });
        })
        .catch(error => console.error('Error loading categories:', error));
}

// Load Products
function loadProducts() {
    fetch('AdminServlet?action=getProducts')
        .then(response => response.json())
        .then(products => {
            const tbody = document.querySelector('#products-table tbody');
            tbody.innerHTML = '';

            products.forEach(product => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${product.bookId}</td>
                    <td>${product.title}</td>
                    <td>${product.author}</td>
                    <td>${product.category}</td>
                    <td>${product.quantity}</td>
                    <td>${product.price.toFixed(2)}</td>
                    <td>
                        <button class="action-btn btn-delete" onclick="deleteProduct('${product.bookId}')">
                            <i class="fas fa-trash"></i> Delete
                        </button>
                    </td>
                `;
                tbody.appendChild(row);
            });
        })
        .catch(error => console.error('Error loading products:', error));
}

// Load Customers
function loadCustomers() {
    fetch('AdminServlet?action=getCustomers')
        .then(response => response.json())
        .then(customers => {
            const tbody = document.querySelector('#customers-table tbody');
            tbody.innerHTML = '';

            customers.forEach(customer => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${customer.accountNumber}</td>
                    <td>${customer.fullName}</td>
                    <td>${customer.email}</td>
                    <td>${customer.address}</td>
                    <td>${customer.telephone}</td>
                    <td>${customer.password}</td>
                    <td>
                        <button class="action-btn btn-delete" onclick="deleteCustomer('${customer.accountNumber}')">
                            <i class="fas fa-trash"></i> Delete
                        </button>
                    </td>
                `;
                tbody.appendChild(row);
            });
        })
        .catch(error => console.error('Error loading customers:', error));
}

// Load Billings
function loadBillings() {
    fetch('AdminServlet?action=getBillings')
        .then(response => response.json())
        .then(billings => {
            const tbody = document.querySelector('#billings-table tbody');
            tbody.innerHTML = '';

            billings.forEach(billing => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${billing.accountNumber}</td>
                    <td>${billing.fullName}</td>
                    <td>${billing.address}</td>
                    <td>${billing.telephone}</td>
                    <td>${billing.billingMethod}</td>
                    <td>${billing.orderSummary}</td>
                    <td>
                        <button class="action-btn btn-delete" onclick="deleteBilling('${billing.id}')">
                            <i class="fas fa-trash"></i> Delete
                        </button>
                    </td>
                `;
                tbody.appendChild(row);
            });
        })
        .catch(error => console.error('Error loading billings:', error));
}

// Add Product
function addProduct() {
    const formData = new FormData(document.getElementById('add-product-form'));

    fetch('AdminServlet?action=addProduct', {
        method: 'POST',
        body: formData
    })
        .then(response => response.text())
        .then(result => {
            showSuccess('Successfully Book Added to the System.');
            document.getElementById('add-product-form').reset();
            loadProducts();
        })
        .catch(error => console.error('Error adding product:', error));
}

// Update Product
function updateProduct() {
    const formData = new FormData(document.getElementById('add-product-form'));

    fetch('AdminServlet?action=updateProduct', {
        method: 'POST',
        body: formData
    })
        .then(response => response.text())
        .then(result => {
            showSuccess('Successfully Book Updated.');
            document.getElementById('add-product-form').reset();
            loadProducts();
        })
        .catch(error => console.error('Error updating product:', error));
}

// Add Category
function addCategory() {
    const formData = new FormData(document.getElementById('add-category-form'));

    fetch('AdminServlet?action=addCategory', {
        method: 'POST',
        body: formData
    })
        .then(response => response.text())
        .then(result => {
            showSuccess('Successfully Added the Category to the system.');
            document.getElementById('add-category-form').reset();
            loadCategories();
        })
        .catch(error => console.error('Error adding category:', error));
}

// Add Customer
function addCustomer() {
    const formData = new FormData(document.getElementById('add-customer-form'));

    fetch('AdminServlet?action=addCustomer', {
        method: 'POST',
        body: formData
    })
        .then(response => response.text())
        .then(result => {
            showSuccess('Successfully customer registered to the system.');
            document.getElementById('add-customer-form').reset();
            loadCustomers();
        })
        .catch(error => console.error('Error adding customer:', error));
}

// Delete Product
function deleteProduct(bookId) {
    if (confirm('Are you sure you want to delete this book?')) {
        fetch(`AdminServlet?action=deleteProduct&bookId=${bookId}`, {
            method: 'POST'
        })
            .then(response => response.text())
            .then(result => {
                showSuccess('Successfully Book Deleted from the system.');
                loadProducts();
            })
            .catch(error => console.error('Error deleting product:', error));
    }
}

// Delete Customer
function deleteCustomer(accountNumber) {
    if (confirm('Are you sure you want to delete this customer?')) {
        fetch(`AdminServlet?action=deleteCustomer&accountNumber=${accountNumber}`, {
            method: 'POST'
        })
            .then(response => response.text())
            .then(result => {
                showSuccess('Successfully Customer Deleted.');
                loadCustomers();
            })
            .catch(error => console.error('Error deleting customer:', error));
    }
}

// Delete Billing
function deleteBilling(billingId) {
    if (confirm('Are you sure you want to delete this billing information?')) {
        fetch(`AdminServlet?action=deleteBilling&billingId=${billingId}`, {
            method: 'POST'
        })
            .then(response => response.text())
            .then(result => {
                showSuccess('Successfully deleted the billing info.');
                loadBillings();
            })
            .catch(error => console.error('Error deleting billing:', error));
    }
}

// Show Success Message
function showSuccess(message) {
    document.getElementById('popupMessage').textContent = message;
    document.getElementById('successPopup').classList.add('active');

    setTimeout(() => {
        document.getElementById('successPopup').classList.remove('active');
    }, 3000);
}