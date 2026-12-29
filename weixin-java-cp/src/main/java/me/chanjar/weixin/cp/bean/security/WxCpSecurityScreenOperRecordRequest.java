package me.chanjar.weixin.cp.bean.security;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 查询截屏/录屏操作记录请求参数。
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSecurityScreenOperRecordRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 开始时间（Unix时间戳，秒）。 */
  @SerializedName("start_time")
  private Long startTime;

  /** 结束时间（Unix时间戳，秒，与start_time跨度不超过14天）。 */
  @SerializedName("end_time")
  private Long endTime;

  /** 需要查询的截屏操作者userid列表，单次最多100个。 */
  @SerializedName("userid_list")
  private List<String> userIdList;

  /** 需要查询的截屏操作者部门department_id列表，单次最多100个。 */
  @SerializedName("department_id_list")
  private List<Long> departmentIdList;

  /** 截屏内容类型：1-聊天，2-通讯录，3-邮件，4-文件，5-日程，6-其他。 */
  @SerializedName("screen_shot_type")
  private Integer screenShotType;

  /** 分页游标，第一次调用可不填。 */
  @SerializedName("cursor")
  private String cursor;

  /** 限制返回的条数，最多设置为1000。 */
  @SerializedName("limit")
  private Integer limit;
}
