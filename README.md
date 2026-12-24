# Курсовой проект ООП — Реестр актуаторов IoT «Умный дом»

Курсовая работа по ООП: наследование, коллекции, модель состояния, Stream API, архитектурный рефакторинг (SRP, DIP, OCP) и графический интерфейс на JavaFX.

## Требования
- JDK 21+ (подойдёт 17+, проверено на JDK 21/25)
- JavaFX SDK 21 (например, `C:\javafx-sdk-21.0.13.1`)

## Запуск JavaFX-версии

### В IntelliJ IDEA
`Run → Edit Configurations → VM options`:
--module-path "C:\javafx-sdk-21.0.13.1\lib" --add-modules javafx.controls,javafx.fxml

### Из терминала (Git Bash)
```bash
javac --module-path /c/javafx-sdk-21.0.13.1/lib --add-modules javafx.controls,javafx.fxml -encoding UTF-8 -d out src/*.java
java --module-path /c/javafx-sdk-21.0.13.1/lib --add-modules javafx.controls,javafx.fxml -cp out presentation.Main

## Структура проекта
- `src/domain/` — бизнес-слой (Actuator, наследники, Capability, DeviceState, порты, реестр)
- `src/infrastructure/` — InMemoryActuatorRepository (реализация порта)
- `src/presentation/` — Main (JavaFX), StreamQueries
- `ARCHITECTURE.md` — описание ЛР5.3
- `result.txt` — эталонный консольный вывод
- `Report_Lab5.docx` — отчёт