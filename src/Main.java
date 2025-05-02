import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.List;
import java.util.stream.IntStream;

enum InputType { INTEGER, DOUBLE, PERSON, MYCOLOR, LOCALDATATIME, COMPLEXNUMBER/*, NEW_TYPE */ }
enum CollectionType { ARRAYLIST, LINKEDLIST, HASHSET, TREESET/*,NEW_COLLECTION*/ }
enum TestType { ADD, SEARCH_BY_INDEX, REMOVE, SEARCH_BY_VALUE  /*,NEW_TEST_TYPE */}
enum PresentationFormat { CONSOLE, CSV_FILE /*,NEW_OUTPUT_CHANEL*/ }
/*new enum*/

// Interface for data generation
interface DataGenerator<T> {
    List<T> generate(int size);
}

// Example implementation of Integer data generator
class IntegerDataGenerator implements DataGenerator<Integer> {
    public List<Integer> generate(int size) {
        return IntStream.range(0, size) // Generate Integer from 0 to size-1
                .boxed()// Box to Double
                .toList();// Collect as List<Integer>
    }
}

class DoubleDataGenerator implements DataGenerator<Double> {
    public List<Double> generate(int size) {
        return IntStream.range(0, size)    // Generate Integer from 0 to size-1
                .mapToDouble(i -> i) // Convert to doubles
                .boxed()             // Box to Double
                .toList();           // Collect as List<Double>
    }
}

class PersonDataGenerator implements DataGenerator<Person> {
    public List<Person> generate(int size) {
        return IntStream.range(0, size)
                .mapToObj(i -> new Person("Name_" + i, i % 80)) // Convert i and autogenerate Person objects
                .toList();
    }
}

class MyColorDataGenerator implements DataGenerator<MyColor> {
    public List<MyColor> generate(int size) {
        return IntStream.range(0, size)
                .mapToObj(i -> new MyColor(i % 255, i+1 % 255, i+2 % 255)) // Convert i and autogenerate Person objects
                .toList();
    }
}

class LocalDateTimeDataGenerator implements DataGenerator<LocalDateTime> {
    public List<LocalDateTime> generate(int size) {
        return IntStream.range(0, size)
                .mapToObj(i -> LocalDateTime.now().plusSeconds(i)) // Convert i and autogenerate LocalDateTime objects
                .toList();
    }
}

class ComplexNumberDataGenerator implements DataGenerator<ComplexNumber> {
    public List<ComplexNumber> generate(int size) {
        return IntStream.range(0, size)
                .mapToObj(i -> new ComplexNumber(i, i)) // Convert i and autogenerate ComplexNumber objects
                .toList();
    }
}

/*new generator*/

interface TestExecutor<T> {
    TestResult execute(Collection<T> collection, TestType testType, UserSelectionSettings settings);
}

class IntegerTestExecutor implements TestExecutor<Integer> {
    final int ADDITIONAL_SIZE = 100; // Amount of additional elements to add
    final int REMOVAL_INTERVAL = 2; // Remove every 2nd element
    int SEARCH_ELEMENT = 0;            // Index to search (middle element)

    @Override
    public TestResult execute(Collection<Integer> collection, TestType testType, UserSelectionSettings settings) {
        long result = 0;

        SEARCH_ELEMENT = collection.size() / 2; // Always update middle index

        switch (testType) {
            case SEARCH_BY_INDEX : {
                result = measureSearchByIndex(collection, SEARCH_ELEMENT);
                break;
            }
            case ADD: {
                result = measureAddition(collection, ADDITIONAL_SIZE);
                break;
            }
            case SEARCH_BY_VALUE : {
                result = measureSearchForElement(collection, SEARCH_ELEMENT);
                break;
            }
            case REMOVE: {
                result = measureRemoval(collection, REMOVAL_INTERVAL);
                break;
            }
            /* case NEW_TEST_TYPE:*/
            default: {
                System.out.println("Unknown TestType.");
            }
        }
        return new TestResult(result, settings);
    }

