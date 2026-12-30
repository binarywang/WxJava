package me.chanjar.weixin.cp.bean.oa.wedrive;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 微盘容量信息响应（/cgi-bin/wedrive/mng_capacity）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/95856">微盘版本和容量管理</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpWeDriveCapacityResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 全部成员可用总容量（字节）.
   */
  @SerializedName("total_capacity_for_all")
  private Long totalCapacityForAll;

  /**
   * VIP 成员可用总容量（字节）.
   */
  @SerializedName("total_capacity_for_vip")
  private Long totalCapacityForVip;

  /**
   * 从 JSON 字符串反序列化.
   *
   * @param json JSON 字符串
   * @return 响应对象
   */
  public static WxCpWeDriveCapacityResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpWeDriveCapacityResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
