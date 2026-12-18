const statusDiv = document.getElementById('status');
const receiptContainer = document.getElementById('receipt-container');
const productsContainer = document.getElementById('products');
const productCountEl = document.getElementById('product-count');

let loadedProductsMap = {};

const PRODUCT_METADATA = {
    'PROD-101': {
        category: 'Audio',
        description: 'Over-ear Bluetooth headphones with 30-hour battery life.',
        fallbackImage: '/images/headphones.jpg'
    },
    'PROD-102': {
        category: 'Peripherals',
        description: 'Tactile hot-swappable RGB mechanical keyboard.',
        fallbackImage: '/images/keyboard.jpg'
    },
    'PROD-103': {
        category: 'Accessories',
        description: '7-in-1 aluminum adapter with HDMI and PD charging.',
        fallbackImage: '/images/usb-hub.jpg'
    }
};

const DEFAULT_METADATA = {
    category: 'Electronics',
    description: 'High-performance tech accessory backed by a 1-year warranty.',
    fallbackImage: '/images/headphones.jpg'
};

function getProductMetadata(product) {
    if (PRODUCT_METADATA[product.id]) return PRODUCT_METADATA[product.id];

    const name = (product.name || '').toLowerCase();
    if (name.includes('headphone')) return PRODUCT_METADATA['PROD-101'];
    if (name.includes('keyboard')) return PRODUCT_METADATA['PROD-102'];
    if (name.includes('hub') || name.includes('usb')) return PRODUCT_METADATA['PROD-103'];
    return DEFAULT_METADATA;
}

function showStatus(message, type) {
    statusDiv.textContent = message;
    statusDiv.className = `status-banner ${type}`;
    statusDiv.hidden = false;
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

function hideStatus() {
    statusDiv.hidden = true;
}

function renderReceipt({ isSuccess, statusLabel, orderRef, txnReference, providerReference, errorMessage }) {
    hideStatus();

    let savedOrder = {};
    try {
        savedOrder = JSON.parse(sessionStorage.getItem('lastCheckout') || '{}');
    } catch (e) {
        savedOrder = {};
    }

    const itemName = savedOrder.productName || 'TechVault Order Item';
    const amountText = savedOrder.price
        ? `$${Number(savedOrder.price).toFixed(2)} ${savedOrder.currency || 'USD'}`
        : '—';
    const timestamp = new Date().toLocaleString();

    receiptContainer.innerHTML = `
        <div class="receipt-card">
            <div class="receipt-header">
                <div class="receipt-icon ${isSuccess ? 'paid' : 'failed'}">${isSuccess ? '✓' : '✕'}</div>
                <div class="receipt-title">${isSuccess ? 'Payment Receipt' : 'Transaction Summary'}</div>
                <div class="receipt-subtitle">${isSuccess ? 'Thank you for shopping with TechVault' : (errorMessage || 'Your order was not completed')}</div>
            </div>

            <div class="receipt-rows">
                <div class="receipt-row">
                    <span class="receipt-label">Status</span>
                    <span class="receipt-badge ${isSuccess ? 'paid' : 'failed'}">${statusLabel}</span>
                </div>
                <div class="receipt-row">
                    <span class="receipt-label">Order Reference</span>
                    <span class="receipt-value">${orderRef || '—'}</span>
                </div>
                <div class="receipt-row">
                    <span class="receipt-label">Payment Txn ID</span>
                    <span class="receipt-value">${txnReference || savedOrder.txnReference || '—'}</span>
                </div>
                <div class="receipt-row">
                    <span class="receipt-label">PayPal Order ID</span>
                    <span class="receipt-value">${providerReference || savedOrder.providerReference || '—'}</span>
                </div>
                <div class="receipt-row">
                    <span class="receipt-label">Item Purchased</span>
                    <span class="receipt-value">${itemName}</span>
                </div>
                <div class="receipt-row">
                    <span class="receipt-label">Payment Method</span>
                    <span class="receipt-value">PayPal</span>
                </div>
                <div class="receipt-row">
                    <span class="receipt-label">Date & Time</span>
                    <span class="receipt-value">${timestamp}</span>
                </div>
            </div>

            <div class="receipt-total">
                <span>${isSuccess ? 'Total Paid' : 'Order Total'}</span>
                <span>${amountText}</span>
            </div>

            <div class="receipt-actions">
                <button type="button" class="btn-secondary" onclick="window.print()">Print Receipt</button>
                <button type="button" class="btn-primary-dark" id="btn-close-receipt">Continue Shopping</button>
            </div>
        </div>
    `;

    receiptContainer.hidden = false;
    document.getElementById('btn-close-receipt').addEventListener('click', () => {
        receiptContainer.hidden = true;
    });
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

async function handleRedirectCallback() {
    const params = new URLSearchParams(window.location.search);
    const step = params.get('step');
    const txnReference = params.get('txnReference');
    const orderRef = params.get('orderRef');

    if (!step || !orderRef) return;

    window.history.replaceState({}, document.title, '/index.html');

    try {
        if (step === 'return') {
            showStatus('Completing your PayPal payment...', 'info');
            const res = await fetch('/api/orders/complete', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    merchantTransactionReference: orderRef,
                    txnReference
                })
            });
            const data = await res.json();
            const isPaid = res.ok && data.orderStatus === 'PAID';

            renderReceipt({
                isSuccess: isPaid,
                statusLabel: data.orderStatus || 'FAILED',
                orderRef: data.merchantTransactionReference || orderRef,
                txnReference: data.txnReference || txnReference,
                providerReference: data.providerReference,
                errorMessage: data.errorMessage
            });
        } else if (step === 'cancel') {
            const res = await fetch(`/api/orders/${encodeURIComponent(orderRef)}/cancel`, {
                method: 'POST'
            });
            const data = await res.json();

            renderReceipt({
                isSuccess: false,
                statusLabel: data.orderStatus || 'CANCELLED',
                orderRef: data.merchantTransactionReference || orderRef,
                txnReference,
                errorMessage: 'Payment was cancelled by the user on PayPal.'
            });
        }
    } catch (err) {
        renderReceipt({
            isSuccess: false,
            statusLabel: 'ERROR',
            orderRef,
            txnReference,
            errorMessage: `Network error while processing order: ${err.message}`
        });
    }
}

