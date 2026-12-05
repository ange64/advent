package org.example.problems.year2015;

import org.example.template.Template;

import java.util.Arrays;
import java.util.function.IntBinaryOperator;
import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;
import java.util.function.ToIntFunction;

public class Pb07 extends Template<Pb07.Op[]> {
    private static final int INVALID = -1;
    private static final IntPredicate IS_INVALID = a -> a == INVALID;

    private final int[] wires = new int[27 * 32];
    private final int[] destMap = new int[27 * 32];
    private int aValue = 0;

    public Pb07() {
        super(2015, 7, "a");
    }

    @Override
    protected void exec_part_1(Op[] data) throws Exception {
        Arrays.fill(wires, INVALID);
        initDestMap(data);
        for (int i = 0; i < data.length; i++) {
            evaluateTree(destMap, data, i);
        }
        aValue = wires[wireIndex("a")];
    }

    @Override
    protected void exec_part_2(Op[] data) throws Exception {
        Arrays.fill(wires, INVALID);
        wires[wireIndex("b")] = aValue;
        initDestMap(data);
        for (int i = 0; i < data.length; i++) {
            evaluateTree(destMap, data, i);
        }
        printWires();
    }

    private void initDestMap(Op[] data) {
        Arrays.fill(destMap, 0);
        for (int i = 0; i < data.length; i++) {
            destMap[wireIndex(data[i].dest())] = i;
        }
    }

    private void printWires() {
        for (int i1 = 0; i1 < wires.length; i1++) {
            if (wires[i1] == INVALID) continue;
            char first = (char) ((i1 >> 5) + 96);
            char second = (char) ((i1 & 0b11111) + 96);
            var str = first + " " + second;
            System.out.println(str + " " + wires[i1]);
        }
    }

    private void evaluateTree(int[] destMap, Op[] data, int opIdx) {
        Op op = data[opIdx];
        if (op == null) return;
        int wireInt = wireIndex(op.dest());
        if (wires[wireInt] != -1) return; //already evaluated
        var result = op.evaluate(this::operandValue, IS_INVALID);
        switch (result) {
            case Fail f -> {
                evaluateTree(destMap, data, destMap[wireIndex(f.wire)]);
                evaluateTree(destMap, data, opIdx); // re-evaluate root on failure after subtree is evaluated
            }
            case Ok k -> wires[wireInt] = k.value;
        }
    }

    private int operandValue(String operand) {
        if (Character.isDigit(operand.charAt(0))) return Integer.parseInt(operand);
        else return wires[wireIndex(operand)];
    }

    private int wireIndex(String wire) {
        return (wire.length() == 1 ? 0 : (wire.charAt(1) - 96)) << 5 | (wire.charAt(0) - 96);
    }

    enum BinaryOp {
        AND((a, b) -> a & b),
        OR((a, b) -> a | b),
        LSHIFT((a, b) -> a << b),
        RSHIFT((a, b) -> a >>> b);

        private final IntBinaryOperator fn;

        BinaryOp(IntBinaryOperator fn) {
            this.fn = fn;
        }

        int apply(int a, int b) {
            return fn.applyAsInt(a, b) & 0xFFFF;
        }
    }

    enum UnaryOp {
        NOT(a -> ~a),
        ASSIGN(a -> a);

        private final IntUnaryOperator fn;

        UnaryOp(IntUnaryOperator fn) {
            this.fn = fn;
        }

        int apply(int a) {
            return fn.applyAsInt(a) & 0xFFFF;
        }
    }


    sealed interface Result permits Ok, Fail {
    }

    record Ok(int value) implements Result {
    }

    record Fail(String wire) implements Result {
    }

    sealed interface Op permits Binary, Unary {
        String dest();

        Result evaluate(ToIntFunction<String> read, IntPredicate isInvalid);

        static Op parse(String s) {
            String[] split = s.split(" -> ");
            String[] op = split[0].split(" ");
            String target = split[1];
            if (op.length == 1) return new Unary(UnaryOp.ASSIGN, op[0], target);
            return switch (op[1].charAt(0)) {
                case 'A' -> new Binary(BinaryOp.AND, op[0], op[2], target);
                case 'O' -> new Binary(BinaryOp.OR, op[0], op[2], target);
                case 'L' -> new Binary(BinaryOp.LSHIFT, op[0], op[2], target);
                case 'R' -> new Binary(BinaryOp.RSHIFT, op[0], op[2], target);
                default -> new Unary(UnaryOp.NOT, op[1], target);
            };
        }
    }

    record Binary(BinaryOp op, String left, String right, String dest) implements Op {

        public Result evaluate(ToIntFunction<String> read, IntPredicate isInvalid) {
            int leftVal = read.applyAsInt(left);
            int rightVal = read.applyAsInt(right);
            int state = (isInvalid.test(leftVal) ? 2 : 0) + (isInvalid.test(rightVal) ? 1 : 0);
            return switch (state) {
                case 1 -> new Fail(right);
                case 2, 3 -> new Fail(left);
                default -> new Ok(op.apply(leftVal, rightVal));
            };
        }
    }

    record Unary(UnaryOp op, String input, String dest) implements Op {

        public Result evaluate(ToIntFunction<String> read, IntPredicate isInvalid) {
            int inVal = read.applyAsInt(input);
            if (isInvalid.test(inVal)) {
                return new Fail(input);
            } else {
                return new Ok(op.apply(inVal));
            }
        }
    }

    @Override
    protected Op[] parseInput(String[] lines) {
        Op[] result = new Op[lines.length];
        for (int i = 0; i < lines.length; i++) {
            result[i] = Op.parse(lines[i]);
        }
        return result;
    }

}
