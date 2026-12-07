package org.example.problems.year2015;

import org.example.template.Template;
import org.example.template.primitive.functional.Pmapper;

import java.util.TreeSet;

public class Pb06 extends Template<Pb06.Op[]> {

    public Pb06() {
        super(2015, 6, " Probably a Fire Hazard");
    }

    @Override
    protected void exec_part_1(Op[] data) throws Exception {
        boolean[][] map = new boolean[1000][];
        for (var op : data) {
            //System.out.println(op);
            for (int i = op.i1; i <= op.i2; i++) {
                for (int j = op.j1; j <= op.j2; j++) {
                    if (map[i] == null) map[i] = new boolean[1000];
                    switch (op.state) {
                        case 1 -> map[i][j] = true;
                        case -1 -> map[i][j] = false;
                        default -> map[i][j] = !map[i][j];
                    }
                }
            }
        }
        int sum = 0;
        for (boolean[] row : map) {
            if (row == null) continue;
            for (boolean b : row) {
                if (b) sum++;
            }
        }
        System.out.println(sum);

    }

    @Override
    protected void exec_part_2(Op[] data) throws Exception {
        byte[][] map = new byte[1000][];
        for (var op : data) {
            //System.out.println(op);
            for (int i = op.i1; i <= op.i2; i++) {
                for (int j = op.j1; j <= op.j2; j++) {
                    if (map[i] == null) map[i] = new byte[1000];
                    switch (op.state) {
                        case 1 -> map[i][j]++;
                        case -1 -> map[i][j] = (byte) Math.max(0, map[i][j] - 1);
                        default -> map[i][j]+= 2;
                    }
                }
            }
        }
        long sum = 0;
        for (byte[] row : map) {
            if (row == null) continue;
            for (byte b : row) {
                sum += b;
            }
        }
        System.out.println(sum);
    }

    @Override
    protected Op[] parseInput(String[] lines) {
        var ops = new Op[lines.length];
        int opi = 0;
        for (String line : lines) {
            int j = 6;
            int state = 0;
            switch (line.charAt(j)) {
                case 'n' -> state = 1;
                case 'f' -> state = -1;
            }
            int[] idx = new int[] {j};
            int i1 = parseNumber(line, idx);
            int j1 = parseNumber(line, idx);
            int i2 = parseNumber(line, idx);
            int j2 = parseNumber(line, idx);
            ops[opi++] = new Op(state, i1,  j1, i2, j2);
        }
        return ops;
    }

    private int parseNumber(String s, int[] idx) {
        int n = 0;
        while (!Character.isDigit(s.charAt(idx[0]))) idx[0]++;
        while (true) {
            n += s.charAt(idx[0]++) - '0';
            if (idx[0] == s.length() || !Character.isDigit(s.charAt(idx[0]))) break;
            n *= 10;
        }
        return n;
    }

    record Op(int state, int i1, int j1, int i2, int j2){}
}