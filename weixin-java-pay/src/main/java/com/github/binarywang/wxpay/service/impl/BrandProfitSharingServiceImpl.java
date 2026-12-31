package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.brandprofitsharing.*;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.profitsharing.notify.ProfitSharingNotifyV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.BrandProfitSharingService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.auth.Verifier;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.Gson;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.cert.X509Certificate;

/** 连锁品牌分账接口实现。 */
public class BrandProfitSharingServiceImpl implements BrandProfitSharingService {
  private static final Gson GSON = new Gson();
  private static final String PATH = "/v3/brand/profitsharing";
  private final WxPayService payService;

  /**
   * 创建连锁品牌分账服务。
   * @param payService 微信支付服务，提供 API v3 配置和 HTTP 执行能力
   */
  public BrandProfitSharingServiceImpl(WxPayService payService) {
    this.payService = payService;
  }

  @Override
  public BrandProfitSharingResult profitSharing(BrandProfitSharingRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("请求连锁品牌分账参数不能为空");
    }
    // 保留原始姓名，允许调用方在暂时失败后使用同一请求对象重试。
    BrandProfitSharingRequest encrypted = GSON.fromJson(GSON.toJson(request), BrandProfitSharingRequest.class);
    RsaCryptoUtil.encryptFields(encrypted, requireValidCertificate());
    return GSON.fromJson(this.payService.postV3WithWechatpaySerial(url("/orders"), GSON.toJson(encrypted)),
      BrandProfitSharingResult.class);
  }

  @Override
  public BrandProfitSharingResult query(BrandProfitSharingQueryRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("查询连锁品牌分账参数不能为空");
    }
    String path = "/orders?sub_mchid=" + encode(request.getSubMchId())
      + "&transaction_id=" + encode(request.getTransactionId())
      + "&out_order_no=" + encode(request.getOutOrderNo());
    return GSON.fromJson(this.payService.getV3(url(path)), BrandProfitSharingResult.class);
  }

  @Override
  public BrandProfitSharingReturnResult returnOrder(BrandProfitSharingReturnRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("请求连锁品牌分账回退参数不能为空");
    }
    return GSON.fromJson(this.payService.postV3(url("/returnorders"), GSON.toJson(request)),
      BrandProfitSharingReturnResult.class);
  }

  @Override
  public BrandProfitSharingReturnResult queryReturn(BrandProfitSharingReturnQueryRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("查询连锁品牌分账回退参数不能为空");
    }
    String path = "/returnorders?sub_mchid=" + encode(request.getSubMchId())
      + "&out_return_no=" + encode(request.getOutReturnNo());
    if (StringUtils.isNotBlank(request.getOrderId())) {
      path += "&order_id=" + encode(request.getOrderId());
    }
    if (StringUtils.isNotBlank(request.getOutOrderNo())) {
      path += "&out_order_no=" + encode(request.getOutOrderNo());
    }
    return GSON.fromJson(this.payService.getV3(url(path)), BrandProfitSharingReturnResult.class);
  }

  @Override
  public BrandProfitSharingFinishResult finish(BrandProfitSharingFinishRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("解冻连锁品牌分账剩余资金参数不能为空");
    }
    return GSON.fromJson(this.payService.postV3(url("/finish-order"), GSON.toJson(request)),
      BrandProfitSharingFinishResult.class);
  }

  @Override
  public BrandProfitSharingAmountResult queryRemainingAmount(String transactionId) throws WxPayException {
    validatePathSegment(transactionId, "transactionId");
    return GSON.fromJson(this.payService.getV3(url("/orders/" + encode(transactionId) + "/amounts")),
      BrandProfitSharingAmountResult.class);
  }

  @Override
  public BrandProfitSharingRatioResult queryMaxRatio(String brandMchId) throws WxPayException {
    validatePathSegment(brandMchId, "brandMchId");
    return GSON.fromJson(this.payService.getV3(url("/brand-configs/" + encode(brandMchId))),
      BrandProfitSharingRatioResult.class);
  }

  @Override
  public BrandProfitSharingReceiverResult addReceiver(BrandProfitSharingReceiverRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("添加连锁品牌分账接收方参数不能为空");
    }
    return GSON.fromJson(postReceiver("/receivers/add", request),
      BrandProfitSharingReceiverResult.class);
  }

  @Override
  public BrandProfitSharingReceiverResult deleteReceiver(BrandProfitSharingReceiverDeleteRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("删除连锁品牌分账接收方参数不能为空");
    }
    return GSON.fromJson(postReceiver("/receivers/delete", request),
      BrandProfitSharingReceiverResult.class);
  }

  @Override
  public ProfitSharingNotifyV3Result parseNotifyResult(String notifyData, SignatureHeader header) throws WxPayException {
    if (header == null) {
      throw new WxPayException("通知签名头不能为空");
    }
    return new ProfitSharingServiceImpl(this.payService).parseProfitSharingNotifyResult(notifyData, header);
  }

  // 使用通用执行器，保留接口要求的明文实体，同时避免记录收款人信息。
  private String postReceiver(String path, Object request) throws WxPayException {
    String address = url(path);
    HttpPost post = new HttpPost(address);
    post.setEntity(new StringEntity(GSON.toJson(request), ContentType.create("application/json", StandardCharsets.UTF_8)));
    return this.payService.requestV3(address, post);
  }

  private String url(String path) {
    return this.payService.getPayBaseUrl() + PATH + path;
  }

  private X509Certificate requireValidCertificate() throws WxPayException {
    Verifier verifier = this.payService.getConfig() == null ? null : this.payService.getConfig().getVerifier();
    X509Certificate certificate = verifier == null ? null : verifier.getValidCertificate();
    if (certificate == null) {
      throw new WxPayException("未配置微信支付公钥或平台证书，无法加密敏感字段");
    }
    return certificate;
  }

  private static void validatePathSegment(String value, String fieldName) throws WxPayException {
    if (StringUtils.isBlank(value) || ".".equals(value) || "..".equals(value) || value.contains("/")) {
      throw new WxPayException(fieldName + "不能为空或包含非法路径字符");
    }
  }

  private static String encode(String value) {
    if (value == null) {
      throw new IllegalArgumentException("连锁品牌分账必填参数不能为空");
    }
    try {
      return URLEncoder.encode(value, "UTF-8").replace("+", "%20").replace("*", "%2A");
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException(e);
    }
  }
}
