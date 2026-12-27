package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/** 商家的 We 分析权限集。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenWeDataPermissionsResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /** 可分配的权限集。 */
  @SerializedName("perm")
  private List<WxOpenWeDataPermission> perm;
}
