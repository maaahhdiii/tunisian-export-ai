"""
Tunisia Export Data - Web API
Flask server for querying FAOSTAT and UN Comtrade data
"""

from flask import Flask, request, jsonify
from flask_cors import CORS
import faostat
import requests
import time

app = Flask(__name__)
CORS(app)  # Enable CORS for frontend

# UN Comtrade API key
COMTRADE_KEY = "efe1874d81a54d8bb4f353e190b67d39"

# Product mappings
PRODUCT_CODES = {
    'OLIVE_OIL': {'hs': '1509', 'fao_keywords': ['olive']},
    'DATES': {'hs': '0804', 'fao_keywords': ['date']},
    'TOMATOES': {'hs': '0702', 'fao_keywords': ['tomato']},
    'CITRUS_FRUITS': {'hs': '0805', 'fao_keywords': ['citrus', 'orange']}
}

@app.route('/api/products', methods=['GET'])
def get_products():
    """Get list of available products"""
    return jsonify({
        'products': list(PRODUCT_CODES.keys())
    })

# Initialize AI Search Engine (loads on startup)
try:
    from ai_search import AISearchEngine
    print("🤖 Initializing AI Search Engine...")
    ai_search = AISearchEngine()
    USE_AI_SEARCH = True
except Exception as e:
    print(f"⚠️  AI Search not available: {e}")
    print("📌 Using fallback fuzzy matching")
    USE_AI_SEARCH = False

def fuzzy_match_product(search_term):
    """Fallback fuzzy matching if AI is not available"""
    search_term = search_term.lower().strip()
    
    known_products = {
        'olive oil': ['olive', 'oliv', 'oli', 'oilve', 'olives', 'oyl'],
        'dates': ['date', 'dat', 'datte', 'datess', 'dattes'],
        'tomatoes': ['tomato', 'tomat', 'tomatoe', 'tomatos', 'tomate'],
        'oranges': ['orange', 'orang', 'citrus', 'citru'],
    }
    
    for product, variations in known_products.items():
        if search_term == product:
            return product, 1.0
        for variation in variations:
            if variation == search_term or variation in search_term or search_term in variation:
                return product, 0.9
    
    for product, variations in known_products.items():
        for variation in variations:
            if len(search_term) >= 3:
                common = set(search_term) & set(variation)
                if len(common) / len(search_term) > 0.6:
                    return product, 0.7
    
    return search_term, 0.5

def match_product(search_term):
    """Smart product matching - uses AI if available, otherwise fuzzy matching"""
    if USE_AI_SEARCH:
        return ai_search.match_product(search_term)
    else:
        return fuzzy_match_product(search_term)

