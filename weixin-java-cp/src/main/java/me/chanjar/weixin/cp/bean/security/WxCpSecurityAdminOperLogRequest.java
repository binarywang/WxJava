package me.chanjar.weixin.cp.bean.security;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 获取管理端操作日志请求参数。
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSecurityAdminOperLogRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 开始时间（Unix时间戳，不早于180天前）。 */
  @SerializedName("start_time")
  private Long startTime;

  /** 结束时间（Unix时间戳，大于start_time且跨度不超过7天）。 */
  @SerializedName("end_time")
  private Long endTime;

  /** 操作类型（如2-权限管理变更，3-成员与部门变更等），不填表示全部。 */
  @SerializedName("oper_type")
  private Integer operType;

  /** 操作者userid过滤。 */
  @SerializedName("userid")
  private String userId;

  /** 分页游标，不填表示首页。 */
  @SerializedName("cursor")
  private String cursor;

  /** 最大记录数，1~400，不填默认400。 */
  @SerializedName("limit")
  private Integer limit;
}
