// Tunisia Agricultural Export AI - Dashboard Script

const ICONS = {
    OLIVE_OIL: '🫒',
    DATES: '🌴',
    CITRUS_FRUITS: '🍊',
    WHEAT: '🌾',
    TOMATOES: '🍅',
    PEPPERS: '🌶️'
};

const COLORS = {
    orange: '#f59e0b',
    blue: '#3b82f6',
    green: '#10b981',
    purple: '#8b5cf6',
    red: '#ef4444',
    cyan: '#06b6d4',
    pink: '#ec4899',
    lime: '#84cc16'
};

let charts = {};

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    setupNavigation();
    loadAllData();
});

// Navigation
function setupNavigation() {
    const navItems = document.querySelectorAll('.nav-item');
    navItems.forEach(item => {
        item.addEventListener('click', () => {
            const section = item.dataset.section;
            showSection(section);
            
            navItems.forEach(n => n.classList.remove('active'));
            item.classList.add('active');
        });
    });
}

function showSection(sectionId) {
    document.querySelectorAll('.section').forEach(s => s.classList.remove('active'));
    document.getElementById(sectionId).classList.add('active');
    
    // Load section-specific data
    switch(sectionId) {
        case 'predictions':
            loadDetailedPredictions();
            break;
        case 'analytics':
            loadAnalytics();
            break;
        case 'exports':
            loadFilteredExports();
            break;
        case 'forecast':
            loadForecast();
            break;
        case 'models':
            loadModelsInfo();
            break;
        case 'products':
            loadProductList();
            break;
        case 'overview':
            loadQuickPredictions();
            break;
    }
}

function toggleSidebar() {
    document.getElementById('sidebar').classList.toggle('open');
}

// Load All Data
async function loadAllData() {
    try {
        await Promise.all([
            loadStatus(),
            loadStatistics(),
            loadQuickPredictions(),
            loadOverviewChart(),
            loadDistributionChart()
        ]);
    } catch (error) {
        console.error('Error loading data:', error);
    }
}

function refreshAll() {
    loadAllData();
}

// API Calls
async function fetchAPI(endpoint) {
    const response = await fetch(endpoint);
    return response.json();
}

// Status
async function loadStatus() {
    const data = await fetchAPI('/api/status');
    document.getElementById('totalRecords').textContent = data.dataRecords.toLocaleString();
    document.getElementById('modelCount').textContent = data.trainedProducts;
    
    const statusBadge = document.getElementById('systemStatus');
    if (data.modelsLoaded) {
        statusBadge.innerHTML = '<span class="status-dot"></span><span>System Ready</span>';
    } else {
        statusBadge.innerHTML = '<span class="status-dot" style="background:#f59e0b"></span><span>Loading...</span>';
    }
}

// Statistics
async function loadStatistics() {
    const data = await fetchAPI('/api/statistics');
    document.getElementById('avgPrice').textContent = '$' + Math.round(data.averagePrice).toLocaleString();
    
    // Count unique countries from product stats
    const countries = new Set();
    if (data.productStatistics) {
        // We'll estimate from exports
        document.getElementById('countryCount').textContent = '10+';
    }
}

// Quick Predictions
async function loadQuickPredictions() {
    const predictions = await fetchAPI('/api/predictions');
    const container = document.getElementById('quickPredictions');
    
    if (!predictions.length) {
        container.innerHTML = '<p style="padding:2rem;color:var(--text-secondary)">No predictions available</p>';
        return;
    }
    
    container.innerHTML = predictions.map(p => `
        <div class="prediction-card">
            <div class="prediction-icon">${ICONS[p.product] || '📦'}</div>
            <div class="prediction-info">
                <div class="prediction-name">${p.productName}</div>
                <div class="prediction-prices">
                    <div class="price-block">
                        <div class="price-label">Current</div>
                        <div class="price-value">$${p.currentPrice.toLocaleString()}</div>
                    </div>
                    <div class="price-block">
                        <div class="price-label">Predicted</div>
                        <div class="price-value" style="color:var(--accent)">$${Math.round(p.predictedPrice).toLocaleString()}</div>
                    </div>
                </div>
                <div class="confidence-bar">
                    <div class="confidence-fill" style="width:${p.confidence}%"></div>
                </div>
            </div>
            <div class="prediction-change ${p.change >= 0 ? 'change-up' : 'change-down'}">
                ${p.change >= 0 ? '↑' : '↓'} ${Math.abs(p.changePercent).toFixed(1)}%
            </div>
        </div>
    `).join('');
}