@app.route('/api/suggest', methods=['GET'])
def suggest_products():
    """
    Comprehensive autocomplete for ALL Tunisian agricultural exports
    Query params: ?q=oli
    """
    try:
        query = request.args.get('q', '').strip().lower()
        
        if not query or len(query) < 1:
            return jsonify({'suggestions': []})
        
        # COMPLETE LIST - ALL Tunisian Agricultural Export Products
        products = [
            # === OILS & FATS ===
            {'name': 'olive oil', 'keywords': ['olive', 'oil', 'extra virgin', 'virgin', 'huile', 'zait', 'aceite', 'edible oil']},
            {'name': 'olives preserved', 'keywords': ['olives', 'table olives', 'pickled', 'conserved', 'preserved']},
            
            # === DATES ===
            {'name': 'dates', 'keywords': ['date', 'deglet nour', 'palm date', 'datte', 'dried dates', 'fresh dates']},
            
            # === CITRUS FRUITS ===
            {'name': 'oranges', 'keywords': ['orange', 'citrus', 'maltaise', 'valencia', 'navel']},
            {'name': 'mandarins', 'keywords': ['mandarin', 'clementine', 'tangerine', 'satsuma']},
            {'name': 'lemons', 'keywords': ['lemon', 'citron', 'lime']},
            {'name': 'grapefruit', 'keywords': ['grapefruit', 'pomelo']},
            
            # === STONE FRUITS ===
            {'name': 'apricots', 'keywords': ['apricot', 'abricot', 'dried apricot', 'fresh apricot']},
            {'name': 'peaches', 'keywords': ['peach', 'pêche', 'nectarine']},
            {'name': 'plums', 'keywords': ['plum', 'prune', 'dried plum']},
            {'name': 'cherries', 'keywords': ['cherry', 'cerise']},
            
            # === OTHER FRUITS ===
            {'name': 'figs', 'keywords': ['fig', 'figue', 'dried fig', 'fresh fig']},
            {'name': 'grapes', 'keywords': ['grape', 'raisin', 'table grape', 'wine grape']},
            {'name': 'pomegranates', 'keywords': ['pomegranate', 'grenade']},
            {'name': 'strawberries', 'keywords': ['strawberry', 'fraise']},
            {'name': 'watermelons', 'keywords': ['watermelon', 'melon', 'pastèque']},
            {'name': 'melons', 'keywords': ['melon', 'cantaloupe', 'honeydew']},
            {'name': 'pears', 'keywords': ['pear', 'poire']},
            {'name': 'apples', 'keywords': ['apple', 'pomme']},
            {'name': 'quinces', 'keywords': ['quince', 'coing']},
            {'name': 'prickly pears', 'keywords': ['prickly pear', 'cactus fruit', 'opuntia', 'barbary fig']},
            
            # === VEGETABLES ===
            {'name': 'tomatoes', 'keywords': ['tomato', 'tomate', 'cherry tomato', 'plum tomato']},
            {'name': 'peppers', 'keywords': ['pepper', 'bell pepper', 'sweet pepper', 'chili', 'hot pepper', 'poivron']},
            {'name': 'potatoes', 'keywords': ['potato', 'pomme de terre', 'spud']},
            {'name': 'onions', 'keywords': ['onion', 'oignon', 'red onion', 'white onion']},
            {'name': 'garlic', 'keywords': ['garlic', 'ail']},
            {'name': 'artichokes', 'keywords': ['artichoke', 'artichaut', 'globe artichoke']},
            {'name': 'zucchini', 'keywords': ['zucchini', 'courgette', 'squash']},
            {'name': 'eggplant', 'keywords': ['eggplant', 'aubergine', 'brinjal']},
            {'name': 'cucumbers', 'keywords': ['cucumber', 'concombre', 'gherkin']},
            {'name': 'carrots', 'keywords': ['carrot', 'carotte']},
            {'name': 'cauliflower', 'keywords': ['cauliflower', 'chou-fleur']},
            {'name': 'cabbage', 'keywords': ['cabbage', 'chou', 'red cabbage', 'white cabbage']},
            {'name': 'lettuce', 'keywords': ['lettuce', 'laitue', 'salad', 'iceberg']},
            {'name': 'spinach', 'keywords': ['spinach', 'épinard']},
            {'name': 'turnips', 'keywords': ['turnip', 'navet']},
            {'name': 'radishes', 'keywords': ['radish', 'radis']},
            {'name': 'beets', 'keywords': ['beet', 'beetroot', 'betterave']},
            {'name': 'pumpkins', 'keywords': ['pumpkin', 'squash', 'courge', 'butternut']},
            {'name': 'green beans', 'keywords': ['green bean', 'string bean', 'haricot vert']},
            {'name': 'peas', 'keywords': ['pea', 'petit pois', 'snow pea', 'snap pea']},
            {'name': 'celery', 'keywords': ['celery', 'céleri']},
            {'name': 'leeks', 'keywords': ['leek', 'poireau']},
            {'name': 'fennel', 'keywords': ['fennel', 'fenouil']},
            
            # === CEREALS & GRAINS ===
            {'name': 'wheat', 'keywords': ['wheat', 'blé', 'durum wheat', 'hard wheat', 'soft wheat']},
            {'name': 'barley', 'keywords': ['barley', 'orge']},
            {'name': 'oats', 'keywords': ['oat', 'avoine']},
            {'name': 'corn', 'keywords': ['corn', 'maize', 'maïs', 'sweet corn']},
            {'name': 'rice', 'keywords': ['rice', 'riz']},
            {'name': 'sorghum', 'keywords': ['sorghum', 'sorgo']},
            
            # === LEGUMES & PULSES ===
            {'name': 'chickpeas', 'keywords': ['chickpea', 'garbanzo', 'pois chiche']},
            {'name': 'lentils', 'keywords': ['lentil', 'lentille', 'red lentil', 'green lentil']},
            {'name': 'fava beans', 'keywords': ['fava bean', 'broad bean', 'fève']},
            {'name': 'white beans', 'keywords': ['white bean', 'haricot blanc', 'navy bean']},
            {'name': 'red beans', 'keywords': ['red bean', 'kidney bean', 'haricot rouge']},
            {'name': 'black beans', 'keywords': ['black bean', 'haricot noir']},
            {'name': 'soybeans', 'keywords': ['soybean', 'soja', 'soy']},
            {'name': 'peanuts', 'keywords': ['peanut', 'groundnut', 'arachide']},
            
            # === NUTS ===
            {'name': 'almonds', 'keywords': ['almond', 'amande']},
            {'name': 'pistachios', 'keywords': ['pistachio', 'pistache']},
            {'name': 'hazelnuts', 'keywords': ['hazelnut', 'filbert', 'noisette']},
            {'name': 'walnuts', 'keywords': ['walnut', 'noix']},
            {'name': 'pine nuts', 'keywords': ['pine nut', 'pignon']},
            
            # === SPICES & HERBS ===
            {'name': 'harissa', 'keywords': ['harissa', 'chili paste', 'hot sauce']},
            {'name': 'cumin', 'keywords': ['cumin', 'cummin']},
            {'name': 'coriander', 'keywords': ['coriander', 'cilantro', 'coriandre']},
            {'name': 'caraway', 'keywords': ['caraway', 'carvi']},
            {'name': 'mint', 'keywords': ['mint', 'menthe', 'peppermint', 'spearmint']},
            {'name': 'parsley', 'keywords': ['parsley', 'persil']},
            {'name': 'basil', 'keywords': ['basil', 'basilic']},
            {'name': 'thyme', 'keywords': ['thyme', 'thym']},
            {'name': 'rosemary', 'keywords': ['rosemary', 'romarin']},
            {'name': 'oregano', 'keywords': ['oregano', 'origan']},
            {'name': 'sage', 'keywords': ['sage', 'sauge']},
            {'name': 'bay leaves', 'keywords': ['bay leaf', 'laurier']},
            {'name': 'saffron', 'keywords': ['saffron', 'safran']},
            {'name': 'paprika', 'keywords': ['paprika', 'red pepper powder']},
            {'name': 'chili powder', 'keywords': ['chili', 'chile', 'cayenne']},
            
            # === PROCESSED PRODUCTS ===
            {'name': 'tomato paste', 'keywords': ['tomato paste', 'tomato concentrate', 'conserve']},
            {'name': 'tomato sauce', 'keywords': ['tomato sauce', 'ketchup']},
            {'name': 'preserved vegetables', 'keywords': ['preserved', 'pickled', 'canned vegetables', 'conserved']},
            {'name': 'fruit preserves', 'keywords': ['jam', 'jelly', 'preserve', 'confiture']},
            {'name': 'dried fruits', 'keywords': ['dried fruit', 'séché', 'dehydrated', 'sun-dried']},
            {'name': 'fruit juices', 'keywords': ['juice', 'jus', 'nectar', 'orange juice']},
            {'name': 'canned fruits', 'keywords': ['canned fruit', 'fruit in syrup']},
            {'name': 'frozen vegetables', 'keywords': ['frozen', 'surgelé', 'frozen veg']},
            
            # === SEAFOOD ===
            {'name': 'tuna', 'keywords': ['tuna', 'thon', 'canned tuna', 'fresh tuna']},
            {'name': 'sardines', 'keywords': ['sardine', 'canned sardines']},
            {'name': 'octopus', 'keywords': ['octopus', 'poulpe']},
            {'name': 'squid', 'keywords': ['squid', 'calamari', 'calmar']},
            {'name': 'shrimp', 'keywords': ['shrimp', 'prawn', 'crevette']},
            {'name': 'sea bream', 'keywords': ['sea bream', 'dorade']},
            {'name': 'mullet', 'keywords': ['mullet', 'mulet']},
            {'name': 'anchovy', 'keywords': ['anchovy', 'anchois']},
            {'name': 'bottarga', 'keywords': ['bottarga', 'fish roe', 'poutargue']},
            
            # === DAIRY PRODUCTS ===
            {'name': 'cheese', 'keywords': ['cheese', 'fromage']},
            {'name': 'yogurt', 'keywords': ['yogurt', 'yaourt', 'yoghurt']},
            {'name': 'butter', 'keywords': ['butter', 'beurre']},
            {'name': 'milk', 'keywords': ['milk', 'lait']},
            
            # === BEVERAGES ===
            {'name': 'wine', 'keywords': ['wine', 'vin', 'red wine', 'white wine', 'rosé']},
            {'name': 'mineral water', 'keywords': ['water', 'mineral water', 'eau minérale']},
            {'name': 'beer', 'keywords': ['beer', 'bière']},
            
            # === OTHER PRODUCTS ===
            {'name': 'honey', 'keywords': ['honey', 'miel', 'thyme honey', 'orange blossom honey']},
            {'name': 'couscous', 'keywords': ['couscous', 'semolina']},
            {'name': 'pasta', 'keywords': ['pasta', 'pâtes', 'macaroni']},
            {'name': 'flour', 'keywords': ['flour', 'farine', 'wheat flour']},
            {'name': 'semolina', 'keywords': ['semolina', 'semoule']},
            {'name': 'sugar', 'keywords': ['sugar', 'sucre']},
            {'name': 'salt', 'keywords': ['salt', 'sel', 'sea salt']},
            {'name': 'vinegar', 'keywords': ['vinegar', 'vinaigre']},
            {'name': 'capers', 'keywords': ['caper', 'câpre']},
        ]
        
        suggestions = []
        
        for product in products:
            score = 0
            product_name = product['name']
            
            # Exact match - highest score
            if query == product_name:
                score = 100
            # Starts with query
            elif product_name.startswith(query):
                score = 90
            # Contains query
            elif query in product_name:
                score = 80
            # Check keywords
            else:
                for keyword in product['keywords']:
                    if query in keyword or keyword in query:
                        score = max(score, 70)
                    elif keyword.startswith(query):
                        score = max(score, 85)
            
            if score > 0:
                suggestions.append({
                    'product': product_name,
                    'confidence': score / 100,
                    'display': product_name.title()
                })
        
        # Sort by score (highest first)
        suggestions.sort(key=lambda x: x['confidence'], reverse=True)
        
        return jsonify({
            'suggestions': suggestions[:15],  # Show top 15
            'query': query
        })
        
    except Exception as e:
        return jsonify({'error': str(e), 'suggestions': []}), 500

