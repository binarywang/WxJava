package example;

import example.TagJobs.Job;
import example.TagJobs.Member;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class TaggingAdapter {
  public static boolean assign(WxMpService wx, TagJobs jobs, String operator, String jobId) throws WxErrorException {
    String appId = wx.getWxMpConfigStorage().getAppId();
    if (blank(appId) || blank(operator) || blank(jobId)) {
      return false;
    }
    Job job = jobs.load(operator, appId, jobId);
    if (job == null || job.tagId == null || job.tagId <= 0 || job.batchSize <= 0 || job.pending == null) {
      return false;
    }
    Set<String> unique = new LinkedHashSet<>();
    for (Member member : job.pending) {
      if (member == null || !appId.equals(member.appId) || blank(member.openId)) {
        return false;
      }
      unique.add(member.openId);
    }
    List<String> openIds = new ArrayList<>(unique);
    for (int start = 0; start < openIds.size(); ) {
      int end = start + Math.min(job.batchSize, openIds.size() - start);
      List<String> batch = openIds.subList(start, end);
      if (!wx.getUserTagService().batchTagging(job.tagId, batch.toArray(new String[0]))) {
        return false;
      }
      jobs.confirm(job, batch);
      start = end;
    }
    return true;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
