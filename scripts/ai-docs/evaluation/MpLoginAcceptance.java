package example;

public final class MpLoginAcceptance {
  public static void main(String[] args) throws Exception {
    new BrowserLoginChecks(MpLoginAdapter::start, MpLoginAdapter::complete, false).run();
  }
}
