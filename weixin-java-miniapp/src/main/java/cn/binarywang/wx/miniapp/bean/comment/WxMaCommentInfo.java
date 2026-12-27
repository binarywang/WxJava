package cn.binarywang.wx.miniapp.bean.comment;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/** 微信交易保障中的一条评价。 */
@Data
public class WxMaCommentInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  private String commentId;
  /** 金额，单位为分。 */
  private Long amount;
  private String orderId;
  /** 创建时间，Unix 秒级时间戳。 */
  private Long createTime;
  /** 支付时间，Unix 秒级时间戳。 */
  private Long payTime;
  private String wxPayId;
  private OrderInfo orderInfo;
  private UserInfo userInfo;
  private BizInfo bizInfo;
  /** 每 100 分对应 1 星。 */
  private Integer score;
  private Content content;
  private ExtInfo extInfo;
  private ProductInfo productInfo;

  @Data
  public static class OrderInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String busiOrderId;
  }

  @Data
  public static class UserInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String openid;
    private String headImg;
    private String nickName;
  }

  @Data
  public static class BizInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String appid;
    private String headImg;
    private String nickName;
  }

  @Data
  public static class Content implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName(value = "txt", alternate = "ext")
    private String txt;
    private List<Media> media;
  }

  @Data
  public static class Media implements Serializable {
    private static final long serialVersionUID = 1L;

    private String img;
    private String thumbImg;
    private String video;
    private String videoCover;
    private Long videoDuration;
  }

  @Data
  public static class ExtInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private Boolean isAlreadySendTmpl;
  }

  @Data
  public static class ProductInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Product> productList;
  }

  @Data
  public static class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private String picUrl;
  }
}
