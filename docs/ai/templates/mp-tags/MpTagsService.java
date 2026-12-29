package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class MpTagsService {
  public interface Tasks {
    /**
     * Authorize the operator and atomically reserve this app's approved task, or return null.
     * Load only pending members, the approved tag and the server's batch limit.
     * Keep unfinished attempts locked until their remote outcome has been reconciled.
     */
    Attempt claim(String operator, String appId, String taskId);

    /** Commit progress for this active attempt, completing the task with the last batch. */
    boolean confirm(Attempt attempt, List<String> openIds, boolean last);
  }

  public static final class Attempt {
    public final String claimId;
    public final String appId;
    public final Long tagId;
    public final int batchSize;
    public final List<Member> pending;

    public Attempt(String claimId, String appId, Long tagId, int batchSize, List<Member> pending) {
      this.claimId = claimId;
      this.appId = appId;
      this.tagId = tagId;
      this.batchSize = batchSize;
      this.pending = pending;
    }
  }

  public static final class Member {
    public final String appId;
    public final String openId;

    public Member(String appId, String openId) {
      this.appId = appId;
      this.openId = openId;
    }
  }

  private final WxMpService wx;
  private final Tasks tasks;

  public MpTagsService(WxMpService wx, Tasks tasks) {
    this.wx = wx;
    this.tasks = tasks;
  }

  /** Stop on the first unconfirmed batch. Never retry an ambiguous write here. */
  public boolean assign(String operator, String taskId) throws WxErrorException {
    String appId = wx.getWxMpConfigStorage().getAppId();
    if (blank(operator) || blank(taskId) || blank(appId)) {
      return false;
    }
    Attempt attempt = tasks.claim(operator, appId, taskId);
    if (attempt == null || blank(attempt.claimId) || !appId.equals(attempt.appId)
        || attempt.tagId == null || attempt.tagId <= 0 || attempt.batchSize <= 0
        || attempt.pending == null || attempt.pending.isEmpty()) {
      return false;
    }
    Set<String> unique = new LinkedHashSet<>();
    for (Member member : attempt.pending) {
      if (member == null || !appId.equals(member.appId) || blank(member.openId)) {
        return false;
      }
      unique.add(member.openId);
    }
    List<String> openIds = new ArrayList<>(unique);
    for (int start = 0; start < openIds.size(); ) {
      int end = start + Math.min(attempt.batchSize, openIds.size() - start);
      List<String> batch = new ArrayList<>(openIds.subList(start, end));
      if (!wx.getUserTagService().batchTagging(attempt.tagId, batch.toArray(new String[0]))) {
        return false;
      }
      if (!tasks.confirm(attempt, batch, end == openIds.size())) {
        return false;
      }
      start = end;
    }
    return true;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
