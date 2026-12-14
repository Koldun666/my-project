# Архитектурное описание (ЛР 5.3)

## 1. Схема «до»
Все классы в одной папке. domain.Actuator совмещает метаданные, валидацию (switch по 10 ключам), clone и поиск.
domain.ActuatorRegistry сам создаёт List/Set/Map и проверяет instanceof domain.LockActuator.
presentation.presentation.StreamQueries проверяет instanceof domain.LightActuator / domain.LockActuator.

## 2. Схема «после»
- domain (логически): domain.Actuator, *domain.Actuator, domain.Capability-*, domain.DeviceState, domain.ActuatorRepository, domain.BatteryReporter, domain.ActuatorRegistry
- infrastructure (логически): infrastructure.InMemoryActuatorRepository
- presentation (логически): presentation.Main, presentation.presentation.StreamQueries

Направление зависимостей: presentation → domain ← infrastructure.

## 3. Таблица принципов
| Принцип | Где применён | Что изменилось |
|---|---|---|
| SRP | domain.Actuator + domain.Capability-* | Валидация вынесена в 8 классов domain.Capability |
| SRP | domain.ActuatorRegistry / infrastructure.InMemoryActuatorRepository | Хранение коллекций ушло в infrastructure-класс |
| DIP | domain.ActuatorRepository, domain.BatteryReporter | Бизнес-слой зависит от интерфейсов; реализации создаются в presentation.Main |
| OCP | domain.Capability-* | Новая возможность = новый класс domain.Capability без правки switch |
| OCP | presentation.presentation.StreamQueries | Проверка через isCapabilitySupported / domain.BatteryReporter вместо instanceof конкретных классов |

## 4. Решение (не паттерн)
Я вынес валидацию состояния в отдельные классы domain.Capability, чтобы добавление новой возможности не требовало правки domain.Actuator и switch. Без этого каждый новый тип поля менял бы базовый класс (нарушение OCP).
Я вынес хранение в порт domain.ActuatorRepository, чтобы бизнес-логика реестра не зависела от конкретных коллекций и могла быть заменена (например, на БД) без изменения domain.

## 5. Протокол замера расширяемости
Добавление новой возможности «power»:
- До рефакторинга: правка domain.Actuator.validateState (switch) + регистрация в наследнике = 2 файла, но правка базового класса.
- После: создан 1 новый класс PowerCapability + вызов registerCapability в наследнике = 2 файла, базовый класс не трогаем.

## 6. Что осталось неотрефакторенным
Cloneable и equals/hashCode оставлены в domain.Actuator — относятся к идентичности устройства.
presentation.presentation.StreamQueries всё ещё знает строковые ключи возможностей ("brightness"), но это допустимо для presentation-слоя.

## 7. Выводы
Разделение ответственности и введение портов уменьшило связанность, устранило switch и instanceof по конкретным типам. Добавление новой возможности требует ≤ 2 файлов и не меняет базовый класс.

## Слоистая структура (физически)
- `src/domain/` — Actuator, *Actuator, Capability-*, DeviceState, Protocol, Searchable,
  ActuatorRepository, BatteryReporter, ActuatorRegistry
- `src/infrastructure/` — InMemoryActuatorRepository
- `src/presentation/` — Main (JavaFX), StreamQueries

Направление зависимостей: presentation → domain ← infrastructure.
domain не импортирует infrastructure и presentation.
Конкретная реализация InMemoryActuatorRepository создаётся только в presentation/Main.