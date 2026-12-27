package cn.binarywang.wx.miniapp.bean.analysis;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 小程序访问来源。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaSceneListResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("scene")
  private List<Scene> scene;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Scene implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("name")
    private String name;

    /** 兼容数字和全部来源标识。 */
    @SerializedName("value")
    private String value;
  }
}