def suggest_products():
    """
    Fast autocomplete suggestions for all Tunisian agricultural exports
    Query params: ?q=oli
    """
    try:
        query = request.args.get('q', '').strip().lower()
        
        if not query or len(query) < 1:
            return jsonify({'suggestions': []})
        
        # Complete list of major Tunisian agricultural exports
        products = [
            # Oils & Fats
            {'name': 'olive oil', 'keywords': ['olive', 'oil', 'olives', 'huile', 'zait', 'aceite']},
            
            # Fruits
            {'name': 'dates', 'keywords': ['date', 'dat', 'datte', 'dattes', 'palm', 'deglet', 'nour']},
            {'name': 'oranges', 'keywords': ['orange', 'orang', 'citrus', 'citru', 'maltaise']},
            {'name': 'mandarins', 'keywords': ['mandarin', 'clementine', 'tangerine']},
            {'name': 'lemons', 'keywords': ['lemon', 'citron', 'lime']},
            {'name': 'grapes', 'keywords': ['grape', 'raisin', 'vine']},
            {'name': 'apricots', 'keywords': ['apricot', 'abricot', 'dried apricot']},
            {'name': 'figs', 'keywords': ['fig', 'figue', 'dried fig']},
            {'name': 'pomegranates', 'keywords': ['pomegranate', 'grenade']},
            {'name': 'strawberries', 'keywords': ['strawberry', 'fraise']},
            {'name': 'watermelons', 'keywords': ['watermelon', 'melon', 'pastèque']},
            
            # Vegetables
            {'name': 'tomatoes', 'keywords': ['tomato', 'tomat', 'tomatoe', 'tomate']},
            {'name': 'peppers', 'keywords': ['pepper', 'bell pepper', 'chili', 'poivron', 'capsicum']},
            {'name': 'potatoes', 'keywords': ['potato', 'pomme de terre', 'spud']},
            {'name': 'onions', 'keywords': ['onion', 'oignon']},
            {'name': 'garlic', 'keywords': ['garlic', 'ail']},
            {'name': 'artichokes', 'keywords': ['artichoke', 'artichaut']},
            {'name': 'zucchini', 'keywords': ['zucchini', 'courgette', 'squash']},
            {'name': 'eggplant', 'keywords': ['eggplant', 'aubergine', 'brinjal']},
            {'name': 'cucumbers', 'keywords': ['cucumber', 'concombre']},
            {'name': 'carrots', 'keywords': ['carrot', 'carotte']},
            
            # Cereals & Grains
            {'name': 'wheat', 'keywords': ['wheat', 'blé', 'durum']},
            {'name': 'barley', 'keywords': ['barley', 'orge']},
            {'name': 'oats', 'keywords': ['oat', 'avoine']},
            
            # Legumes & Nuts
            {'name': 'almonds', 'keywords': ['almond', 'amande', 'nut']},
            {'name': 'pistachios', 'keywords': ['pistachio', 'pistache']},
            {'name': 'chickpeas', 'keywords': ['chickpea', 'pois chiche', 'garbanzo']},
            {'name': 'lentils', 'keywords': ['lentil', 'lentille']},
            {'name': 'beans', 'keywords': ['bean', 'haricot', 'fava']},
            
            # Spices & Herbs
            {'name': 'harissa', 'keywords': ['harissa', 'chili paste', 'hot sauce']},
            {'name': 'cumin', 'keywords': ['cumin', 'cummin']},
            {'name': 'coriander', 'keywords': ['coriander', 'cilantro', 'coriandre']},
            {'name': 'mint', 'keywords': ['mint', 'menthe']},
            {'name': 'parsley', 'keywords': ['parsley', 'persil']},
            
            # Processed Products
            {'name': 'preserved vegetables', 'keywords': ['preserved', 'pickled', 'canned', 'conserved']},
            {'name': 'fruit preserves', 'keywords': ['jam', 'preserve', 'confiture', 'jelly']},
            {'name': 'dried fruits', 'keywords': ['dried', 'séché', 'dehydrated']},
            
            # Seafood
            {'name': 'tuna', 'keywords': ['tuna', 'thon', 'fish']},
            {'name': 'sardines', 'keywords': ['sardine', 'fish']},
            {'name': 'octopus', 'keywords': ['octopus', 'poulpe', 'seafood']},
            
            # Other
            {'name': 'wine', 'keywords': ['wine', 'vin', 'grape wine']},
            {'name': 'honey', 'keywords': ['honey', 'miel']},
        ]
        
        suggestions = []
        
        for product in products:
            score = 0
            product_name = product['name']
            
            # Exact match - highest score
            if query == product_name:
                score = 100
            # Starts with query
            elif product_name.startswith(query):
                score = 90
            # Contains query
            elif query in product_name:
                score = 80
            # Check keywords
            else:
                for keyword in product['keywords']:
                    if query in keyword or keyword in query:
                        score = max(score, 70)
                    elif keyword.startswith(query):
                        score = max(score, 85)
            
            if score > 0:
                suggestions.append({
                    'product': product_name,
                    'confidence': score / 100,
                    'display': product_name.title()
                })
        
        # Sort by score (highest first)
        suggestions.sort(key=lambda x: x['confidence'], reverse=True)
        
        return jsonify({
            'suggestions': suggestions[:10],  # Show top 10
            'query': query
        })
        
    except Exception as e:
        return jsonify({'error': str(e), 'suggestions': []}), 500

