package me.chanjar.weixin.cp.bean.devicedata;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 第三方应用查询已授权企业的门禁记录。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpAccessControlDataRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 0企业成员、2学生。 */
  @SerializedName("user_type")
  private Integer userType;

  /** 设备上传起始时间，Unix秒。 */
  @SerializedName("begin_time")
  private Long beginTime;

  /** 设备上传结束时间，跨度不超过一个月，避免跨月。 */
  @SerializedName("end_time")
  private Long endTime;

  /** 1按设备序列号、2按成员标识。 */
  @SerializedName("data_filter_type")
  private Integer dataFilterType;

  /** 按设备筛选时必填，最多100个。 */
  @SerializedName("device_sn_list")
  private List<String> deviceSnList;

  /** 按成员筛选时必填，最多100个。 */
  @SerializedName("open_userid_list")
  private List<String> openUserIdList;

  /** 下一页使用上次返回的next_cursor。 */
  @SerializedName("cursor")
  private String cursor;

  /** 默认200，最大500。 */
  @SerializedName("limit")
  private Integer limit;

  /** 第三方套件应用必填，单应用可省略。 */
  @SerializedName("agentid")
  private Long agentId;
}
