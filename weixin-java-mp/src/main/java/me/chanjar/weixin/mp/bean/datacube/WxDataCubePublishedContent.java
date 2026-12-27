package me.chanjar.weixin.mp.bean.datacube;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 公众号发表内容统计，具体指标随查询类型变化。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxDataCubePublishedContent implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 按日期或文章返回的统计数据。 */
  @SerializedName("list")
  private List<Item> list;

  /** 数据是否延迟，false表示数据为最新。 */
  @SerializedName("is_delay")
  private Boolean isDelay;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Item implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 统计日期，发表详情中为文章发表日期。 */
    @SerializedName("ref_date")
    private String refDate;

    /** 由消息数据ID和文章序号组成。 */
    @SerializedName("msgid")
    private String msgId;

    /** 0已通知，1未开启通知。 */
    @SerializedName("publish_type")
    private Integer publishType;

    @SerializedName("title")
    private String title;

    @SerializedName("content_url")
    private String contentUrl;

    /** 当日阅读、分享或账号概况。 */
    @SerializedName("detail")
    private Metrics detail;

    /** 发表详情按统计日期返回的指标。 */
    @SerializedName("detail_list")
    private List<Metrics> detailList;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Metrics implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 详细数据的统计日期。 */
    @SerializedName("stat_date")
    private String statDate;

    /** 阅读人数。 */
    @SerializedName("read_user")
    private Long readUser;

    /** 各来源阅读人数。 */
    @SerializedName("read_user_source")
    private List<ReadSource> readUserSource;

    /** 分享人数。 */
    @SerializedName("share_user")
    private Long shareUser;

    /** 爱心赞人数。 */
    @SerializedName("zaikan_user")
    private Long zaikanUser;

    /** 点赞人数。 */
    @SerializedName("like_user")
    private Long likeUser;

    /** 留言条数。 */
    @SerializedName("comment_count")
    private Long commentCount;

    /** 收藏人数。 */
    @SerializedName("collection_user")
    private Long collectionUser;

    /** 跳转原文人数。 */
    @SerializedName("redirect_ori_page_user")
    private Long redirectOriPageUser;

    /** 发表篇数。 */
    @SerializedName("send_page_count")
    private Long sendPageCount;

    /** 赞赏金额，单位分。 */
    @SerializedName("praise_money")
    private Long praiseMoney;

    /** 阅读后关注人数。 */
    @SerializedName("read_subscribe_user")
    private Long readSubscribeUser;

    /** 阅读送达率。 */
    @SerializedName("read_delivery_rate")
    private Double readDeliveryRate;

    /** 阅读完成率。 */
    @SerializedName("read_finish_rate")
    private Double readFinishRate;

    /** 平均阅读时长，单位分钟。 */
    @SerializedName("read_avg_activetime")
    private Double readAvgActiveTime;

    /** 各阅读进度的跳出比例。 */
    @SerializedName("read_jump_position")
    private List<JumpPosition> readJumpPosition;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ReadSource implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("user_count")
    private Long userCount;

    @SerializedName("scene_desc")
    private String sceneDesc;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class JumpPosition implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 阅读进度区间编号。 */
    @SerializedName("position")
    private Integer position;

    /** 跳出用户比例。 */
    @SerializedName("rate")
    private Double rate;
  }
}
