package example;

public final class WebsiteLoginAcceptance {
  public static void main(String[] args) throws Exception {
    new BrowserLoginChecks(WebsiteLoginAdapter::start, WebsiteLoginAdapter::complete, true).run();
  }
}