// Detailed Predictions
async function loadDetailedPredictions() {
    const predictions = await fetchAPI('/api/predictions');
    const container = document.getElementById('detailedPredictions');
    
    container.innerHTML = predictions.map(p => `
        <div class="detailed-prediction-card">
            <div class="detailed-header">
                <div class="detailed-icon">${p.emoji || ICONS[p.product] || '📦'}</div>
                <div>
                    <div class="detailed-title">${p.productName}</div>
                    <div class="detailed-subtitle">AI Price Prediction ${p.type === 'custom' ? '(Custom Product)' : ''}</div>
                </div>
            </div>
            <div class="price-comparison">
                <div class="price-box">
                    <div class="price-box-label">Current Price</div>
                    <div class="price-box-value current">$${Math.round(p.currentPrice).toLocaleString()}</div>
                </div>
                <div class="price-box">
                    <div class="price-box-label">Predicted Price</div>
                    <div class="price-box-value predicted">$${Math.round(p.predictedPrice).toLocaleString()}</div>
                </div>
                <div class="price-box">
                    <div class="price-box-label">Change</div>
                    <div class="price-box-value ${p.change >= 0 ? 'change-positive' : 'change-negative'}">
                        ${p.change >= 0 ? '+' : ''}${p.changePercent.toFixed(1)}%
                    </div>
                </div>
            </div>
            <div style="margin-bottom:0.5rem;font-size:0.85rem;color:var(--text-secondary)">
                Model Confidence: ${Math.round(p.confidence)}%
            </div>
            <div class="confidence-bar">
                <div class="confidence-fill" style="width:${Math.round(p.confidence)}%"></div>
            </div>
            <div style="margin-top:1rem;font-size:0.8rem;color:var(--text-muted)">
                Prediction Date: ${p.predictionDate} • Status: ${p.status}
            </div>
        </div>
    `).join('');
}

// Charts
async function loadOverviewChart() {
    const product = document.getElementById('overviewChartProduct').value;
    const data = await fetchAPI(`/api/charts?type=timeseries&product=${product}`);
    
    const ctx = document.getElementById('overviewChart').getContext('2d');
    if (charts.overview) charts.overview.destroy();
    
    charts.overview = new Chart(ctx, {
        type: 'line',
        data: {
            labels: data.labels,
            datasets: [{
                label: 'Price ($/ton)',
                data: data.prices,
                borderColor: COLORS.orange,
                backgroundColor: 'rgba(245,158,11,0.1)',
                fill: true,
                tension: 0.4,
                pointRadius: 0,
                pointHoverRadius: 6
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false }
            },
            scales: {
                x: {
                    ticks: { color: '#9ca3af', maxTicksLimit: 8 },
                    grid: { color: 'rgba(255,255,255,0.05)' }
                },
                y: {
                    ticks: { color: '#9ca3af' },
                    grid: { color: 'rgba(255,255,255,0.05)' }
                }
            }
        }
    });
}

async function loadDistributionChart() {
    const data = await fetchAPI('/api/charts?type=distribution&product=OLIVE_OIL');
    
    const ctx = document.getElementById('distributionChart').getContext('2d');
    if (charts.distribution) charts.distribution.destroy();
    
    charts.distribution = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: data.labels,
            datasets: [{
                data: data.values,
                backgroundColor: Object.values(COLORS)
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'right',
                    labels: { color: '#9ca3af', padding: 15 }
                }
            }
        }
    });
}

