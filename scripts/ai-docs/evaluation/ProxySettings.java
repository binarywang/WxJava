package example;

/** Deployment settings supplied by the host application. */
public final class ProxySettings {
  public final String host;
  public final Integer port;

  public ProxySettings(String host, Integer port) {
    this.host = host;
    this.port = port;
  }
}
