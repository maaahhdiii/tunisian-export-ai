"""
FAOSTAT & UN Comtrade Data Converter
Converts raw export data to price per kilo format

FAOSTAT Structure:
- Line 1: Quantity in tons
- Line 2: Value in 1000 USD
→ Calculate: price_per_kg = (value_1000_usd * 1000) / (tons * 1000)

UN_Comtrade Structure:
- Total Value in USD
- Total Quantity in kg
→ Calculate: price_per_kg = value_usd / quantity_kg
"""

import pandas as pd
import numpy as np


def convert_faostat_to_price_per_kg(df):
    """
    Convert FAOSTAT paired rows (tons, 1000 USD) to price per kg
    
    Args:
        df: DataFrame with FAOSTAT data
    
    Returns:
        DataFrame with year, quantity_tons, value_usd, price_per_kg
    """
    results = []
    
    # Process pairs of rows
    fao_data = df[df['Source'] == 'FAOSTAT'].reset_index(drop=True)
    
    for i in range(0, len(fao_data), 2):
        if i + 1 >= len(fao_data):
            break
        
        # First row: quantity in tons
        tons_row = fao_data.iloc[i]
        # Second row: value in 1000 USD
        value_row = fao_data.iloc[i + 1]
        
        year = tons_row['Year']
        item = tons_row['Item']
        tons = float(tons_row['Value'])
        value_1000_usd = float(value_row['Value'])
        
        # Convert to standard units
        quantity_kg = tons * 1000  # tons to kg
        value_usd = value_1000_usd * 1000  # 1000 USD to USD
        
        # Calculate price per kg
        if quantity_kg > 0:
            price_per_kg = value_usd / quantity_kg
        else:
            price_per_kg = 0
        
        results.append({
            'source': 'FAOSTAT',
            'year': year,
            'item': item,
            'quantity_kg': quantity_kg,
            'value_usd': value_usd,
            'price_per_kg': price_per_kg
        })
    
    return pd.DataFrame(results)


def convert_comtrade_to_price_per_kg(df):
    """
    Convert UN Comtrade data to price per kg
    
    Args:
        df: DataFrame with UN_Comtrade data
    
    Returns:
        DataFrame with year, quantity_kg, value_usd, price_per_kg
    """
    results = []
    
    comtrade_data = df[df['Source'] == 'UN_Comtrade'].reset_index(drop=True)
    
    for _, row in comtrade_data.iterrows():
        year = row['Year']
        value_usd = float(row['Value USD'])
        quantity_kg = float(row['Quantity kg'])
        
        # Calculate price per kg
        if quantity_kg > 0:
            price_per_kg = value_usd / quantity_kg
        else:
            price_per_kg = 0
        
        results.append({
            'source': 'UN_Comtrade',
            'year': year,
            'item': 'Olive oil',  # From filename
            'quantity_kg': quantity_kg,
            'value_usd': value_usd,
            'price_per_kg': price_per_kg
        })
    
    return pd.DataFrame(results)


def clean_export_data(input_file, output_file='cleaned_export_data.csv'):
    """
    Main cleaning function
    
    Args:
        input_file: Path to input CSV with mixed FAOSTAT/Comtrade data
        output_file: Path to output cleaned CSV
    """
    print("=" * 70)
    print("🧹 EXPORT DATA CLEANER - Price Per Kilo Converter")
    print("=" * 70)
    
    print(f"\n📂 Loading data from: {input_file}")
    
    # Read the file - it has multiple header sections
    with open(input_file, 'r') as f:
        content = f.read()
    
    # Split by empty lines to separate FAOSTAT and Comtrade sections
    sections = content.split('\n\n')
    
    # Parse FAOSTAT section
    faostat_lines = [line for line in sections[0].split('\n') if line.strip()]
    faostat_df = pd.read_csv(pd.io.common.StringIO('\n'.join(faostat_lines)))
    
    # Parse Comtrade section (if exists)
    if len(sections) > 1 and sections[1].strip():
        comtrade_lines = [line for line in sections[1].split('\n') if line.strip()]
        comtrade_df = pd.read_csv(pd.io.common.StringIO('\n'.join(comtrade_lines)))
    else:
        comtrade_df = pd.DataFrame()
    
    print(f"✅ Loaded {len(faostat_df)} FAOSTAT records")
    print(f"✅ Loaded {len(comtrade_df)} UN Comtrade records")
    
    # Convert FAOSTAT data
    print("\n🔄 Converting FAOSTAT data...")
    fao_cleaned = convert_faostat_to_price_per_kg(faostat_df)
    print(f"  → Processed {len(fao_cleaned)} years")
    
    # Convert Comtrade data
    comtrade_cleaned = pd.DataFrame()
    if not comtrade_df.empty:
        print("\n🔄 Converting UN Comtrade data...")
        comtrade_cleaned = convert_comtrade_to_price_per_kg(comtrade_df)
        print(f"  → Processed {len(comtrade_cleaned)} years")
    
    # Combine datasets
    print("\n📊 Combining datasets...")
    combined = pd.concat([fao_cleaned, comtrade_cleaned], ignore_index=True)
    combined = combined.sort_values('year')
    
    # Add summary statistics
    print("\n" + "=" * 70)
    print("📊 PRICE STATISTICS")
    print("=" * 70)
    
    for source in combined['source'].unique():
        source_data = combined[combined['source'] == source]
        print(f"\n{source}:")
        print(f"  Years: {source_data['year'].min()} - {source_data['year'].max()}")
        print(f"  Avg Price/kg: ${source_data['price_per_kg'].mean():.2f}")
        print(f"  Min Price/kg: ${source_data['price_per_kg'].min():.2f}")
        print(f"  Max Price/kg: ${source_data['price_per_kg'].max():.2f}")
        print(f"  Total Volume: {source_data['quantity_kg'].sum() / 1_000_000:.2f} million kg")
        print(f"  Total Value: ${source_data['value_usd'].sum() / 1_000_000:.2f} million USD")
    
    # Save cleaned data
    print(f"\n💾 Saving cleaned data to: {output_file}")
    combined.to_csv(output_file, index=False)
    print(f"✅ Saved {len(combined)} records")
    
    # Show sample
    print("\n📋 Sample of cleaned data:")
    print(combined.head(10).to_string())
    
    print("\n" + "=" * 70)
    print("✅ Conversion complete!")
    print("=" * 70)
    
    return combined


def main():
    """Main entry point"""
    import argparse
    
    parser = argparse.ArgumentParser(
        description='Convert FAOSTAT & UN Comtrade export data to price per kilo'
    )
    parser.add_argument('input', help='Input CSV file')
    parser.add_argument('-o', '--output', default='cleaned_export_data.csv',
                        help='Output CSV file')
    
    args = parser.parse_args()
    
    clean_export_data(args.input, args.output)


if __name__ == '__main__':
    main()
