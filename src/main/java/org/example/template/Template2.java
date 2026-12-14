package org.example.template;

import org.example.utils.Utils;

public abstract class Template2<T, R> implements  Runnable{


    private String[] testInput;
    private String[] input;

    private final String day;
    private final String year;
    private final String name;

    public Template2(int year, int day, String name) {
        this.day = String.valueOf(day);
        this.year = String.valueOf(year);
        this.name = name;
    }

    protected abstract R exec_part_1(T data) throws Exception;

    protected abstract R exec_part_2(T data) throws Exception;

    protected abstract T parseInput(String[] lines);

    protected void init() {
    }

    @Override
    public void run() {
        executePart(this::exec_part_1, 1);
        executePart(this::exec_part_2, 2);
    }

    private void executePart(ThrowConsumer<T, R> f, int part) {
        this.init();
        System.out.println("////////////////////////////////////////////////////////////////////////////////////////////");
        System.out.println(" ---------------- execute day " + "day :" + day + " " + name + " part " + part + " with test data ------");

        try {
            R result = null;
            if (testInput == null)
                testInput = Utils.readFile(year, day, "test.txt");
            if (testInput.length > 0)
                result =  f.accept(parseInput(testInput));
            System.out.println("---Result---");
            System.out.println(result);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        this.init();
        System.out.println("////////////////////////////////////////////////////////////////////////////////////////////");
        System.out.println(" ---------------- execute day " + "day :" + day + " " + name + " part " + part + " with real data -------");
        try {
            R result = null;
            if (input == null)
                input = Utils.readFile(year, day, "real.txt");
            long time = System.nanoTime();
            if (input.length > 0)
                result = f.accept(parseInput(input));
            long after = System.nanoTime();
            long delta = (after - time);
            System.out.println("delta time " + delta / 1_000_000 + "ms");
            System.out.println("---Result---");
            System.out.println(result);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        System.out.println("////////////////////////////////////////////////////////////////////////////////////////////");
    }

    private interface ThrowConsumer<T, R> {
        R accept(T arg) throws Exception;
    }
}
