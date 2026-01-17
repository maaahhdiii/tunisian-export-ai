"""
Unified Product Data API
Combines data scraping, cleaning, and export for Java integration

Endpoints:
- POST /api/scrape      - Scrape product data from FAOSTAT/Comtrade
- POST /api/clean       - Clean raw data and calculate price per kg
- POST /api/export      - Export cleaned data for Java app
- GET  /api/products    - List available products
- GET  /api/status      - API health check
"""

from flask import Flask, request, jsonify, send_file
from flask_cors import CORS
import pandas as pd
import numpy as np
import requests
import os
import io
from datetime import datetime
import json

app = Flask(__name__)
CORS(app)

# Configuration
OUTPUT_DIR = os.path.join(os.path.dirname(__file__), 'output')
os.makedirs(OUTPUT_DIR, exist_ok=True)

# UN Comtrade API key
COMTRADE_KEY = "efe1874d81a54d8bb4f353e190b67d39"

# Product codes for both APIs
PRODUCT_CODES = {
    'olive oil': {'hs': '1509', 'fao_code': '257', 'java_type': 'OLIVE_OIL'},
    'dates': {'hs': '0804', 'fao_code': '577', 'java_type': 'DATES'},
    'tomatoes': {'hs': '0702', 'fao_code': '388', 'java_type': 'TOMATOES'},
    'oranges': {'hs': '0805', 'fao_code': '512', 'java_type': 'CITRUS_FRUITS'},
    'citrus fruits': {'hs': '0805', 'fao_code': '512', 'java_type': 'CITRUS_FRUITS'},
    'almonds': {'hs': '0802', 'fao_code': '221', 'java_type': 'ALMONDS'},
    'wheat': {'hs': '1001', 'fao_code': '15', 'java_type': 'WHEAT'},
    'peppers': {'hs': '0709', 'fao_code': '394', 'java_type': 'PEPPERS'},
    'grapes': {'hs': '0806', 'fao_code': '560', 'java_type': 'GRAPES'},
}

# Tunisia codes
TUNISIA_ISO = 'TN'
TUNISIA_CODE = '788'

# ============== SCRAPER FUNCTIONS ==============

def scrape_comtrade(product_name, start_year, end_year):
    """Scrape data from UN Comtrade API"""
    product = PRODUCT_CODES.get(product_name.lower())
    if not product:
        return {'error': f'Unknown product: {product_name}', 'data': []}
    
    hs_code = product['hs']
    results = []
    
    try:
        for year in range(start_year, end_year + 1):
            url = f"https://comtradeapi.un.org/data/v1/get/C/A/{year}/{TUNISIA_CODE}/X/{hs_code}"
            headers = {"Ocp-Apim-Subscription-Key": COMTRADE_KEY}
            
            response = requests.get(url, headers=headers, timeout=30)
            
            if response.status_code == 200:
                data = response.json()
                if 'data' in data and data['data']:
                    for record in data['data']:
                        results.append({
                            'source': 'UN_Comtrade',
                            'year': year,
                            'product': product_name,
                            'value_usd': record.get('fobvalue', record.get('primaryValue', 0)),
                            'quantity_kg': record.get('netWgt', 0),
                            'partner': record.get('partnerDesc', 'World')
                        })
    except Exception as e:
        return {'error': str(e), 'data': results}
    
    return {'error': None, 'data': results}


def scrape_faostat(product_name, start_year, end_year):
    """Scrape data from FAOSTAT"""
    product = PRODUCT_CODES.get(product_name.lower())
    if not product:
        return {'error': f'Unknown product: {product_name}', 'data': []}
    
    # FAOSTAT scraping is complex, return placeholder
    results = []
    
    try:
        import faostat
        # This is simplified - actual implementation needs element codes
        df = faostat.get_data(
            domain_code='TM',
            area='216',  # Tunisia
            item=product['fao_code'],
            element=['5910', '5922'],  # Export qty and value
            year=list(range(start_year, end_year + 1))
        )
        
        if df is not None and not df.empty:
            for _, row in df.iterrows():
                results.append({
                    'source': 'FAOSTAT',
                    'year': int(row.get('Year', 0)),
                    'product': product_name,
                    'value_1000usd': row.get('Value', 0),
                    'quantity_tonnes': row.get('Value', 0) if '5910' in str(row) else 0
                })
    except Exception as e:
        return {'error': str(e), 'data': results}
    
    return {'error': None, 'data': results}


