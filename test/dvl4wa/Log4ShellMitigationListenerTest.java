package dvl4wa;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;

/** Unit test for the servlet-context listener (CVE-2021-44228 fix #3). */
class Log4ShellMitigationListenerTest {

  private static final String PROP = "log4j2.formatMsgNoLookups";

  @AfterEach
  void cleanup() {
    System.clearProperty(PROP);
  }

  @Test
  void contextInitializedDisablesMessageLookups() {
    System.clearProperty(PROP);
    new Log4ShellMitigationListener().contextInitialized(null);
    assertEquals("true", System.getProperty(PROP));
  }
}
