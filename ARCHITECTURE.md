# Архитектурное описание (ЛР 5.3)

## 1. Схема «до»
Все классы в одной папке. Actuator совмещает метаданные, валидацию (switch по 10 ключам), clone и поиск.
ActuatorRegistry сам создаёт List/Set/Map и проверяет instanceof LockActuator.
StreamQueries проверяет instanceof LightActuator / LockActuator.

## 2. Схема «после»
- domain (логически): Actuator, *Actuator, Capability-*, DeviceState, ActuatorRepository, BatteryReporter, ActuatorRegistry
- infrastructure (логически): InMemoryActuatorRepository
- presentation (логически): Main, StreamQueries

Направление зависимостей: presentation → domain ← infrastructure.

## 3. Таблица принципов
| Принцип | Где применён | Что изменилось |
|---|---|---|
| SRP | Actuator + Capability-* | Валидация вынесена в 8 классов Capability |
| SRP | ActuatorRegistry / InMemoryActuatorRepository | Хранение коллекций ушло в infrastructure-класс |
| DIP | ActuatorRepository, BatteryReporter | Бизнес-слой зависит от интерфейсов; реализации создаются в Main |
| OCP | Capability-* | Новая возможность = новый класс Capability без правки switch |
| OCP | StreamQueries | Проверка через isCapabilitySupported / BatteryReporter вместо instanceof конкретных классов |

## 4. Решение (не паттерн)
Я вынес валидацию состояния в отдельные классы Capability, чтобы добавление новой возможности не требовало правки Actuator и switch. Без этого каждый новый тип поля менял бы базовый класс (нарушение OCP).
Я вынес хранение в порт ActuatorRepository, чтобы бизнес-логика реестра не зависела от конкретных коллекций и могла быть заменена (например, на БД) без изменения domain.

## 5. Протокол замера расширяемости
Добавление новой возможности «power»:
- До рефакторинга: правка Actuator.validateState (switch) + регистрация в наследнике = 2 файла, но правка базового класса.
- После: создан 1 новый класс PowerCapability + вызов registerCapability в наследнике = 2 файла, базовый класс не трогаем.

## 6. Что осталось неотрефакторенным
Cloneable и equals/hashCode оставлены в Actuator — относятся к идентичности устройства.
StreamQueries всё ещё знает строковые ключи возможностей ("brightness"), но это допустимо для presentation-слоя.

## 7. Выводы
Разделение ответственности и введение портов уменьшило связанность, устранило switch и instanceof по конкретным типам. Добавление новой возможности требует ≤ 2 файлов и не меняет базовый класс.