package cn.binarywang.wx.miniapp.bean.internet;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 *  获取用户encryptKey。 用户最近三次的加密key，每个key的存活时间为3600s。
 * 【小程序-服务端-网络】网络相关接口.
 *  文档地址：https://developers.weixin.qq.com/miniprogram/dev/server/API/user-info/internet/api_getuserencryptkey.html
 * </pre>
 *
 * @author <a href="https://github.com/chutian0124">chutian0124</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true, exclude = {"keyInfoList"})
public class WxMaInternetResponse extends WxMaBaseResponse implements Serializable {

  private static final long serialVersionUID = 6254922047193011785L;
  /**
   * 用户最近三次的加密key列表
   */
  @SerializedName("key_info_list")
  List<WxMaInternetUserKeyInfo> keyInfoList;
}
