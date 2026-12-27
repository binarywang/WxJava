package me.chanjar.weixin.cp.bean.oa.smartdoc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 页面结构，按父页面ID构建层级。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSmartDocHierarchyResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("pages")
  private List<WxCpSmartDocPage> pages;
}
