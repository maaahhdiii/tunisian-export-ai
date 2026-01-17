"""
AI-Powered Product Search using Sentence Embeddings
Lightweight AI - no Ollama/Llama installation needed!
Model auto-downloads to D:/ai/models/
"""

from sentence_transformers import SentenceTransformer, util
import os

class AISearchEngine:
    """Lightweight AI search using semantic embeddings"""
    
    def __init__(self, model_path="D:/ai/models"):
        print(f"🤖 Loading AI model to {model_path}...")
        os.makedirs(model_path, exist_ok=True)
        
        # Lightweight multilingual model (~50MB)
        self.model = SentenceTransformer(
            'paraphrase-MiniLM-L3-v2',
            cache_folder=model_path
        )
        
        # Product catalog with variations
        self.products = {
            'olive oil': [
                'olive oil', "huile d'olive", 'olives', 'olive', 
                'oliv', 'oli', 'oilve', 'oyl', 'aceite'
            ],
            'dates': [
                'dates', 'date', 'dat', 'datte', 'dattes', 
                'datess', 'palm dates', 'dried dates'
            ],
            'tomatoes': [
                'tomatoes', 'tomato', 'tomat', 'tomatoe', 
                'tomatos', 'tomate', 'tomates'
            ],
            'oranges': [
                'oranges', 'orange', 'orang', 'citrus', 
                'citru', 'mandarin', 'clementine'
            ]
        }
        
        # Precompute embeddings
        print("🔄 Computing product embeddings...")
        self.product_embeddings = {}
        for product_name, variations in self.products.items():
            embeddings = self.model.encode(variations, convert_to_tensor=True)
            self.product_embeddings[product_name] = embeddings
        
        print("✅ AI Search Engine ready!")
    
    def match_product(self, search_term):
        """
        AI-powered product matching
        Returns: (product_name, confidence_score)
        """
        if not search_term or len(search_term.strip()) == 0:
            return search_term, 0.0
        
        search_term = search_term.strip()
        query_embedding = self.model.encode(search_term, convert_to_tensor=True)
        
        # Find best match
        best_product = None
        best_score = 0.0
        
        for product_name, embeddings in self.product_embeddings.items():
            scores = util.cos_sim(query_embedding, embeddings)[0]
            max_score = scores.max().item()
            
            if max_score > best_score:
                best_score = max_score
                best_product = product_name
        
        # Return original if low confidence
        if best_score < 0.4:
            return search_term, best_score
        
        return best_product, best_score


if __name__ == "__main__":
    # Test the AI
    print("\n" + "="*60)
    print("Testing AI Product Search")
    print("="*60 + "\n")
    
    ai = AISearchEngine()
    
    tests = ["oliv", "tomat", "dat", "citrus", "huile d'olive", 
             "tomatoe", "orang", "I need dates"]
    
    for query in tests:
        product, conf = ai.match_product(query)
        print(f"'{query:20}' → '{product:15}' ({conf:.0%})")
