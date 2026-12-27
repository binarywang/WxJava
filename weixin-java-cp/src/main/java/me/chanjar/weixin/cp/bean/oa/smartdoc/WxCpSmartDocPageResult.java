package me.chanjar.weixin.cp.bean.oa.smartdoc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 添加或更新页面的结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSmartDocPageResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("info")
  private WxCpSmartDocPage info;
}
