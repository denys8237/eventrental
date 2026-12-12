# EventRental

Навчальний консольний прототип прокату обладнання для заходів на Java 17. Запуск без аргументів виконує безінтерактивний цикл: заявка організатора, перевірка доступності й комплект менеджером, монтаж і демонтаж, фіксація пошкодження та повернення. Окремо демонструється відмова недопустимого переходу стану.

Дані зберігаються лише в пам'яті процесу; зовнішніх бібліотек, мережі та бази даних немає.

## Windows (PowerShell)

Виконуйте команди по одній з кореня репозиторію:

```powershell
chcp 65001
javac -encoding UTF-8 -d out src/com/eventrental/*.java src/com/eventrental/cli/*.java src/com/eventrental/demo/*.java src/com/eventrental/model/*.java src/com/eventrental/repository/*.java src/com/eventrental/role/*.java src/com/eventrental/service/*.java src/com/eventrental/state/*.java tests/*.java tests/unit/*.java tests/integration/*.java tests/contract/*.java
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out com.eventrental.Main
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out com.eventrental.tests.EventRentalTestRunner
```

## Linux/macOS

Виконуйте команди по одній з кореня репозиторію:

```bash
javac -encoding UTF-8 -d out src/com/eventrental/*.java src/com/eventrental/cli/*.java src/com/eventrental/demo/*.java src/com/eventrental/model/*.java src/com/eventrental/repository/*.java src/com/eventrental/role/*.java src/com/eventrental/service/*.java src/com/eventrental/state/*.java tests/*.java tests/unit/*.java tests/integration/*.java tests/contract/*.java
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out com.eventrental.Main
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out com.eventrental.tests.EventRentalTestRunner
```

Тести є функціональними й перевіряють правила предметної області, послідовність станів та контракт текстового виводу; поріг швидкодії або пропускної здатності для трьох одиниць не встановлено.