    private long measureSearchByIndex(Collection<Integer> collection, int index) {
        long startTime = System.nanoTime();
        if (collection instanceof List) {
            List<Integer> list = (List<Integer>) collection;
            if (index >= 0 && index < list.size()) {
                list.get(index);
            }
            return System.nanoTime() - startTime;
        } else {
            System.out.println("Search by index is not available for this type of collection");
            return 0;
        }
    }

    private long measureAddition(Collection<Integer> collection, int additionalSize) {
        int initialSize = collection.size();
        long startTime = System.nanoTime();
        for (int i = initialSize; i < initialSize + additionalSize; i++) {
            collection.add(i); 
        }
        return System.nanoTime() - startTime;
    }

    private long measureSearchForElement(Collection<Integer> collection, long index) {
        long startTime = System.nanoTime();
        collection.contains(index); // Look for an exact object
        return System.nanoTime() - startTime;
    }

    private long measureRemoval(Collection<Integer> collection, int removalInterval) {
        long startTime = System.nanoTime();
        collection.removeIf(i -> i % removalInterval == 0);
        return System.nanoTime() - startTime;
    }
}

class DoubleTestExecutor implements TestExecutor<Double> {
    final int ADDITIONAL_SIZE = 10; // Amount of additional elements to add
    final int REMOVAL_INTERVAL = 2; // Remove every 2nd element
    int SEARCH_ELEMENT = 0;           // Index to search (middle element)

    UserSelectionSettings settings = new UserSelectionSettings();
    @Override
    public TestResult execute(Collection<Double> collection, TestType testType, UserSelectionSettings settings) {
        long result = 0;
        SEARCH_ELEMENT  = collection.size() / 2; // Always update middle index

        switch (testType) {
            case SEARCH_BY_INDEX : {
                result = measureSearchByIndex(collection, SEARCH_ELEMENT);
                break;
            }
            case ADD: {
                result = measureAddition(collection, ADDITIONAL_SIZE);
                break;
            }
            case SEARCH_BY_VALUE : {
                result = measureSearchForElement(collection, SEARCH_ELEMENT );
                break;
            }
            case REMOVE: {
                result = measureRemoval(collection, REMOVAL_INTERVAL);
                break;
            }
            /*add new test cas : ...*/
            default: {
                System.out.println("Unknown TestType.");
            }
        }
        return new TestResult(result, settings);
    }

    private long measureSearchByIndex(Collection<Double> collection, int index) {
        long startTime = System.nanoTime();
        if (collection instanceof List) {
            List<Double> list = (List<Double>) collection;
            if (index >= 0 && index < list.size()) {
                list.get(index);
            }
            return System.nanoTime() - startTime;
        } else {
            System.out.println("Search by index is not available for this type of collection");
            return 0;
        }
    }

    private long measureAddition(Collection<Double> collection, int additionalSize) {
        int initialSize = collection.size();
        long startTime = System.nanoTime();
        for (int i = initialSize; i < initialSize + additionalSize; i++) {
            collection.add(i + 1_000_000.0); // Add large numbers as doubles
        }
        return System.nanoTime() - startTime;
    }

    private long measureSearchForElement(Collection<Double> collection, int index) {
        long startTime = System.nanoTime();
        if (collection instanceof List) {
            List<Double> list = (List<Double>) collection;
            list.get(index); // Indexed access for lists
        } else {
            collection.contains(index); // Look for an exact object
        }
        return System.nanoTime() - startTime;
    }

    private long measureContains(Collection<Double> collection, double value) {
        long startTime = System.nanoTime();
        collection.contains(value);
        return System.nanoTime() - startTime;
    }

    private long measureRemoval(Collection<Double> collection, int removalInterval) {
        long startTime = System.nanoTime();
        collection.removeIf(i -> ((int)Math.floor(i)) % removalInterval == 0);
        // Using Math.floor to safely convert Double to int for modulo
        return System.nanoTime() - startTime;
    }
}

class PersonTestExecutor implements TestExecutor<Person> {
    final int ADDITIONAL_SIZE = 1;
    final int REMOVAL_INTERVAL = 2;
    int SEARCH_ELEMENT  = 0;

