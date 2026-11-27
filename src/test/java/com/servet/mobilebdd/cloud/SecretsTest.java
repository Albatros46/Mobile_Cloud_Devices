package com.servet.mobilebdd.cloud;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.servet.mobilebdd.config.RunConfig;
import com.servet.mobilebdd.config.Target;

@Tag("unit")
public class SecretsTest {

    @Test
    public void removesBothSecretsAndDropsFollowingLines() {
        RunConfig config = config("bs-user", "bs-key");
        String raw = "Response code 401. Message: bs-user bs-key\n{\"browserstack.user\":\"bs-user\",\"browserstack.key\":\"bs-key\"}";
        assertEquals("Response code 401. Message: *** ***", Secrets.strip(raw, config));
    }

    @Test
    public void nullAndBlankInputAreSafe() {
        RunConfig config = config("bs-user", "bs-key");
        assertEquals("", Secrets.strip(null, config));
        assertEquals("", Secrets.strip("", config));
        assertEquals("   ", Secrets.strip("   ", config));
        assertEquals("plain", Secrets.strip("plain", config(null, null)));
        assertEquals("a b", Secrets.strip("a b", config(" ", "\t")));
        assertEquals("line", Secrets.strip("line\nrest", null));
    }

    @Test
    public void textWithoutSecretsIsUnchanged() {
        RunConfig config = config("bs-user", "bs-key");
        assertEquals("session could not start", Secrets.strip("session could not start", config));
    }

    private static RunConfig config(String user, String key) {
        return new RunConfig(Target.BROWSERSTACK, user, key, List.of(), 1, "build", null);
    }
}
