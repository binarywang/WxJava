package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"authorizeUrl", "uniqueId"})
public class WxOpenRegisterBetaWeappResult extends WxOpenResult {
  private static final long serialVersionUID = -7019283746501928371L;

  @SerializedName("authorize_url")
  private String authorizeUrl;
  @SerializedName("unique_id")
  protected String uniqueId;
}
