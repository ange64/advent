package org.example.template.primitive;


import org.example.template.primitive.functional.PBiConsumer;

import java.util.NoSuchElementException;

public class StringUtils {

    public static int indexOfEnd(String toSearch, String toFind, int start) {
        var idx = toSearch.indexOf(toFind, start);
        return idx == -1 ? -1 : idx + toFind.length();
    }

    public static int indexOfEnd(String toSearch, String toFind, int start, int end) {
        var idx = toSearch.indexOf(toFind, start, end);
        return idx == -1 ? -1 : idx + toFind.length();
    }

    public static String between(String toSearch, char start, char end, int startIndex, int endIndex) {
        int idx = toSearch.indexOf(start, startIndex, endIndex);
        if (idx == -1) throw new NoSuchElementException("start delimiter not found");
        int idx2 = toSearch.indexOf(end, idx + 1, endIndex);
        if (idx2 == -1) throw new NoSuchElementException("end delimiter not found");
        return toSearch.substring(idx + 1, idx2);
    }

    public static String between(String toSearch, char start, char end, int startIndex) {
        return between(toSearch, start, end, startIndex, toSearch.length());
    }

    public static int rangeOf(String toSearch, char start, char end, int startIndex, int endIndex) {
        int idx = toSearch.indexOf(start, startIndex);
        if (idx == -1) throw new NoSuchElementException("start delimiter not found");
        int idx2 = toSearch.indexOf(end, idx + 1, endIndex);
        if (idx2 == -1) throw new NoSuchElementException("end delimiter not found");
        return ((idx + 1) << 16 | idx2);
    }

    public static int rangeOf(String toSearch, char start, char end, int startIndex) {
        return rangeOf(toSearch, start, end, startIndex, toSearch.length());
    }

    public static void splitRanges(String toSplit, char split, PBiConsumer.Int range) {
        int idx1 = toSplit.charAt(0) == split ? 1 : 0;
        int idx2 = toSplit.indexOf(split, idx1);
        while (idx2 != -1) {
            range.accept(idx1, idx2);
            idx1 = idx2 + 1;
            idx2 = toSplit.indexOf(split, idx1);
        }
        range.accept(idx1, toSplit.length());
    }

    public static void splitRanges(String toSplit, int start, int end, char split, PBiConsumer.Int range) {
        int idx1 = start + toSplit.charAt(start) == split ? 1 : 0;
        int idx2 = toSplit.indexOf(split, idx1);
        while (idx2 != -1 && idx2 < end) {
            range.accept(idx1, idx2);
            idx1 = idx2 + 1;
            idx2 = toSplit.indexOf(split, idx1);
        }
    }

    public static void splitRanges(String toSplit, String split, PBiConsumer.Int range) {
        int idx1 = toSplit.startsWith(split) ? split.length() : 0;
        int idx2 = toSplit.indexOf(split, idx1);
        while (idx2 != -1) {
            range.accept(idx1, idx2);
            idx1 = idx2 + split.length();
            idx2 = toSplit.indexOf(split, idx1);
        }
        range.accept(idx1, toSplit.length());
    }


    /**
     * Extracts all ints in the string into the output array.
     * Very fast (no substrings), one pass
     * Handle negative integers.
     *
     * @param str
     * @param out
     */
    public static void extractInts(String str, int[] out) {
        int start = 0;
        int end = str.length();
        if (str.endsWith("-")) end--;
        int idx = 0;
        while (start < end) {
            while (start < end && str.charAt(start) != '-' && !isDigit(str, start)) start++;
            if (start == end) return;
            boolean neg = str.charAt(start) == '-';
            if (neg) {
                start++;
                // skip regular dashes that are not negations
                if (str.charAt(start) == '0' || !isDigit(str, start)) continue;
            }
            int localEnd = start;
            while (localEnd < end && isDigit(str, localEnd)) localEnd++;
            out[idx++] = neg ? -parseInt(str, start, localEnd) : parseInt(str, start, localEnd);
            start = localEnd + 1;
        }
        if (idx != 6) {
            System.out.println("???????");
        }
    }

    /**
     * parses an int on a substring range, with no allocations.
     * handle negative numbers and trailing / leading non-digits.
     * returns 0 for an empty string.
     * @param toParse
     * @param start
     * @param end
     * @return
     */
    public static int parseInt(String toParse, int start, int end) {
        int result = 0;
        int pow = 1;
        while (start < end && !isDigit(toParse, start) && toParse.charAt(start) != '-') start++;
        while (end > start && !isDigit(toParse, end)) end--;
        for (int i = end; i > start; i--) {
            int digit = toParse.charAt(i) - 48;
            if (digit < 0 || digit > 9) {
                throw new IllegalArgumentException("Non digit char " + toParse.charAt(i) + " found at index " + i);
            }
            result += digit * pow;
            pow *= 10;
        }
        char first = toParse.charAt(start);
        return first == '-' ? -result : (first - 48) * pow + result;
    }

    public static boolean isDigit(String str, int index) {
        return str.charAt(index) > 47 && str.charAt(index) < 58;
    }
}
