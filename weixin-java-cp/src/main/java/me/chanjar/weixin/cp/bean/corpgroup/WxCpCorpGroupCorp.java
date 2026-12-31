package me.chanjar.weixin.cp.bean.corpgroup;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;

/**
 * @author libo
 */
@NoArgsConstructor
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"corpid", "corpName"})
public class WxCpCorpGroupCorp implements Serializable {

  private static final long serialVersionUID = 6842919838272832415L;
  @SerializedName("corpid")
  private String corpid;
  @SerializedName("corp_name")
  private String corpName;
  @SerializedName("agentid")
  private Integer agentid;

  public static WxCpCorpGroupCorp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpCorpGroupCorp.class);
  }

  /**
   * To json string.
   *
   * @return the string
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

}
