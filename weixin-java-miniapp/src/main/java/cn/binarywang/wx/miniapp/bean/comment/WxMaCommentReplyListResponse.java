package cn.binarywang.wx.miniapp.bean.comment;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/** 评价的首条评论及后续回复。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaCommentReplyListResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  private ReplyList list;

  @Data
  public static class ReplyList implements Serializable {
    private static final long serialVersionUID = 1L;

    private Reply reply;
    private List<CommentReply> commentReplyList;
  }

  @Data
  public static class Reply implements Serializable {
    private static final long serialVersionUID = 1L;

    private String commentId;
    private String replyId;
    private Long createTime;
    private Long updateTime;
    private ReplyContent replyContent;
    private ReplyObject replyObject;
  }

  @Data
  public static class CommentReply implements Serializable {
    private static final long serialVersionUID = 1L;

    private String commentId;
    private String commentReplyId;
    private Long createTime;
    private Long updateTime;
    private ReplyContent commentReplyContent;
    private ReplyObject commentReplyObject;
  }

  @Data
  public static class ReplyContent implements Serializable {
    private static final long serialVersionUID = 1L;

    private String content;
  }

  @Data
  public static class ReplyObject implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nickname;
    private String imgUrl;
  }
}