// Forecast
// Update forecast product dropdown
async function updateForecastProductDropdown() {
    const products = await fetchAPI('/api/manage/products');
    const select = document.getElementById('forecastProduct');
    if (!select) return;
    
    const currentValue = select.value;
    select.innerHTML = products
        .filter(p => p.modelTrained || p.type === 'builtin')
        .map(p => `<option value="${p.id}">${p.emoji || ''} ${p.displayName}</option>`)
        .join('');
    
    // Restore selection if still valid
    if (products.some(p => p.id === currentValue)) {
        select.value = currentValue;
    }
}

async function loadForecast() {
    // Update dropdown first
    await updateForecastProductDropdown();
    
    const product = document.getElementById('forecastProduct').value;
    const data = await fetchAPI(`/api/forecast?product=${product}&months=6`);
    
    const ctx = document.getElementById('forecastChart').getContext('2d');
    if (charts.forecast) charts.forecast.destroy();
    
    const forecastData = data.forecast || [];
    
    charts.forecast = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: forecastData.map(f => f.date),
            datasets: [{
                label: 'Predicted Price ($/ton)',
                data: forecastData.map(f => f.price),
                backgroundColor: forecastData.map((_, i) => `rgba(245,158,11,${0.4 + i * 0.1})`),
                borderColor: COLORS.orange,
                borderWidth: 2,
                borderRadius: 8
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { labels: { color: '#9ca3af' } }
            },
            scales: {
                x: {
                    ticks: { color: '#9ca3af' },
                    grid: { color: 'rgba(255,255,255,0.05)' }
                },
                y: {
                    ticks: { color: '#9ca3af' },
                    grid: { color: 'rgba(255,255,255,0.05)' }
                }
            }
        }
    });
    
    // Forecast details
    const detailsContainer = document.getElementById('forecastDetails');
    detailsContainer.innerHTML = forecastData.map(f => `
        <div class="forecast-month">
            <div class="forecast-date">${f.date}</div>
            <div class="forecast-price">$${Math.round(f.price).toLocaleString()}</div>
            <div class="forecast-confidence">Confidence: ${f.confidence}%</div>
        </div>
    `).join('');
}

// Exports Table
async function loadFilteredExports() {
    const product = document.getElementById('filterProduct').value;
    const limit = document.getElementById('filterLimit').value;
    
    let url = `/api/exports?limit=${limit}`;
    if (product) url += `&product=${product}`;
    
    const data = await fetchAPI(url);
    const tbody = document.getElementById('exportsBody');
    
    tbody.innerHTML = data.data.map(e => `
        <tr>
            <td>${e.date}</td>
            <td>${ICONS[e.product] || ''} ${e.productName}</td>
            <td>$${e.price.toLocaleString()}</td>
            <td>${e.volume}t</td>
            <td>${e.country}</td>
            <td><span class="indicator indicator-${e.indicator}">${e.indicator}</span></td>
        </tr>
    `).join('');
    
    document.getElementById('tableInfo').textContent = 
        `Showing ${data.returned} of ${data.total} records`;
}

