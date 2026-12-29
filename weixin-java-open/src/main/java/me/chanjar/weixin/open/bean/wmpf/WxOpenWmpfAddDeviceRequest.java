package me.chanjar.weixin.open.bean.wmpf;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台小程序硬件框架（WMPF）注册设备 ID 请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenWmpfAddDeviceRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 产品 ID.
   */
  @SerializedName("product_id")
  private Long productId;

  /**
   * 设备 ID 列表（可使用设备 SN 码或由开发者生成的唯一标识）.
   */
  @SerializedName("device_id_list")
  private List<String> deviceIdList;

  /**
   * 「微信终端合作平台」上登记的 model name.
   */
  @SerializedName("model_name")
  private String modelName;
}
