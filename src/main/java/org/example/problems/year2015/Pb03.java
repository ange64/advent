package org.example.problems.year2015;

import org.example.template.Template;
import org.example.template.primitive.functional.Pmapper;

import java.util.HashMap;

public class Pb03 extends Template<String> {

    public Pb03() {
        super(2015, 3, "Perfectly Spherical Houses in a Vacuum ");
    }

    @Override
    protected void exec_part_1(String data) throws Exception {
        var map = new HashMap<Integer, Integer>();
        int i = 1000;
        int j = 1000;
        map.merge((i << 16) | j, 1, Integer::sum);
        for (char c : data.toCharArray()) {
            switch (c) {
                case '>' -> j++;
                case '<' -> j--;
                case '^' -> i--;
                case 'v' -> i++;
            }
            map.merge((i << 16) | j, 1, Integer::sum);
        }
        System.out.println(map.size());
    }

    @Override
    protected void exec_part_2(String data) throws Exception {
        var map = new boolean[60000];
        int r = 1 + housesVisited(data, 0, map) + housesVisited(data, 1, map);
        System.out.println(r);
    }

    private int housesVisited(String data,int parity, boolean[] map) {
        int i = 64;
        int j = 64;
        int count = 0;
        for (int k = parity; k < data.length(); k += 2) {
            switch (data.charAt(k)) {
                case '>' -> j++;
                case '<' -> j--;
                case '^' -> i--;
                case 'v' -> i++;
            }
            if (!map[(i << 7) | j]) count++;
            map[(i << 7) | j] = true;
        }
        return count;
    }

    @Override
    protected String parseInput(String[] lines) {
        return lines[0];
    }


}
