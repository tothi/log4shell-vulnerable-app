package dvl4wa;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Appender;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.layout.PatternLayout;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Behavioral test proving fix #1 blocks the log4j lookup mechanism that Log4Shell
 * relies on. Uses the benign ${sys:user.name} lookup (same interpolation path as
 * ${jndi:...}) with message lookups ENABLED (formatMsgNoLookups unset), so this
 * isolates the sanitization on its own.
 */
class Log4jLookupBehaviorTest {

  /** Captures the formatted %m output of each event. */
  static final class CapturingAppender extends AbstractAppender {
    final List<String> messages = new ArrayList<>();
    CapturingAppender(String name, PatternLayout layout) {
      super(name, null, layout, true, null);
    }
    @Override public void append(LogEvent event) {
      Serializable s = getLayout().toSerializable(event);
      messages.add(String.valueOf(s));
    }
  }

  private CapturingAppender attach(String loggerName) {
    LoggerContext ctx = (LoggerContext) LogManager.getContext(false);
    Configuration cfg = ctx.getConfiguration();
    PatternLayout layout = PatternLayout.newBuilder().withPattern("%m").withConfiguration(cfg).build();
    CapturingAppender app = new CapturingAppender("cap-" + loggerName, layout);
    app.start();
    Logger logger = (Logger) LogManager.getLogger(loggerName);
    logger.addAppender(app);
    logger.setLevel(Level.INFO);
    logger.setAdditive(false);
    return app;
  }

  @Test
  void unsanitizedLookupIsInterpolated() {
    CapturingAppender app = attach("behavior.unsanitized");
    LogManager.getLogger("behavior.unsanitized").info("${sys:user.name}");
    assertEquals(1, app.messages.size());
    String out = app.messages.get(0);
    // demonstrates the vulnerability mechanism: the lookup is resolved
    assertEquals(System.getProperty("user.name"), out);
    assertFalse(out.contains("${"), "raw payload proves interpolation happened");
  }

  @Test
  void sanitizedLookupIsNotInterpolated() {
    CapturingAppender app = attach("behavior.sanitized");
    LogManager.getLogger("behavior.sanitized").info(VulnServlet.sanitizeForLog("${sys:user.name}"));
    assertEquals(1, app.messages.size());
    String out = app.messages.get(0);
    // the fix: payload survives verbatim (escaped), no lookup performed
    assertEquals("$\\{sys:user.name}", out);
    assertNotEquals(System.getProperty("user.name"), out);
  }
}
