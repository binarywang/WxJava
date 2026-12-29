package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信云托管自动扩缩容策略项.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenCloudRunPolicyDetail implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 策略类型.
   */
  @SerializedName("policy_type")
  private String policyType;

  /**
   * 策略阈值.
   */
  @SerializedName("policy_threshold")
  private Integer policyThreshold;
}
