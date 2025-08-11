package main.java.hw2;

import java.util.*;
import java.util.stream.Collectors;

public class StreamHwTasks {

    static class Employee {
        String name;
        int age;
        String position;

        Employee(String name, int age, String position) {
            this.name = name;
            this.age = age;
            this.position = position;
        }

        public int getAge() {
            return age;
        }
    }

    public static void main(String[] args) {
        // Пример данных задача 1-2
        List<Integer> numbers = Arrays.asList(5, 2, 10, 9, 4, 3, 10, 1, 13);

        // 1. 3-е наибольшее число
        Optional<Integer> thirdMax = numbers.stream()
                .sorted(Comparator.reverseOrder())
                .skip(2)
                .findFirst();
        System.out.println("3-е наибольшее число: " + (thirdMax.isPresent() ? thirdMax.get() : "Нет такого числа"));

        // 2. 3-е наибольшее уникальное число
        Optional<Integer> thirdMaxUnique = numbers.stream()
                .distinct()
                .sorted(Comparator.reverseOrder())
                .skip(2)
                .findFirst();
        System.out.println("3-е наибольшее уникальное число: " + (thirdMaxUnique.isPresent() ? thirdMaxUnique.get() : "Нет такого числа"));

        // Пример данных задача 3-4
        List<Employee> employees = Arrays.asList(
                new Employee("Ivan", 45, "Инженер"),
                new Employee("Petr", 38, "Менеджер"),
                new Employee("Sergey", 50, "Инженер"),
                new Employee("Alex", 29, "Инженер"),
                new Employee("Oleg", 55, "Директор"),
                new Employee("Anna", 40, "Инженер")
        );

        // 3. Имена 3 самых старших сотрудников с должностью "Инженер"
        List<String> topEngineers = employees.stream()
                .filter(e -> "Инженер".equals(e.position))
                .sorted(Comparator.comparingInt(Employee::getAge).reversed())
                .limit(3)
                .map(e -> e.name)
                .toList();
        System.out.println("Имена 3 самых старших инженеров: " + topEngineers);

        // 4. Средний возраст инженеров
        OptionalDouble averageAgeEngineers = employees.stream()
                .filter(e -> "Инженер".equals(e.position))
                .mapToInt(e -> e.age)
                .average();
        System.out.println("Средний возраст инженеров: " + (averageAgeEngineers.isPresent() ? averageAgeEngineers.getAsDouble() : "Нет инженеров"));

        // Пример данных задача 5-7
        String text = "hello world hello java java stream stream api api";

        // 5. Самое длинное слово
        Optional<String> longestWord = Arrays.stream(text.split("\\s+"))
                .max(Comparator.comparingInt(String::length));
        System.out.println("Самое длинное слово: " + longestWord.orElse("Нет слов"));

        // 6. Частота слов
        Map<String, Long> wordCount = Arrays.stream(text.split("\\s+"))
                .collect(Collectors.groupingBy(w -> w, Collectors.counting()));
        System.out.println("Частота слов: " + wordCount);

        // 7. Сортировка слов по длине, при равной — по алфавиту
        List<String> sortedWords = Arrays.stream(text.split("\\s+"))
                .sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()))
                .toList();
        System.out.println("Отсортированные слова: " + sortedWords);

        // Пример данных задача 8
        String[] arrayOfStrings = {
                "apple banana cherry date egg",
                "kiwi lemon mango nectarine",
                "orange papaya quince raspberry",
                "strawberry tangerine ugli fruit",
                "watermelon xigua yam zucchini"
        };

        // 8. Самое длинное слово среди массива строк
        Optional<String> maxLengthWord = Arrays.stream(arrayOfStrings)
                .flatMap(s -> Arrays.stream(s.split("\\s+")))
                .max(Comparator.comparingInt(String::length));
        System.out.println("Самое длинное слово в массиве: " + maxLengthWord.orElse("Нет слов"));
    }
}