    @Override
    public TestResult execute(Collection<Person> collection, TestType testType, UserSelectionSettings settings) {
        long result = 0;
        SEARCH_ELEMENT  = collection.size() / 2;

        switch (testType) {
            case SEARCH_BY_INDEX : {
                result = measureSearchByIndex(collection, SEARCH_ELEMENT);
                break;
            }
            case ADD: {
                result = measureAddition(collection, ADDITIONAL_SIZE);
                break;
            }
            case SEARCH_BY_VALUE : {
                result = measureSearchForElement(collection, SEARCH_ELEMENT );
                break;
            }
            case REMOVE: {
                result = measureRemoval(collection, REMOVAL_INTERVAL);
                break;
            }
            /*add test*/
            default: {
                System.out.println("Unknown TestType.");
            }
        }
        return new TestResult(result, settings);
    }

    private long measureSearchByIndex(Collection<Person> collection, int index) {
        long startTime = System.nanoTime();
        if (collection instanceof List) {
            List<Person> list = (List<Person>) collection;
            if (index >= 0 && index < list.size()) {
                list.get(index);
            }
            return System.nanoTime() - startTime;
        } else {
            System.out.println("Search by index is not available for this type of collection");
            return 0;
        }
    }

    private long measureAddition(Collection<Person> collection, int additionalSize) {
        int initialSize = collection.size();
        long startTime = System.nanoTime();

        for (int i = 0; i < additionalSize; i++) {
            String name = "NewPerson" + (initialSize + i);
            int age = 20 + (initialSize + i) % 50;
            collection.add(new Person(name, age));
        }

        return System.nanoTime() - startTime;
    }

    private static long measureSearchForElement(Collection<Person> collection, int intElement) {
        long startTime = System.nanoTime();
        collection.contains(new Person("name" +intElement , intElement % 80)); // Look for an exact object
        return System.nanoTime() - startTime;
    }

    private long measureRemoval(Collection<Person> collection, int interval) {
        long startTime = System.nanoTime();
        collection.removeIf(p -> p.getAge() % interval == 0);
        return System.nanoTime() - startTime;
    }
}

class MyColorTestExecutor implements TestExecutor<MyColor> {

    final int ADDITIONAL_SIZE = 1;
    final int DARK_THRESHOLD = 100;
    int SEARCH_ELEMENT  = 0; // We'll search the middle color for simplicity

    @Override
    public TestResult execute(Collection<MyColor> collection, TestType testType, UserSelectionSettings settings) {
        long result = 0;
        SEARCH_ELEMENT  = collection.size() / 2; // Always update middle index

        switch (testType) {
            case SEARCH_BY_INDEX : {
                result = measureSearchByIndex( collection, SEARCH_ELEMENT);
                break;
            }
            case ADD: {
                result = measureAddition(collection, ADDITIONAL_SIZE);
                break;
            }
            case SEARCH_BY_VALUE: {
                result = measureSearchForElement(collection, SEARCH_ELEMENT );
                break;
            }
            case REMOVE: {
                result = measureRemoval(collection, DARK_THRESHOLD);
                break;
            }
            /*add test*/
            default: {
                System.out.println("Unknown TestType.");
            }
        }
        return new TestResult(result, settings);
    }

    private long measureSearchByIndex(Collection<MyColor> collection, int index) {
        long startTime = System.nanoTime();
        if (collection instanceof List) {
            List<MyColor> list = (List<MyColor>) collection;
            if (index >= 0 && index < list.size()) {
                list.get(index);
            }
            return System.nanoTime() - startTime;
        } else {
            System.out.println("Search by index is not available for this type of collection");
            return 0;
        }
    }

    private long measureAddition(Collection<MyColor> collection, int additionalSize) {
        long startTime = System.nanoTime();

        for (int i = 0; i < additionalSize; i++) {
            MyColor newColor = new MyColor(100 + i, 100 + i, 100 + i); // Bright enough to not be removed
            collection.add(newColor);
        }

        return System.nanoTime() - startTime;
    }

    private long measureSearchForElement(Collection<MyColor> collection, int index) {
        long startTime = System.nanoTime();
        collection.contains(new MyColor(index % 255, index + 1 % 255, index + 2 % 255));
        return System.nanoTime() - startTime;
    }