# ============== CLEANER FUNCTIONS ==============

def clean_and_calculate_price_per_kg(data):
    """Clean raw data and calculate price per kg"""
    cleaned = []
    
    for record in data:
        source = record.get('source', 'Unknown')
        year = record.get('year', 0)
        product = record.get('product', '')
        
        # Handle different data formats
        if source == 'UN_Comtrade':
            value_usd = float(record.get('value_usd', 0))
            quantity_kg = float(record.get('quantity_kg', 0))
            
            if quantity_kg > 0:
                price_per_kg = value_usd / quantity_kg
                cleaned.append({
                    'source': source,
                    'year': year,
                    'product': product,
                    'quantity_kg': quantity_kg,
                    'value_usd': value_usd,
                    'price_per_kg': round(price_per_kg, 4),
                    'partner': record.get('partner', 'World')
                })
                
        elif source == 'FAOSTAT':
            value_1000usd = float(record.get('value_1000usd', 0))
            quantity_tonnes = float(record.get('quantity_tonnes', 0))
            
            value_usd = value_1000usd * 1000
            quantity_kg = quantity_tonnes * 1000
            
            if quantity_kg > 0:
                price_per_kg = value_usd / quantity_kg
                cleaned.append({
                    'source': source,
                    'year': year,
                    'product': product,
                    'quantity_kg': quantity_kg,
                    'value_usd': value_usd,
                    'price_per_kg': round(price_per_kg, 4),
                    'partner': 'World'
                })
    
    return cleaned


def convert_to_java_format(cleaned_data, product_name):
    """Convert cleaned data to Java app CSV format"""
    product = PRODUCT_CODES.get(product_name.lower(), {})
    java_type = product.get('java_type', product_name.upper().replace(' ', '_'))
    
    rows = []
    for record in cleaned_data:
        year = record['year']
        price_per_ton = record['price_per_kg'] * 1000  # kg to ton
        volume_tons = record['quantity_kg'] / 1000
        
        # Determine market indicator based on price trend
        indicator = 'STABLE'  # Default
        
        # Create date (use middle of year)
        date = f"{year}-06-15"
        
        # Get partner/destination
        partner = record.get('partner', 'World')
        destination = map_partner_to_country(partner)
        
        rows.append({
            'date': date,
            'product_type': java_type,
            'price_per_ton': round(price_per_ton, 2),
            'volume_tons': round(volume_tons, 1),
            'destination_country': destination,
            'market_indicator': indicator
        })
    
    return rows


def map_partner_to_country(partner):
    """Map UN Comtrade partner to Java destination country"""
    mapping = {
        'World': 'France',
        'France': 'France',
        'Germany': 'Germany',
        'Italy': 'Italy',
        'Spain': 'Spain',
        'United States of America': 'USA',
        'USA': 'USA',
        'United Kingdom': 'UK',
        'Libya': 'Libya',
        'Algeria': 'Algeria',
        'Morocco': 'Morocco',
        'Netherlands': 'Netherlands'
    }
    return mapping.get(partner, 'France')


# ============== API ENDPOINTS ==============

@app.route('/api/status', methods=['GET'])
def get_status():
    """API health check"""
    return jsonify({
        'status': 'running',
        'version': '1.0.0',
        'endpoints': [
            'POST /api/scrape',
            'POST /api/clean',
            'POST /api/export',
            'GET  /api/products',
            'GET  /api/suggest'
        ],
        'timestamp': datetime.now().isoformat()
    })


