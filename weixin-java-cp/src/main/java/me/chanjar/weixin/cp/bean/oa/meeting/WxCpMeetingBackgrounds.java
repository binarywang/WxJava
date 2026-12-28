package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 会议背景列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingBackgrounds extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("selected_background_id")
  private String selectedBackgroundId;

  @SerializedName("background_list")
  private List<Background> backgroundList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Background implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("background_id")
    private String backgroundId;

    @SerializedName("image_md5")
    private String imageMd5;
  }
}
