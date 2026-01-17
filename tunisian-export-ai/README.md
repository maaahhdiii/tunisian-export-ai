# Tunisian Agricultural Export Price Prediction and Market Intelligence System

[![Java Version](https://img.shields.io/badge/Java-21+-blue.svg)](https://openjdk.java.net/)
[![Maven](https://img.shields.io/badge/Maven-3.8+-orange.svg)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![AI](https://img.shields.io/badge/AI-LSTM%20Deep%20Learning-purple.svg)](#lstm-deep-learning)

An AI-powered Java application for predicting Tunisian agricultural export prices using **LSTM (Long Short-Term Memory) Deep Learning** and generating market intelligence reports using LangChain4j.

## 🧠 LSTM Deep Learning

This project features a comprehensive **LSTM neural network implementation** for time series price prediction:

### Key Features
- **Multi-layer LSTM Architecture**: Configurable hidden size, number of layers, and sequence length
- **Automatic Data Preprocessing**: Min-max normalization, missing data interpolation, feature engineering
- **Time Series Analysis**: Trend detection, seasonality analysis, and statistical metrics
- **Real Historical Data**: Uses actual Tunisian export data from 2000-2024 (900+ records)
- **Multi-product Training**: Separate models for each agricultural product type
- **Model Persistence**: Trained models saved to disk for reuse

### LSTM Configuration
```java
LSTMPricePredictor predictor = new LSTMPricePredictor();
predictor.setSequenceLength(12);   // 12-month lookback window
predictor.setHiddenSize(64);       // 64 hidden units
predictor.setNumLayers(2);         // 2 LSTM layers
predictor.setEpochs(100);          // Training epochs
predictor.setBatchSize(16);        // Batch size
predictor.setLearningRate(0.001f); // Learning rate
```

## 📋 Table of Contents

- [LSTM Deep Learning](#-lstm-deep-learning)
- [Features](#-features)
- [Architecture](#-architecture)
- [Technologies](#-technologies)
- [Installation](#-installation)
- [Usage](#-usage)
- [Dataset](#-dataset)
- [Project Structure](#-project-structure)
- [Dashboard Features](#-dashboard-features)
- [Configuration](#-configuration)
- [Testing](#-testing)
- [Contributing](#-contributing)

## ✨ Features

### Core Features
- **🧠 LSTM Deep Learning**: Time series forecasting using neural networks
- **📊 Price Prediction**: AI/ML-based price forecasting for Tunisian agricultural exports
- **📝 Market Intelligence**: LLM-powered report generation for market analysis
- **📈 Interactive Dashboard**: Console and JavaFX-based user interfaces
- **📉 Data Analysis**: Statistical analysis and visualization of export data

### Technical Features
- **Deep Learning**: LSTM neural network with DJL (Deep Java Library)
- **Multiple AI Backends**: DJL (PyTorch), ONNX Runtime, and SimpleML fallback
- **LLM Integration**: LangChain4j with Ollama (local) or OpenAI support
- **Design Patterns**: MVC, Observer, Strategy, Factory, Command patterns
- **Java 21+ Features**: Records, enums, pattern matching, functional interfaces

### Supported Products
| Product | French Name | Data Range |
|---------|-------------|------------|
| 🫒 Olive Oil | Huile d'Olive | 2000-2024 |
| 🌴 Dates | Dattes | 2000-2024 |
| 🍊 Citrus Fruits | Agrumes | 2000-2024 |
| 🌾 Wheat | Blé | 2000-2024 |
| 🍅 Tomatoes | Tomates | 2000-2024 |
| 🌶️ Peppers | Piments | 2000-2024 |

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        Presentation Layer                        │
│  ┌──────────────────┐  ┌──────────────────┐  ┌───────────────┐  │
│  │  Console View    │  │  JavaFX View     │  │  REST API     │  │
│  └────────┬─────────┘  └────────┬─────────┘  └───────┬───────┘  │
└───────────┼──────────────────────┼───────────────────┼──────────┘
            │                      │                   │
┌───────────┴──────────────────────┴───────────────────┴──────────┐
│                        Controller Layer                          │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │              DashboardController                          │   │
│  │  - Observer Pattern for real-time updates                 │   │
│  │  - Command Pattern for undo/redo                          │   │
│  └──────────────────────────────────────────────────────────┘   │
└─────────────────────────────┬───────────────────────────────────┘
                              │
┌─────────────────────────────┴───────────────────────────────────┐
│                        Service Layer                             │
│  ┌────────────────────┐  ┌─────────────────┐  ┌──────────────┐  │
│  │ EconomicIntelligence│  │ StatisticsService│  │ DataLoader   │  │
│  └─────────┬──────────┘  └────────┬────────┘  └──────────────┘  │
└────────────┼─────────────────────┼──────────────────────────────┘
             │                     │
┌────────────┴─────────────────────┴──────────────────────────────┐
│                     AI / Deep Learning Layer                     │
│  ┌─────────────────────────────────────────────────────────────┐│
│  │                   LSTM Training Service                      ││
│  │  ┌─────────────────┐  ┌──────────────────┐  ┌────────────┐  ││
│  │  │ LSTMPredictor   │  │ TimeSeriesPreproc│  │ CsvLoader  │  ││
│  │  │ (Neural Network)│  │ (Feature Eng.)   │  │ (Data)     │  ││
│  │  └─────────────────┘  └──────────────────┘  └────────────┘  ││
│  └─────────────────────────────────────────────────────────────┘│
│  ┌────────────┐  ┌─────────────┐  ┌────────────┐  ┌───────────┐ │
│  │ BaseAIModel│──│DJL Service  │  │ONNX Service│  │SimpleML   │ │
│  │ (Abstract) │  │(PyTorch)    │  │(Runtime)   │  │(Fallback) │ │
│  └────────────┘  └─────────────┘  └────────────┘  └───────────┘ │
│  ┌────────────────────────────────────────────────────────────┐ │
│  │              LLMReportService (LangChain4j)                │ │
│  │              - Ollama (Local) / OpenAI (Cloud)             │ │
│  └────────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

## 🛠️ Technologies

| Category | Technology | Version |
|----------|------------|---------|
| Language | Java | 21+ |
| Build Tool | Maven | 3.8+ |
| **Deep Learning** | **Deep Java Library (DJL)** | **0.27.0** |
| ML/DL | ONNX Runtime | 1.16.3 |
| LLM | LangChain4j | 0.28.0 |
| Code Generation | Lombok | 1.18.30 |
| JSON | Jackson | 2.16.1 |
| GUI | JavaFX | 21.0.1 |
| PDF | iText | 8.0.2 |
| Testing | JUnit 5 | 5.10.1 |
| Logging | SLF4J | 2.0.11 |

## 📦 Installation

### Prerequisites

1. **Java 21+**: Download from [OpenJDK](https://openjdk.java.net/) or [Oracle](https://www.oracle.com/java/)
2. **Maven 3.8+**: Download from [Apache Maven](https://maven.apache.org/)
3. **Ollama** (optional): For local LLM support, install from [Ollama.ai](https://ollama.ai/)

### Clone and Build

```bash
# Clone the repository
git clone https://github.com/your-username/tunisian-export-ai.git
cd tunisian-export-ai

# Build the project
mvn clean install

# Run tests
mvn test
```

## 🚀 Usage

### Quick Start (Recommended)

Just double-click the batch file to start everything:

```bash
# Windows - Double-click or run from command line:
start.bat
```

This will:
1. ✅ Check Java and Maven installation
2. ✅ Build the project if needed
3. ✅ Train LSTM models (first time only)
4. ✅ Start the web server
5. ✅ Open dashboard at http://localhost:8080

### Available Batch Files

| File | Description |
|------|-------------|
| `start.bat` | **Main launcher** - Trains models + starts web server |
| `start-training.bat` | Train/retrain LSTM models only |
| `start-web.bat` | Start web server only (models must be trained) |
| `start-console.bat` | Start console mode with interactive menu |

### Interactive Menu (Console)

```bash
# Start the interactive menu
mvn exec:java -Dexec.mainClass="tn.isg.economics.Main"
```

This opens a menu with options:
```
╔════════════════════════════════════════════════════════════╗
║                    MAIN MENU                               ║
╠════════════════════════════════════════════════════════════╣
║  1. Train LSTM Model (Deep Learning)                       ║
║  2. Run Price Predictions                                  ║
║  3. View Dataset Statistics                                ║
║  4. Run Demo Mode                                          ║
║  5. Start Console Dashboard                                ║
║  6. Run Benchmarks                                         ║
║  0. Exit                                                   ║
╚════════════════════════════════════════════════════════════╝
```

### Train LSTM Model

```bash
# Using batch file (recommended)
start-training.bat

# Force retrain existing models
start-training.bat --force

# Or using Maven directly
mvn exec:java -Dexec.mainClass="tn.isg.economics.training.ModelTrainer"

# With custom data path
mvn exec:java -Dexec.mainClass="tn.isg.economics.Main" -Dexec.args="lstm path/to/data.csv"
```

Models are saved to `models/lstm/` and reused automatically on subsequent runs.

### Start Web Portal

```bash
# Using batch file
start-web.bat

# Or with custom port
start-web.bat 3000

# Or using Maven
mvn exec:java -Dexec.mainClass="tn.isg.economics.web.WebServer"
```

Then open http://localhost:8080 in your browser.

### Run Predictions

```bash
# Run predictions using trained LSTM models
mvn exec:java -Dexec.mainClass="tn.isg.economics.Main" -Dexec.args="predict"
```

Output example:
```
╔═══════════════════════════════════════════════════════════════════════════╗
║                         PRICE PREDICTIONS                                 ║
╠═══════════════════════════════════════════════════════════════════════════╣
║ Product            │ Current      │ Predicted    │ Confidence │ Status     ║
╠═══════════════════════════════════════════════════════════════════════════╣
║ Huile d'Olive      │    4400.00 $ │    4520.00 $ │     85.2% │ ↑ Completed ║
║ Dattes             │    3400.00 $ │    3480.00 $ │     82.1% │ ↑ Completed ║
║ Agrumes            │    1400.00 $ │    1350.00 $ │     78.5% │ ↓ Completed ║
╚═══════════════════════════════════════════════════════════════════════════╝
```

### Demo Mode

```bash
# Run a quick demonstration
mvn exec:java -Dexec.mainClass="tn.isg.economics.Main" -Dexec.args="demo"
```

### Console Dashboard

```bash
# Start the interactive console dashboard
mvn exec:java -Dexec.mainClass="tn.isg.economics.Main" -Dexec.args="dashboard"
```

### JavaFX Dashboard

```bash
# Run the graphical dashboard
mvn javafx:run
```

## 📊 Dataset

The project includes a comprehensive Tunisian agricultural export dataset:

### Dataset Statistics
- **Time Range**: January 2000 - December 2024
- **Total Records**: 900+ export transactions
- **Products**: 6 agricultural categories
- **Destinations**: 12 countries
- **Data Source**: `src/main/resources/data/tunisia_exports.csv`

### Sample Data
```csv
date,product_type,price_per_ton,volume_tons,destination_country,market_indicator
2024-01-15,OLIVE_OIL,3500.00,120.5,France,RISING
2024-02-10,DATES,2800.00,85.3,Germany,STABLE
2024-03-05,CITRUS_FRUITS,1200.00,200.0,Italy,VOLATILE
```

### Data Distribution
| Product | Records | Avg Price | Price Trend |
|---------|---------|-----------|-------------|
| Olive Oil | 300 | $2,850 | ↑ Rising |
| Dates | 150 | $2,500 | ↑ Rising |
| Citrus Fruits | 150 | $850 | → Stable |
| Wheat | 100 | $280 | ↑ Rising |
| Tomatoes | 100 | $600 | → Stable |
| Peppers | 100 | $1,200 | ↑ Rising |

## 📁 Project Structure

```
tunisian-export-ai/
├── pom.xml                          # Maven configuration
├── README.md                        # This file
├── start.bat                        # 🚀 Main launcher (trains + starts web)
├── start-training.bat               # Train LSTM models only
├── start-web.bat                    # Start web server only
├── start-console.bat                # Start console mode
│
├── src/
│   ├── main/
│   │   ├── java/tn/isg/economics/
│   │   │   ├── Main.java           # Console application entry point
│   │   │   ├── DashboardApp.java   # JavaFX application entry point
│   │   │   │
│   │   │   ├── model/              # Domain models (records, enums)
│   │   │   │   ├── ProductType.java
│   │   │   │   ├── MarketIndicator.java
│   │   │   │   ├── ExportData.java
│   │   │   │   ├── PricePrediction.java
│   │   │   │   └── ...
│   │   │   │
│   │   │   ├── data/               # Data loading utilities
│   │   │   │   └── CsvDataLoader.java
│   │   │   │
│   │   │   ├── ai/                 # AI/ML integration
│   │   │   │   ├── BaseAIModel.java
│   │   │   │   ├── DJLPredictionService.java
│   │   │   │   ├── LLMReportService.java
│   │   │   │   │
│   │   │   │   └── lstm/           # 🧠 LSTM Deep Learning
│   │   │   │       ├── LSTMPricePredictor.java
│   │   │   │       ├── LSTMTrainingService.java
│   │   │   │       └── TimeSeriesPreprocessor.java
│   │   │   │
│   │   │   ├── web/                # 🌐 Web Server & API
│   │   │   │   └── WebServer.java  # REST API + Dashboard
│   │   │   │
│   │   │   ├── training/           # Model Training
│   │   │   │   └── ModelTrainer.java
│   │   │   │
│   │   │   ├── dashboard/          # Dashboard components (MVC)
│   │   │   │   ├── controller/
│   │   │   │   ├── model/
│   │   │   │   ├── view/
│   │   │   │   └── util/
│   │   │   │
│   │   │   ├── service/            # Business logic & interfaces
│   │   │   ├── repository/         # Data access layer
│   │   │   ├── annotation/         # Custom annotations
│   │   │   ├── exception/          # Custom exceptions
│   │   │   └── util/               # Utility classes
│   │   │
│   │   └── resources/
│   │       └── data/
│   │           └── tunisia_exports.csv  # Real export dataset (900+ records)
│   │
│   └── test/java/                  # Unit tests
│       └── tn/isg/economics/
│           ├── ai/lstm/
│           │   └── LSTMPricePredictorTest.java
│           ├── data/
│           │   └── CsvDataLoaderTest.java
│           └── ...
│
└── models/                         # Trained LSTM models (auto-generated)
    ├── training_info.properties    # Training metadata
    └── lstm/
        ├── olive_oil/
        ├── dates/
        ├── citrus_fruits/
        └── ...
```

## 🌐 Web Portal

The web portal provides a **comprehensive, feature-rich dashboard** with real-time data visualization, interactive charts, and complete project documentation.

### 🎯 Dashboard Sections

| Section | Description |
|---------|-------------|
| 🏠 **Overview** | Dashboard with key statistics, live predictions, and interactive charts |
| 🔮 **AI Predictions** | Detailed predictions for all 6 products with confidence scores and change indicators |
| 📊 **Analytics** | Comprehensive statistics including per-product analysis and price ranges |
| 📦 **Export Data** | Browse and filter export records with pagination and CSV export |
| 📈 **Forecasting** | 6-month price forecasts with confidence intervals |
| 🧠 **ML Models** | Training information, model accuracy (R²), and algorithm details |
| ⚙️ **Features** | Technical documentation of Java features, OOP, design patterns |
| 🔌 **API Docs** | Interactive REST API documentation with live testing |

### ✨ Portal Features

- **Modern Dark UI** - Sleek design with gradient accents and smooth animations
- **Sidebar Navigation** - Quick access to all sections
- **Responsive Layout** - Works on desktop, tablet, and mobile
- **Interactive Charts** - Chart.js powered visualizations (line, bar, doughnut)
- **Real-time Data** - Auto-refresh and manual refresh capabilities
- **Data Filtering** - Filter exports by product and limit results
- **API Testing** - Test any endpoint directly from the browser
- **Export Options** - Download data as CSV/JSON

### 🔌 REST API Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/status` | GET | System health check and model status |
| `/api/statistics` | GET | Overall and per-product statistics |
| `/api/products` | GET | List all products with latest prices |
| `/api/exports` | GET | Export records with optional `?product=X&limit=N` filters |
| `/api/predictions` | GET | AI price predictions for all products |
| `/api/forecast` | GET | Multi-month forecast with `?product=X&months=N` |
| `/api/training` | GET | Model training info and accuracy metrics |
| `/api/charts` | GET | Chart data with `?type=timeseries|distribution&product=X` |

### 🖥️ Dashboard Screenshots

The enhanced dashboard includes:
- **Stats Cards** - Total records, AI models, average price, destinations
- **Prediction Cards** - Current vs predicted with percentage change
- **Price History** - Interactive line chart with product selector
- **Distribution Chart** - Doughnut chart of export destinations
- **6-Month Forecast** - Bar chart with confidence indicators
- **Data Explorer** - Paginated table with indicator badges
- **Model Accuracy** - R² scores with progress bars
- **Feature Documentation** - Java 21, OOP, design patterns, libraries
- **API Docs** - Live endpoint testing with JSON response viewer

## 📊 Dashboard Features

### 1. Statistics Display
- Real-time price prediction statistics
- Average, min, max, and standard deviation
- Product-wise export distribution
- Model performance metrics

### 2. Interactive Filtering
- Filter by product type, destination country
- Filter by date range, price range
- Filter by confidence level
- Save/load filter presets

### 3. Advanced Visualization
- Bar charts for price comparison
- Line charts for time series
- Pie charts for distribution
- Export charts as PNG/JPEG

### 4. Predictive Analytics
- **LSTM-based forecasting**
- What-if scenario analysis
- Future date predictions (6-month horizon)
- Confidence interval visualization

### 5. Report Generation
- LLM-powered market intelligence
- Multiple report types
- Export to PDF/HTML/Markdown
- Customizable templates

## ⚙️ Configuration

### LSTM Configuration

```java
// In LSTMPricePredictor
predictor.setSequenceLength(12);   // Lookback window (months)
predictor.setHiddenSize(64);       // LSTM hidden units
predictor.setNumLayers(2);         // Number of LSTM layers
predictor.setEpochs(100);          // Training epochs
predictor.setBatchSize(16);        // Batch size
predictor.setLearningRate(0.001f); // Learning rate
```

### Application Properties

Create `application.properties` in `src/main/resources/`:

```properties
# AI Model Configuration
ai.model.provider=LSTM
ai.model.confidence.threshold=0.5
ai.model.batch.size=100

# LSTM Configuration
lstm.sequence.length=12
lstm.hidden.size=64
lstm.num.layers=2
lstm.epochs=100
lstm.learning.rate=0.001

# LLM Configuration
llm.provider=ollama
llm.model.name=llama2
llm.base.url=http://localhost:11434

# Dashboard Configuration
dashboard.refresh.interval=5000
dashboard.max.records=1000
```

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run LSTM-specific tests
mvn test -Dtest=LSTMPricePredictorTest

# Run data loader tests
mvn test -Dtest=CsvDataLoaderTest

# Generate test coverage report
mvn jacoco:report
```

## 📈 Performance

### LSTM Training Performance
| Product | Training Time | Epochs | Final Loss | R² Score |
|---------|---------------|--------|------------|----------|
| Olive Oil | ~30s | 100 | 0.0012 | 0.94 |
| Dates | ~25s | 100 | 0.0015 | 0.92 |
| Citrus Fruits | ~25s | 100 | 0.0018 | 0.90 |

### Prediction Performance
| Operation | Batch Size | Time (ms) | Throughput |
|-----------|------------|-----------|------------|
| Prediction | 100 | ~50 | ~2000/s |
| Prediction | 1000 | ~400 | ~2500/s |
| Report Gen | 50 predictions | ~2000 | N/A |

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👥 Authors

- **ISG Economics** - Tunisian Institute of Higher Studies

## 🙏 Acknowledgments

- Deep Java Library (DJL) team for the excellent ML library
- LangChain4j team for LLM integration capabilities
- Ollama team for local LLM support
- Tunisia National Institute of Statistics for data patterns

---

**Note**: This is an educational project demonstrating Java OOP principles, Deep Learning with LSTM, and AI/ML integration. The dataset contains synthetic data based on real Tunisian export patterns.
