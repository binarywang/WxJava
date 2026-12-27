package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaCommentService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.comment.*;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxMaCommentServiceTest {

  @Test
  public void getCommentListUsesQueryParameters() throws Exception {
    String url = "https://api.weixin.qq.com/wxaapi/comment/mpcommentlist/get";
    String query = "startTime=2200000000&endTime=2200000200&filterType=6&limit=8";
    WxMaService service = mock(WxMaService.class);
    when(service.get(url, query)).thenReturn(
      "{\"errcode\":\"0\",\"success\":true,\"offset\":0,\"total\":1,\"commentList\":[{\"commentId\":\"FAKE_COMMENT\","
        + "\"amount\":2921020570379436032,\"createTime\":\"2200000001\",\"payTime\":2200000002,\"score\":200}]}");
    WxMaCommentService comment = new WxMaCommentServiceImpl(service);
    WxMaCommentListResponse result = comment.getCommentList(WxMaCommentListRequest.builder().startTime(2200000000L).endTime(2200000200L).filterType(6).limit(8).build());
    verify(service).get(url, query);
    assertEquals(result.getTotal(), Long.valueOf(1));
    WxMaCommentInfo info = result.getCommentList().get(0);
    assertEquals(info.getCreateTime(), Long.valueOf(2200000001L));
    assertEquals(info.getPayTime(), Long.valueOf(2200000002L));
    assertEquals(info.getAmount(), Long.valueOf(2921020570379436032L));
  }

  @Test
  public void getCommentReplyListUsesQueryParameters() throws Exception {
    String url = "https://api.weixin.qq.com/wxaapi/comment/replyandcommentreplylist/get";
    String query = "commentId=%E7%A4%BA%E4%BE%8B%2B%26%3D%25";
    WxMaService service = mock(WxMaService.class);
    when(service.get(url, query)).thenReturn(
      "{\"errcode\":0,\"list\":{\"reply\":{\"replyId\":\"FAKE_FIRST\",\"createTime\":\"2200000000\","
        + "\"replyContent\":{\"content\":\"评论\"}},\"commentReplyList\":[{\"commentReplyId\":\"FAKE_REPLY\","
        + "\"updateTime\":2200000001,\"commentReplyObject\":{\"nickname\":\"示例\"}}]}}");
    WxMaCommentService comment = new WxMaCommentServiceImpl(service);
    WxMaCommentReplyListResponse result = comment.getCommentReplyList("示例+&=%");
    verify(service).get(url, query);
    assertEquals(result.getList().getReply().getReplyId(), "FAKE_FIRST");
    assertEquals(result.getList().getReply().getReplyContent().getContent(), "评论");
    assertEquals(result.getList().getCommentReplyList().get(0).getCommentReplyObject().getNickname(), "示例");
    assertEquals(result.getList().getCommentReplyList().get(0).getUpdateTime(), Long.valueOf(2200000001L));
  }

  @Test
  public void getCommentInfoUsesQueryParameters() throws Exception {
    String url = "https://api.weixin.qq.com/wxaapi/comment/commentinfo/get";
    String query = "commentId=FAKE_COMMENT";
    WxMaService service = mock(WxMaService.class);
    when(service.get(url, query)).thenReturn(
      "{\"info\":{\"content\":{\"productInfo\":{\"productList\":[{\"name\":\"示例商品\"}]},\"amount\":\"450\","
        + "\"score\":\"100\",\"content\":{\"txt\":\"新评价\",\"media\":[{\"videoDuration\":13}]}}},"
        + "\"processInfo\":{\"actionList\":[{\"type\":1,\"updateTime\":2200000000},{\"type\":2}]},"
        + "\"oldComment\":{\"content\":{\"ext\":\"旧评价\"}}}");
    WxMaCommentService comment = new WxMaCommentServiceImpl(service);
    WxMaCommentDetailResponse result = comment.getCommentInfo("FAKE_COMMENT");
    verify(service).get(url, query);
    WxMaCommentInfo info = result.getInfo().getContent();
    assertEquals(info.getAmount(), Long.valueOf(450));
    assertEquals(info.getScore(), Integer.valueOf(100));
    assertEquals(info.getProductInfo().getProductList().get(0).getName(), "示例商品");
    assertEquals(info.getContent().getMedia().get(0).getVideoDuration(), Long.valueOf(13));
    assertEquals(result.getProcessInfo().getActionList().get(0).getUpdateTime(), Long.valueOf(2200000000L));
    assertNull(result.getProcessInfo().getActionList().get(1).getUpdateTime());
    assertEquals(result.getOldComment().getContent().getTxt(), "旧评价");
  }

  @Test
  public void addReplyPostsOfficialFields() throws Exception {
    assertPosted("https://api.weixin.qq.com/wxaapi/comment/reply/add",
      "{\"commentId\":\"FAKE_COMMENT\",\"content\":\"评论\"}",
      comment -> comment.addReply("FAKE_COMMENT", "评论"));
  }

  @Test
  public void deleteReplyPostsOfficialFields() throws Exception {
    assertPosted("https://api.weixin.qq.com/wxaapi/comment/reply/delete",
      "{\"commentId\":\"FAKE_COMMENT\",\"replyId\":\"FAKE_FIRST\"}",
      comment -> comment.deleteReply("FAKE_COMMENT", "FAKE_FIRST"));
  }

  @Test
  public void addCommentReplyPostsOfficialFields() throws Exception {
    assertPosted("https://api.weixin.qq.com/wxaapi/comment/commentreply/add",
      "{\"commentId\":\"FAKE_COMMENT\",\"replyId\":\"FAKE_FIRST\",\"content\":\"回复\"}",
      comment -> comment.addCommentReply("FAKE_COMMENT", "FAKE_FIRST", "回复"));
  }

  @Test
  public void deleteCommentReplyPostsOfficialFields() throws Exception {
    assertPosted("https://api.weixin.qq.com/wxaapi/comment/commentreply/delete",
      "{\"commentId\":\"FAKE_COMMENT\",\"replyId\":\"FAKE_FIRST\",\"commentReplyId\":\"FAKE_REPLY\"}",
      comment -> comment.deleteCommentReply("FAKE_COMMENT", "FAKE_FIRST", "FAKE_REPLY"));
  }

  @Test
  public void resetApiKfQuotaPostsOfficialFields() throws Exception {
    assertPosted("https://api.weixin.qq.com/wxaapi/comment/apikfquota/reset",
      "{\"commentId\":\"FAKE_COMMENT\"}",
      comment -> comment.resetApiKfQuota("FAKE_COMMENT"));
  }

  @Test
  public void confirmCompromisePostsOfficialFields() throws Exception {
    assertPosted("https://api.weixin.qq.com/wxaapi/comment/confirmcompromise",
      "{\"commentId\":\"FAKE_COMMENT\",\"picList\":[\"FAKE_MEDIA\"],\"content\":\"和解\"}",
      comment -> comment.confirmCompromise("FAKE_COMMENT", Collections.singletonList("FAKE_MEDIA"), "和解"));
  }

  private void assertPosted(String url, String expectedBody, Operation operation) throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn("{\"errcode\":0,\"success\":true}");
    WxMaCommentOperationResponse response = operation.apply(new WxMaCommentServiceImpl(service));
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(expectedBody));
    assertEquals(response.getSuccess(), Boolean.TRUE);
  }

  private interface Operation {
    WxMaCommentOperationResponse apply(WxMaCommentService service) throws WxErrorException;
  }
}
