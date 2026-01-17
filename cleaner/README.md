# AI Data Cleaner for Tunisian Export Data

## Overview

This AI-powered data cleaner validates and cleans CSV export data for the `tunisian-export-ai` Java project.

## Features

✅ **AI Product Name Standardization**  
- Uses semantic AI matching to handle typos, variations, and multiple languages
- Example: "oliv" → "olive oil", "huile d'olive" → "olive oil"

✅ **Statistical Anomaly Detection**  
- Detects price outliers (>3 standard deviations from mean)
- Flags unrealistic volumes (>1 million tons)

✅ **Data Validation**  
- Date parsing and validation
- Destination country verification
- Market indicator standardization

✅ **Comprehensive Reporting**  
- Creates cleaned CSV output
- Generates issues report for problematic records

## Installation

```bash
# Install dependencies
pip install pandas numpy

# AI features require sentence-transformers (optional)
pip install sentence-transformers
```

## Usage

### Basic Usage

```bash
python ai_data_cleaner.py input.csv
```

This creates:
- `input_cleaned.csv` - Cleaned data
- `input_cleaned_issues.csv` - List of issues found

### Specify Output File

```bash
python ai_data_cleaner.py input.csv -o cleaned_data.csv
```

### From Python

```python
from ai_data_cleaner import AIDataCleaner

cleaner = AIDataCleaner()
cleaner.clean_data(
    input_file='tunisia_exports.csv',
    output_file='tunisia_exports_cleaned.csv'
)
```

## How It Works

### 1. AI Product Standardization

The cleaner uses the AI search engine from `../data_scraper/ai_search.py` to intelligently match product names:

- Handles typos: "tomatoe" → "tomatoes"
- Handles variations: "olive" → "olive oil"  
- Handles multiple languages: "huile d'olive" → "olive oil"
- Returns confidence score

### 2. Statistical Validation

Computes statistics for each product:
- Mean price/volume
- Standard deviation
- Flags outliers (>3σ from mean)

### 3. Data Validation

- **Dates**: Parses various formats, flags invalid dates
- **Countries**: Validates against known Tunisian export destinations
- **Indicators**: Standardizes to: stable, rising, falling, volatile, unknown
- **Prices/Volumes**: Checks for negative or zero values

## Example Output

```
======================================================================
🤖 AI DATA CLEANER - Tunisian Agricultural Exports
======================================================================

📂 Loading data from: tunisia_exports.csv
✅ Loaded 902 records

📋 Columns: date, product_type, price_per_ton, volume_tons, destination_country, market_indicator

📊 Computing statistics for anomaly detection...

🔍 Cleaning data...

💾 Saving cleaned data to: tunisia_exports_cleaned.csv
✅ Saved 902 records

⚠️  Found 15 records with issues - saved to tunisia_exports_cleaned_issues.csv

======================================================================
📊 CLEANING SUMMARY
======================================================================
Total records: 902
Cleaned records: 902
Records with issues: 15

💰 Price Statistics:
  olive_oil: $2500.00/ton (±$800.00)
  dates: $2300.00/ton (±$200.00)
  tomatoes: $600.00/ton (±$50.00)

✅ Cleaning complete!
======================================================================
```

## Issues Report Format

The `*_issues.csv` file contains:

| row | product | issues |
|-----|---------|--------|
| 125 | OLIVE_OIL | Price anomaly: Price 5000 is 3.1 std devs from mean $2500.00 |
| 342 | DATES | Low confidence product match (65%) |
| 589 | TOMATOES | Unknown country: XYZ |

## Integration with Java Project

To clean data for the Java project:

```bash
# Clean the training data
python ai_data_cleaner.py \
  ../tunisian-export-ai/src/main/resources/data/tunisia_exports.csv \
  -o ../tunisian-export-ai/src/main/resources/data/tunisia_exports_cleaned.csv
```

## Valid Values

### Products (Autocomplete)
olive oil, dates, tomatoes, oranges, mandarins, lemons, grapefruit, apricots, peaches, figs, grapes, strawberries, watermelons, peppers, potatoes, onions, garlic, wheat, barley, almonds, pistachios, harissa, cumin, tuna, sardines, wine, honey, etc. (120+ products)

### Countries
Italy, France, Spain, Germany, USA, Libya, Algeria, Morocco, UK, Belgium, Netherlands, Poland, Austria, Switzerland, Portugal, Greece, Turkey, Egypt, Saudi Arabia, UAE, Qatar

### Market Indicators
stable, rising, falling, volatile, unknown

## Requirements

- Python 3.7+
- pandas
- numpy
- sentence-transformers (optional, for AI features)

## License

MIT
