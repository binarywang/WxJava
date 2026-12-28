package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingAmount;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingBalance;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingOrder;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingReceiver;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingReceiverId;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingReceiverRequest;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingRefundableAmounts;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingRequest;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.GlobalProfitSharingService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.WechatPayUploadHttpPost;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.common.io.ByteStreams;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.methods.HttpEntityEnclosingRequestBase;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;

/** 境外分账。 */
@RequiredArgsConstructor
public class GlobalProfitSharingServiceImpl implements GlobalProfitSharingService {
  private static final Gson GSON = new Gson();
  private final WxPayService payService;

  private static JsonObject merchant(String subMchId) {
    JsonObject params = new JsonObject();
    if (StringUtils.isNotBlank(subMchId)) {
      params.addProperty("sub_mchid", subMchId);
    }
    return params;
  }

  @Override
  public void mark(String outTradeNo, String subMchId) throws WxPayException {
    JsonObject body = merchant(subMchId);
    body.addProperty("out_trade_no", outTradeNo);
    body.addProperty("currency", "CNY");
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + "/v3/global/profit-sharing/transactions/mark";
    payService.postV3WithWechatpaySerial(url, body.toString());
  }

  @Override
  public GlobalProfitSharingAmount queryRemainingAmount(String transactionId, String subMchId)
    throws WxPayException {
    String path = String.format("/v3/global/profit-sharing/transactions/%s/amounts",
      GlobalPayUtils.encode(transactionId));
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + path + GlobalPayUtils.query(merchant(subMchId));
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), GlobalProfitSharingAmount.class);
  }

  @Override
  public GlobalProfitSharingRefundableAmounts queryRefundableAmounts(String transactionId, String subMchId)
    throws WxPayException {
    String path = String.format("/v3/global/profit-sharing/transactions/%s/refundable-amounts",
      GlobalPayUtils.encode(transactionId));
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + path + GlobalPayUtils.query(merchant(subMchId));
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), GlobalProfitSharingRefundableAmounts.class);
  }

  @Override
  public GlobalProfitSharingBalance queryRefundableBalance() throws WxPayException {
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + "/v3/global/profit-sharing/refunds/refundable-balance";
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), GlobalProfitSharingBalance.class);
  }

  private String billUrl(String path, String billDate, String subMchId) throws WxPayException {
    JsonObject params = merchant(subMchId);
    params.addProperty("bill_date", billDate);
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + path + GlobalPayUtils.query(params);
    JsonObject result = GSON.fromJson(payService.getV3WithWechatPaySerial(url), JsonObject.class);
    if (result == null || !result.has("download_url") || result.get("download_url").isJsonNull()
      || StringUtils.isBlank(result.get("download_url").getAsString())) {
      throw new WxPayException("未返回境外分账账单下载地址");
    }
    return result.get("download_url").getAsString();
  }

  @Override
  public String getBillDownloadUrl(String billDate, String subMchId) throws WxPayException {
    return billUrl("/v3/global/profit-sharing/bill-download-url", billDate, subMchId);
  }

  @Override
  public String getRefundBillDownloadUrl(String billDate, String subMchId) throws WxPayException {
    return billUrl("/v3/global/profit-sharing/refunds/bill-download-url", billDate, subMchId);
  }

  private static void checkOrder(String transactionId, String outOrderNo) throws WxPayException {
    if (StringUtils.isBlank(transactionId) || outOrderNo == null || !outOrderNo.matches("[0-9a-zA-Z_-]{1,64}")) {
      throw new WxPayException("请提供微信支付订单号和有效的商户分账单号");
    }
  }

  private void prepareReceivers(GlobalProfitSharingRequest request) throws WxPayException {
    if (request.getReceivers() == null) {
      return;
    }
    if (request.getReceivers().isEmpty() || request.getReceivers().size() > 50) {
      throw new WxPayException("指定接收方时须提供 1 至 50 条分账明细");
    }
    for (GlobalProfitSharingRequest.Receiver receiver : request.getReceivers()) {
      if (receiver == null || receiver.getAmount() == null || receiver.getAmount() <= 0
        || !"CNY".equals(receiver.getCurrency())
        || StringUtils.isBlank(receiver.getDescription())) {
        throw new WxPayException("请检查分账明细中的接收方、币种、金额和描述");
      }
      checkReceiver(receiver.getType(), receiver.getAccount(), request.getAppId(), request.getSubAppId());
      if (StringUtils.isNotBlank(receiver.getName())) {
        if (!Boolean.TRUE.equals(receiver.getAuthorized())) {
          throw new WxPayException("提供分账个人接收方姓名前须获得授权");
        }
        RsaCryptoUtil.encryptFields(receiver, payService.getConfig().getVerifier().getValidCertificate());
      }
    }
  }

  @Override
  public GlobalProfitSharingOrder requestSharing(GlobalProfitSharingRequest request) throws WxPayException {
    checkOrder(request.getTransactionId(), request.getOutOrderNo());
    if (request.getUnfreezeUnsplit() == null) {
      throw new WxPayException("请明确是否解冻剩余未分账资金");
    }
    GlobalProfitSharingRequest copy = GSON.fromJson(GSON.toJsonTree(request), GlobalProfitSharingRequest.class);
    prepareReceivers(copy);
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + "/v3/global/profit-sharing/orders";
    String result = payService.postV3WithWechatpaySerial(url, GSON.toJson(copy));
    return GSON.fromJson(result, GlobalProfitSharingOrder.class);
  }

  @Override
  public GlobalProfitSharingOrder unfreeze(
    String transactionId, String outOrderNo, String description, String subMchId)
    throws WxPayException {
    checkOrder(transactionId, outOrderNo);
    if (StringUtils.isBlank(description)) {
      throw new WxPayException("解冻原因不能为空");
    }
    JsonObject body = merchant(subMchId);
    body.addProperty("transaction_id", transactionId);
    body.addProperty("out_order_no", outOrderNo);
    body.addProperty("description", description);
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + "/v3/global/profit-sharing/orders/unfreeze";
    String result = payService.postV3WithWechatpaySerial(url, body.toString());
    return GSON.fromJson(result, GlobalProfitSharingOrder.class);
  }

  @Override
  public GlobalProfitSharingOrder queryOrder(String transactionId, String outOrderNo, String subMchId)
    throws WxPayException {
    checkOrder(transactionId, outOrderNo);
    JsonObject query = merchant(subMchId);
    query.addProperty("transaction_id", transactionId);
    String path = String.format("/v3/global/profit-sharing/orders/%s", GlobalPayUtils.encode(outOrderNo));
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + path + GlobalPayUtils.query(query);
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), GlobalProfitSharingOrder.class);
  }

  private static void checkReceiver(String type, String account, String appId, String subAppId)
    throws WxPayException {
    if (StringUtils.isAnyBlank(type, account)) {
      throw new WxPayException("请提供境外分账接收方类型和账号");
    }
    if (("PERSONAL_OPENID".equals(type) && StringUtils.isBlank(appId))
      || ("PERSONAL_SUB_OPENID".equals(type) && StringUtils.isBlank(subAppId))) {
      throw new WxPayException("个人分账接收方须提供对应的应用 ID");
    }
  }

  @Override
  public GlobalProfitSharingReceiver addReceiver(GlobalProfitSharingReceiverRequest request)
    throws WxPayException {
    checkReceiver(request.getType(), request.getAccount(), request.getAppId(), request.getSubAppId());
    boolean merchant = "MERCHANT_ID".equals(request.getType());
    if (merchant && StringUtils.isAnyBlank(request.getName(), request.getMajorService())) {
      throw new WxPayException("商户接收方须提供商户全称和主营业务范围");
    }
    if (StringUtils.isAnyBlank(request.getRelationType(), request.getScene()) || request.getExpectedRatio() == null
      || ("CUSTOM".equals(request.getRelationType()) && StringUtils.isBlank(request.getCustomRelation()))) {
      throw new WxPayException("请检查分账关系、场景和预计分账比例");
    }
    GlobalProfitSharingReceiverRequest copy = GSON.fromJson(GSON.toJsonTree(request),
      GlobalProfitSharingReceiverRequest.class);
    if (StringUtils.isNotBlank(copy.getName())) {
      if (!merchant && !Boolean.TRUE.equals(copy.getAuthorized())) {
        throw new WxPayException("提供分账个人接收方姓名前须获得授权");
      }
      RsaCryptoUtil.encryptFields(copy, payService.getConfig().getVerifier().getValidCertificate());
    }
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + "/v3/global/profit-sharing/receivers";
    String result = payService.postV3WithWechatpaySerial(url, GSON.toJson(copy));
    return GSON.fromJson(result, GlobalProfitSharingReceiver.class);
  }

  private JsonObject receiverParams(GlobalProfitSharingReceiverId receiver) throws WxPayException {
    checkReceiver(receiver.getType(), receiver.getAccount(), receiver.getAppId(), receiver.getSubAppId());
    return GSON.toJsonTree(receiver).getAsJsonObject();
  }

  @Override
  public GlobalProfitSharingReceiver queryReceiver(GlobalProfitSharingReceiverId receiver)
    throws WxPayException {
    JsonObject query = receiverParams(receiver);
    query.remove("account");
    String path = String.format("/v3/global/profit-sharing/receivers/%s", GlobalPayUtils.encode(receiver.getAccount()));
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + path + GlobalPayUtils.query(query);
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), GlobalProfitSharingReceiver.class);
  }

  @Override
  public void deleteReceiver(GlobalProfitSharingReceiverId receiver) throws WxPayException {
    JsonObject body = receiverParams(receiver);
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + "/v3/global/profit-sharing/receivers";
    HttpEntityEnclosingRequestBase request = new HttpEntityEnclosingRequestBase() {
      @Override
      public String getMethod() {
        return "DELETE";
      }
    };
    request.setURI(URI.create(url));
    request.setEntity(new StringEntity(body.toString(), ContentType.APPLICATION_JSON));
    payService.requestV3(url, request);
  }

  @Override
  public String uploadFile(File file) throws IOException, WxPayException {
    String filename = file.getName();
    if (filename.length() > 256 || !filename.matches("(?i).+\\.(pdf|jpg|bmp|png)")
      || filename.indexOf('"') >= 0 || filename.indexOf('\\') >= 0
      || filename.chars().anyMatch(Character::isISOControl)) {
      throw new WxPayException("境外分账文件名或文件类型无效");
    }
    // 仅保留一份有界快照，避免计算摘要后源文件变化导致签名和上传内容不一致。
    int maxBytes = 5 * 1024 * 1024;
    byte[] content;
    try (InputStream input = new FileInputStream(file)) {
      content = ByteStreams.toByteArray(ByteStreams.limit(input, maxBytes + 1L));
    }
    if (content.length == 0 || content.length > maxBytes) {
      throw new WxPayException("境外分账文件不能为空或超过 5 MB");
    }
    JsonObject meta = new JsonObject();
    meta.addProperty("filename", filename);
    meta.addProperty("digest", DigestUtils.sha256Hex(content));
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + "/v3/global/merchant-storage/file/upload";
    WechatPayUploadHttpPost post = new WechatPayUploadHttpPost.Builder(URI.create(url))
      .buildWithMeta(filename, meta.toString(), new ByteArrayInputStream(content));
    JsonObject result = GSON.fromJson(payService.postV3(url, post), JsonObject.class);
    if (result == null || !result.has("file_id") || result.get("file_id").isJsonNull()
      || StringUtils.isBlank(result.get("file_id").getAsString())) {
      throw new WxPayException("未返回境外分账文件标识");
    }
    return result.get("file_id").getAsString();
  }
}
