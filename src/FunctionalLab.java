import java.util.*;
import java.util.function.*;
import java.util.stream.*;

@FunctionalInterface
interface Transformer<T, R> {
    R execute(T input);

    default R executeWithLog(T input) {
        System.out.println("Input: " + input);
        return execute(input);
    }

    static <T> Transformer<T, T> identity() {
        return t -> t;
    }
}

public class FunctionalLab {

    public static void main(String[] args) {
        runTests();
        runPerformanceTest();
    }

    private static void runTests() {
        System.out.println("--- Unit Tests ---");
        
        testCustomInterfaceLambda();
        testMethodReferences();
        testPipeline();
        testCompositionAndThen();
        testCompositionCompose();
        
        System.out.println("All tests passed.\n");
    }

    private static void testCustomInterfaceLambda() {
        Transformer<String, Integer> lengthFunc = s -> s.length();
        assertEquals(5, lengthFunc.execute("Hello"), "Lambda Test");
    }

    private static void testMethodReferences() {
        Transformer<String, Integer> parser = Integer::parseInt;
        assertEquals(123, parser.execute("123"), "Static Method Ref Test");

        String prefix = "User:";
        Transformer<String, String> concat = prefix::concat;
        assertEquals("User:Bob", concat.execute("Bob"), "Instance Method Ref Test");
    }

    private static void testPipeline() {
        List<String> data = Arrays.asList("10", "20", "5", "30", "8");
        
        Predicate<Integer> isGreaterThanTen = n -> n > 10;
        Function<Integer, Integer> square = n -> n * n;
        List<Integer> result = new ArrayList<>();
        Consumer<Integer> aggregator = result::add;

        data.stream()
            .map(Integer::parseInt)
            .filter(isGreaterThanTen)
            .map(square)
            .forEach(aggregator);

        List<Integer> expected = Arrays.asList(400, 900);
        assertEquals(expected, result, "Pipeline Test");
    }

    private static void testCompositionAndThen() {
        Function<Integer, Integer> multiplyBy2 = x -> x * 2;
        Function<Integer, Integer> add5 = x -> x + 5;

        Function<Integer, Integer> pipeline = multiplyBy2.andThen(add5);
        
        int input = 10;
        int expected = (10 * 2) + 5; 
        assertEquals(expected, pipeline.apply(input), "andThen Composition Test");
    }

    private static void testCompositionCompose() {
        Function<Integer, Integer> multiplyBy2 = x -> x * 2;
        Function<Integer, Integer> add5 = x -> x + 5;

        Function<Integer, Integer> pipeline = multiplyBy2.compose(add5);
        
        int input = 10;
        int expected = (10 + 5) * 2;
        assertEquals(expected, pipeline.apply(input), "compose Composition Test");
    }

    private static void runPerformanceTest() {
        System.out.println("--- Performance Comparison (10,000 elements) ---");
        
        int size = 10_000;
        List<Integer> numbers = new ArrayList<>(size);
        Random r = new Random();
        for (int i = 0; i < size; i++) {
            numbers.add(r.nextInt(100));
        }

        long startStream = System.nanoTime();
        long sumStream = numbers.stream()
                .filter(n -> n % 2 == 0)
                .mapToLong(n -> n * n)
                .sum();
        long endStream = System.nanoTime();

        long startLoop = System.nanoTime();
        long sumLoop = 0;
        for (Integer n : numbers) {
            if (n % 2 == 0) {
                sumLoop += (long) n * n;
            }
        }
        long endLoop = System.nanoTime();

        System.out.println("Stream Result: " + sumStream + " | Time: " + (endStream - startStream) + " ns");
        System.out.println("Loop Result:   " + sumLoop + " | Time: " + (endLoop - startLoop) + " ns");
        
        double ratio = (double) (endStream - startStream) / (endLoop - startLoop);
        System.out.printf("Stream/Loop Time Ratio: %.2f%n", ratio);
    }

    private static void assertEquals(Object expected, Object actual, String testName) {
        if (!Objects.equals(expected, actual)) {
            throw new RuntimeException("Test Failed: " + testName + ". Expected " + expected + " but got " + actual);
        }
        System.out.println("✅ " + testName + " Passed");
    }
}