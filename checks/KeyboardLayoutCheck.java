import jp.kanaprompt.ime.KeyboardLayout;
import jp.kanaprompt.ime.DakutenConverter;

public class KeyboardLayoutCheck {
    static void equal(Object actual, Object expected) {
        if (!java.util.Objects.equals(actual, expected))
            throw new AssertionError("Expected " + expected + ", got " + actual);
    }
    static void checkWeightedRow(KeyboardLayout k, int row, int... edges) {
        // Edges are in half-key units. Check the exact floats used for drawing and hits.
        equal(k.getRows().get(row).size(), edges.length - 1);
        float previousEnd = 0f;
        for (int col = 0; col < edges.length - 1; col++) {
            float start = edges[col] / 20f;
            float width = (edges[col + 1] - edges[col]) / 20f;
            equal(k.keyStart(row, col), start);
            equal(k.keyWidth(row, col), width);
            equal(k.keyIndex(row, Math.nextDown(start)), col - 1);
            // At 0.65f the previous key still wins due to rounding of start + width.
            equal(k.keyIndex(row, start), start < previousEnd ? col - 1 : col);
            equal(k.keyIndex(row, Math.nextUp(start)), col);
            previousEnd = start + width;
        }
        equal(k.keyIndex(row, 1f), -1);
    }
    static void checkGeometry(KeyboardLayout k) {
        for (int row = 0; row < k.getRows().size(); row++) {
            float end = k.keyStart(row, 0);
            for (int col = 0; col < k.getRows().get(row).size(); col++) {
                float start = k.keyStart(row, col), width = k.keyWidth(row, col);
                if (Math.abs(start - end) > .00001f || width <= 0) throw new AssertionError("Key bounds");
                equal(k.keyIndex(row, start + width / 2), col);
                end = start + width;
            }
            float inset = k.keyStart(row, 0);
            if (Math.abs(end - (1 - inset)) > .00001f) throw new AssertionError("Row width");
            equal(k.keyIndex(row, -0.01f), -1);
            equal(k.keyIndex(row, 1.01f), -1);
            if (inset > 0) {
                equal(k.keyIndex(row, inset / 2), -1);
                equal(k.keyIndex(row, 1 - inset / 2), -1);
            }
        }
        if (k.getRows().get(0).size() == 10) {
            checkWeightedRow(k, 2, 0, 3, 5, 7, 9, 11, 13, 15, 17, 20);
            checkWeightedRow(k, 3, 0, 3, 5, 7, 15, 17, 20);
        }
    }

