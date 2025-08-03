package hw1;

import hw1.annotations.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;

public class TestRunner {

    public static void runTests(Class<?> testClass) {
        Method methodWithBeforeSuite = null;
        Method methodWithAfterSuite = null;
        List<Method> testMethods = new ArrayList<>();
        Map<Method, String[]> methodParams = new HashMap<>();

        for (Method method : testClass.getDeclaredMethods()) {
            if (method.isAnnotationPresent(BeforeSuite.class)) {
                if (methodWithBeforeSuite != null) {
                    throw new RuntimeException("Должен быть только один метод с @BeforeSuite");
                }
                if (!Modifier.isStatic(method.getModifiers())) {
                    throw new RuntimeException("@BeforeSuite должен быть статическим");
                }
                methodWithBeforeSuite = method;
            } else if (method.isAnnotationPresent(AfterSuite.class)) {
                if (methodWithAfterSuite != null) {
                    throw new RuntimeException("Должен быть только один метод с @AfterSuite");
                }
                if (!Modifier.isStatic(method.getModifiers())) {
                    throw new RuntimeException("@AfterSuite должен быть статическим");
                }
                methodWithAfterSuite = method;
            } else if (method.isAnnotationPresent(Test.class)) {
                Test testAnnotation = method.getAnnotation(Test.class);
                int priority = testAnnotation.priority();
                if (priority < 1 || priority > 10) {
                    throw new RuntimeException("Значение priority должно быть в диапазоне от 1 до 10");
                }

                testMethods.add(method);
                CsvSource csvSource = method.getAnnotation(CsvSource.class);
                if (csvSource != null) {
                    String[] params = csvSource.value().split(",");
                    for (int i = 0; i < params.length; i++) {
                        params[i] = params[i].trim();
                    }
                    methodParams.put(method, params);
                }
            }
        }

        try {
            testMethods.sort((m1, m2) -> {
                int p1 = m1.getAnnotation(Test.class).priority();
                int p2 = m2.getAnnotation(Test.class).priority();
                return Integer.compare(p2, p1);
            });

            Constructor<?> constructor = testClass.getConstructor();
            Object testObj = constructor.newInstance();

            for (Method testMethod : testMethods) {
                if (methodWithBeforeSuite != null) {
                    methodWithBeforeSuite.setAccessible(true);
                    methodWithBeforeSuite.invoke(testObj);
                }

                Object[] args;
                Class<?>[] paramTypes = testMethod.getParameterTypes();
                if (methodParams.containsKey(testMethod)) {
                    String[] params = methodParams.get(testMethod);
                    args = new Object[params.length];
                    for (int i = 0; i < params.length; i++) {
                        String paramStr = params[i];
                        Class<?> type = paramTypes[i];
                        args[i] = convertStringToType(paramStr, type);
                    }
                } else {
                    args = null;
                }

                testMethod.setAccessible(true);
                if (args != null) {
                    testMethod.invoke(testObj, args);
                } else {
                    testMethod.invoke(testObj);
                }

                if (methodWithAfterSuite != null) {
                    methodWithAfterSuite.setAccessible(true);
                    methodWithAfterSuite.invoke(testObj);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Object convertStringToType(String str, Class<?> type) {
        if (type == String.class) {
            return str;
        } else if (type == int.class || type == Integer.class) {
            return Integer.parseInt(str);
        } else if (type == boolean.class || type == Boolean.class) {
            return Boolean.parseBoolean(str);
        } else if (type == double.class || type == Double.class) {
            return Double.parseDouble(str);
        } else if (type == long.class || type == Long.class) {
            return Long.parseLong(str);
        } else {
            throw new RuntimeException("Не поддерживаемый тип: " + type);
        }
    }
}