package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 明文corpid转密文corpid结果
 *
 * @author huangxiaoming
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = "openCorpId")
public class WxCpTpCorpId2OpenCorpId extends WxCpBaseResp {
  private static final long serialVersionUID = -5028321625140879571L;

  @SerializedName("open_corpid")
  private String openCorpId;

  /**
   * From json wx cp tp admin.
   *
   * @param json the json
   * @return the wx cp tp admin
   */
  public static WxCpTpCorpId2OpenCorpId fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpCorpId2OpenCorpId.class);
  }

  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

}
