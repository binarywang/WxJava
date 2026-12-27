package cn.binarywang.wx.miniapp.bean.kefu;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/** 客服子商户列表响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaKfListBusinessResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 子商户资料列表。 */
  private List<WxMaKfBusinessInfo> list;
}
