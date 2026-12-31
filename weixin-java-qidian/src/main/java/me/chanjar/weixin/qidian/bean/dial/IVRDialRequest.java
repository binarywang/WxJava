package me.chanjar.weixin.qidian.bean.dial;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * IVR 外呼请求参数.
 */
@Getter
@Setter
@EqualsAndHashCode
public class IVRDialRequest implements Serializable {
  private static final long serialVersionUID = -5552935329136465927L;

  private String phone_number;
  private String ivr_id;
  private List<String> corp_phone_list;
  private Integer loc_pref_on = 1;
  private List<String> backup_corp_phone_list;
  private Boolean skip_restrict = false;

  /**
   * 脱敏字符串表示（排除客户手机号码与企业外呼号码列表明文）.
   */
  @Override
  public String toString() {
    return "IVRDialRequest{"
      + "ivr_id='" + this.ivr_id + '\''
      + ", loc_pref_on=" + this.loc_pref_on
      + ", skip_restrict=" + this.skip_restrict
      + '}';
  }

  public String toJson() {
    return WxGsonBuilder.create().toJson(this);
  }
}