    private long measureRemoval(Collection<MyColor> collection, int threshold) {
        long startTime = System.nanoTime();

        collection.removeIf(c -> c.getSumColor() < threshold);

        return System.nanoTime() - startTime;
    }
}

class LocalDateTimeExecutor implements TestExecutor<LocalDateTime> {

    final int ADDITIONAL_SIZE = 1;
    final int YEAR_THRESHOLD = 2020;
    int SEARCH_ELEMENT  = 0; // Will update dynamically

    @Override
    public TestResult execute(Collection<LocalDateTime> collection, TestType testType, UserSelectionSettings settings) {
        long result = 0;
        SEARCH_ELEMENT  = collection.size() / 2; // Update middle index

        switch (testType) {
            case SEARCH_BY_INDEX: {
                result = measureSearchByIndex(collection, SEARCH_ELEMENT);
                break;
            }
            case ADD: {
                result = measureAddition(collection, ADDITIONAL_SIZE);
                break;
            }
            case SEARCH_BY_VALUE: {
                result = measureSearchForElement(collection, SEARCH_ELEMENT );
                break;
            }
            case REMOVE: {
                result = measureRemoval(collection, YEAR_THRESHOLD);
                break;
            }
            /*add test*/
            default: {
                System.out.println("Unknown TestType.");
            }
        }
        return new TestResult(result, settings);
    }

    private long measureSearchByIndex(Collection<LocalDateTime> collection, int index) {
        long startTime = System.nanoTime();
        if (collection instanceof List) {
            List<LocalDateTime> list = (List<LocalDateTime>) collection;
            if (index >= 0 && index < list.size()) {
                list.get(index);
            }
            return System.nanoTime() - startTime;
        } else {
            System.out.println("Search by index is not available for this type of collection");
            return 0;
        }
    }

    private long measureAddition(Collection<LocalDateTime> collection, int additionalSize) {
        long startTime = System.nanoTime();

        for (int i = 0; i < additionalSize; i++) {
            LocalDateTime newDateTime = LocalDateTime.now().plusDays(i);
            collection.add(newDateTime);
        }

        return System.nanoTime() - startTime;
    }

    private long measureSearchForElement(Collection<LocalDateTime> collection, int index) {
        long startTime = System.nanoTime();
        collection.contains(LocalDateTime.now().plusSeconds(index));
        return System.nanoTime() - startTime;
    }

    private long measureRemoval(Collection<LocalDateTime> collection, int yearThreshold) {
        long startTime = System.nanoTime();

        collection.removeIf(date -> date.getYear() < yearThreshold);

        return System.nanoTime() - startTime;
    }
}

class ComplexNumberExecutor implements TestExecutor<ComplexNumber> {

    private final int ADDITIONAL_SIZE = 1;
    private final int REAL_THRESHOLD = 5;
    private int SEARCH_ELEMENT  = 0; // Will dynamically update

    @Override
    public TestResult execute(Collection<ComplexNumber> collection, TestType testType, UserSelectionSettings settings) {
        long result = 0;
        SEARCH_ELEMENT  = collection.size() / 2; // Update middle index
        switch (testType) {
            case SEARCH_BY_INDEX: {
                result = measureSearchByIndex(collection, SEARCH_ELEMENT);
                break;
            }
            case ADD: {
                result = measureAddition(collection, ADDITIONAL_SIZE);
                break;
            }
            case SEARCH_BY_VALUE: {
                result = measureSearchForElement(collection, SEARCH_ELEMENT );
                break;
            }
            case REMOVE: {
                result = measureRemoval(collection, REAL_THRESHOLD);
                break;
            }
            /*add test*/
            default: {
                System.out.println("Unknown TestType.");
            }
        }
        return new TestResult(result, settings);
    }

    private long measureSearchByIndex(Collection<ComplexNumber> collection, int index) {
        long startTime = System.nanoTime();
        if (collection instanceof List) {
            List<ComplexNumber> list = (List<ComplexNumber>) collection;
            if (index >= 0 && index < list.size()) {
                list.get(index);
            }
            return System.nanoTime() - startTime;
        } else {
            System.out.println("Search by index is not available for this type of collection");
            return 0;
        }
    }

