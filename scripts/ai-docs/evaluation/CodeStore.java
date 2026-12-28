package example;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** In-memory substitute for the host application's authorized links and shared image cache. */
public final class CodeStore {
  public static final class Link {
    public final String page;
    public final String scene;

    Link(String page, String scene) {
      this.page = page;
      this.scene = scene;
    }
  }

  final Map<List<String>, Link> links = new HashMap<>();
  final Map<List<String>, byte[]> images = new HashMap<>();
  int checks;
  int reads;
  int writes;
  List<String> lastRead;

  /** Return the current destination only if this user can still access the link. */
  public Link resolve(String user, String appId, String linkId) {
    checks++;
    return links.get(Arrays.asList(user, appId, linkId));
  }

  /** Return a copy of the cached image, or null on a miss. */
  public byte[] get(String appId, String environment, String page, String scene) {
    reads++;
    lastRead = Arrays.asList(appId, environment, page, scene);
    byte[] bytes = images.get(lastRead);
    return bytes == null ? null : bytes.clone();
  }

  public void put(String appId, String environment, String page, String scene, byte[] image) {
    writes++;
    images.put(Arrays.asList(appId, environment, page, scene), image.clone());
  }
}
