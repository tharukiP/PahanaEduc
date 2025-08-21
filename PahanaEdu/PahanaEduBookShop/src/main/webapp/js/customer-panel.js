class CustomerPanel {
    constructor() {
        this.cart = [];
        this.books = [];
        this.currentSection = 'books';
        this.customerInfo = {};
        this.init();
    }

    init() {
        console.log('Initializing CustomerPanel...');
        this.setupEventListeners();
        this.loadCustomerInfo().then(() => {
            this.loadBooks();
        });
    }

    async loadBooks() {
        console.log('Loading books...');

        const booksGrid = document.getElementById('booksGrid');
        if (booksGrid) {
            booksGrid.innerHTML = '<div style="text-align: center; padding: 20px; color: #666;">Loading books...</div>';
        }

        try {
            const response = await fetch('BookServlet');
            console.log('BookServlet response status:', response.status);

            if (!response.ok) {
                throw new Error(`HTTP ${response.status}: ${response.statusText}`);
            }

            const responseText = await response.text();
            console.log('Raw response from server:', responseText);

            let books;
            try {
                books = JSON.parse(responseText);
            } catch (parseError) {
                console.error('JSON parse error:', parseError);
                console.error('Response text that failed to parse:', responseText);
                throw new Error('Invalid JSON response from server');
            }

            console.log('Parsed books array:', books);

            if (!Array.isArray(books)) {
                throw new Error('Expected array of books, got: ' + typeof books);
            }

            // Validate each book object
            books.forEach((book, index) => {
                console.log(`Book ${index}:`, {
                    id: book.id,
                    title: book.title,
                    author: book.author,
                    price: book.price
                });
            });

            this.books = books;
            this.displayBooks();

            if (books.length > 0) {
                this.showSuccessMessage(`Successfully loaded ${books.length} books from Books-Info.txt!`);
            } else {
                this.showErrorMessage('No books found in Books-Info.txt file. Please add books to the file.');
            }

        } catch (error) {
            console.error('Error loading books:', error);
            this.showErrorMessage(`Failed to load books: ${error.message}`);

            this.books = [];
            this.displayBooks();
        }
    }

    displayBooks() {
        const booksGrid = document.getElementById('booksGrid');
        if (!booksGrid) {
            console.error('Books grid element not found');
            return;
        }

        console.log('Displaying books. Total count:', this.books.length);

        // Show loading animation
        booksGrid.innerHTML = '<div class="books-loading">Loading amazing books for you...</div>';

        // Simulate loading delay for better UX
        setTimeout(() => {
            booksGrid.innerHTML = '';

            if (this.books.length === 0) {
                booksGrid.innerHTML = `
                <div style="text-align: center; padding: 40px; color: #666; font-size: 18px; grid-column: 1 / -1;">
                    <div style="font-size: 48px; margin-bottom: 20px;">📚</div>
                    <h3 style="color: #2c3e50; margin-bottom: 15px;">No Books Available</h3>
                    <p>Please add books to the Books-Info.txt file located at:</p>
                    <p style="font-family: monospace; background: #f5f5f5; padding: 15px; border-radius: 8px; margin: 15px 0; border-left: 4px solid #3498db;">
                        C:\\Users\\janid\\OneDrive\\Desktop\\PahanaEdu\\PahanaEduBookShop\\target\\PahanaEduBookShop-1.0-SNAPSHOT\\data\\Books-Info.txt
                    </p>
                    <div style="background: #e8f5e8; padding: 15px; border-radius: 8px; margin-top: 20px;">
                        <p><strong>Format:</strong> Title, Author, Price</p>
                        <p><strong>Example:</strong> The Great Gatsby, F. Scott Fitzgerald, 12.99</p>
                    </div>
                </div>
            `;
                return;
            }

            this.books.forEach((book, index) => {
                console.log(`Creating animated card for book ${index}:`, book);

                // Extract and validate book data
                const bookId = book.id || String(index + 1);
                const bookTitle = book.title || 'Unknown Title';
                const bookAuthor = book.author || 'Unknown Author';
                const bookPrice = book.price || '0.00';

                // Validate and format price
                let formattedPrice = '0.00';
                try {
                    const priceNum = parseFloat(bookPrice);
                    if (!isNaN(priceNum) && priceNum >= 0) {
                        formattedPrice = priceNum.toFixed(2);
                    }
                } catch (e) {
                    console.warn(`Error parsing price for book ${bookTitle}:`, bookPrice, e);
                }

                const bookCard = document.createElement('div');
                bookCard.className = 'book-card';

                // Add entrance animation delay
                bookCard.style.animationDelay = `${index * 0.1}s`;

                // Create the enhanced HTML content
                const cardHTML = `
                <div class="book-content">
                    <div class="book-title">${this.escapeHtml(bookTitle)}</div>
                    <div class="book-author">by ${this.escapeHtml(bookAuthor)}</div>
                    <div class="book-price" data-price="${formattedPrice}">$${formattedPrice}</div>
                </div>
                <div class="book-actions">
                    <select class="quantity-select" id="qty-${bookId}" title="Select quantity">
                        ${Array.from({length: 10}, (_, i) => `<option value="${i+1}">${i+1}</option>`).join('')}
                    </select>
                    <button class="add-to-cart-btn" onclick="customerPanel.addToCart('${bookId}')" title="Add ${this.escapeHtml(bookTitle)} to cart">
                        <span>Add to Cart</span>
                    </button>
                </div>
            `;

                bookCard.innerHTML = cardHTML;

                // Add hover effects for price highlighting
                const priceElement = bookCard.querySelector('.book-price');
                bookCard.addEventListener('mouseenter', () => {
                    priceElement.classList.add('highlight');
                });

                bookCard.addEventListener('mouseleave', () => {
                    priceElement.classList.remove('highlight');
                });

                booksGrid.appendChild(bookCard);
            });

            console.log('Successfully displayed', this.books.length, 'animated book cards');

            // Show success message after all cards are loaded
            setTimeout(() => {
                this.showSuccessMessage(`📚 Loaded ${this.books.length} books with beautiful animations!`);
            }, 500);

        }, 300); // Small delay for loading animation
    }


    escapeHtml(text) {
        if (!text) return '';
        const div = document.createElement('div');
        div.textContent = String(text);
        return div.innerHTML;
    }

    async loadCustomerInfo() {
        console.log('Loading customer info...');
        try {
            const response = await fetch('CustomerServlet?action=getInfo');
            console.log('CustomerServlet response status:', response.status);

            if (response.ok) {
                const responseText = await response.text();
                console.log('Customer info response:', responseText);

                try {
                    this.customerInfo = JSON.parse(responseText);
                    console.log('Parsed customer info:', this.customerInfo);
                    sessionStorage.setItem('customerInfo', JSON.stringify(this.customerInfo));
                } catch (parseError) {
                    console.error('Error parsing customer info:', parseError);
                    this.customerInfo = {
                        accountNumber: 'CUST001',
                        fullName: 'John Doe',
                        email: 'john.doe@example.com',
                        address: '123 Main Street',
                        telephone: '1234567890'
                    };
                }
            } else {
                console.warn('Failed to load customer info, using defaults');
                this.customerInfo = {
                    accountNumber: 'CUST001',
                    fullName: 'John Doe',
                    email: 'john.doe@example.com',
                    address: '123 Main Street',
                    telephone: '1234567890'
                };
            }
        } catch (error) {
            console.error('Error loading customer info:', error);
            this.customerInfo = {
                accountNumber: 'CUST001',
                fullName: 'John Doe',
                email: 'john.doe@example.com',
                address: '123 Main Street',
                telephone: '1234567890'
            };
        }
    }

    setupEventListeners() {
        const booksBtn = document.getElementById('booksBtn');
        const cartBtn = document.getElementById('cartBtn');
        const billingsBtn = document.getElementById('billingsBtn');
        const logoutBtn = document.getElementById('logoutBtn');

        if (booksBtn) booksBtn.addEventListener('click', () => this.showSection('books'));
        if (cartBtn) cartBtn.addEventListener('click', () => this.showSection('cart'));
        if (billingsBtn) billingsBtn.addEventListener('click', () => this.showSection('billings'));
        if (logoutBtn) logoutBtn.addEventListener('click', () => this.logout());

        const checkoutBtn = document.getElementById('checkoutBtn');
        const fullCheckoutBtn = document.getElementById('fullCheckoutBtn');

        if (checkoutBtn) checkoutBtn.addEventListener('click', () => this.goToCheckout());
        if (fullCheckoutBtn) fullCheckoutBtn.addEventListener('click', () => this.goToCheckout());

        const printBillBtn = document.getElementById('printBillBtn');
        if (printBillBtn) printBillBtn.addEventListener('click', () => this.printBill());

        const closeBtn = document.querySelector('.close');
        if (closeBtn) {
            closeBtn.addEventListener('click', () => this.closeModal());
        }

        window.addEventListener('click', (e) => {
            const modal = document.getElementById('successModal');
            if (modal && e.target === modal) {
                this.closeModal();
            }
        });
    }

    addToCart(bookId) {
        console.log('Adding to cart, bookId:', bookId);

        const book = this.books.find(b => b.id === bookId);
        if (!book) {
            console.error('Book not found:', bookId);
            this.showErrorMessage('Book not found!');
            return;
        }

        console.log('Found book for cart:', book);

        const quantityElement = document.getElementById(`qty-${bookId}`);
        if (!quantityElement) {
            console.error('Quantity element not found for book:', bookId);
            this.showErrorMessage('Error adding to cart!');
            return;
        }

        const quantity = parseInt(quantityElement.value);
        const price = parseFloat(book.price) || 0;

        const existingItem = this.cart.find(item => item.id === bookId);
        if (existingItem) {
            existingItem.quantity += quantity;
        } else {
            this.cart.push({
                id: bookId,
                title: book.title || 'Unknown Title',
                price: price,
                quantity: quantity
            });
        }

        console.log('Updated cart:', this.cart);
        this.updateCartDisplay();
        this.showSuccessMessage(`Added ${quantity} x ${book.title} to cart!`);
    }

    updateCartDisplay() {
        this.updateCartSidebar();
        this.updateFullCart();
    }

    updateCartSidebar() {
        const cartItems = document.getElementById('cartItems');
        const cartTotal = document.getElementById('cartTotal');
        const checkoutBtn = document.getElementById('checkoutBtn');

        if (!cartItems || !cartTotal || !checkoutBtn) {
            return;
        }

        if (this.cart.length === 0) {
            cartItems.innerHTML = '<p class="empty-cart">Your cart is empty</p>';
            cartTotal.textContent = '0.00';
            checkoutBtn.disabled = true;
            return;
        }

        let total = 0;
        cartItems.innerHTML = '';

        this.cart.forEach(item => {
            const itemTotal = item.price * item.quantity;
            total += itemTotal;

            const cartItem = document.createElement('div');
            cartItem.className = 'cart-item';
            cartItem.innerHTML = `
                <div class="cart-item-name">${this.escapeHtml(item.title)}</div>
                <div class="cart-item-details">
                    Qty: ${item.quantity} × $${item.price.toFixed(2)} = $${itemTotal.toFixed(2)}
                </div>
            `;
            cartItems.appendChild(cartItem);
        });

        cartTotal.textContent = total.toFixed(2);
        checkoutBtn.disabled = false;
    }

    updateFullCart() {
        const fullCartItems = document.getElementById('fullCartItems');
        const fullCartTotal = document.getElementById('fullCartTotal');
        const fullCheckoutBtn = document.getElementById('fullCheckoutBtn');

        if (!fullCartItems || !fullCartTotal || !fullCheckoutBtn) {
            return;
        }

        if (this.cart.length === 0) {
            fullCartItems.innerHTML = '<p class="empty-cart">Your cart is empty</p>';
            fullCartTotal.textContent = '0.00';
            fullCheckoutBtn.disabled = true;
            return;
        }

        let total = 0;
        fullCartItems.innerHTML = '';

        this.cart.forEach((item, index) => {
            const itemTotal = item.price * item.quantity;
            total += itemTotal;

            const cartItem = document.createElement('div');
            cartItem.className = 'cart-item';
            cartItem.innerHTML = `
                <div class="cart-item-name">${this.escapeHtml(item.title)}</div>
                <div class="cart-item-details">
                    Qty: ${item.quantity} × $${item.price.toFixed(2)} = $${itemTotal.toFixed(2)}
                    <button onclick="customerPanel.removeFromCart(${index})" style="margin-left: 10px; background: #e74c3c; color: white; border: none; padding: 5px 10px; border-radius: 3px; cursor: pointer;">Remove</button>
                </div>
            `;
            fullCartItems.appendChild(cartItem);
        });

        fullCartTotal.textContent = total.toFixed(2);
        fullCheckoutBtn.disabled = false;
    }

    removeFromCart(index) {
        this.cart.splice(index, 1);
        this.updateCartDisplay();
        this.showSuccessMessage('Item removed from cart');
    }

    showSection(section) {
        document.querySelectorAll('.section').forEach(s => s.classList.remove('active'));
        document.querySelectorAll('.nav-btn').forEach(btn => btn.classList.remove('active'));

        const sectionElement = document.getElementById(`${section}Section`);
        const btnElement = document.getElementById(`${section}Btn`);

        if (sectionElement) sectionElement.classList.add('active');
        if (btnElement) btnElement.classList.add('active');

        this.currentSection = section;

        if (section === 'billings') {
            this.loadBillings();
        }
    }

    async loadBillings() {
        try {
            const response = await fetch('BillingServlet');
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            const billings = await response.json();
            this.displayBillings(billings);
        } catch (error) {
            console.error('Error loading billings:', error);
            this.showErrorMessage('Failed to load billing information.');
        }
    }

    displayBillings(billings) {
        const tableBody = document.getElementById('billingsTableBody');
        if (!tableBody) return;

        tableBody.innerHTML = '';

        billings.forEach(billing => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${this.escapeHtml(billing.orderNumber)}</td>
                <td>${this.escapeHtml(billing.accountNumber)}</td>
                <td>${this.escapeHtml(billing.fullName)}</td>
                <td>${this.escapeHtml(billing.address)}</td>
                <td>${this.escapeHtml(billing.telephone)}</td>
                <td>${this.escapeHtml(billing.billingMethod)}</td>
                <td>${this.escapeHtml(billing.orderSummary)}</td>
            `;
            tableBody.appendChild(row);
        });
    }

    async printBill() {
        const orderNumberInput = document.getElementById('orderNumberInput');
        if (!orderNumberInput) return;

        const orderNumber = orderNumberInput.value.trim();
        if (!orderNumber) {
            alert('Please enter an order number');
            return;
        }

        try {
            const response = await fetch(`BillingServlet?action=print&orderNumber=${orderNumber}`);
            if (response.ok) {
                const blob = await response.blob();
                const url = window.URL.createObjectURL(blob);
                const a = document.createElement('a');
                a.href = url;
                a.download = `bill_${orderNumber}.png`;
                document.body.appendChild(a);
                a.click();
                document.body.removeChild(a);
                window.URL.revokeObjectURL(url);
            } else {
                alert('Order not found or error generating bill');
            }
        } catch (error) {
            console.error('Error printing bill:', error);
            alert('Error printing bill');
        }
    }

    goToCheckout() {
        if (this.cart.length === 0) {
            alert('Your cart is empty');
            return;
        }

        sessionStorage.setItem('checkoutCart', JSON.stringify(this.cart));
        sessionStorage.setItem('customerInfo', JSON.stringify(this.customerInfo));
        window.location.href = 'checkout-panel.html';
    }

    logout() {
        if (confirm('Are you sure you want to logout?')) {
            fetch('LogoutServlet', { method: 'POST' })
                .then(() => {
                    sessionStorage.clear();
                    window.location.href = 'login.html';
                })
                .catch(error => {
                    console.error('Error during logout:', error);
                    sessionStorage.clear();
                    window.location.href = 'login.html';
                });
        }
    }

    showSuccessMessage(message) {
        const successDiv = document.createElement('div');
        successDiv.style.cssText = `
            position: fixed;
            top: 20px;
            right: 20px;
            background: #27ae60;
            color: white;
            padding: 15px 20px;
            border-radius: 5px;
            z-index: 1000;
            animation: slideIn 0.3s ease;
            box-shadow: 0 4px 12px rgba(0,0,0,0.15);
        `;
        successDiv.textContent = message;
        document.body.appendChild(successDiv);

        setTimeout(() => {
            successDiv.remove();
        }, 3000);
    }

    showErrorMessage(message) {
        const errorDiv = document.createElement('div');
        errorDiv.style.cssText = `
            position: fixed;
            top: 20px;
            right: 20px;
            background: #e74c3c;
            color: white;
            padding: 15px 20px;
            border-radius: 5px;
            z-index: 1000;
            animation: slideIn 0.3s ease;
            box-shadow: 0 4px 12px rgba(0,0,0,0.15);
        `;
        errorDiv.textContent = message;
        document.body.appendChild(errorDiv);

        setTimeout(() => {
            errorDiv.remove();
        }, 5000);
    }

    showModal(orderNumber) {
        const modal = document.getElementById('successModal');
        const orderNumberSpan = document.getElementById('orderNumber');

        if (modal && orderNumberSpan) {
            orderNumberSpan.textContent = orderNumber;
            modal.style.display = 'block';
        }
    }

    closeModal() {
        const modal = document.getElementById('successModal');
        if (modal) {
            modal.style.display = 'none';
        }
    }
}

// Initialize the customer panel when the page loads
document.addEventListener('DOMContentLoaded', function() {
    console.log('DOM loaded, initializing CustomerPanel...');
    window.customerPanel = new CustomerPanel();
});

// Fallback initialization
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', function() {
        if (!window.customerPanel) {
            console.log('Fallback: DOM loaded, initializing CustomerPanel...');
            window.customerPanel = new CustomerPanel();
        }
    });
} else {
    console.log('DOM already loaded, initializing CustomerPanel immediately...');
    window.customerPanel = new CustomerPanel();
}

// Add CSS animation for messages
const style = document.createElement('style');
style.textContent = `
    @keyframes slideIn {
        from {
            transform: translateX(100%);
            opacity: 0;
        }
        to {
            transform: translateX(0);
            opacity: 1;
        }
    }
`;
document.head.appendChild(style);