async function loadProducts() {
    try {
        const res = await fetch('/api/products');
        if (!res.ok) throw new Error('Failed to fetch products');

        const products = await res.json();
        productCountEl.textContent = `${products.length} items available`;

        if (!products.length) {
            productsContainer.textContent = 'No products available.';
            return;
        }

        loadedProductsMap = {};
        products.forEach(p => {
            loadedProductsMap[p.id] = p;
        });

        productsContainer.innerHTML = products.map(p => {
            const meta = getProductMetadata(p);
            const imgSrc = p.imageUrl || meta.fallbackImage;
            const placeholder = `https://placehold.co/600x400/e2e8f0/1e293b?text=${encodeURIComponent(p.name)}`;

            return `
                <article class="card">
                    <div class="image-wrapper">
                        <span class="stock-badge">In Stock</span>
                        <img src="${imgSrc}" alt="${p.name}" loading="lazy" onerror="this.onerror=null;this.src='${placeholder}';">
                    </div>
                    <div class="card-body">
                        <div class="product-category">${p.category || meta.category}</div>
                        <h3 class="product-name">${p.name}</h3>
                        <p class="product-desc">${p.description || meta.description}</p>
                        <div class="card-footer">
                            <div class="product-price">$${Number(p.price).toFixed(2)} <small>${p.currency}</small></div>
                            <button class="btn-paypal" data-product-id="${p.id}">Buy with PayPal</button>
                        </div>
                    </div>
                </article>
            `;
        }).join('');

        productsContainer.querySelectorAll('.btn-paypal').forEach(btn => {
            btn.addEventListener('click', () => buyProduct(btn.dataset.productId, btn));
        });
    } catch (err) {
        productsContainer.textContent = `Error loading products: ${err.message}`;
    }
}

async function buyProduct(productId, button) {
    button.disabled = true;
    const originalText = button.textContent;
    button.textContent = 'Redirecting...';
    receiptContainer.hidden = true;
    showStatus('Initiating secure PayPal checkout...', 'info');

    const selectedProduct = loadedProductsMap[productId] || {};

    try {
        const res = await fetch('/api/orders/checkout', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ productId, userId: 'user123' })
        });
        const data = await res.json();

        if (res.ok && data.redirectUrl) {
            sessionStorage.setItem('lastCheckout', JSON.stringify({
                productId,
                productName: selectedProduct.name,
                price: selectedProduct.price,
                currency: selectedProduct.currency,
                txnReference: data.txnReference,
                providerReference: data.providerReference
            }));
            window.location.href = data.redirectUrl;
        } else {
            showStatus(`Checkout error: ${data.errorMessage || 'Unable to start payment'}`, 'error');
            button.disabled = false;
            button.textContent = originalText;
        }
    } catch (err) {
        showStatus(`Network error: ${err.message}`, 'error');
        button.disabled = false;
        button.textContent = originalText;
    }
}

document.addEventListener('DOMContentLoaded', () => {
    handleRedirectCallback();
    loadProducts();
});