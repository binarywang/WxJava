package me.chanjar.weixin.mp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.mp.api.WxMpDraftService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.draft.WxMpDraftProductCardInfo;
import me.chanjar.weixin.mp.bean.draft.WxMpDraftProductCardRequest;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;

/**
 * 草稿箱获取商品卡片 DOM 结构单元测试.
 */
public class WxMpDraftProductCardTest {

  @Test
  public void testGetProductCardInfoWithNewspic() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    when(mpService.post(any(WxMpApiUrl.class), any(ToJson.class)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"product_key\":\"PRODUCT_KEY\",\"DOM\":\"<mp-product></mp-product>\"}");

    WxMpDraftService draftService = new WxMpDraftServiceImpl(mpService);
    WxMpDraftProductCardInfo result = draftService.getProductCardInfo("1000000000", WxConsts.ArticleType.NEWS_PIC, 2);

    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    ArgumentCaptor<ToJson> bodyCaptor = ArgumentCaptor.forClass(ToJson.class);
    verify(mpService).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getValue().getUrl(null),
      "https://api.weixin.qq.com/channels/ec/service/product/getcardinfo");
    JsonObject payload = GsonParser.parse(bodyCaptor.getValue().toJson());
    assertEquals(payload.get("product_id").getAsString(), "1000000000");
    assertEquals(payload.get("article_type").getAsString(), "newspic");
    assertEquals(payload.get("card_type").getAsInt(), 2);

    assertEquals(result.getProductKey(), "PRODUCT_KEY");
    assertEquals(result.getDom(), "<mp-product></mp-product>");
  }

  @Test
  public void testGetProductCardInfoPartialFields() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    when(mpService.post(any(WxMpApiUrl.class), any(ToJson.class)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"DOM\":\"<div>card</div>\"}");

    WxMpDraftService draftService = new WxMpDraftServiceImpl(mpService);
    WxMpDraftProductCardRequest request = WxMpDraftProductCardRequest.builder()
      .productId("2000000001")
      .articleType(WxConsts.ArticleType.NEWS)
      .cardType(0)
      .build();
    WxMpDraftProductCardInfo result = draftService.getProductCardInfo(request);

    assertNull(result.getProductKey());
    assertEquals(result.getDom(), "<div>card</div>");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectsNullRequest() throws WxErrorException {
    new WxMpDraftServiceImpl(mock(WxMpService.class)).getProductCardInfo(null);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectsBlankProductId() throws WxErrorException {
    new WxMpDraftServiceImpl(mock(WxMpService.class)).getProductCardInfo(" ", "newspic", 1);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectsNullCardType() throws WxErrorException {
    new WxMpDraftServiceImpl(mock(WxMpService.class)).getProductCardInfo("1000000000", "news", null);
  }
}
