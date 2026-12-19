# Blackjack — аттестация 2 (вариант 7)

Проект одной Maven-сборки. Java 21, JUnit 5.

## Состав
- Карты, ранги, масти и многоколодный башмак с воспроизводимым seed.
- Рука и подсчёт очков с гибким тузом.
- Несколько игроков, ставки, раздача, HIT, STAND, DOUBLE, SPLIT, SURRENDER.
- Страховка при открытом тузе дилера.
- Дилер добирает до 17; опционально можно включить добор на soft 17.
- Перебор, ничья, выигрыш и выплата за blackjack 3:2.
- Игровая механика отделена от консольного интерфейса.

## Сборка и тесты
```bash
mvn clean test
```

## Запуск
```bash
mvn exec:java -Dexec.mainClass="ru.student.blackjack.console.Main"
```
Если Maven не добавлен в PATH на macOS:
```bash
~/Downloads/apache-maven-3.10.3/bin/mvn clean test
~/Downloads/apache-maven-3.10.3/bin/mvn exec:java -Dexec.mainClass="ru.student.blackjack.console.Main"
```

## Важное примечание
Это учебная реализация базовых правил. Варианты правил казино (например, split aces,
insurance limits, dealer peek) можно уточнить и формализовать под требования преподавателя.
