package cn.binarywang.wx.miniapp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 获取插件用户标识结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaPluginOpenPidResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("openpid")
  private String openPid;
}
