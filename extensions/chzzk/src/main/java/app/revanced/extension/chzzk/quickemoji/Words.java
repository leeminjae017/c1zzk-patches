package app.revanced.extension.chzzk.quickemoji;

import java.util.*;

final class Words {
    static final String SEP = "|";

    static String token(CharSequence s, int end) {
        if (end <= 0 || end > s.length()) return "";
        int i = end;
        while (i > 0 && !Character.isWhitespace(s.charAt(i - 1)) && s.charAt(i - 1) != '▫') i--;
        return s.subSequence(i, end).toString();
    }

    static boolean valid(String s) {
        return !s.isEmpty() && s.length() <= 24 && s.equals(token(s, s.length()));
    }

    static List<String> split(String value) {
        List<String> out = new ArrayList<>();
        if (value == null || value.isEmpty()) return out;
        int start = 0;
        while (start <= value.length()) {
            int idx = value.indexOf('|', start);
            String part = (idx < 0 ? value.substring(start) : value.substring(start, idx)).trim();
            if ((part.startsWith("c:") || part.startsWith("u:")) && part.length() > 2) {
                out.add(part);
            }
            if (idx < 0) break;
            start = idx + 1;
        }
        return out;
    }

    static String join(List<String> items) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append('|');
            sb.append(items.get(i));
        }
        return sb.toString();
    }

    static boolean validValue(String value) {
        return !split(value).isEmpty();
    }

    static boolean allSame(List<String> items) {
        if (items.size() <= 1) return false;
        String first = items.get(0);
        for (int i = 1; i < items.size(); i++) {
            if (!first.equals(items.get(i))) return false;
        }
        return true;
    }
}
