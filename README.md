# Курсовой проект ООП — Реестр актуаторов IoT «Умный дом»

Лабораторная работа №5: коллекции и модель состояния устройства.

## Требования
- JDK 21 (подойдёт 17+)

## Сборка и запуск
\\\ash
mkdir -p out
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
\\\

## Структура
- \src/\ — 10 исходников
- \
esult.txt\ — эталонный вывод
- \Report_Lab5.docx\ — отчёт

## Stream API (ЛР5 ч.2)
В классе `StreamQueries` реализованы 10 запросов через Stream API:
группировка, средние значения, фильтрация, flatMap, partitioningBy, allMatch.