package org.example.problems.year2015;

import org.example.template.Template;

public class Pb01 extends Template<String> {

    public Pb01() {
        super(2015, 1, "Not Quite Lisp");
    }

    @Override
    protected void exec_part_1(String data) throws Exception {
         int count = 0;
         for (char c : data.toCharArray()) {
             count += c == '(' ? 1 : - 1;
         }
        System.out.println(count);
    }

    @Override
    protected void exec_part_2(String data) throws Exception {
        int count = 0;
        int i = 0;
        while (count > -1){
            count += data.charAt(i++) == '(' ? 1 : - 1;
        }
        System.out.println(i);
    }

    @Override
    protected String parseInput(String[] lines) {
        return lines[0];
    }
}
