package com.servet.mobilebdd.cloud;

import com.servet.mobilebdd.config.RunConfig;

/** Günlük ve istisna metninden BrowserStack kimlik bilgilerini ayıklar. */
public final class Secrets {

    private Secrets() {
    }

    /** Kullanıcı adı ve anahtarı siler; yetenek dökümünün ilk satırından sonrasını atar. */
    public static String strip(String text, RunConfig config) {
        String user = config == null ? null : config.userName();
        String key = config == null ? null : config.accessKey();
        return firstLine(redact(text, user, key));
    }

    /** SessionStatus ile paylaşılan giz silme; boş giz metni delmesin diye atlanır. */
    static String redact(String text, String... secrets) {
        String cleaned = text == null ? "" : text;
        if (secrets == null) {
            return cleaned;
        }
        for (String secret : secrets) {
            if (secret != null && !secret.isBlank()) {
                cleaned = cleaned.replace(secret, "***");
            }
        }
        return cleaned;
    }

    private static String firstLine(String text) {
        int newline = text.indexOf('\n');
        int carriage = text.indexOf('\r');
        int cut = newline < 0 ? carriage : (carriage < 0 ? newline : Math.min(newline, carriage));
        return cut < 0 ? text : text.substring(0, cut);
    }
}