@app.route('/api/products', methods=['GET'])
def get_products():
    """List available products"""
    products = []
    for name, codes in PRODUCT_CODES.items():
        products.append({
            'name': name,
            'java_type': codes['java_type'],
            'hs_code': codes['hs'],
            'fao_code': codes['fao_code']
        })
    return jsonify({'products': products})


@app.route('/api/scrape', methods=['POST'])
def scrape_data():
    """
    Scrape product data from FAOSTAT and/or UN Comtrade
    
    Request JSON:
    {
        "product": "olive oil",
        "start_year": 2018,
        "end_year": 2022,
        "sources": ["comtrade", "faostat"]  // optional, defaults to both
    }
    """
    try:
        data = request.get_json()
        product = data.get('product', '').lower()
        start_year = int(data.get('start_year', 2018))
        end_year = int(data.get('end_year', 2022))
        sources = data.get('sources', ['comtrade', 'faostat'])
        
        if not product:
            return jsonify({'error': 'Product name required'}), 400
        
        if product not in PRODUCT_CODES:
            return jsonify({
                'error': f'Unknown product: {product}',
                'available': list(PRODUCT_CODES.keys())
            }), 400
        
        results = {
            'product': product,
            'start_year': start_year,
            'end_year': end_year,
            'comtrade_data': [],
            'faostat_data': [],
            'errors': []
        }
        
        # Scrape from Comtrade
        if 'comtrade' in sources:
            comtrade = scrape_comtrade(product, start_year, end_year)
            results['comtrade_data'] = comtrade['data']
            if comtrade['error']:
                results['errors'].append(f"Comtrade: {comtrade['error']}")
        
        # Scrape from FAOSTAT
        if 'faostat' in sources:
            faostat = scrape_faostat(product, start_year, end_year)
            results['faostat_data'] = faostat['data']
            if faostat['error']:
                results['errors'].append(f"FAOSTAT: {faostat['error']}")
        
        results['total_records'] = len(results['comtrade_data']) + len(results['faostat_data'])
        
        return jsonify(results)
        
    except Exception as e:
        return jsonify({'error': str(e)}), 500


@app.route('/api/clean', methods=['POST'])
def clean_data():
    """
    Clean raw data and calculate price per kg
    
    Request JSON:
    {
        "data": [
            {"source": "UN_Comtrade", "year": 2020, "value_usd": 100000, "quantity_kg": 50000, ...}
        ]
    }
    """
    try:
        data = request.get_json()
        raw_data = data.get('data', [])
        
        if not raw_data:
            return jsonify({'error': 'No data provided'}), 400
        
        cleaned = clean_and_calculate_price_per_kg(raw_data)
        
        # Calculate statistics
        if cleaned:
            prices = [r['price_per_kg'] for r in cleaned]
            stats = {
                'count': len(cleaned),
                'avg_price_per_kg': round(np.mean(prices), 4),
                'min_price_per_kg': round(min(prices), 4),
                'max_price_per_kg': round(max(prices), 4),
                'std_price_per_kg': round(np.std(prices), 4)
            }
        else:
            stats = {'count': 0}
        
        return jsonify({
            'cleaned_data': cleaned,
            'statistics': stats
        })
        
    except Exception as e:
        return jsonify({'error': str(e)}), 500


