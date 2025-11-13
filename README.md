# FitCoach AI - Aplikacja do Trackowania Treningów z AI Coachem

Aplikacja na Android podobna do Hevy, z zaawansowanym AI Coach, który monitoruje postępy i daje personalizowany feedback.

## Funkcjonalności

### 📊 Trackowanie Treningów
- Logowanie treningów z wieloma ćwiczeniami
- Zapisywanie serii, powtórzeń i ciężarów
- Historia wszystkich treningów
- Podział na kategorie ćwiczeń (klatka, plecy, nogi, barki, ramiona, brzuch, cardio)

### 🤖 AI Coach
AI Coach automatycznie analizuje Twoje postępy i generuje inteligentny feedback:

**Wykrywanie problemów:**
- **Spadek siły** - wykrywa kiedy tracisz siłę w danym ćwiczeniu (np. wyciskanie na klatce)
- **Stagnacja** - identyfikuje brak postępu
- **Analiza trendów** - porównuje obecne wyniki z historycznymi

**Personalizowane rekomendacje:**
- Specyficzne wskazówki dla każdego ćwiczenia
- Sugestie dotyczące volumenu i częstotliwości treningów
- Wskazówki techniczne
- Porady żywieniowe i dotyczące regeneracji
- Rekomendacje ćwiczeń pomocniczych

## Technologie

- **Kotlin** - język programowania
- **Jetpack Compose** - nowoczesny UI framework
- **Room Database** - lokalna baza danych SQLite
- **Coroutines & Flow** - asynchroniczne przetwarzanie danych
- **Material Design 3** - design system
- **MVVM Architecture** - architektura aplikacji

## Jak Używać

### Rozpoczęcie Treningu
1. Kliknij przycisk "Nowy trening"
2. Wprowadź nazwę treningu (np. "Trening klatki piersiowej")
3. Dodawaj serie klikając "Dodaj serię"

### Dodawanie Serii
1. Wybierz nazwę ćwiczenia
2. Wybierz kategorię (klatka, plecy, nogi, itp.)
3. Wprowadź liczbę powtórzeń
4. Wprowadź ciężar w kg
5. Kliknij "Dodaj"

### Zakończenie Treningu
1. Kliknij "Zakończ trening"
2. AI automatycznie przeanalizuje Twoje postępy

### Przeglądanie Feedbacku AI
1. Kliknij ikonę dzwonka (powiadomienia) w górnym pasku
2. Zobacz wszystkie rekomendacje AI
3. Rozwiń każdą kartę aby zobaczyć szczegółowe wskazówki

## Budowanie Aplikacji

### Wymagania
- Android Studio Hedgehog lub nowszy
- JDK 17
- Android SDK (min SDK 26, target SDK 34)

### Kroki
1. Otwórz projekt w Android Studio
2. Poczekaj na synchronizację Gradle
3. Kliknij "Run" lub użyj `./gradlew assembleDebug`
4. APK zostanie wygenerowany w `app/build/outputs/apk/debug/`

## Licencja

MIT License - możesz używać tego kodu w swoich projektach.
