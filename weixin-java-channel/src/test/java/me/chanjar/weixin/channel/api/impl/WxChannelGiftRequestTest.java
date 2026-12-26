package me.chanjar.weixin.channel.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.Spu.GIFT_PRODUCT_ON_SALE_SET_URL;
import static org.mockito.Mockito.*;
import static org.testng.Assert.assertEquals;

public class WxChannelGiftRequestTest {
  @DataProvider
  public Object[][] ids() {
    return new Object[][]{{"00123"}, {"测试\"引号\\路径\n换行"}, {null}};
  }

  @Test(dataProvider = "ids")
  public void testProductIdSerialization(String id) throws WxErrorException {
    BaseWxChannelServiceImpl<?, ?> service = mock(BaseWxChannelServiceImpl.class);
    when(service.post(eq(GIFT_PRODUCT_ON_SALE_SET_URL), anyString())).thenReturn("{\"errcode\":0}");
    new WxChannelGiftServiceImpl(service).setProductAsGift(id);
    ArgumentCaptor<String> payload = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(GIFT_PRODUCT_ON_SALE_SET_URL), payload.capture());
    assertEquals(GsonParser.parse(payload.getValue()).get("product_id").getAsString(), String.valueOf(id));
  }
}
