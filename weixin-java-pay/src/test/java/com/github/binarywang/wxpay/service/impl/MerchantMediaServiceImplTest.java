package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.media.ImageUploadResult;
import com.github.binarywang.wxpay.bean.media.VideoUploadResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.MerchantMediaService;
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
 *  媒体文件上传测试类
 * </pre>
 *
 * @author zhouyongshen
 */
@Slf4j
@Test
@Guice(modules = ApiTestModule.class)
public class MerchantMediaServiceImplTest {

  @Inject
  private  WxPayService wxPayService;

  @Test
  public  void testImageUploadV3() throws WxPayException, IOException {

    MerchantMediaService merchantMediaService=new MerchantMediaServiceImpl(wxPayService);

      File file = java.nio.file.Files.createTempFile("wxpay-mch-", ".jpg").toFile();
      file.deleteOnExit();
      java.nio.file.Files.write(file.toPath(), new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xD9});

    ImageUploadResult imageUploadResult = merchantMediaService.imageUploadV3(file);
    String mediaId = imageUploadResult.getMediaId();

    log.info("mediaId1：[{}]",mediaId);

    File file2 = file;

    ImageUploadResult imageUploadResult2 = merchantMediaService.imageUploadV3(file2);
    String mediaId2 = imageUploadResult2.getMediaId();

    log.info("mediaId2：[{}]",mediaId2);

  }

  @Test
  public void testVideoUploadV3() throws WxPayException, IOException {

    MerchantMediaService merchantMediaService = new MerchantMediaServiceImpl(wxPayService);

    File file = java.nio.file.Files.createTempFile("wxpay-vid-", ".mp4").toFile();
    file.deleteOnExit();
    java.nio.file.Files.write(file.toPath(), new byte[]{0x00, 0x00, 0x00, 0x18, 'f', 't', 'y', 'p', 'm', 'p', '4', '2'});

    VideoUploadResult videoUploadResult = merchantMediaService.videoUploadV3(file);
    String mediaId = videoUploadResult.getMediaId();

    log.info("视频上传成功，mediaId：[{}]", mediaId);

    VideoUploadResult videoUploadResult2 = merchantMediaService.videoUploadV3(file);
    String mediaId2 = videoUploadResult2.getMediaId();

    log.info("视频上传成功2，mediaId2：[{}]", mediaId2);

  }

  @Test
  public void testVideoUploadV3WithInputStream() throws WxPayException, IOException {

    MerchantMediaService merchantMediaService = new MerchantMediaServiceImpl(wxPayService);

    File file = java.nio.file.Files.createTempFile("wxpay-vid2-", ".mp4").toFile();
    file.deleteOnExit();
    java.nio.file.Files.write(file.toPath(), new byte[]{0x00, 0x00, 0x00, 0x18, 'f', 't', 'y', 'p', 'm', 'p', '4', '2'});

    try (java.io.FileInputStream inputStream = new java.io.FileInputStream(file)) {
      VideoUploadResult videoUploadResult = merchantMediaService.videoUploadV3(inputStream, file.getName());
      String mediaId = videoUploadResult.getMediaId();

      log.info("通过InputStream上传视频成功，mediaId：[{}]", mediaId);
    }

  }
}