    public static void main(String[] args) {
        KeyboardLayout k = new KeyboardLayout();
        checkGeometry(k);
        equal(k.displayLabel("あ1"), "1");
        equal(k.displayLabel("あa"), "a");
        equal(k.getKeyAreaHeightDp(), 236);
        equal(k.getKeyGapDp(), 6);
        equal(k.press("か", 0), "か");
        equal(k.press("か", 1), "き");
        equal(k.press("か", 2), "く");
        equal(k.press("か", 3), "け");
        equal(k.press("か", 4), "こ");
        String[] punctuation = {"、", "。", "？", "！", "…"};
        for (int i=0; i<5; i++) equal(k.press("、。", i), punctuation[i]);
        equal(k.press("？", 0), null);
        equal(k.getRows().get(0).get(0), "左全削除");
        equal(k.displayLabel("左全削除"), "〈⌫");
        equal(k.press("左全削除", 0), "左全削除");
        equal(k.press("あa", 0), null);
        equal(String.join("", k.getRows().get(0)), "qwertyuiop");
        equal(k.press("q", 0), "q");
        equal(k.displayLabel("あa"), "あ");
        equal(k.getKeyAreaHeightDp(), 236);
        equal(k.getKeyGapDp(), 4);
        equal(k.getRows().get(3), java.util.List.of("あa", ",", "?123", "空白", ".", "↵"));
        if (Math.abs(k.keyStart(1, 0) - .05f) > .00001f) throw new AssertionError("Home row inset");
        if (Math.abs(k.keyWidth(2, 0) - .15f) > .00001f) throw new AssertionError("Shift width");
        if (Math.abs(k.keyWidth(3, 3) - .4f) > .00001f) throw new AssertionError("Space width");
        checkGeometry(k);
        equal(k.options("q"), null);
        equal(k.press("⇧", 0), null);
        equal(String.join("", k.getRows().get(0)), "QWERTYUIOP");
        checkGeometry(k);
        equal(k.displayLabel("空白"), "");
        equal(k.press("Q", 0), "Q");
        equal(String.join("", k.getRows().get(0)), "qwertyuiop");
        equal(k.press("⇧", 0), null);
        equal(k.press("⇧", 0), null);
        equal(k.getRows().get(2).get(0), "⇪");
        equal(k.press("A", 0), "A");
        equal(k.press("B", 0), "B");
        equal(String.join("", k.getRows().get(0)), "QWERTYUIOP");
        equal(k.press("?123", 0), null);
        equal(String.join("", k.getRows().get(0)), "1234567890");
        equal(k.getRows().get(1), java.util.List.of("@", "#", "$", "_", "&", "-", "+", "(", ")", "/"));
        checkGeometry(k);
        for (var row : k.getRows()) for (String key : row) {
            if (java.util.List.of("ABC", "あa", "=\\<", "⌫", "空白", "↵").contains(key)) continue;
            equal(k.options(key), null);
            for (int direction = 0; direction < 5; direction++) equal(k.press(key, direction), key);
        }
        equal(k.press("=\\<", 0), null);
        equal(k.getRows().get(0), java.util.List.of("~", "`", "|", "•", "√", "π", "÷", "×", "§", "∆"));
        equal(k.getRows().get(1), java.util.List.of("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\"));
        equal(k.getRows().get(2), java.util.List.of("?123", "%", "©", "®", "™", "✓", "[", "]", "⌫"));
        equal(k.getRows().get(3), java.util.List.of("あa", "<", "ABC", "空白", ">", "↵"));
        checkGeometry(k);
        for (var row : k.getRows()) for (String key : row) {
            if (java.util.List.of("ABC", "あa", "?123", "⌫", "空白", "↵").contains(key)) continue;
            for (int direction = 0; direction < 5; direction++) equal(k.press(key, direction), key);
        }
        for (int repeat = 0; repeat < 20; repeat++) {
            equal(k.press("?123", 0), null);
            equal(String.join("", k.getRows().get(0)), "1234567890");
            equal(k.press("=\\<", 0), null);
            equal(k.getRows().get(0).get(0), "~");
        }
        equal(k.press("あa", 0), null);
        equal(k.getRows().get(0).get(1), "あ");
        equal(k.press("あa", 0), null);
        equal(String.join("", k.getRows().get(0)), "QWERTYUIOP");
        equal(k.press("?123", 0), null);
        equal(k.press("ABC", 0), null);
        equal(String.join("", k.getRows().get(0)), "QWERTYUIOP");
        checkGeometry(k);
        equal(k.press("あa", 0), null);
        equal(k.getRows().get(0).get(1), "あ");
        equal(k.press("あ1", 0), null);
        equal(k.getRows().get(3).get(1), "()[]");
        checkGeometry(k);
        equal(k.displayLabel("かな"), "あ");
        equal(k.press("1", 0), "1");
        equal(k.press("あa", 0), null);
        equal(k.getRows().get(0).size(), 10);
        equal(k.press("あa", 0), null);
        equal(k.getRows().get(0).get(1), "1");
        String[] symbols = {".", ",", "-", "/", ""};
        String[] brackets = {"(", ")", "[", "]", ""};
        String[] zero = {"0", "〜", "…", "@", ""};
        for (int i=0; i<5; i++) {
            equal(k.press(".,-/", i), symbols[i]);
            equal(k.press("()[]", i), brackets[i]);
            equal(k.press("0", i), zero[i]);
        }
        for (int n=1; n<=9; n++) equal(k.press(""+n, 0), ""+n);
        equal(k.press("かな", 0), null);
        equal(k.getRows().get(3).get(1), "゛小");
        equal(k.press("つ", 0), "つ");
        String[] modifierActions = {"゛小", "濁点", "小文字", "半濁点", ""};
        for (int i=0; i<5; i++) equal(k.press("゛小", i), modifierActions[i]);
        equal(DakutenConverter.INSTANCE.options("つ"), java.util.List.of("", "づ", "っ", "", ""));
        equal(DakutenConverter.INSTANCE.options("は"), java.util.List.of("", "ば", "", "ぱ", ""));
        String[] bases = {"は", "ひ", "ふ", "へ", "ほ"};
        String[] semis = {"ぱ", "ぴ", "ぷ", "ぺ", "ぽ"};
        String[] voiced = {"ば", "び", "ぶ", "べ", "ぼ"};
        for (int i=0; i<5; i++) {
            for (String source : new String[]{bases[i], voiced[i], semis[i]}) {
                equal(DakutenConverter.INSTANCE.direct(source, "半濁点"), semis[i]);
                equal(DakutenConverter.INSTANCE.direct(source, "濁点"), voiced[i]);
            }
        }
        equal(DakutenConverter.INSTANCE.direct("っ", "濁点"), "づ");
        equal(DakutenConverter.INSTANCE.direct("づ", "小文字"), "っ");
        equal(DakutenConverter.INSTANCE.direct("う", "濁点"), "ゔ");
        equal(DakutenConverter.INSTANCE.direct("あ", "半濁点"), null);
        for (String unsupported : new String[]{"", "😀", "a", "。", "漢"}) {
            equal(DakutenConverter.INSTANCE.options(unsupported), java.util.List.of("", "", "", "", ""));
            equal(DakutenConverter.INSTANCE.convert(unsupported), null);
        }
        String ch = "つ";
        for (String want : new String[]{"っ","づ","つ"}) {
            ch = DakutenConverter.INSTANCE.convert(ch); equal(ch, want);
        }
        for (int i=0; i<20; i++) {
            equal(k.press("あ1", 0), null);
            equal(k.press("かな", 0), null);
        }
        equal(k.press("、。", 2), "？");
        equal(k.displayLabel("空白"), "␣");
        equal(k.press("あa", 0), null);
        equal(k.press("⇪", 0), null);
        equal(String.join("", k.getRows().get(0)), "qwertyuiop");
        checkGeometry(k);
        System.out.println("PASS: mode switching, all symbol directions, digits, kana and dakuten regression checks");
    }
}
