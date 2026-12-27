package me.chanjar.weixin.cp.bean.oa.smartdoc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 绑定的数据源。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSmartDocDataSourceResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 数据表文档ID。 */
  @SerializedName("ss_docid")
  private String ssDocId;
}
