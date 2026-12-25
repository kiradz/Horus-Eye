package com.horus.eye;

import java.text.Normalizer;

// كشف أسماء التطبيقات المنتحلة (جافا خالصة دون مكتبات أندرويد)
public class NameCheck {
    // حروف روسية ويونانية تشبه اللاتينية، وأرقام تشبه الحروف
    private static final String FAKE = "аеёорсхіїукмтнвαβεικμνορτχ01";
    private static final String REAL = "aeeopcxiiykmthbabeikmnoptxol";

    // أسماء البنك وبريد الجزائر: ممنوعة على أي تطبيق آخر
    private static final String[] BANK_NAMES = {
        "baridimob", "baridiweb", "بريدي موب", "بريديموب", "بريد الجزاير", "بريد الجزائر",
        "algerie poste"
    };
    // أسماء النظام: ممنوعة على التطبيقات القادمة من خارج المتاجر
    private static final String[] SYSTEM_NAMES = {
        "google play", "play services", "google services", "system update", "android system",
        "security update", "تحديث النظام", "تحديث نظام", "خدمات جوجل", "متجر بلاي", "تحديث الامان"
    };

    static String normalize(String input) {
        String s = Normalizer.normalize(input, Normalizer.Form.NFKC);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = Character.toLowerCase(s.charAt(i));
            int type = Character.getType(c);
            // حذف الحروف الخفية والتشكيل والتطويل
            if (type == Character.FORMAT || type == Character.NON_SPACING_MARK || c == '\u0640') continue;
            int f = FAKE.indexOf(c);
            if (f >= 0) c = REAL.charAt(f);
            if (c == 'أ' || c == 'إ' || c == 'آ') c = 'ا';
            else if (c == 'ة') c = 'ه';
            else if (c == 'ى') c = 'ي';
            if (Character.isWhitespace(c) || Character.isSpaceChar(c) || c == '-' || c == '_') c = ' ';
            if (c == ' ' && (out.length() == 0 || out.charAt(out.length() - 1) == ' ')) continue;
            out.append(c);
        }
        return out.toString().trim();
    }

    private static boolean contains(String label, String[] names) {
        String a = normalize(label), packed = a.replace(" ", "");
        for (String n : names) {
            String b = normalize(n);
            if (a.contains(b) || packed.contains(b.replace(" ", ""))) return true;
        }
        return false;
    }

    static boolean imitatesBank(String label) { return contains(label, BANK_NAMES); }

    static boolean imitatesSystem(String label) { return contains(label, SYSTEM_NAMES); }

    // خلط حروف روسية أو يونانية مع لاتينية داخل الكلمة نفسها
    static boolean mixedLetters(String label) {
        for (String word : label.split("\\s+")) {
            boolean latin = false, other = false;
            for (int i = 0; i < word.length(); i++) {
                char c = word.charAt(i);
                if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) latin = true;
                Character.UnicodeBlock b = Character.UnicodeBlock.of(c);
                if (b == Character.UnicodeBlock.CYRILLIC || b == Character.UnicodeBlock.GREEK) other = true;
            }
            if (latin && other) return true;
        }
        return false;
    }
}
