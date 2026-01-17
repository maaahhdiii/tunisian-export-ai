"""
AI-Powered Data Cleaner for Tunisian Agricultural Exports
Uses AI to intelligently validate, clean, and standardize export data

Features:
- AI-powered product name standardization (handles typos, variations)
- Smart date validation and parsing
- Price anomaly detection using statistical methods
- Volume sanity checks
- Destination country validation
- Market indicator verification
"""

import pandas as pd
import numpy as np
from datetime import datetime
import os
import sys

# Add parent directory to path to import ai_search
sys.path.append(os.path.join(os.path.dirname(__file__), '..', 'data_scraper'))

try:
    from ai_search import AISearchEngine
    AI_AVAILABLE = True
    print("🤖 AI Search Engine available for product name standardization")
except:
    AI_AVAILABLE = False
    print("⚠️  AI Search Engine not available - using basic standardization")


class AIDataCleaner:
    """AI-powered data cleaner for agricultural export data"""
    
    def __init__(self):
        """Initialize the AI cleaner"""
        # Initialize AI if available
        if AI_AVAILABLE:
            try:
                self.ai_search = AISearchEngine()
                print("✅ AI product matcher loaded")
            except Exception as e:
                print(f"⚠️  Could not load AI: {e}")
                self.ai_search = None
        else:
            self.ai_search = None
        
        # Known valid countries (major Tunisian export destinations)
        self.valid_countries = {
            'italy', 'france', 'spain', 'germany', 'usa', 'united states',
            'libya', 'algeria', 'morocco', 'uk', 'united kingdom', 'belgium',
            'netherlands', 'poland', 'austria', 'switzerland', 'portugal',
            'greece', 'turkey', 'egypt', 'saudi arabia', 'uae', 'qatar'
        }
        
        #  Market indicators
        self.valid_indicators = {'stable', 'rising', 'falling', 'volatile', 'unknown'}
        
        # Statistics for anomaly detection
        self.price_stats = {}
        self.volume_stats = {}
    
    def standardize_product_name(self, product_name):
        """
        Use AI to standardize product names
        Handles typos, variations, different languages
        """
        if pd.isna(product_name) or str(product_name).strip() == '':
            return None, 0.0
        
        product = str(product_name).strip()
        
        # Use AI matching if available
        if self.ai_search:
            matched_product, confidence = self.ai_search.match_product(product)
            return matched_product.lower(), confidence
        else:
            # Fallback: basic standardization
            product_lower = product.lower()
            
            # Simple mapping
            mappings = {
                'olive oil': ['olive', 'oil', 'oliv', 'huile'],
                'dates': ['date', 'datte', 'palm'],
                'tomatoes': ['tomato', 'tomate'],
                'oranges': ['orange', 'citrus']
            }
            
            for standard_name, variations in mappings.items():
                for variation in variations:
                    if variation in product_lower:
                        return standard_name, 0.8
            
            return product_lower, 0.5
    
    def validate_date(self, date_value):
        """Validate and parse dates"""
        if pd.isna(date_value):
            return None
        
        # If already datetime
        if isinstance(date_value, (pd.Timestamp, datetime)):
            return date_value
        
        # Try to parse string dates
        try:
            return pd.to_datetime(str(date_value))
        except:
            return None
    
    def detect_price_anomaly(self, product, price):
        """Detect price anomalies using statistical methods"""
        if pd.isna(price) or price <= 0:
            return True, "Invalid price value"
        
        # If we have historical data for this product
        if product in self.price_stats:
            stats = self.price_stats[product]
            mean = stats['mean']
            std = stats['std']
            
            # Flag if price is more than 3 standard deviations from mean
            if abs(price - mean) > 3 * std:
                return True, f"Price {price} is {((price - mean) / std):.1f} std devs from mean ${mean:.2f}"
        
        return False, "OK"
    
    def detect_volume_anomaly(self, product, volume):
        """Detect volume anomalies"""
        if pd.isna(volume) or volume <= 0:
            return True, "Invalid volume value"
        
        # Check for unrealistic values (e.g., > 1 million tons)
        if volume > 1000000:
            return True, f"Volume {volume} tons seems unrealistically high"
        
        # If we have historical data
        if product in self.volume_stats:
            stats = self.volume_stats[product]
            mean = stats['mean']
            std = stats['std']
            
            if abs(volume - mean) > 3 * std:
                return True, f"Volume {volume} is {((volume - mean) / std):.1f} std devs from mean {mean:.0f}"
        
        return False, "OK"
    
    def validate_country(self, country):
        """Validate destination country"""
        if pd.isna(country):
            return False, "Missing country"
        
        country_str = str(country).strip().lower()
        
        if country_str in self.valid_countries:
            return True, "Valid"
        
        return False, f"Unknown country:  {country}"
    
    def validate_indicator(self, indicator):
        """Validate market indicator"""
        if pd.isna(indicator):
            return 'unknown'
        
        indicator_str = str(indicator).strip().lower()
        
        if indicator_str in self.valid_indicators:
            return indicator_str
        
        return 'unknown'
    
    def compute_statistics(self, df):
        """Compute price and volume statistics for anomaly detection"""
        print("\n📊 Computing statistics for anomaly detection...")
        
        # Group by product and compute stats
        for product in df['product_type'].unique():
            if pd.isna(product):
                continue
            
            product_data = df[df['product_type'] == product]
            
            # Price stats
            prices = product_data['price_per_ton'].dropna()
            if len(prices) > 0:
                self.price_stats[product] = {
                    'mean': prices.mean(),
                    'std': prices.std(),
                    'min': prices.min(),
                    'max': prices.max()
                }
            
            # Volume stats
            volumes = product_data['volume_tons'].dropna()
            if len(volumes) > 0:
                self.volume_stats[product] = {
                    'mean': volumes.mean(),
                    'std': volumes.std(),
                    'min': volumes.min(),
                    'max': volumes.max()
                }
    
    def clean_data(self, input_file, output_file):
        """
        Main cleaning function
        
        Args:
            input_file: Path to input CSV
            output_file: Path to output cleaned CSV
        """
        print("=" * 70)
        print("🤖 AI DATA CLEANER - Tunisian Agricultural Exports")
        print("=" * 70)
        
        # Load data
        print(f"\n📂 Loading data from: {input_file}")
        try:
            df = pd.read_csv(input_file)
            print(f"✅ Loaded {len(df)} records")
        except Exception as e:
            print(f"❌ Error loading file: {e}")
            return
        
        print(f"\n📋 Columns: {', '.join(df.columns.tolist())}")
        
        # Create report dataframe
        issues = []
        
        # Step 1: Compute statistics first
        if 'product_type' in df.columns and 'price_per_ton' in df.columns:
            self.compute_statistics(df)
        
        # Step 2: Clean each row
        print("\n🔍 Cleaning data...")
        cleaned_rows = []
        
        for idx, row in df.iterrows():
            row_issues = []
            cleaned_row = row.copy()
            
            # 1. Standardize product name with AI
            if 'product_type' in df.columns:
                product, confidence = self.standardize_product_name(row['product_type'])
                if product:
                    cleaned_row['product_type'] = product
                    if confidence < 0.7:
                        row_issues.append(f"Low confidence product match ({confidence*100:.0f}%)")
                else:
                    row_issues.append("Invalid product name")
            
            # 2. Validate date
            if 'date' in df.columns:
                date = self.validate_date(row['date'])
                if date:
                    cleaned_row['date'] = date
                else:
                    row_issues.append("Invalid date")
            
            # 3. Check price anomalies
            if 'price_per_ton' in df.columns and 'product_type' in df.columns:
                is_anomaly, msg = self.detect_price_anomaly(
                    cleaned_row.get('product_type'), 
                    row.get('price_per_ton')
                )
                if is_anomaly:
                    row_issues.append(f"Price anomaly: {msg}")
            
            # 4. Check volume anomalies
            if 'volume_tons' in df.columns and 'product_type' in df.columns:
                is_anomaly, msg = self.detect_volume_anomaly(
                    cleaned_row.get('product_type'), 
                    row.get('volume_tons')
                )
                if is_anomaly:
                    row_issues.append(f"Volume anomaly: {msg}")
            
            # 5. Validate country
            if 'destination_country' in df.columns:
                is_valid, msg = self.validate_country(row['destination_country'])
                if not is_valid:
                    row_issues.append(msg)
            
            # 6. Standardize market indicator
            if 'market_indicator' in df.columns:
                cleaned_row['market_indicator'] = self.validate_indicator(row['market_indicator'])
            
            # Add to cleaned data
            cleaned_rows.append(cleaned_row)
            
            # Record issues
            if row_issues:
                issues.append({
                    'row': idx + 1,
                    'product': row.get('product_type', 'N/A'),
                    'issues': '; '.join(row_issues)
                })
        
        # Create cleaned dataframe
        cleaned_df = pd.DataFrame(cleaned_rows)
        
        # Save cleaned data
        print(f"\n💾 Saving cleaned data to: {output_file}")
        cleaned_df.to_csv(output_file, index=False)
        print(f"✅ Saved {len(cleaned_df)} records")
        
        # Save issues report
        if issues:
            issues_file = output_file.replace('.csv', '_issues.csv')
            issues_df = pd.DataFrame(issues)
            issues_df.to_csv(issues_file, index=False)
            print(f"⚠️  Found {len(issues)} records with issues - saved to {issues_file}")
        else:
            print("✅ No issues found - data is clean!")
        
        # Print summary
        print("\n" + "=" * 70)
        print("📊 CLEANING SUMMARY")
        print("=" * 70)
        print(f"Total records: {len(df)}")
        print(f"Cleaned records: {len(cleaned_df)}")
        print(f"Records with issues: {len(issues)}")
        
        if self.price_stats:
            print("\n💰 Price Statistics:")
            for product, stats in self.price_stats.items():
                print(f"  {product}: ${stats['mean']:.2f}/ton (±${stats['std']:.2f})")
        
        print("\n✅ Cleaning complete!")
        print("=" * 70)


def main():
    """Main entry point"""
    import argparse
    
    parser = argparse.ArgumentParser(description='AI-Powered Data Cleaner for Tunisian Exports')
    parser.add_argument('input', help='Input CSV file')
    parser.add_argument('-o', '--output', help='Output CSV file (default: input_cleaned.csv)')
    
    args = parser.parse_args()
    
    # Determine output file
    if args.output:
        output_file = args.output
    else:
        base = os.path.splitext(args.input)[0]
        output_file = f"{base}_cleaned.csv"
    
    # Create cleaner and run
    cleaner = AIDataCleaner()
    cleaner.clean_data(args.input, output_file)


if __name__ == '__main__':
    main()
