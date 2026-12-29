package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台创建微信云托管环境请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenCreateCloudRunEnvRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 环境别名，需以 a-z 开头，不能包含 a-z、0-9、- 以外的字符（可选）.
   */
  @SerializedName("alias")
  private String alias;

  /**
   * 私有网络 ID（可选）.
   */
  @SerializedName("vpc_id")
  private String vpcId;

  /**
   * 子网列表（可选）.
   */
  @SerializedName("sub_net_ids")
  private List<String> subNetIds;
}
