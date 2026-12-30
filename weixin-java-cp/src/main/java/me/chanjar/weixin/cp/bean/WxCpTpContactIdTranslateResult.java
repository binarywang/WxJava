package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 异步通讯录id转译响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/91846">异步通讯录id转译</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpTpContactIdTranslateResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 异步任务id，最大长度为64字节.
   */
  @SerializedName("jobid")
  private String jobId;

  public static WxCpTpContactIdTranslateResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpContactIdTranslateResult.class);
  }
}