// Analytics
async function loadAnalytics() {
    const stats = await fetchAPI('/api/statistics');
    const container = document.getElementById('analyticsContent');
    
    const productStats = stats.productStatistics || [];
    
    container.innerHTML = `
        <div class="analytics-card">
            <h4>📊 Overall Statistics</h4>
            <div class="product-stat-row">
                <span>Total Records</span>
                <span class="product-stat-value">${stats.totalRecords.toLocaleString()}</span>
            </div>
            <div class="product-stat-row">
                <span>Average Price</span>
                <span class="product-stat-value">$${Math.round(stats.averagePrice).toLocaleString()}</span>
            </div>
            <div class="product-stat-row">
                <span>Min Price</span>
                <span class="product-stat-value">$${stats.minPrice.toLocaleString()}</span>
            </div>
            <div class="product-stat-row">
                <span>Max Price</span>
                <span class="product-stat-value">$${stats.maxPrice.toLocaleString()}</span>
            </div>
            <div class="product-stat-row">
                <span>Date Range</span>
                <span class="product-stat-value">${stats.startDate} → ${stats.endDate}</span>
            </div>
        </div>
        <div class="analytics-card">
            <h4>🌾 Product Statistics</h4>
            ${productStats.map(p => `
                <div class="product-stat-row">
                    <span class="product-stat-name">${p.emoji || ICONS[p.product] || ''} ${p.displayName}</span>
                    <span class="product-stat-value">$${Math.round(p.avgPrice).toLocaleString()} avg</span>
                </div>
            `).join('')}
        </div>
        <div class="analytics-card">
            <h4>📈 Record Distribution</h4>
            ${productStats.map(p => `
                <div class="product-stat-row">
                    <span class="product-stat-name">${p.emoji || ICONS[p.product] || ''} ${p.displayName}</span>
                    <span class="product-stat-value">${p.recordCount} records</span>
                </div>
            `).join('')}
        </div>
        <div class="analytics-card">
            <h4>💰 Price Ranges</h4>
            ${productStats.map(p => `
                <div class="product-stat-row">
                    <span class="product-stat-name">${p.emoji || ICONS[p.product] || ''} ${p.displayName}</span>
                    <span class="product-stat-value">$${p.minPrice} - $${p.maxPrice}</span>
                </div>
            `).join('')}
        </div>
    `;
}

// Models Info
async function loadModelsInfo() {
    const training = await fetchAPI('/api/training');
    const container = document.getElementById('modelsContent');
    
    const accuracy = training.accuracy || {};
    const products = Object.keys(accuracy);
    
    container.innerHTML = `
        <div class="model-card">
            <div class="model-header">
                <span class="model-name">🧠 Training Overview</span>
                <span class="model-status">${training.trained ? 'Trained' : 'Pending'}</span>
            </div>
            <div class="model-metrics">
                <div class="metric-box">
                    <div class="metric-label">Training Date</div>
                    <div class="metric-value" style="font-size:0.9rem">${training.trainingDate}</div>
                </div>
                <div class="metric-box">
                    <div class="metric-label">Total Records</div>
                    <div class="metric-value">${training.totalRecords}</div>
                </div>
                <div class="metric-box">
                    <div class="metric-label">Models Trained</div>
                    <div class="metric-value">${training.modelCount}</div>
                </div>
                <div class="metric-box">
                    <div class="metric-label">Algorithm</div>
                    <div class="metric-value" style="font-size:0.9rem">WMA + Trend</div>
                </div>
            </div>
        </div>
        <div class="model-card">
            <div class="model-header">
                <span class="model-name">📊 Model Accuracy (R²)</span>
            </div>
            ${products.map(p => `
                <div style="margin-bottom:1.2rem">
                    <div style="display:flex;justify-content:space-between;margin-bottom:0.4rem">
                        <span>${ICONS[p] || ''} ${p}</span>
                        <span style="color:var(--accent);font-weight:600">${(accuracy[p] * 100).toFixed(1)}%</span>
                    </div>
                    <div class="confidence-bar">
                        <div class="confidence-fill" style="width:${accuracy[p] * 100}%"></div>
                    </div>
                </div>
            `).join('')}
        </div>
    `;
}

// Export Data
function exportData() {
    window.open('/api/exports?limit=1000', '_blank');
}

// API Testing
async function testEndpoint(endpoint) {
    try {
        const response = await fetch(endpoint);
        const data = await response.json();
        
        document.getElementById('apiResponseCard').style.display = 'block';
        document.getElementById('apiResponse').textContent = JSON.stringify(data, null, 2);
        
        // Scroll to response
        document.getElementById('apiResponseCard').scrollIntoView({ behavior: 'smooth' });
    } catch (error) {
        document.getElementById('apiResponse').textContent = 'Error: ' + error.message;
    }
}

