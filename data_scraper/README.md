# Tunisia Export Data Platform 🌍

AI-powered web application for searching Tunisian agricultural export data from FAOSTAT and UN Comtrade.

## 🚀 Quick Start

**Easy Way (Windows):**
```batch
Double-click start.bat
```
This will:
- Check Python installation
- Install required packages if needed
- Start the Flask API server
- Display the web interface link

**Manual Way:**
```bash
# Install dependencies
pip install sentence-transformers faostat flask flask-cors pandas requests

# Start server
python web_api.py

# Open web interface
# Navigate to: file:///D:/javaagrecultur/data_scraper/index.html
```

## ✨ Features

- 🤖 **AI-Powered Search** - Handles typos, French, Arabic, natural language
- 📊 **Real Data** - FAOSTAT & UN Comtrade APIs  
- 💾 **CSV Export** - Download combined results
- 🎨 **Modern UI** - Beautiful gradient design
✅ **Quarterly Data** - FAOSTAT provides quarterly breakdowns (Q1-Q4)  
✅ **Annual Comtrade Data** - UN Comtrade aggregated by year  
✅ **CSV Download** - Export search results as CSV  
✅ **Real-time API** - Fresh data from official sources  

## 🔍 Search Examples

Try these in the search box:
- `"oliv"` → Finds "Olive oil"
- `"huile d'olive"` → Finds "Olive oil" (French!)
- `"tomat"` → Finds "Tomatoes"
- `"I need dates"` → Finds "Dates")  

## Data Sources

**FAOSTAT** - Food and Agriculture Organization statistics (quarterly)  
**UN Comtrade** - United Nations trade database (annual)

## Output Format

Results include:
- Year and quarter/period
- Product name (exactly matched)
- Export values and volumes
- Price calculations

Perfect for AI training and market analysis! 📊
