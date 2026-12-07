package org.example.problems.year2026;

import org.example.template.Template;

import java.util.Arrays;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Pb01 extends Template<int[]> {
    public Pb01() {
        super(2026, 01, "bitte");
    }

    @Override
    protected void exec_part_1(int[] data) throws Exception {
        int[] histo = new int[1001];
        int d = 0;
        for (int i : data) {
            if (histo[i]++ == 0) d++;
        }

        int[] sorted = new int[d + 1];
        int j = 0;
        for (int i : data) {
            if (histo[i] == 0) continue;
            sorted[j++] = histo[i] << 16 | i;
            histo[i] = 0;
        }

        Arrays.sort(sorted);
        int acc = 1;
        for (int i = d; i > d - 3; i--) {
            System.out.println((sorted[i] >> 16) + " " + (sorted[i] & 0xFFFF));
            acc *= sorted[i] & 0xFFFF;
        }

        acc = 1;
        for (int i = 1; i < 4; i++) {
            System.out.println((sorted[i] >> 16) + " " + (sorted[i] & 0xFFFF));
            acc *= sorted[i] & 0xFFFF;
        }
        System.out.println(acc);
    }

    @Override
    protected void exec_part_2(int[] data) throws Exception {

    }

    @Override
    protected int[] parseInput(String[] lines) {
        int[] r = new int[lines.length];
        for (int i = 0; i < lines.length; i++) {
            r[i] =  Integer.parseInt(lines[i]);
        }
        return r;
    }
}
