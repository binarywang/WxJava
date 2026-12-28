package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.media.MarketingImageUploadResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.MarketingMediaService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.WechatPayUploadHttpPost;
import com.google.common.io.ByteStreams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;

import java.io.*;
import java.net.URI;

/**
 * 微信支付-营销专用媒体文件上传service
 *
 * @author thinsstar
 */
@Slf4j
@RequiredArgsConstructor
public class MarketingMediaServiceImpl implements MarketingMediaService {
  private static final int MAX_IMAGE_BYTES = 2 * 1024 * 1024;
  private final WxPayService payService;

  @Override
  public MarketingImageUploadResult imageUploadV3(File imageFile) throws WxPayException, IOException {
    if (imageFile == null) {
      throw new WxPayException("请选择营销图片");
    }
    try (InputStream input = new FileInputStream(imageFile)) {
      return imageUploadV3(input, imageFile.getName());
    }
  }

  @Override
  public MarketingImageUploadResult imageUploadV3(InputStream inputStream, String fileName)
    throws WxPayException, IOException {
    if (inputStream == null || fileName == null || fileName.length() > 128 || !fileName.matches("(?i).+\\.(jpg|bmp|png)")
      || fileName.indexOf('"') >= 0 || fileName.indexOf('\\') >= 0 || fileName.chars().anyMatch(Character::isISOControl)) {
      throw new WxPayException("营销图片流或文件名无效，支持 JPG、BMP、PNG");
    }
    // 只读取上限加一个字节。计算摘要和发送请求使用同一份内容，避免重复打开文件。
    byte[] data = ByteStreams.toByteArray(ByteStreams.limit(inputStream, MAX_IMAGE_BYTES + 1L));
    if (data.length == 0 || data.length > MAX_IMAGE_BYTES) {
      throw new WxPayException("营销图片不能为空或超过2 MB");
    }
    String url = payService.getPayBaseUrl() + "/v3/marketing/favor/media/image-upload";
    WechatPayUploadHttpPost request = new WechatPayUploadHttpPost.Builder(URI.create(url))
      .withImage(fileName, DigestUtils.sha256Hex(data), new ByteArrayInputStream(data))
      .build();
    return MarketingImageUploadResult.fromJson(payService.postV3(url, request));
  }
}