@app.route('/api/search', methods=['POST'])
def search_data():
    """
    Search for export data - searches exactly what you type
    Request body: {
        "product": "Olive oil",
        "start_year": 2018,
        "end_year": 2022
    }
    """
    try:
        data = request.get_json()
        product = data.get('product', '').strip()  # Use exact input
        start_year = int(data.get('start_year', 2018))
        end_year = int(data.get('end_year', 2022))
        
        if not product:
            return jsonify({'error': 'Product name required'}), 400
        
        results = {
            'product': product,
            'start_year': start_year,
            'end_year': end_year,
            'faostat_data': [],
            'comtrade_data': []
        }
        
        # Get FAOSTAT data
        try:
            fao_data = get_faostat_data(product, start_year, end_year)
            results['faostat_data'] = fao_data
        except Exception as e:
            results['faostat_error'] = str(e)
        
        # Get Comtrade data
        try:
            comtrade_data = get_comtrade_data(product, start_year, end_year)
            results['comtrade_data'] = comtrade_data
        except Exception as e:
            results['comtrade_error'] = str(e)
        
        return jsonify(results)
        
    except Exception as e:
        return jsonify({'error': str(e)}), 500

    """
    Search for export data with smart fuzzy matching
    Request body: {
        "product": "Olive oil",  # Free text search
        "start_year": 2018,
        "end_year": 2022
    }
    """
    try:
        data = request.get_json()
        product_input = data.get('product', '').strip()  # User input
        start_year = int(data.get('start_year', 2018))
        end_year = int(data.get('end_year', 2022))
        
        if not product_input:
            return jsonify({'error': 'Product name required'}), 400
        
        # Use AI or fuzzy matching to find best product match
        product, confidence = match_product(product_input)
        
        results = {
            'product': product,
            'searched_for': product_input if product_input.lower() != product.lower() else None,
            'match_confidence': confidence,
            'ai_powered': USE_AI_SEARCH,
            'start_year': start_year,
            'end_year': end_year,
            'faostat_data': [],
            'comtrade_data': []
        }
        
        # Get FAOSTAT data with matched product name
        try:
            fao_data = get_faostat_data(product, start_year, end_year)
            results['faostat_data'] = fao_data
        except Exception as e:
            results['faostat_error'] = str(e)
        
        # Get Comtrade data (using HS code mapping)
        try:
            comtrade_data = get_comtrade_data(product, start_year, end_year)
            results['comtrade_data'] = comtrade_data
        except Exception as e:
            results['comtrade_error'] = str(e)
        
        return jsonify(results)
        
    except Exception as e:
        return jsonify({'error': str(e)}), 500