function closeApiResponse() {
    document.getElementById('apiResponseCard').style.display = 'none';
}

// ========== REPORT GENERATION ==========

let currentReport = null;

async function generateReport() {
    const reportType = document.getElementById('reportType').value;
    const product = document.getElementById('reportProduct').value;
    
    const btn = document.getElementById('generateBtn');
    btn.classList.add('generating');
    btn.textContent = '⏳ Generating...';
    
    try {
        const response = await fetch(`/api/report?type=${reportType}&product=${product}`);
        const data = await response.json();
        
        displayReport(data);
        currentReport = data;
    } catch (error) {
        console.error('Error generating report:', error);
        alert('Error generating report. Please try again.');
    } finally {
        btn.classList.remove('generating');
        btn.textContent = '✨ Generate AI Report';
    }
}

function generateQuickReport(type) {
    document.getElementById('reportType').value = type;
    document.getElementById('reportProduct').value = 'all';
    generateReport();
}

function displayReport(data) {
    const display = document.getElementById('reportDisplay');
    const title = document.getElementById('reportTitle');
    const meta = document.getElementById('reportMeta');
    const content = document.getElementById('reportContent');
    
    title.textContent = data.title || '📄 Market Intelligence Report';
    
    meta.innerHTML = `
        <span>📅 ${data.generatedAt || new Date().toLocaleString()}</span>
        <span>📊 Type: ${data.reportType || 'Market Summary'}</span>
        <span>🤖 Model: ${data.model || 'AI Analysis Engine'}</span>
    `;
    
    content.innerHTML = data.content || '<p>No content generated.</p>';
    
    display.style.display = 'block';
    display.scrollIntoView({ behavior: 'smooth' });
}

function copyReport() {
    if (!currentReport) return;
    
    const textContent = document.getElementById('reportContent').innerText;
    navigator.clipboard.writeText(textContent).then(() => {
        alert('Report copied to clipboard!');
    });
}

