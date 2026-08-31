package dvl4wa;

public class LogSanitizer {
  public static String sanitize(String input) {
    return input.replaceAll("\\$\\{", "\\$_{");
  }
}
