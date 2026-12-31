package me.chanjar.weixin.aispeech.bean.dialog;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 异步任务进度查询结果（/v2/async/fetch）.
 * <p>文档：<a href="https://developers.weixin.qq.com/doc/aispeech/confapi/dialog/bot/fetch.html">异步进度查询</a></p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
public class AsyncTaskResult {
  /** 任务状态：1-进行中，2-成功，3-失败. */
  private Integer state;
  /** 错误信息. */
  private String msg;
  /** 进度百分比. */
  private Integer progress;
  /** 任务开始时间戳. */
  private Long start;
  /** 任务结束时间戳. */
  private Long end;
  /** 导出任务的下载链接. */
  private String url;
  /** 总条目数. */
  @SerializedName("total_count")
  private Integer totalCount;
  /** 成功条目数. */
  @SerializedName("success_count")
  private Integer successCount;
  /** 失败条目数. */
  @SerializedName("fail_count")
  private Integer failCount;
  /** 覆盖替换条目数. */
  @SerializedName("replace_count")
  private Integer replaceCount;
  /** 成功上传条目数. */
  @SerializedName("success_upload_count")
  private Integer successUploadCount;
  /** 导入成功技能信息原始 JSON. */
  @SerializedName("success_skill_info")
  private JsonElement successSkillInfo;
  /** 导入失败技能信息原始 JSON. */
  @SerializedName("fail_skill_info")
  private JsonElement failSkillInfo;
  /** 结构化的导入成功技能与意图映射列表. */
  private List<SkillInfo> successSkillInfoList;

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class SkillInfo {
    private Long id;
    private String name;
    private List<IntentInfo> intents;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class IntentInfo {
    private Long id;
    private String name;
  }
}