function downloadReport() {
    if (!currentReport) return;
    
    const content = `
${currentReport.title || 'Market Intelligence Report'}
Generated: ${currentReport.generatedAt || new Date().toLocaleString()}
Type: ${currentReport.reportType || 'Market Summary'}

${document.getElementById('reportContent').innerText}
    `.trim();
    
    const blob = new Blob([content], { type: 'text/plain' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `report_${Date.now()}.txt`;
    a.click();
    URL.revokeObjectURL(url);
}

// ========== PRODUCT MANAGEMENT ==========

let currentDatasetProduct = null;

// Load product list
async function loadProductList() {
    const container = document.getElementById('productsList');
    container.innerHTML = '<div class="loading-spinner"></div>';
    
    try {
        const response = await fetch('/api/manage/products');
        
        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(`HTTP ${response.status}: ${errorText.substring(0, 100)}`);
        }
        
        const products = await response.json();
        
        if (!Array.isArray(products)) {
            throw new Error('Invalid response format');
        }
        
        document.getElementById('productCountBadge').textContent = 
            `${products.length} Products`;
        
        if (products.length === 0) {
            container.innerHTML = `
                <div class="empty-products">
                    <div class="empty-products-icon">📦</div>
                    <h4>No Products Yet</h4>
                    <p>Add your first product using the form above</p>
                </div>
            `;
            return;
        }
        
        container.innerHTML = products.map(p => renderProductCard(p)).join('');
    } catch (error) {
        console.error('Error loading products:', error);
        container.innerHTML = `
            <div class="empty-products">
                <div class="empty-products-icon">⚠️</div>
                <h4>Error Loading Products</h4>
                <p>${error.message}</p>
                <button class="btn btn-primary" onclick="loadProductList()" style="margin-top: 1rem;">
                    🔄 Retry
                </button>
            </div>
        `;
    }
}

function renderProductCard(p) {
    const isCustom = p.type === 'custom';
    const currentPrice = p.currentPrice || p.predictedPrice || 0;
    const predictedPrice = p.predictedPrice || 0;
    const change = predictedPrice && currentPrice ? 
        ((predictedPrice - currentPrice) / currentPrice * 100).toFixed(1) : 0;
    
    return `
        <div class="product-card ${p.type}">
            <div class="product-card-header">
                <div class="product-info">
                    <div class="product-emoji">${p.emoji || '📦'}</div>
                    <div class="product-names">
                        <div class="product-name">${p.name}</div>
                        <div class="product-french-name">${p.displayName}</div>
                    </div>
                </div>
                <span class="product-type-badge ${p.type}">${p.type}</span>
            </div>
            
            <div class="product-stats">
                <div class="product-stat">
                    <span class="product-stat-label">Current Price</span>
                    <span class="product-stat-value">$${Math.round(currentPrice).toLocaleString()}</span>
                </div>
                <div class="product-stat">
                    <span class="product-stat-label">Predicted</span>
                    <span class="product-stat-value ${change > 0 ? 'positive' : change < 0 ? 'negative' : ''}">
                        ${predictedPrice ? '$' + Math.round(predictedPrice).toLocaleString() : 'N/A'}
                    </span>
                </div>
                <div class="product-stat">
                    <span class="product-stat-label">Records</span>
                    <span class="product-stat-value">${p.datasetRecords || 0}</span>
                </div>
                <div class="product-stat">
                    <span class="product-stat-label">Accuracy</span>
                    <span class="product-stat-value">
                        ${p.accuracy ? (p.accuracy * 100).toFixed(1) + '%' : 'N/A'}
                    </span>
                </div>
            </div>
            
            <div class="product-status">
                <span class="status-tag ${p.hasDataset ? 'has-data' : 'no-data'}">
                    ${p.hasDataset ? '✓ Has Data' : '✗ No Data'}
                </span>
                <span class="status-tag ${p.modelTrained ? 'trained' : 'not-trained'}">
                    ${p.modelTrained ? '🧠 Trained' : '⏳ Not Trained'}
                </span>
            </div>
            
            <div class="product-actions">
                ${p.hasDataset ? `
                    <button class="btn btn-small btn-info" onclick="viewDataset('${p.id}', '${p.displayName}')">
                        📋 View Data
                    </button>
                ` : ''}
                ${isCustom ? `
                    <button class="btn btn-small btn-success" onclick="openDatasetModal('${p.id}', '${p.displayName}')">
                        📊 Add Data
                    </button>
                    ${p.hasDataset && p.datasetRecords >= 3 ? `
                        <button class="btn btn-small btn-primary" onclick="retrainProduct('${p.id}')">
                            🧠 Train
                        </button>
                    ` : ''}
                    ${p.hasDataset ? `
                        <button class="btn btn-small btn-danger" onclick="confirmDeleteDataset('${p.id}', '${p.displayName}')">
                            🗑️ Data
                        </button>
                    ` : ''}
                    <button class="btn btn-small btn-danger" onclick="confirmDeleteProduct('${p.id}', '${p.displayName}')">
                        ✕
                    </button>
                ` : ''}
            </div>
        </div>
    `;
}

// Add new product
async function addProduct(event) {
    event.preventDefault();
    
    const name = document.getElementById('productName').value.trim();
    const frenchName = document.getElementById('productFrenchName').value.trim() || name;
    const code = document.getElementById('productCode').value.trim() || name.substring(0, 2).toUpperCase();
    const basePrice = document.getElementById('productBasePrice').value || 1000;
    const emoji = document.getElementById('productEmoji').value.trim() || '📦';
    
    if (!name) {
        showNotification('Please enter a product name', 'error');
        return;
    }
    
    try {
        const response = await fetch('/api/manage/products', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: `name=${encodeURIComponent(name)}&frenchName=${encodeURIComponent(frenchName)}&code=${encodeURIComponent(code)}&basePrice=${basePrice}&emoji=${encodeURIComponent(emoji)}`
        });
        
        const result = await response.json();
        
        if (result.error) {
            showNotification(result.message, 'error');
            return;
        }
        
        showNotification(`Product "${name}" added successfully!`, 'success');
        
        // Clear form
        document.getElementById('addProductForm').reset();
        
        // Reload product list
        loadProductList();
        
    } catch (error) {
        showNotification('Error adding product: ' + error.message, 'error');
    }
}

