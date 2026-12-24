package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.media.MarketingImageUploadResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.testbase.ApiTestModule;
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.testng.annotations.Guice;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;

/**
 * <pre>
 *  营销专用媒体文件上传测试类
 * </pre>
 *
 * @author thinsstar
 */
@Slf4j
@Test
@Guice(modules = ApiTestModule.class)
public class MarketingMediaServiceImplTest {

  @Inject
  private WxPayService wxPayService;

  @Test
  public void testMarketingImageUploadV3() throws WxPayException, IOException {
    File file = java.nio.file.Files.createTempFile("wxpay-mkt-", ".jpg").toFile();
    file.deleteOnExit();
    java.nio.file.Files.write(file.toPath(), new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xD9});

    MarketingImageUploadResult imageUploadResult = wxPayService.getMarketingMediaService().imageUploadV3(file);
    String mediaUrl = imageUploadResult.getMediaUrl();

    log.info("mediaUrl：[{}]", mediaUrl);

    File file2 = file;

    MarketingImageUploadResult imageUploadResult2 = wxPayService.getMarketingMediaService().imageUploadV3(file2);
    String mediaUrl2 = imageUploadResult2.getMediaUrl();

    log.info("mediaUrl2：[{}]", mediaUrl2);

  }
}
