package cn.binarywang.wx.miniapp.bean.analysis;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 客户端版本列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaClientVersionListResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("cvlist")
  private List<VersionGroup> cvList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class VersionGroup implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 1为客户端，2为服务直达。 */
    @SerializedName("type")
    private Integer type;

    @SerializedName("client_version_list")
    private List<String> clientVersionList;
  }
}