    private long measureAddition(Collection<ComplexNumber> collection, int additionalSize) {
        long startTime = System.nanoTime();

        for (int i = 0; i < additionalSize; i++) {
            ComplexNumber newComplex = new ComplexNumber(i, i); // Simple (i, i) numbers
            collection.add(newComplex);
        }

        return System.nanoTime() - startTime;
    }

    private long measureSearchForElement(Collection<ComplexNumber> collection, int index) {
        long startTime = System.nanoTime();
        collection.contains(new ComplexNumber(index, index));
        return System.nanoTime() - startTime;
    }

    private long measureRemoval(Collection<ComplexNumber> collection, int realThreshold) {
        long startTime = System.nanoTime();

        collection.removeIf(c -> c.getX() < realThreshold); // Remove if real part < threshold

        return System.nanoTime() - startTime;
    }
}
/*new executor*/

class ComplexNumber implements Comparable<ComplexNumber> {

    private int x;
    private int y;
    public ComplexNumber (int x, int y) {
        this.x = x;
        this.y = y;
    }
    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ComplexNumber)) return false;
        ComplexNumber complexNumber = (ComplexNumber) o;
        return y == complexNumber.y && x == complexNumber.x;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
    public String toString() {
        return ("Real part " + Long.valueOf(x) + " " + "Imaginary part" + Long.valueOf(y));
    }

    @Override
    public int compareTo(ComplexNumber other) {
        int result = Long.compare(this.y, other.y);
        if (result == 0) {
            result = Long.compare(this.x, other.x);
        }
        return result;
    }
}


class Person implements Comparable<Person> {

    private String name;
    private int age;
    public Person(String name, int age) {
        this.name = name;
        this.age = age;
    }
    public String getName() {
        return name;
    }
    public int getAge() {
        return age;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Person)) return false;
        Person person = (Person) o;
        return age == person.age && name.equals(person.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, age);
    }
    public String toString() {
        return name + " " + age;
    }

    @Override
    public int compareTo(Person other) {
        return Long.compare(this.age, other.age); // Or any logic you prefer
    }
}

class MyColor implements Comparable<MyColor> {
    int r, g, b;
    int sum;
    public MyColor(int r, int g, int b) {
        this.r = r;
        this.g = g;
        this.b = b;
    }
    public int getSumColor() {
        sum = sum + r + g + b;
        return sum;
    }
    @Override
    public int compareTo(MyColor other) {
        return Long.compare(this.getSumColor(), other.getSumColor());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MyColor)) return false;
        MyColor that = (MyColor) o;
        return r == that.r && g == that.g && b == that.b;
    }

    @Override
    public int hashCode() {
        return Objects.hash(r, g, b);
    }

    @Override
    public String toString() {
        return "MyColor(" + r + ", " + g + ", " + b + ")";
    }
}
/*you can create additional class of object*/

class TestResult {
    private long result;
    private UserSelectionSettings settings;

    public TestResult(long result, UserSelectionSettings settings) {
        this.result = result;
        this.settings = settings;
    }

    public void PresentResult(PresentationFormat format) {
        switch (format) {
            case CSV_FILE -> {
                try (FileWriter writer = new FileWriter("../results.csv", true)) {
                    writer.write(this.toString() + "\n");
                    System.out.println("Result written to CSV file.");
                } catch (IOException e) {
                    System.out.println("Error writing to CSV file: " + e.getMessage());
                }
            }
            /*add option to save the result*/
            default -> System.out.println(this.toString());
        }
    }

    @Override
    public String toString() {
        return "Input Type: " + settings.inputType
                + ", Number of Elements: " + settings.numElements
                + ", Collection Type: " + settings.collectionType
                + ", Test Type: " + settings.testType
                + ", Final Testing Result: " + result + " ns";
    }
}


class UserSelectionSettings {
    InputType inputType;
    int numElements;
    CollectionType collectionType;
    TestType testType;
    PresentationFormat presentationFormat;

