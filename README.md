# NutriScan 🍎

**Scan packaged food. Understand what’s inside.**

NutriScan is an Android app that scans packaged-food barcodes, retrieves product and nutrition information from [Open Food Facts](https://world.openfoodfacts.org/), and checks the information against user-entered allergies and health concerns using a simple rule-based analysis.

The app also provides ingredient lists in **English, Hindi, and Marathi** to make packaged-food information easier to read.

> **Disclaimer:** NutriScan is an educational project and is not a medical, diagnostic, or clinically validated nutrition tool. Its results depend on the availability and accuracy of third-party product data and on the app's predefined rules. It does not replace advice from a qualified healthcare professional.

---

## ✨ Features

- **Barcode scanning** — Scan supported product barcodes using the phone camera.
- **Product lookup** — Retrieve product name, ingredients, sugar, and sodium information from Open Food Facts.
- **Local product cache** — Store retrieved product information with Room and check the local database before making another API request.
- **Rule-based food screening** — Compare ingredient text and nutrition values with user-entered allergies and health concerns.
- **Color-coded result** — Display a GREEN, ORANGE, or RED result with a summary and personalized text.
- **Ingredient translations** — View mapped ingredients in English, Hindi, and Marathi.
- **Local profile information** — Save selected user details on the device with SharedPreferences.
- **Separate app screens** — Main screen, analysis form, result screen, and profile section.

---

## 📱 App Flow

1. Open NutriScan and start scanning.
2. Scan a packaged-food barcode.
3. Enter the requested profile details, allergies, and health concerns.
4. NutriScan checks its local product database.
5. If the product is not cached, the app requests it from Open Food Facts.
6. Product information is parsed and stored locally when retrieved from the API.
7. The rule-based analysis evaluates the available ingredients and nutrition data against the user's inputs.
8. View the result, advice, and ingredient list in English, Hindi, or Marathi.

---

## 🧰 Tech Stack

| Technology | Use |
|---|---|
| Java | Android app logic |
| Android SDK | Native Android development |
| XML | Screen layouts |
| Android Activities & Fragments | App screens and reusable UI |
| ZXing / JourneyApps | Barcode scanning |
| Retrofit 2 | HTTP API requests |
| Gson | JSON-to-Java mapping |
| Open Food Facts API | External product data |
| Room | Local database abstraction |
| SQLite | Local database storage |
| SharedPreferences | Small local profile values |
| ViewPager2 & TabLayout | Language pages |
| Material Components | UI components |
| Gradle | Build configuration |

---

## 🏗️ Architecture & Data Flow

```mermaid
flowchart TD
    A[MainActivity] --> B[Barcode Scanner]
    B --> C[Scanned Barcode]
    C --> D[AnalysisActivity]
    D --> E[User Inputs]
    D --> F{Product in Room?}
    F -->|Yes| G[Read Cached Product]
    F -->|No| H[Retrofit Request]
    H --> I[Open Food Facts]
    I --> J[Gson Response Mapping]
    J --> K[Save Product in Room]
    J --> G
    E --> L[Rule-Based Analysis]
    G --> L
    L --> M[AnalysisResult]
    M --> N[ResultsActivity]
    N --> O[Rating and Advice]
    N --> P[Ingredient Language Tabs]
```

### Main components

| Component | Responsibility |
|---|---|
| `MainActivity` | Home screen, launches barcode scanner, navigation to profile |
| `AnalysisActivity` | Receives barcode, collects user input, checks cache, calls API, processes data, performs analysis, prepares results |
| `ResultsActivity` | Displays rating, summary, advice, and language tabs |
| `ProfileActivity` | Profile input and local storage |
| `DietPlanActivity` | Diet-plan screen placeholder |
| `IngredientFragment` | Displays ingredient text for a selected language |
| `OpenFoodFactsService` | Defines the product lookup endpoint |
| `ProductApiData` | API response models used for Gson mapping |
| `Product` | Room entity for cached product information |
| `ProductDao` | Product database queries and operations |
| `ScanHistory` | Room entity intended for scan records |
| `ScanHistoryDao` | Scan-history database operations |
| `AppDatabase` | Room database configuration and access |

The current implementation keeps most product retrieval, analysis, and translation logic inside `AnalysisActivity`. Separating these responsibilities into repository and analysis classes is a possible future improvement.

---

## 🗄️ Local Storage

NutriScan uses Room for product data and scan-history records.

### `products`

Stores cached product details associated with a barcode.

| Field | Description |
|---|---|
| `barcode` | Primary key |
| `productName` | Product name |
| `ingredients` | Ingredient text |
| `sugar` | Sugar value retrieved from product data |
| `sodium` | Sodium value retrieved from product data |
| `lastScanDate` | Timestamp |

### `scan_history`

Designed to store individual scan records.

| Field | Description |
|---|---|
| `id` | Auto-generated primary key |
| `barcode` | Scanned barcode |
| `productName` | Product name |
| `scanDate` | Scan timestamp |

> The current code defines the scan-history database and DAO, but does not yet provide a history screen. Scan-history insertion currently occurs in the API-fetch path; cached-product scans are not recorded as new history entries.

User profile values are stored locally using `SharedPreferences`.

---

## 🧪 How the Analysis Works

The analysis is **rule-based**. It uses ingredient keyword matching and predefined numeric thresholds—not machine learning or an AI service.

The app starts with a GREEN rating and evaluates user-entered information and available product data. Depending on the checks that match, the result may change to ORANGE or RED.

### Checks currently implemented

- **Allergy matching:** Checks user-entered allergy terms against the product's ingredient text. A detected match can set the result to RED.
- **User-entered ingredient concerns:** Checks selected entered terms against ingredient text.
- **Diabetes-related sugar rule:** Uses the current code's sugar thresholds (`> 10` and `> 20`) to assign caution or red status.
- **High-blood-pressure sodium rule:** Uses the current code's sodium thresholds (`> 500 mg` and `> 750 mg`) to assign caution or red status.
- **General sugar check:** A user-entered sugar concern can trigger ORANGE based on the implemented threshold.
- **General ingredient check:** Searches for selected ingredient keywords, including high fructose corn syrup, aspartame, Red 40, MSG, and hydrogenated ingredients.
- **Advice:** Builds a summary and text suggestions based on the rules triggered.

### Result categories

| Result | Meaning in the app |
|---|---|
| 🟢 GREEN | No concern was triggered by the implemented checks |
| 🟠 ORANGE | One or more caution rules were triggered |
| 🔴 RED | A high-priority rule, such as a matching allergy term, was triggered |

**These categories are app-defined screening labels, not medical assessments or validated health classifications.** Nutrition values are based on the fields returned by the API; values may be missing or may not represent a user's serving size.

---

## 🌐 API Integration

NutriScan uses the Open Food Facts product endpoint:

```http
GET https://world.openfoodfacts.org/api/v2/product/{barcode}
```

Retrofit defines the request in `OpenFoodFactsService`. Gson maps the response into the Java models in `ProductApiData`.

The app extracts the product name, ingredients, sugar, and sodium fields it needs. Product names use a fallback approach when the preferred name field is unavailable.

API data availability varies by product. A barcode may not be present in Open Food Facts, and a listed product may have incomplete ingredient or nutrition information.

---

## 🌍 Ingredient Languages

NutriScan includes a local dictionary for selected ingredients in:

- English
- Hindi
- Marathi

The app splits the ingredient text, checks its translation map, and displays mapped terms in the language tabs. If a term has no mapping, the app falls back to displaying the original ingredient text.

This is a limited dictionary-based feature, not a full automatic translation system. Ingredient wording, synonyms, and overlapping keyword matches can affect the result.

---

## 🚀 Getting Started

### Requirements

- Android Studio
- Android SDK 34
- JDK compatible with the Android Gradle project
- Android device or emulator running **Android 7.0 (API 24) or later**
- Internet access for product lookup
- Camera access for barcode scanning

### Run the project

1. Clone the repository:

   ```bash
   git clone <your-repository-url>
   ```

2. Open the project folder in Android Studio.
3. Allow Android Studio to sync Gradle dependencies.
4. Connect an Android device or start an emulator.
5. Grant camera permission when prompted.
6. Run the `app` configuration.

The project uses `com.example.nutriscan` as its application ID.

### Build configuration

| Setting | Value |
|---|---|
| Compile SDK | 34 |
| Target SDK | 34 |
| Minimum SDK | 24 (Android 7.0) |
| Java compatibility | Java 8 |
| Version name | 1.0 |

No API key is required for the current Open Food Facts endpoint.

---

## 📂 Project Structure

```text
NutriScan/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/example/nutriscan/
│           │   ├── MainActivity.java
│           │   ├── AnalysisActivity.java
│           │   ├── ResultsActivity.java
│           │   ├── ProfileActivity.java
│           │   ├── DietPlanActivity.java
│           │   ├── IngredientFragment.java
│           │   ├── OpenFoodFactsService.java
│           │   ├── ProductApiData.java
│           │   ├── AppDatabase.java
│           │   ├── Product.java
│           │   ├── ProductDao.java
│           │   ├── ScanHistory.java
│           │   └── ScanHistoryDao.java
│           │
│           ├── res/
│           │   ├── layout/
│           │   ├── drawable/
│           │   ├── values/
│           │   └── ...
│           │
│           └── AndroidManifest.xml
│
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## 🔮 Planned Improvements

- [ ] Move analysis logic out of `AnalysisActivity` into a dedicated class.
- [ ] Introduce a repository layer for product retrieval and caching.
- [ ] Improve ingredient and allergen matching beyond basic substring checks.
- [ ] Handle missing nutrition values separately from actual zero values.
- [ ] Correctly label and handle nutrition values per 100 g vs. per serving.
- [ ] Add cache-refresh or expiration logic for stored product data.
- [ ] Record every scan consistently, including cached scans.
- [ ] Build a scan-history screen.
- [ ] Implement the daily, weekly, and monthly diet-plan features.
- [ ] Add unit tests for the analysis rules and data-processing logic.
- [ ] Improve loading, empty-data, and network-error states.

---

## 📸 Screenshots

### Home Screen
![NutriScan Home Page](Screenshots/Nutriscan_HomePage.jpeg)

### Barcode Scanner
![NutriScan Scanner](Screenshots/Nutriscan_ScannerPage.jpeg)

### Health Analysis Results

| Green Result | Orange Result | Red Result |
|---|---|---|
| ![Green Result](Screenshots/Nutriscan_GreenResult.jpeg) | ![Orange Result](Screenshots/Nutriscan_OrangeResult.jpeg) | ![Red Result](Screenshots/Nutriscan_RedResult.jpeg) |

### Language Selection
![Language Section](Screenshots/Nutriscan_LanguageSection.jpeg)

---

## 🙌 Data Source

Product information is retrieved from **[Open Food Facts](https://world.openfoodfacts.org/)**.

Open Food Facts is a community-maintained product database. Product coverage and data completeness can vary. Review its data and licensing terms before redistributing product data or building a commercial application.

---

## 👤 Author

**Anuj Indulkar**

- GitHub: [AnujIndulkar](https://github.com/AnujIndulkar)

---

## 📄 License

Add a license file to this repository if you intend to specify the terms under which others may use, modify, or distribute the project.
