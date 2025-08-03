package hw1;

import hw1.annotations.*;

public class MyTests {

    private static String startTestMethodMessage;
    private static String endTestMethodMessage;

    @BeforeSuite
    public static void init() {
        System.out.println("Инициализация");

        startTestMethodMessage = "Запуск тестового метода";
        endTestMethodMessage = "Завершение работы тестового метода";
    }

    @Test(priority = 8)
    public void helloTest() {
        System.out.println(startTestMethodMessage);

        System.out.println("Потестируем методы сложения, вычитания и деления");

        System.out.println(endTestMethodMessage);
    }

    @Test(priority = 3)
    @CsvSource("10,20,Сложение:")
    public void addTest(int a, int b, String message) {
        System.out.println(startTestMethodMessage);

        System.out.println(String.format("%s %d + %d = %d", message, a, b, a + b));

        System.out.println(endTestMethodMessage);
    }

    @Test(priority = 6)
    @CsvSource("20,10,Вычитание:")
    public void diffTest(int a, int b, String message) {
        System.out.println(startTestMethodMessage);

        System.out.println(String.format("%s %d - %d = %d", message, a, b, a - b));

        System.out.println(endTestMethodMessage);
    }

    @Test(priority = 2)
    @CsvSource("10,20,Деление:")
    public void DivisionTest(int a, int b, String message) {
        System.out.println(startTestMethodMessage);

        Double result = (double) a / b;

        System.out.println(String.format("%s %d / %d = %.2f", message, a, b, result));

        System.out.println(endTestMethodMessage);
    }

    @AfterSuite
    public static void cleanup() {
        System.out.println("Очистка");

        startTestMethodMessage = null;
        endTestMethodMessage = null;

        System.out.println();
        System.out.println("---------------------------");
        System.out.println();
    }
}