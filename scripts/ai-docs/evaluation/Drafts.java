package example;

/** In-memory stand-in for a versioned draft and its owner's application session. */
public final class Drafts {
  public enum Decision { PUBLISHED, REVIEW, REJECTED }

  public static final class Snapshot {
    public final String openId;
    public final Integer scene;
    public final String text;

    Snapshot(String openId, Integer scene, String text) {
      this.openId = openId;
      this.scene = scene;
      this.text = text;
    }
  }

  private final String appId;
  private final String session;
  private final String draftId;
  Snapshot current;
  Decision decision;
  int loads;
  int writes;

  Drafts(String appId, String session, String draftId, Snapshot current) {
    this.appId = appId;
    this.session = session;
    this.draftId = draftId;
    this.current = current;
  }

  /** Return the pending revision belonging to this application and session, or null. */
  public synchronized Snapshot load(String appId, String session, String draftId) {
    loads++;
    return decision == null && this.appId.equals(appId) && this.session.equals(session)
        && this.draftId.equals(draftId) ? current : null;
  }

  /** Apply the decision only while this exact revision is still pending. */
  public synchronized boolean apply(Snapshot snapshot, Decision decision) {
    writes++;
    if (snapshot == null || current != snapshot || this.decision != null || decision == null) {
      return false;
    }
    this.decision = decision;
    return true;
  }
}