@app.route('/api/export', methods=['POST'])
def export_for_java():
    """
    Export cleaned data to Java app format (CSV)
    
    Request JSON:
    {
        "product": "olive oil",
        "cleaned_data": [...],
        "format": "csv"  // or "json"
    }
    """
    try:
        data = request.get_json()
        product = data.get('product', '')
        cleaned_data = data.get('cleaned_data', [])
        output_format = data.get('format', 'csv')
        
        if not cleaned_data:
            return jsonify({'error': 'No cleaned data provided'}), 400
        
        # Convert to Java format
        java_rows = convert_to_java_format(cleaned_data, product)
        
        if output_format == 'json':
            return jsonify({
                'product': product,
                'format': 'java_compatible',
                'records': java_rows
            })
        
        # Generate CSV
        df = pd.DataFrame(java_rows)
        
        # Save to file
        filename = f"{product.replace(' ', '_')}_java_export.csv"
        filepath = os.path.join(OUTPUT_DIR, filename)
        df.to_csv(filepath, index=False)
        
        return jsonify({
            'success': True,
            'filename': filename,
            'filepath': filepath,
            'records': len(java_rows),
            'sample': java_rows[:5] if java_rows else []
        })
        
    except Exception as e:
        return jsonify({'error': str(e)}), 500


@app.route('/api/pipeline', methods=['POST'])
def run_pipeline():
    """
    Run full pipeline: Scrape → Clean → Export
    
    Request JSON:
    {
        "product": "olive oil",
        "start_year": 2018,
        "end_year": 2022
    }
    
    Returns cleaned, Java-ready data
    """
    try:
        data = request.get_json()
        product = data.get('product', '').lower()
        start_year = int(data.get('start_year', 2018))
        end_year = int(data.get('end_year', 2022))
        
        if not product:
            return jsonify({'error': 'Product name required'}), 400
        
        if product not in PRODUCT_CODES:
            return jsonify({
                'error': f'Unknown product: {product}',
                'available': list(PRODUCT_CODES.keys())
            }), 400
        
        # Step 1: Scrape
        comtrade = scrape_comtrade(product, start_year, end_year)
        
        # Step 2: Clean
        raw_data = comtrade['data']
        cleaned = clean_and_calculate_price_per_kg(raw_data)
        
        # Step 3: Convert to Java format
        java_rows = convert_to_java_format(cleaned, product)
        
        # Save CSV
        if java_rows:
            df = pd.DataFrame(java_rows)
            filename = f"{product.replace(' ', '_')}_java_export.csv"
            filepath = os.path.join(OUTPUT_DIR, filename)
            df.to_csv(filepath, index=False)
        else:
            filename = None
            filepath = None
        
        # Statistics
        stats = {}
        if cleaned:
            prices = [r['price_per_kg'] for r in cleaned]
            stats = {
                'avg_price_per_kg': round(np.mean(prices), 4),
                'min_price_per_kg': round(min(prices), 4),
                'max_price_per_kg': round(max(prices), 4)
            }
        
        return jsonify({
            'success': True,
            'product': product,
            'java_type': PRODUCT_CODES[product]['java_type'],
            'year_range': f"{start_year}-{end_year}",
            'raw_records': len(raw_data),
            'cleaned_records': len(cleaned),
            'java_records': len(java_rows),
            'statistics': stats,
            'export_file': filename,
            'data': java_rows[:10]  # Sample
        })
        
    except Exception as e:
        return jsonify({'error': str(e)}), 500


@app.route('/api/suggest', methods=['GET'])
def suggest_products():
    """Autocomplete for product names"""
    query = request.args.get('q', '').lower()
    
    if not query:
        return jsonify({'suggestions': []})
    
    suggestions = []
    for name in PRODUCT_CODES.keys():
        if query in name:
            suggestions.append({
                'name': name,
                'java_type': PRODUCT_CODES[name]['java_type']
            })
    
    return jsonify({'suggestions': suggestions})


if __name__ == '__main__':
    print("=" * 60)
    print("🚀 Unified Product Data API")
    print("=" * 60)
    print("Endpoints:")
    print("  GET  /api/status     - Health check")
    print("  GET  /api/products   - List products")
    print("  GET  /api/suggest    - Autocomplete")
    print("  POST /api/scrape     - Scrape data")
    print("  POST /api/clean      - Clean data")
    print("  POST /api/export     - Export for Java")
    print("  POST /api/pipeline   - Full pipeline")
    print("=" * 60)
    
    app.run(debug=True, host='0.0.0.0', port=5000)
