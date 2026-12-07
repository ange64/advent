package org.example.problems.year2015;

import org.example.template.Template;

import java.util.List;

public class Pb02 extends Template<String[]> {

    public Pb02() {
        super(2015, 2, "I Was Told There Would Be No Math ");
    }

    @Override
    protected void exec_part_1(String[] data) throws Exception {
        int sum = 0;
        for (var row : data) {
            String[] split = row.split("x");
            int l = Integer.parseInt(split[0]);
            int w = Integer.parseInt(split[1]);
            int h = Integer.parseInt(split[2]);
            int sideA = l * h;
            int sideB = l * w;
            int sideC = w * h;
            sum += (sideA << 1) + (sideB << 1) + (sideC << 1) + Math.min(sideA, Math.min(sideB, sideC));
        }
        System.out.println(sum);
    }

    @Override
    protected void exec_part_2(String[] data) throws Exception {
        int sum = 0;
        for (var row : data) {
            String[] split = row.split("x");
            int l = Integer.parseInt(split[0]);
            int w = Integer.parseInt(split[1]);
            int h = Integer.parseInt(split[2]);
            int min1, min2;
            if (l < w) {
                min1 = l;
                min2 = Math.min(w,h);
            } else {
                min1 = w;
                min2 = Math.min(l, h);
            }
            sum += (min2 * 2 + min1 * 2) + l * h * w;

        }
        System.out.println(sum);
    }

    @Override
    protected String[] parseInput(String[] lines) {
        return lines;
    }



}
