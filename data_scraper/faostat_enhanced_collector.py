"""
Enhanced FAOSTAT Data Collector
Uses proper element codes for more accurate, detailed trade data

FAOSTAT Element Codes for Trade Data:
- 5910: Export Quantity (tonnes)
- 5922: Export Value (1000 USD)
- 5610: Import Quantity (tonnes)  
- 5622: Import Value (1000 USD)
"""

import pandas as pd
from faostat import get_data
import requests
import time


class EnhancedFAOSTATCollector:
    """Enhanced FAOSTAT collector with proper element codes and detailed data"""
    
    # Proper FAOSTAT element codes
    ELEMENT_CODES = {
        'export_quantity': '5910',  # Export Quantity (tonnes)
        'export_value': '5922',     # Export Value (1000 USD)
        'import_quantity': '5610',  # Import Quantity (tonnes)
        'import_value': '5622',     # Import Value (1000 USD)
    }
    
    # Tunisia area code
    TUNISIA_CODE = '216'
    
    # Product item codes (major Tunisian exports)
    ITEM_CODES = {
        'olive oil': '257',
        'dates': '577',
        'tomatoes': '388',
        'oranges': '512',
        'mandarins': '513',
        'lemons': '514',
        'almonds': '221',
        'pistachios': '222',
        'grapes': '560',
        'wheat': '15',
        'barley': '44',
    }
    
    def __init__(self):
        """Initialize the collector"""
        print("🌾 Enhanced FAOSTAT Collector initialized")
        print(f"📍 Country: Tunisia (Code: {self.TUNISIA_CODE})")
    
    def get_detailed_export_data(self, product, start_year, end_year, partner_countries=None):
        """
        Get detailed export data with both quantity and value
        
        Args:
            product: Product name (e.g., 'olive oil')
            start_year: Start year
            end_year: End year
            partner_countries: List of destination country codes (optional)
        
        Returns:
            DataFrame with year, quantity_tonnes, value_1000usd, price_per_kg, partner
        """
        print(f"\n📊 Fetching FAOSTAT data for {product} ({start_year}-{end_year})")
        
        product_lower = product.lower()
        if product_lower not in self.ITEM_CODES:
            print(f"⚠️  Product '{product}' not in predefined list, using generic search")
            return self._get_generic_export_data(product, start_year, end_year)
        
        item_code = self.ITEM_CODES[product_lower]
        
        try:
            # Get export quantity and value
            print(f"  → Querying item code: {item_code}")
            
            # Get data using faostat package with simpler parameters
            print(f"  → Downloading...")
            
            try:
                df = get_data(
                    domain_code='TM',  # Trade: Crops and livestock products
                    area=self.TUNISIA_CODE,
                    item=item_code,
                    element=['5910', '5922'],  # Export quantity and value
                    year=list(range(start_year, end_year + 1))
                )
            except TypeError:
                # Try alternative parameter format
                df = get_data(
                    domain_code='TM',
                    pars={
                        'area': [self.TUNISIA_CODE],
                        'item': [item_code],
                        'element': ['5910', '5922'],
                        'year': list(range(start_year, end_year + 1))
                    }
                )
            
            if df is None or df.empty:
                print(f"  ❌ No data returned")
                return pd.DataFrame()
            
            print(f"  ✅ Retrieved {len(df)} records")
            
            # Process the data
            results = self._process_faostat_data(df, product)
            
            return results
            
        except Exception as e:
            print(f"  ❌ Error: {e}")
            return pd.DataFrame()
    
    def _process_faostat_data(self, df, product):
        """Process raw FAOSTAT data into usable format"""
        results = []
        
        # Group by year and partner
        grouped = df.groupby(['Year', 'Reporter Countries', 'Partner Countries', 'Element'])
        
        for (year, reporter, partner, element), group in grouped:
            # Skip if not export data
            if reporter != 'Tunisia':
                continue
            
            # Try to pair quantity and value for same year/partner
            year_partner_data = df[
                (df['Year'] == year) & 
                (df['Partner Countries'] == partner)
            ]
            
            quantity_data = year_partner_data[
                year_partner_data['Element Code'] == self.ELEMENT_CODES['export_quantity']
            ]
            value_data = year_partner_data[
                year_partner_data['Element Code'] == self.ELEMENT_CODES['export_value']
            ]
            
            if not quantity_data.empty and not value_data.empty:
                quantity_tonnes = quantity_data['Value'].iloc[0]
                value_1000usd = value_data['Value'].iloc[0]
                
                # Calculate price per kg
                if quantity_tonnes > 0:
                    quantity_kg = quantity_tonnes * 1000
                    value_usd = value_1000usd * 1000
                    price_per_kg = value_usd / quantity_kg
                else:
                    quantity_kg = 0
                    value_usd = 0
                    price_per_kg = 0
                
                results.append({
                    'source': 'FAOSTAT_Enhanced',
                    'year': year,
                    'product': product,
                    'partner': partner,
                    'quantity_tonnes': quantity_tonnes,
                    'quantity_kg': quantity_kg,
                    'value_1000usd': value_1000usd,
                    'value_usd': value_usd,
                    'price_per_kg': price_per_kg,
                    'unit': 'tonnes'
                })
        
        result_df = pd.DataFrame(results)
        
        if not result_df.empty:
            print(f"  📈 Processed {len(result_df)} year-partner combinations")
            print(f"  💰 Price range: ${result_df['price_per_kg'].min():.2f} - ${result_df['price_per_kg'].max():.2f} per kg")
        
        return result_df
    
    def _get_generic_export_data(self, product, start_year, end_year):
        """Fallback for products not in predefined list"""
        print(f"  ⚠️  Product '{product}' not in predefined list")
        print(f"  → Available products: {', '.join(self.ITEM_CODES.keys())}")
        return pd.DataFrame()
    
    def get_all_destinations(self, product, start_year, end_year):
        """
        Get export data broken down by destination country
        
        Returns:
            DataFrame with detailed per-country export data
        """
        print(f"\n🌍 Getting destination breakdown for {product}")
        
        df = self.get_detailed_export_data(product, start_year, end_year)
        
        if df.empty:
            return df
        
        # Group by destination
        summary = df.groupby('partner').agg({
            'quantity_kg': 'sum',
            'value_usd': 'sum',
        }).reset_index()
        
        summary['avg_price_per_kg'] = summary['value_usd'] / summary['quantity_kg']
        summary = summary.sort_values('value_usd', ascending=False)
        
        print("\n📊 Top Destinations:")
        print(summary.head(10).to_string())
        
        return df


def main():
    """Test the enhanced collector"""
    collector = EnhancedFAOSTATCollector()
    
    # Test with olive oil
    product = 'olive oil'
    start_year = 2018
    end_year = 2022
    
    print("=" * 70)
    print(f"Testing Enhanced FAOSTAT Collector")
    print(f"Product: {product}, Years: {start_year}-{end_year}")
    print("=" * 70)
    
    # Get data
    df = collector.get_detailed_export_data(product, start_year, end_year)
    
    if not df.empty:
        print("\n" + "=" * 70)
        print("RESULTS")
        print("=" * 70)
        print(df.to_string())
        
        # Save to CSV
        output_file = f'{product.replace(" ", "_")}_faostat_enhanced.csv'
        df.to_csv(output_file, index=False)
        print(f"\n💾 Saved to: {output_file}")
    else:
        print("\n❌ No data retrieved")


if __name__ == '__main__':
    main()
