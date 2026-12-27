package cn.binarywang.wx.miniapp.bean;

import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/** 添加或更新附近地点。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaNearbyPoiRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 按接口要求固定为字符串1。 */
  @SerializedName("is_comm_nearby")
  private final String isCommNearby = "1";

  /** 客服配置 JSON 字符串。 */
  @SerializedName("kf_info")
  private String kfInfo;

  /** 包含list数组的JSON字符串，门店图片1至9张。 */
  @SerializedName("pic_list")
  private String picList;

  /** 包含service_infos数组的JSON字符串。 */
  @SerializedName("service_infos")
  private String serviceInfos;

  /** 腾讯地图返回的门店名。 */
  @SerializedName("store_name")
  private String storeName;

  /** 门店电话。 */
  @SerializedName("contract_phone")
  private String contractPhone;

  /** 营业时间。 */
  @SerializedName("hour")
  private String hour;

  /** 主体名称。 */
  @SerializedName("company_name")
  private String companyName;

  /** 营业执照注册号或组织机构代码。 */
  @SerializedName("credential")
  private String credential;

  /** 地址。 */
  @SerializedName("address")
  private String address;

  /** 主体不一致时的证明材料。 */
  @SerializedName("qualification_list")
  private String qualificationList;

  /** 更新时传入附近地点ID，新增时留空。 */
  @SerializedName("poi_id")
  private String poiId;

  /** 腾讯地图地点标识。 */
  @SerializedName("map_poi_id")
  private String mapPoiId;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ServiceInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("id")
    private String id;

    @SerializedName("type")
    private String type;

    @SerializedName("name")
    private String name;

    @SerializedName("appid")
    private String appId;

    @SerializedName("path")
    private String path;

    /** 服务描述，不超过10个字符。 */
    @SerializedName("desc")
    private String desc;
  }

  /**
   * 将图片地址包装为接口要求的 pic_list 字符串。
   *
   * @param urls 门店图片地址，1 至 9 张
   * @return 当前请求对象
   */
  public WxMaNearbyPoiRequest setPictureUrls(List<String> urls) {
    this.picList = WxMaGsonBuilder.create().toJson(Collections.singletonMap("list", urls));
    return this;
  }

  /**
   * 将服务标签包装为接口要求的 service_infos 字符串。
   *
   * @param services 服务标签及落地页
   * @return 当前请求对象
   */
  public WxMaNearbyPoiRequest setServices(List<ServiceInfo> services) {
    this.serviceInfos = WxMaGsonBuilder.create().toJson(Collections.singletonMap("service_infos", services));
    return this;
  }
}