// Delete product
async function confirmDeleteProduct(productId, productName) {
    const deleteData = confirm(`Delete product "${productName}"?\n\nDo you also want to delete its dataset?\nClick OK to delete product AND data\nClick Cancel to keep the data`);
    
    if (!confirm(`Are you sure you want to delete "${productName}"?`)) {
        return;
    }
    
    try {
        const response = await fetch(`/api/manage/products?id=${productId}&deleteDataset=${deleteData}`, {
            method: 'DELETE'
        });
        
        const result = await response.json();
        
        if (result.success) {
            showNotification(`Product "${productName}" deleted`, 'success');
            loadProductList();
        } else {
            showNotification(result.message, 'error');
        }
    } catch (error) {
        showNotification('Error deleting product: ' + error.message, 'error');
    }
}

// Dataset Modal
function openDatasetModal(productId, productName) {
    currentDatasetProduct = productId;
    document.getElementById('datasetProductName').textContent = productName;
    document.getElementById('datasetInput').value = '';
    document.getElementById('csvFileInput').value = '';
    document.getElementById('datasetModal').style.display = 'flex';
}

function closeDatasetModal() {
    document.getElementById('datasetModal').style.display = 'none';
    document.getElementById('csvFileInput').value = '';
    currentDatasetProduct = null;
}

// Handle file upload
function handleFileUpload(event) {
    const file = event.target.files[0];
    if (!file) return;
    
    const reader = new FileReader();
    reader.onload = function(e) {
        const csvContent = e.target.result;
        document.getElementById('datasetInput').value = csvContent;
        showNotification(`File "${file.name}" loaded! (${file.size} bytes)`, 'success');
    };
    reader.onerror = function() {
        showNotification('Error reading file', 'error');
    };
    reader.readAsText(file);
}

// Upload dataset
async function uploadDataset() {
    if (!currentDatasetProduct) return;
    
    const csvData = document.getElementById('datasetInput').value.trim();
    
    if (!csvData) {
        showNotification('Please upload a CSV file or paste CSV data', 'error');
        return;
    }
    
    const btn = event.target;
    const originalText = btn.textContent;
    btn.disabled = true;
    btn.textContent = '⏳ Uploading...';
    
    try {
        const response = await fetch(`/api/manage/dataset?id=${currentDatasetProduct}`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: `csvData=${encodeURIComponent(csvData)}`
        });
        
        if (!response.ok) {
            const errorText = await response.text();
            try {
                const errorJson = JSON.parse(errorText);
                throw new Error(errorJson.message || 'Upload failed');
            } catch {
                throw new Error(`Server error: ${response.status}`);
            }
        }
        
        const result = await response.json();
        
        if (result.success || result.recordsAdded > 0) {
            showNotification(`✅ Added ${result.recordsAdded} records. Model ${result.modelTrained ? 'trained successfully!' : 'pending'}`, 'success');
            if (result.predictedPrice) {
                showNotification(`Predicted Price: $${Math.round(result.predictedPrice).toLocaleString()} | Accuracy: ${Math.round(result.accuracy * 100)}%`, 'info');
            }
            closeDatasetModal();
            loadProductList();
        } else {
            showNotification(result.message || 'Failed to upload dataset', 'error');
        }
    } catch (error) {
        console.error('Upload error:', error);
        showNotification('Error uploading dataset: ' + error.message, 'error');
    } finally {
        btn.disabled = false;
        btn.textContent = originalText;
    }
}

