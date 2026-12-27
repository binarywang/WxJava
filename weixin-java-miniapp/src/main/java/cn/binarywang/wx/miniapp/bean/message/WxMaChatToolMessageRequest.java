package cn.binarywang.wx.miniapp.bean.message;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/** 更新小程序聊天工具动态卡片的请求。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaChatToolMessageRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 创建动态消息获得的活动 ID。 */
  @SerializedName("activity_id")
  private String activityId;

  /** 修改后的动态卡片状态。 */
  @SerializedName("target_state")
  private Integer targetState;

  /** 卡片模板 ID。 */
  @SerializedName("template_id")
  private String templateId;

  /** 小程序版本。0 为正式版，1 为开发版，2 为体验版。 */
  @SerializedName("version_type")
  private Integer versionType;

  /** 待更新的群成员状态。 */
  @SerializedName("participator_info_list")
  private List<Participant> participatorInfoList;

  /** 动态卡片所在聊天室的成员状态。 */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Participant implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 用户在动态卡片所在聊天室的 GroupOpenID。 */
    @SerializedName("group_openid")
    private String groupOpenid;

    /** 当前接口仅支持将状态设置为 1（已完成）。 */
    private Integer state;
  }
}
