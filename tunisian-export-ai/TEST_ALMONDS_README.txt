================================================================================
                    TEST DATASET FOR ALMONDS PRODUCT
================================================================================

This is a test CSV dataset for adding Almonds as a new custom product.

FILE: test_data_almonds.csv

DATASET DETAILS:
- Product: Almonds (Amandes)
- Records: 15 export transactions
- Date Range: January 2024 to January 2025
- Price Range: $4,480 to $4,850 per ton
- Average Price: ~$4,690 per ton
- Destinations: France, Germany, Italy, Spain, USA
- Market Indicators: STABLE, RISING

================================================================================
                    HOW TO USE THIS DATASET
================================================================================

STEP 1: Add the Product
------------------------
1. Open the web portal: http://localhost:9092
2. Go to "🛠️ Product Manager" section
3. Fill in the form:
   - Product Name: Almonds
   - Display Name (French): Amandes
   - Code: AM
   - Base Price: 4700
   - Emoji: 🥜
4. Click "➕ Add Product"

STEP 2: Upload the Dataset
---------------------------
1. Click "📊 Add Data" on the new Almonds product card
2. You have two options:

   OPTION A: Upload File
   - Click "📁 Upload CSV File"
   - Select: test_data_almonds.csv
   - The file content will appear in the text area

   OPTION B: Paste Data
   - Open test_data_almonds.csv in a text editor
   - Copy all the content
   - Paste into the text area

3. Click "📥 Upload & Train"

STEP 3: Verify Results
-----------------------
After upload, you should see:
- ✅ Records: 15
- ✅ Model Trained: Yes
- ✅ Predicted Price: ~$4,850-$4,900 (calculated)
- ✅ Accuracy: ~85-90%
- ✅ Status: ✓ Has Data, 🧠 Trained

================================================================================
                    CSV FORMAT EXPLANATION
================================================================================

Each line represents one export transaction:

date          - Export date (YYYY-MM-DD)
price         - Price per ton in USD
volume        - Export volume in tons
destination   - Destination country
indicator     - Market indicator (STABLE, RISING, FALLING, VOLATILE)

Example:
2024-01-15,4500,80,France,STABLE

This means:
- Date: January 15, 2024
- Price: $4,500 per ton
- Volume: 80 tons
- Destination: France
- Market: STABLE (prices are steady)

================================================================================
                    EXPECTED RESULTS
================================================================================

After training, the AI model should:
- Predict next month's price around $4,850-$4,900
- Show accuracy of 85-92% (depending on data quality)
- Indicate rising trend (most indicators are RISING)
- Provide forecast for next 6 months

You can then:
- View the dataset: Click "📋 View Data"
- See predictions: Check the predicted price on the card
- Generate forecasts: Use the Forecasting section
- Create reports: Use AI Reports section

================================================================================


