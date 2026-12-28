package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 会议布局模板列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingLayoutTemplates extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("layout_template_list")
  private List<Template> layoutTemplateList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Template implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("layout_template_id")
    private String layoutTemplateId;

    @SerializedName("thumbnail_url")
    private String thumbnailUrl;

    /** 包含宫格ID的布局图。 */
    @SerializedName("picture_url")
    private String pictureUrl;

    /** 布局渲染规则原文。 */
    @SerializedName("render_rule")
    private String renderRule;
  }
}
