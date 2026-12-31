package me.chanjar.weixin.cp.bean.kf;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.kf.msg.*;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * The type Wx cp kf msg list resp.
 *
 * @author leiin  created on  2022/1/26 5:24 下午
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = "msgList")
@NoArgsConstructor
public class WxCpKfMsgListResp extends WxCpBaseResp {

  private static final long serialVersionUID = -3115552079069452091L;
  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("has_more")
  private Integer hasMore;

  @SerializedName("msg_list")
  private List<WxCpKfMsgItem> msgList;

  /**
   * The type Wx cp kf msg item.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"externalUserId", "servicerUserId", "text", "image", "voice", "video",
    "file", "location", "link", "businessCard", "miniProgram", "msgMenu", "event",
    "channelsShopProduct", "channelsShopOrder", "channels"})
  @NoArgsConstructor
  public static class WxCpKfMsgItem implements Serializable {
    private static final long serialVersionUID = 1L;
    @SerializedName("msgid")
    private String msgId;
    @SerializedName("open_kfid")
    private String openKfid;
    @SerializedName("external_userid")
    private String externalUserId;
    @SerializedName("send_time")
    private Long sendTime;
    private Integer origin;
    @SerializedName("servicer_userid")
    private String servicerUserId;
    @SerializedName("msgtype")
    private String msgType;
    private WxCpKfTextMsg text;
    private WxCpKfResourceMsg image;
    private WxCpKfResourceMsg voice;
    private WxCpKfResourceMsg video;
    private WxCpKfResourceMsg file;
    private WxCpKfLocationMsg location;
    private WxCpKfLinkMsg link;
    @SerializedName("business_card")
    private WxCpKfBusinessCardMsg businessCard;
    @SerializedName("miniprogram")
    private WxCpKfMiniProgramMsg miniProgram;
    @SerializedName("msgmenu")
    private WxCpKfMenuMsg msgMenu;
    private WxCpKfEventMsg event;
    @SerializedName("channels_shop_product")
    private WxCpKfChannelsShopProductMsg channelsShopProduct;
    @SerializedName("channels_shop_order")
    private WxCpKfChannelsShopOrderMsg channelsShopOrder;
    private WxCpKfChannelsMsg channels;
  }

  /**
   * From json wx cp kf msg list resp.
   *
   * @param json the json
   * @return the wx cp kf msg list resp
   */
  public static WxCpKfMsgListResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpKfMsgListResp.class);
  }
}
