package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 绑定的开放平台账号是否与小程序同主体。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenMaSameEntityResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /** 同主体时为true。 */
  @SerializedName("same_entity")
  private Boolean sameEntity;
}
