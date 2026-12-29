package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台批量代云开发云函数列表查询结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenTcbScfListResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 云函数总个数.
   */
  @SerializedName("total_count")
  private Long totalCount;

  /**
   * 云函数信息列表.
   */
  @SerializedName("functions")
  private List<FunctionInfo> functions;

  @Data
  public static class FunctionInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 修改时间. */
    @SerializedName("mod_time")
    private String modTime;

    /** 添加时间. */
    @SerializedName("add_time")
    private String addTime;

    /** 运行时（如 Nodejs8.9）. */
    @SerializedName("runtime")
    private String runtime;

    /** 函数名称. */
    @SerializedName("name")
    private String name;

    /** 状态（如 Active / CreateFailed）. */
    @SerializedName("status")
    private String status;

    /** 状态原因列表. */
    @SerializedName("status_reason")
    private List<StatusReason> statusReason;
  }

  @Data
  public static class StatusReason implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 错误码. */
    @SerializedName("errcode")
    private String errcode;

    /** 错误信息. */
    @SerializedName("errmsg")
    private String errmsg;
  }
}
