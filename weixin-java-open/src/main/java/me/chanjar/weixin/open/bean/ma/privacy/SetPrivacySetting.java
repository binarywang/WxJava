package me.chanjar.weixin.open.bean.ma.privacy;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 设置小程序用户隐私保护指引参数
 *
 * @author <a href="https://www.sacoc.cn">广州跨界</a>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString(exclude = {"ownerSetting"})
public class SetPrivacySetting implements Serializable {
  private static final long serialVersionUID = -4309547831976480043L;

  /**
   * 用户隐私保护指引的版本，1表示现网版本；2表示开发版。默认是2开发版。
   */
  @SerializedName("privacy_ver")
  private Integer privacyVer;

  /**
   * 收集方（开发者）信息配置
   */
  @SerializedName("owner_setting")
  private PrivacyOwnerSetting ownerSetting;

  /**
   * 要收集的用户信息配置
   */
  @SerializedName("setting_list")
  private List<Setting> settingList;

  /**
   * 该小程序中引用了第三方 sdk 的信息说明
   */
  @SerializedName("sdk_privacy_info_list")
  private List<SdkPrivacyInfo> sdkPrivacyInfoList;

  /**
   * 保留原有 3 参构造器向后兼容.
   *
   * @param privacyVer   隐私保护指引版本
   * @param ownerSetting 收集方信息配置
   * @param settingList  收集的用户信息配置
   */
  public SetPrivacySetting(Integer privacyVer, PrivacyOwnerSetting ownerSetting, List<Setting> settingList) {
    this(privacyVer, ownerSetting, settingList, null);
  }


  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Setting implements Serializable {
    private static final long serialVersionUID = 1141496605788764479L;

    /**
     * 官方的可选值参考下方说明；该字段也支持自定义
     *
     * @see PrivacyKeyEnum
     * @see PrivacyKeyEnum#getKey()
     */
    @SerializedName("privacy_key")
    private String privacyKey;

    /**
     * 请填写收集该信息的用途。例如privacy_key=Location（位置信息），那么privacy_text则填写收集位置信息的用途。
     * 无需再带上“为了”或者“用于”这些字眼，小程序端的显示格式是为了xxx，因此开发者只需要直接填写用途即可。
     */
    @SerializedName("privacy_text")
    private String privacyText;
  }

  /**
   * 第三方 SDK 收集隐私信息说明.
   */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class SdkPrivacyInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * sdk 的名称
     */
    @SerializedName("sdk_name")
    private String sdkName;

    /**
     * sdk 提供方的主体名称
     */
    @SerializedName("sdk_biz_name")
    private String sdkBizName;

    /**
     * sdk 收集的信息以及用途
     */
    @SerializedName("sdk_list")
    private List<Setting> sdkList;
  }
}
