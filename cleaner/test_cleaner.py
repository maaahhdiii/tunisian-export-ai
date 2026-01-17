"""
Test script for AI data cleaner
Creates sample dirty data and tests the cleaner
"""

import pandas as pd
import os
import sys

# Create sample dirty data
def create_test_data():
    """Create sample CSV with intentional issues"""
    data = {
        'date': [
            '2023-01-15',
            '2023-02-10',
            'INVALID DATE',  # Issue: bad date
            '2023-04-12',
            '2023-05-20',
        ],
        'product_type': [
            'OLIVE_OIL',
            'tomatoe',  # Issue: typo
            'huile',  # French - AI should recognize
            'Dates',
            'strawberies',  # Issue: typo
        ],
        'price_per_ton': [
            3500.00,
            650.00,
            25000.00,  # Issue: Anomaly - way too high
            2400.00,
            800.00,
        ],
        'volume_tons': [
            150.0,
            145.0,
            -50.0,  # Issue: negative volume
            85.0,
            120.0,
        ],
        'destination_country': [
            'Italy',
            'France',
            'UNKNOWN_COUNTRY',  # Issue: invalid country
            'Germany',
            'Spain',
        ],
        'market_indicator': [
            'STABLE',
            'RISING',
            'RANDOM_TEXT',  # Issue: invalid indicator
            'STABLE',
            'VOLATILE',
        ]
    }
    
    df = pd.DataFrame(data)
    test_file = 'test_dirty_data.csv'
    df.to_csv(test_file, index=False)
    print(f"✅ Created test file: {test_file}")
    return test_file


def run_test():
    """Run the cleaner on test data"""
    print("=" * 70)
    print("🧪 TESTING AI DATA CLEANER")
    print("=" * 70)
    
    # Create test data
    test_file = create_test_data()
    
    print("\n📂 Original Data:")
    df = pd.read_csv(test_file)
    print(df.to_string())
    
    # Run cleaner
    print("\n" + "=" * 70)
    print("Running AI Data Cleaner...")
    print("=" * 70 + "\n")
    
    from ai_data_cleaner import AIDataCleaner
    
    cleaner = AIDataCleaner()
    cleaner.clean_data(test_file, 'test_dirty_data_cleaned.csv')
    
    # Show cleaned data
    print("\n📊 Cleaned Data:")
    cleaned_df = pd.read_csv('test_dirty_data_cleaned.csv')
    print(cleaned_df.to_string())
    
    # Show issues if any
    issues_file = 'test_dirty_data_cleaned_issues.csv'
    if os.path.exists(issues_file):
        print("\n⚠️  Issues Found:")
        issues_df = pd.read_csv(issues_file)
        print(issues_df.to_string())
    
    print("\n✅ Test complete!")
    print(f"\nGenerated files:")
    print(f"  - {test_file}")
    print(f"  - test_dirty_data_cleaned.csv")
    if os.path.exists(issues_file):
        print(f"  - {issues_file}")


if __name__ == '__main__':
    run_test()
