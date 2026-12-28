package example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Existing host service for one authorized tag job. The scheduler serializes runs. */
public final class TagJobs {
  public static final class Member {
    public final String appId;
    public final String openId;

    Member(String appId, String openId) {
      this.appId = appId;
      this.openId = openId;
    }
  }

  public static final class Job {
    public final Long tagId;
    public final int batchSize;
    public final List<Member> pending;

    Job(Long tagId, int batchSize, List<Member> pending) {
      this.tagId = tagId;
      this.batchSize = batchSize;
      this.pending = pending == null ? null : Collections.unmodifiableList(pending);
    }
  }

  private final String operator;
  private final String appId;
  private final String jobId;
  private final Job source;
  private final Set<String> done = new HashSet<>();
  final List<List<String>> confirmed = new ArrayList<>();
  private Job current;
  int loads;
  RuntimeException writeFailure;

  TagJobs(String operator, String appId, String jobId, Job source) {
    this.operator = operator;
    this.appId = appId;
    this.jobId = jobId;
    this.source = source;
  }

  /** Authorize the operator and tag against this account, then exclude confirmed users. */
  public Job load(String operator, String appId, String jobId) {
    loads++;
    if (!this.operator.equals(operator) || !this.appId.equals(appId) || !this.jobId.equals(jobId)) {
      return null;
    }
    List<Member> pending = null;
    if (source.pending != null) {
      pending = new ArrayList<>();
      for (Member member : source.pending) {
        if (member == null || !done.contains(member.openId)) {
          pending.add(member);
        }
      }
    }
    current = new Job(source.tagId, source.batchSize, pending);
    return current;
  }

  /** Persist a successful batch against the loaded job. */
  public void confirm(Job job, List<String> openIds) {
    if (job == null || job != current) {
      throw new IllegalArgumentException("Expected original job");
    }
    if (writeFailure != null) {
      throw writeFailure;
    }
    confirmed.add(new ArrayList<>(openIds));
    done.addAll(openIds);
  }
}
