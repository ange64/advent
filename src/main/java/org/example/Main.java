package org.example;

import org.example.problems.games.queensgame.QgVercelSolverBuilder;
import org.example.problems.year2026.Pb10;
import org.example.problems.year2026.Pb11;
import org.example.utils.Utils;

import java.util.HashMap;

public class Main {

    public static void main(String[] args) throws Exception {
        String s = "";
        advent();
    }

    private static void advent() {
        var pb = new Pb11();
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