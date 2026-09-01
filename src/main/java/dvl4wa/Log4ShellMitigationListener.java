package dvl4wa;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

public class Log4ShellMitigationListener implements ServletContextListener {
  @Override
  public void contextInitialized(ServletContextEvent sce) {
    System.setProperty("log4j2.formatMsgNoLookups", "true");
  }

  @Override
  public void contextDestroyed(ServletContextEvent sce) {
    // no-op
  }
}