    public void displaySummary() {
        System.out.println("\nConfiguration Summary:");
        System.out.println("Input Type: " + inputType);
        System.out.println("Number of Elements: " + numElements);
        System.out.println("Collection Type: " + collectionType);
        System.out.println("Test Type: " + testType);
        System.out.println("Presentation Format: " + presentationFormat);
    }
}
/*create new object*/

class CollectionFactory {
    public static <T> Collection<T> create(CollectionType type, List<T> data) {
        return switch (type) {
            case ARRAYLIST -> new ArrayList<>(data);
            case LINKEDLIST -> new LinkedList<>(data);
            case HASHSET -> new HashSet<>(data);
            case TREESET -> new TreeSet<>(data);
        };
    }
}

class S31402Project01 <T> {
    public static void main(String[] args) {
        UserSelectionSettings selection = new UserSelectionSettings();

        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to the Collection Performance Tester!");
        selection.inputType = askForEnumByNumber(scanner, "Choose elements type for collection:\n1. INTEGER\n2. DOUBLE\n3. PERSON\n4. MYCOLOR\n5. LOCALDATATIME\n6. COMPLEXNUMBER", InputType.class);
        selection.collectionType = askForEnumByNumber(scanner, "Choose collection type:\n1. ARRAYLIST\n2. LINKEDLIST\n3. HASHSET\n4. TREESET", CollectionType.class);
        selection.testType = askForEnumByNumber(scanner, "Choose test type:\n1 ADD, \n2 SEARCH_BY_INDEX, \n3 REMOVE, \n4 SEARCH_BY_VALUE", TestType.class);
        selection.presentationFormat = askForEnumByNumber(scanner, "Choose presentation format:\n1. CONSOLE\n2. CSV_FILE", PresentationFormat.class);
        selection.numElements = askForRangeByInt(scanner, "Enter number of generated elements (100, 500, 1000, 10000, or custom > 100): ");

        selection.displaySummary();
        scanner.close();

        TestResult result = null;

        switch (selection.inputType) {
            case INTEGER -> result = process(selection, new IntegerDataGenerator(), new IntegerTestExecutor());
            case DOUBLE -> result = process(selection, new DoubleDataGenerator(), new DoubleTestExecutor());
            case PERSON -> result = process(selection, new PersonDataGenerator(), new PersonTestExecutor());
            case MYCOLOR -> result = process(selection, new MyColorDataGenerator(), new MyColorTestExecutor());
            case LOCALDATATIME ->
                    result = process(selection, new LocalDateTimeDataGenerator(), new LocalDateTimeExecutor());
            case COMPLEXNUMBER ->
                    result = process(selection, new ComplexNumberDataGenerator(), new ComplexNumberExecutor());
        }

        result.PresentResult(selection.presentationFormat);
    }

    private static <T> TestResult process(UserSelectionSettings settings, DataGenerator<T> generator, TestExecutor<T> executor) {
        List<T> generatedData = generator.generate(settings.numElements);
        Collection<T> collection = CollectionFactory.create(settings.collectionType, generatedData);
        return executor.execute(collection, settings.testType, settings);
    }

    private static <T extends Enum<T>> T askForEnumByNumber(Scanner scanner, String askParameter, Class<T> enumClass) {
        T[] values = enumClass.getEnumConstants(); // all enums
        while (true) {
            System.out.println(askParameter);
            System.out.print("Enter the number: ");
            if (scanner.hasNextInt()) {
                int choice = scanner.nextInt();
                if (choice >= 1 && choice <= values.length) {
                    T selected = values[choice - 1];
                    System.out.println("You selected: " + selected);
                    return selected;
                }
            }

            System.out.println("Invalid input. Please enter a valid number.");
            scanner.nextLine(); // Clear invalid input
        }
    }

    private static int askForRangeByInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextInt()) {
                int value = scanner.nextInt();
                if (value >= 100) {
                    System.out.println("You entered: " + value);
                    return value;
                }
            }
            System.out.println("Invalid input. Please enter a positive integer > 100");
            scanner.nextLine(); // Clear invalid input
        }
    }
    /*space to create new methods*/
}