def get_faostat_data(product_name, start_year, end_year):
    """Fetch data from FAOSTAT using exact product name"""
    df = faostat.get_data_df(
        'TCL',
        pars={'area': [216], 'year': list(range(start_year, end_year + 1))},
        show_flags=False
    )
    
    results = []
    
    if df is not None:
        for _, row in df.iterrows():
            elem = str(row.get('Element', ''))
            item = str(row.get('Item', ''))
            
            # Search for exact match or partial match
            if 'export' in elem.lower() and product_name.lower() in item.lower():
                results.append({
                    'year': int(row.get('Year', 0)),
                    'value': float(row.get('Value', 0)),
                    'unit': str(row.get('Unit', '')),
                    'item': item  # Show what was found
                })
    
    return results

def get_comtrade_data(product_name, start_year, end_year):
    """Fetch annual data from UN Comtrade"""
    # Map common product names to HS codes
    hs_code_map = {
        'olive': '1509',
        'date': '0804',
        'tomato': '0702',
        'citrus': '0805',
        'orange': '0805'
    }
    
    # Find matching HS code
    hs_code = None
    for keyword, code in hs_code_map.items():
        if keyword in product_name.lower():
            hs_code = code
            break
    
    if not hs_code:
        return []  # No matching HS code found
    
    results = []
    
    base_url = "https://comtradeapi.un.org/data/v1/get/C/A/HS"
    headers = {
        'Ocp-Apim-Subscription-Key': COMTRADE_KEY,
        'Content-Type': 'application/json'
    }
    
    for year in range(start_year, end_year + 1):
        try:
            params = {
                'typeCode': 'C',
                'freqCode': 'A',
                'clCode': 'HS',
                'period': str(year),
                'reporterCode': '788',
                'flowCode': 'X',
                'partnerCode': '0',
                'partner2Code': '',
                'customsCode': 'C00',
                'motCode': '0',
                'cmdCode': hs_code,
                'maxRecords': 500
            }
            
            r = requests.get(base_url, params=params, headers=headers, timeout=20)
            
            if r.status_code == 200:
                result = r.json()
                if result and 'data' in result and result['data']:
                    for rec in result['data']:
                        results.append({
                            'year': year,
                            'value_usd': float(rec.get('primaryValue', 0)),
                            'quantity_kg': float(rec.get('netWgt', 0)),
                            'partner': rec.get('partnerDesc', 'World')
                        })
            
            time.sleep(0.6)
            
        except Exception as e:
            print(f"Comtrade error for {year}: {e}")
            continue
    
    return results

@app.route('/api/health', methods=['GET'])
def health():
    """Health check endpoint"""
    return jsonify({'status': 'healthy'})

if __name__ == '__main__':
    print("="*70)
    print("Tunisia Export Data API Server")
    print("="*70)
    print("\nEndpoints:")
    print("  GET  /api/products - List available products")
    print("  POST /api/search   - Search export data")
    print("  GET  /api/health   - Health check")
    print("\nStarting server on http://localhost:5000")
    print("="*70)
    
    app.run(debug=True, host='0.0.0.0', port=5000)
