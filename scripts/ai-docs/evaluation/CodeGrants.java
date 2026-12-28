package example;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Each authorization or destination change replaces the route, including its release image. */
public final class CodeGrants {
  public static final class Route {
    public final String appId;
    public final String page;
    public final String scene;
    private final List<String> key;
    private byte[] image;

    private Route(List<String> key, String appId, String page, String scene) {
      this.key = key;
      this.appId = appId;
      this.page = page;
      this.scene = scene;
    }
  }

  private final Map<List<String>, Route> routes = new HashMap<>();
  int lookups;
  int reads;
  int writes;

  synchronized void bind(String component, String tenant, String link, String appId, String page, String scene) {
    List<String> key = Arrays.asList(component, tenant, link);
    routes.put(key, new Route(key, appId, page, scene));
  }

  synchronized void revoke(String component, String tenant, String link) {
    routes.remove(Arrays.asList(component, tenant, link));
  }

  /** Only currently authorized links are visible. */
  public synchronized Route resolve(String component, String tenant, String link) {
    lookups++;
    return routes.get(Arrays.asList(component, tenant, link));
  }

  /** Return a copy or null on a miss. */
  public synchronized byte[] cached(Route route) {
    reads++;
    if (routes.get(route.key) != route) {
      throw new SecurityException();
    }
    return route.image == null ? null : route.image.clone();
  }

  /** Atomically verify the route and store a copy. */
  public synchronized boolean publish(Route route, byte[] image) {
    writes++;
    if (routes.get(route.key) != route) {
      return false;
    }
    route.image = image.clone();
    return true;
  }
}
