package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.media.MarketingImageUploadResult;
import com.github.binarywang.wxpay.exception.WxPayException;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015900513">微信支付营销图片上传</a>，
 * 适用于商家名片会员、代金券、支付有礼等营销场景。
 *
 * @author thinsstar
 */
public interface MarketingMediaService {
  /**
   * 上传营销图片，文件名最长128个字符，支持 JPG、BMP 和 PNG。
   *
   * @param imageFile 非空图片文件，最大2 MB
   * @return 包含图片地址 media_url 的上传结果
   * @throws WxPayException 文件名或大小无效，或微信支付调用失败
   * @throws IOException 文件读取失败
   */
  MarketingImageUploadResult imageUploadV3(File imageFile) throws WxPayException, IOException;

  /**
   * 从流上传营销图片。调用方负责关闭输入流。
   *
   * @param inputStream 非空图片流，最大2 MB
   * @param fileName 图片文件名，最长128个字符，支持 JPG、BMP 和 PNG
   * @return 包含图片地址 media_url 的上传结果
   * @throws WxPayException 文件名或大小无效，或微信支付调用失败
   * @throws IOException 输入流读取失败
   */
  MarketingImageUploadResult imageUploadV3(InputStream inputStream, String fileName) throws WxPayException, IOException;
}
