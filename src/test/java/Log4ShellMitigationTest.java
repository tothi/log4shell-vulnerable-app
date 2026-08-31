import org.junit.Test;
import static org.junit.Assert.*;

public class Log4ShellMitigationTest {

    private static String sanitize(String input) {
        return input.replace("$", "");
    }

    @Test
    public void testDollarSignStripped() {
        String payload = "${jndi:ldap://127.0.0.1:1389/exploit}";
        String result = sanitize(payload);
        assertFalse("Sanitized output should not contain $", result.contains("$"));
        assertEquals("{jndi:ldap://127.0.0.1:1389/exploit}", result);
    }

    @Test
    public void testObfuscatedPayloadStripped() {
        String payload = "${${lower:j}ndi:ldap://127.0.0.1:1389/exploit}";
        String result = sanitize(payload);
        assertFalse("Sanitized output should not contain $", result.contains("$"));
    }

    @Test
    public void testNestedLookupStripped() {
        String payload = "${${::-j}${::-n}${::-d}${::-i}:ldap://127.0.0.1:1389/exploit}";
        String result = sanitize(payload);
        assertFalse("Sanitized output should not contain $", result.contains("$"));
    }

    @Test
    public void testNormalMessageUnchanged() {
        String message = "Regular log message with no lookups";
        String result = sanitize(message);
        assertEquals("Normal messages should pass through unchanged", message, result);
    }
}