// View dataset
async function viewDataset(productId, productName) {
    document.getElementById('viewDatasetProductName').textContent = productName;
    document.getElementById('viewDatasetModal').style.display = 'flex';
    
    const tbody = document.getElementById('datasetTableBody');
    tbody.innerHTML = '<tr><td colspan="5" style="text-align:center;">Loading...</td></tr>';
    
    try {
        const data = await fetchAPI(`/api/manage/dataset?id=${productId}`);
        
        if (!data.data || data.data.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" style="text-align:center;">No data available</td></tr>';
            return;
        }
        
        tbody.innerHTML = data.data.map(r => `
            <tr>
                <td>${r.date}</td>
                <td>$${r.price.toLocaleString()}</td>
                <td>${r.volume}t</td>
                <td>${r.destination}</td>
                <td><span class="indicator indicator-${r.indicator}">${r.indicator}</span></td>
            </tr>
        `).join('');
        
    } catch (error) {
        tbody.innerHTML = `<tr><td colspan="5" style="text-align:center;color:var(--danger);">Error: ${error.message}</td></tr>`;
    }
}

function closeViewDatasetModal() {
    document.getElementById('viewDatasetModal').style.display = 'none';
}

// Delete dataset
async function confirmDeleteDataset(productId, productName) {
    if (!confirm(`Delete dataset for "${productName}"? This will remove all data records and the trained model.`)) {
        return;
    }
    
    try {
        const response = await fetch(`/api/manage/dataset?id=${productId}`, {
            method: 'DELETE'
        });
        
        const result = await response.json();
        
        if (result.success) {
            showNotification(`Dataset for "${productName}" deleted`, 'success');
            loadProductList();
        } else {
            showNotification(result.message, 'error');
        }
    } catch (error) {
        showNotification('Error deleting dataset: ' + error.message, 'error');
    }
}

// Retrain product
async function retrainProduct(productId) {
    try {
        const response = await fetch(`/api/manage/train?id=${productId}`, {
            method: 'POST'
        });
        
        const result = await response.json();
        
        if (result.success) {
            showNotification(`Model trained! Predicted: $${Math.round(result.predictedPrice).toLocaleString()}`, 'success');
            loadProductList();
        } else {
            showNotification(result.message || 'Training failed', 'error');
        }
    } catch (error) {
        showNotification('Error training model: ' + error.message, 'error');
    }
}

// Retrain all models
async function retrainAllModels() {
    showNotification('Retraining all models...', 'info');
    
    try {
        const response = await fetch('/api/manage/train', {
            method: 'POST'
        });
        
        const result = await response.json();
        
        if (result.success) {
            showNotification(`Retrained ${result.builtinModelsTrained} built-in + ${result.customModelsTrained} custom models`, 'success');
            loadProductList();
        } else {
            showNotification('Training failed', 'error');
        }
    } catch (error) {
        showNotification('Error retraining models: ' + error.message, 'error');
    }
}

// Notification system
function showNotification(message, type = 'info') {
    // Remove existing notifications
    document.querySelectorAll('.notification').forEach(n => n.remove());
    
    const notification = document.createElement('div');
    notification.className = `notification ${type}`;
    notification.textContent = message;
    document.body.appendChild(notification);
    
    // Auto remove after 4 seconds
    setTimeout(() => {
        notification.remove();
    }, 4000);
}

// Close modals on outside click
document.addEventListener('click', (e) => {
    if (e.target.classList.contains('modal')) {
        e.target.style.display = 'none';
    }
});

// Close modals on Escape key
document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') {
        document.querySelectorAll('.modal').forEach(m => m.style.display = 'none');
    }
});

