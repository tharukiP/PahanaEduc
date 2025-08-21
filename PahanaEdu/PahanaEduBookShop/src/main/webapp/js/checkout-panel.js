class CheckoutPanel {
    constructor() {
        this.cart = [];
        this.customerInfo = {};
        this.init();
    }

    init() {
        this.loadCartFromSession();
        this.loadCustomerInfo();
        this.displayOrderSummary();
        this.setupEventListeners();
        this.populateCustomerForm();
    }

    setupEventListeners() {
        document.getElementById('backBtn').addEventListener('click', () => {
            window.location.href = 'customer-panel.html';
        });

        // Billing method change
        document.querySelectorAll('input[name="billingMethod"]').forEach(radio => {
            radio.addEventListener('change', (e) => this.handleBillingMethodChange(e.target.value));
        });

        // Form submission
        document.getElementById('checkoutForm').addEventListener('submit', (e) => this.handlePurchase(e));

        // Input validation
        document.getElementById('telephone').addEventListener('input', (e) => {
            e.target.value = e.target.value.replace(/\D/g, '').substring(0, 10);
        });

        document.getElementById('cardNumber').addEventListener('input', (e) => {
            e.target.value = e.target.value.replace(/\D/g, '').substring(0, 12);
        });

        document.getElementById('cvv').addEventListener('input', (e) => {
            e.target.value = e.target.value.replace(/\D/g, '').substring(0, 3);
        });
    }

    loadCartFromSession() {
        const cartData = sessionStorage.getItem('checkoutCart');
        if (cartData) {
            this.cart = JSON.parse(cartData);
        } else {
            // Redirect back if no cart data
            window.location.href = 'customer-panel.html';
        }
    }

    loadCustomerInfo() {
        const customerData = sessionStorage.getItem('customerInfo');
        if (customerData) {
            this.customerInfo = JSON.parse(customerData);
        }
    }

    displayOrderSummary() {
        const summaryItems = document.getElementById('orderSummaryItems');
        const summaryTotal = document.getElementById('summaryTotal');

        let total = 0;
        summaryItems.innerHTML = '';

        this.cart.forEach(item => {
            const itemTotal = item.price * item.quantity;
            total += itemTotal;

            const summaryItem = document.createElement('div');
            summaryItem.className = 'summary-item';
            summaryItem.innerHTML = `
                <div class="summary-item-name">${item.title}</div>
                <div class="summary-item-details">
                    Quantity: ${item.quantity} × $${item.price.toFixed(2)} = $${itemTotal.toFixed(2)}
                </div>
            `;
            summaryItems.appendChild(summaryItem);
        });

        summaryTotal.textContent = total.toFixed(2);
    }

    populateCustomerForm() {
        if (this.customerInfo.accountNumber) {
            document.getElementById('accountNo').value = this.customerInfo.accountNumber;
        }
        if (this.customerInfo.fullName) {
            document.getElementById('fullName').value = this.customerInfo.fullName;
        }
        if (this.customerInfo.address) {
            document.getElementById('address').value = this.customerInfo.address;
        }
        if (this.customerInfo.telephone) {
            document.getElementById('telephone').value = this.customerInfo.telephone;
        }
    }

    handleBillingMethodChange(method) {
        const cardSection = document.getElementById('cardSection');
        const bankSection = document.getElementById('bankSection');

        // Hide all payment sections
        cardSection.style.display = 'none';
        bankSection.style.display = 'none';

        // Show relevant section
        if (method === 'card') {
            cardSection.style.display = 'block';
            this.setCardFieldsRequired(true);
        } else if (method === 'bank') {
            bankSection.style.display = 'block';
            this.setCardFieldsRequired(false);
        } else {
            this.setCardFieldsRequired(false);
        }
    }

    setCardFieldsRequired(required) {
        const cardFields = ['cardNumber', 'holderName', 'expiryMonth', 'expiryYear', 'cvv'];
        cardFields.forEach(fieldId => {
            const field = document.getElementById(fieldId);
            if (field) {
                field.required = required;
            }
        });
    }

    async handlePurchase(e) {
        e.preventDefault();

        const formData = new FormData(e.target);
        const billingMethod = formData.get('billingMethod');

        // Validate card fields if card payment is selected
        if (billingMethod === 'card') {
            const cardNumber = formData.get('cardNumber');
            const holderName = formData.get('holderName');
            const expiryMonth = formData.get('expiryMonth');
            const expiryYear = formData.get('expiryYear');
            const cvv = formData.get('cvv');

            if (!cardNumber || !holderName || !expiryMonth || !expiryYear || !cvv) {
                alert('Please fill in all card information fields');
                return;
            }

            if (cardNumber.length !== 12) {
                alert('Card number must be 12 digits');
                return;
            }

            if (cvv.length !== 3) {
                alert('CVV must be 3 digits');
                return;
            }
        }

        // Validate telephone
        const telephone = formData.get('telephone');
        if (telephone.length !== 10) {
            alert('Telephone number must be 10 digits');
            return;
        }

        // Prepare order data
        const orderData = {
            accountNumber: formData.get('accountNo'),
            fullName: formData.get('fullName'),
            address: formData.get('address'),
            telephone: telephone,
            billingMethod: this.getBillingMethodText(billingMethod),
            orderSummary: this.generateOrderSummary(),
            cart: this.cart
        };

        // Add card details if card payment
        if (billingMethod === 'card') {
            orderData.cardNumber = formData.get('cardNumber');
            orderData.holderName = formData.get('holderName');
            orderData.expiryMonth = formData.get('expiryMonth');
            orderData.expiryYear = formData.get('expiryYear');
            orderData.cvv = formData.get('cvv');
        }

        try {
            const response = await fetch('CheckoutServlet', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(orderData)
            });

            const result = await response.json();

            if (result.success) {
                // Clear cart from session
                sessionStorage.removeItem('checkoutCart');

                // Show success message with order number
                this.showSuccessModal(result.orderNumber);
            } else {
                alert('Error processing order: ' + result.message);
            }
        } catch (error) {
            console.error('Error processing order:', error);
            alert('Error processing order. Please try again.');
        }
    }

    getBillingMethodText(method) {
        switch (method) {
            case 'card': return 'Paid by Card';
            case 'bank': return 'Bank Transfer';
            case 'cod': return 'Cash On Delivery';
            default: return method;
        }
    }

    generateOrderSummary() {
        let summary = '';
        let total = 0;

        this.cart.forEach(item => {
            const itemTotal = item.price * item.quantity;
            total += itemTotal;
            summary += `${item.title} (Qty: ${item.quantity}) - $${itemTotal.toFixed(2)}; `;
        });

        summary += `Total: $${total.toFixed(2)}`;
        return summary;
    }

    showSuccessModal(orderNumber) {
        // Create and show success modal
        const modal = document.createElement('div');
        modal.className = 'modal';
        modal.style.display = 'block';
        modal.innerHTML = `
            <div class="modal-content">
                <span class="close">&times;</span>
                <h2>Thank You!</h2>
                <p>Successfully Book Purchase!</p>
                <p>Your Order Number: <strong>${orderNumber}</strong></p>
                <button onclick="window.location.href='customer-panel.html'" style="margin-top: 15px; padding: 10px 20px; background: #3498db; color: white; border: none; border-radius: 5px; cursor: pointer;">Continue Shopping</button>
            </div>
        `;

        document.body.appendChild(modal);

        // Close modal functionality
        modal.querySelector('.close').addEventListener('click', () => {
            modal.remove();
            window.location.href = 'customer-panel.html';
        });

        modal.addEventListener('click', (e) => {
            if (e.target === modal) {
                modal.remove();
                window.location.href = 'customer-panel.html';
            }
        });
    }
}

// Initialize checkout panel when page loads
const checkoutPanel = new CheckoutPanel();
