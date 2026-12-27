package cn.binarywang.wx.miniapp.bean.comment;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/** 评价内容、处理进度以及改评前的信息。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaCommentDetailResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  private Info info;
  private ProcessInfo processInfo;
  private WxMaCommentInfo oldComment;

  @Data
  public static class Info implements Serializable {
    private static final long serialVersionUID = 1L;

    private WxMaCommentInfo content;
  }

  @Data
  public static class ProcessInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String commentId;
    private List<Action> actionList;
  }

  @Data
  public static class Action implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 1 为发表差评，2 为开发者处理，3 为用户调研，4 为用户改评。 */
    private Integer type;

    /** Unix 秒级时间戳。平台未完成此步骤时可能省略。 */
    private Long updateTime;
  }
}
