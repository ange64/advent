package org.example;

import kotlin.ranges.IntRange;
import org.example.problems.games.queensgame.*;
import org.example.problems.year2026.*;
import org.example.template.Utils;
import org.example.template.primitive.StringUtils;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.stream.IntStream;

public class Main {

    public static void main(String[] args) throws Exception {
        String s = "";advent();
    }

    private static void advent() {

        var pb = new Pb04();
        pb.run();
    }

    private static void queenSolve() {
        var solver = new QgVercelSolverBuilder(158).build();
        var before = System.nanoTime();
        solver.solve();
        var after = System.nanoTime();
        System.out.println((after - before) / 1_000_000);
        var solution = solver.getSolution();
        Utils.print2dArray(solution, " ", 1, (HashMap<Character, Integer>) solver.getColorMap());
    }


}