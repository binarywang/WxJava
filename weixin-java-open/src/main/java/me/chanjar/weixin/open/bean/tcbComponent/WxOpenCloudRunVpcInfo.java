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
 * 微信云托管服务 VPC 配置信息.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenCloudRunVpcInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * VPC 的 ID.
   */
  @SerializedName("vpc_id")
  private String vpcId;

  /**
   * 子网 ID 列表.
   */
  @SerializedName("subnet_ids")
  private List<String> subnetIds;

  /**
   * 创建类型.
   */
  @SerializedName("create_type")
  private Integer createType;
}
