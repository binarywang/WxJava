package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.complaint.*;
import com.github.binarywang.wxpay.bean.media.ImageUploadResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.ComplaintService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.WechatPayUploadHttpPost;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.BadPaddingException;
import java.io.*;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.util.List;

/**
 * <pre>
 * 消费者投诉2.0 实现.
 * Created by jmdhappy on 2022/3/19.
 * </pre>
 *
 * @author <a href="https://gitee.com/jeequan/jeepay">jmdhappy</a>
 */
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {
  private static final Gson GSON = new GsonBuilder().create();
  private final WxPayService payService;

  @Override
  public ComplaintResult queryComplaints(ComplaintRequest request) throws WxPayException, BadPaddingException {
    if (request == null || StringUtils.isAnyBlank(request.getBeginDate(), request.getEndDate())) {
      throw new WxPayException("查询投诉单列表请求参数及开始/结束日期不能为空");
    }
    StringBuilder url = new StringBuilder(this.payService.getPayBaseUrl())
      .append("/v3/merchant-service/complaints-v2?begin_date=")
      .append(SensitiveRequestUtils.encodeQueryValue(request.getBeginDate()))
      .append("&end_date=")
      .append(SensitiveRequestUtils.encodeQueryValue(request.getEndDate()));
    if (request.getLimit() != null) {
      url.append("&limit=").append(request.getLimit());
    }
    if (request.getOffset() != null) {
      url.append("&offset=").append(request.getOffset());
    }
    if (StringUtils.isNotBlank(request.getComplaintedMchid())) {
      url.append("&complainted_mchid=").append(SensitiveRequestUtils.encodeQueryValue(request.getComplaintedMchid()));
    }
    String response = this.payService.getV3(url.toString());
    ComplaintResult complaintResult = GSON.fromJson(response, ComplaintResult.class);
    List<ComplaintDetailResult> data = complaintResult == null ? null : complaintResult.getData();
    if (data != null) {
      PrivateKey privateKey = null;
      for (ComplaintDetailResult complaintDetailResult : data) {
        // 对手机号进行解密操作
        if (complaintDetailResult != null && complaintDetailResult.getPayerPhone() != null) {
          if (privateKey == null) {
            privateKey = requirePrivateKey();
          }
          String payerPhone = RsaCryptoUtil.decryptOAEP(complaintDetailResult.getPayerPhone(), privateKey);
          complaintDetailResult.setPayerPhone(payerPhone);
        }
      }
    }
    return complaintResult;
  }

  @Override
  public ComplaintDetailResult getComplaint(ComplaintDetailRequest request) throws WxPayException, BadPaddingException {
    String complaintId = request == null ? null : request.getComplaintId();
    validatePathSegment(complaintId, "complaintId");
    String url = String.format("%s/v3/merchant-service/complaints-v2/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(complaintId));
    String response = this.payService.getV3(url);
    ComplaintDetailResult result = GSON.fromJson(response, ComplaintDetailResult.class);
    // 对手机号进行解密操作
    if (result != null && result.getPayerPhone() != null) {
      String payerPhone = RsaCryptoUtil.decryptOAEP(result.getPayerPhone(), requirePrivateKey());
      result.setPayerPhone(payerPhone);
    }
    return result;
  }

  @Override
  public NegotiationHistoryResult queryNegotiationHistorys(NegotiationHistoryRequest request) throws WxPayException {
    String complaintId = request == null ? null : request.getComplaintId();
    validatePathSegment(complaintId, "complaintId");
    StringBuilder url = new StringBuilder(this.payService.getPayBaseUrl())
      .append("/v3/merchant-service/complaints-v2/")
      .append(encodePathSegment(complaintId))
      .append("/negotiation-historys");
    boolean hasParam = false;
    if (request.getLimit() != null) {
      url.append("?limit=").append(request.getLimit());
      hasParam = true;
    }
    if (request.getOffset() != null) {
      url.append(hasParam ? "&" : "?").append("offset=").append(request.getOffset());
    }
    String response = this.payService.getV3(url.toString());
    return GSON.fromJson(response, NegotiationHistoryResult.class);
  }

  @Override
  public ComplaintNotifyUrlResult addComplaintNotifyUrl(ComplaintNotifyUrlRequest request) throws WxPayException {
    String url = String.format("%s/v3/merchant-service/complaint-notifications", this.payService.getPayBaseUrl());
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, ComplaintNotifyUrlResult.class);
  }

  @Override
  public ComplaintNotifyUrlResult getComplaintNotifyUrl() throws WxPayException {
    String url = String.format("%s/v3/merchant-service/complaint-notifications", this.payService.getPayBaseUrl());
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, ComplaintNotifyUrlResult.class);
  }

  @Override
  public ComplaintNotifyUrlResult updateComplaintNotifyUrl(ComplaintNotifyUrlRequest request) throws WxPayException {
    String url = String.format("%s/v3/merchant-service/complaint-notifications", this.payService.getPayBaseUrl());
    String response = this.payService.putV3(url, GSON.toJson(request));
    return GSON.fromJson(response, ComplaintNotifyUrlResult.class);
  }

  @Override
  public void deleteComplaintNotifyUrl() throws WxPayException {
    String url = String.format("%s/v3/merchant-service/complaint-notifications", this.payService.getPayBaseUrl());
    this.payService.deleteV3(url);
  }

  @Override
  public void submitResponse(ResponseRequest request) throws WxPayException {
    String complaintId = request == null ? null : request.getComplaintId();
    validatePathSegment(complaintId, "complaintId");
    String url = String.format("%s/v3/merchant-service/complaints-v2/%s/response",
      this.payService.getPayBaseUrl(), encodePathSegment(complaintId));
    // 上面url已经含有complaintId，在请求体副本中移除，避免篡改调用方原始请求并避免服务端报错
    JsonObject body = GSON.toJsonTree(request).getAsJsonObject();
    body.remove("complaint_id");
    this.payService.postV3(url, GSON.toJson(body));
  }

  @Override
  public ResponseImmediateServiceResult responseImmediateService(ResponseImmediateServiceRequest request)
    throws WxPayException {
    return responseImmediateService(request == null ? null : request.getComplaintId(), request);
  }

  @Override
  public ResponseImmediateServiceResult responseImmediateService(String complaintId,
                                                                 ResponseImmediateServiceRequest request)
    throws WxPayException {
    if (StringUtils.isBlank(complaintId) || complaintId.length() > 64
      || ".".equals(complaintId) || "..".equals(complaintId)) {
      throw new WxPayException("complaintId不能为空且长度不能超过64");
    }
    if (request == null || StringUtils.isAnyBlank(request.getComplaintedMchid(), request.getIdempotentId())
      || request.getMessage() == null) {
      throw new WxPayException("回复即时服务投诉单必填参数不能为空");
    }
    String encodedComplaintId;
    try {
      encodedComplaintId = URLEncoder.encode(complaintId, StandardCharsets.UTF_8.name()).replace("+", "%20");
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException(e);
    }
    String url = String.format("%s/v3/merchant-service/complaints-v2/%s/response-immediate-service",
      this.payService.getPayBaseUrl(), encodedComplaintId);
    JsonObject body = GSON.toJsonTree(request).getAsJsonObject();
    body.remove("complaint_id");
    String response = this.payService.postV3(url, GSON.toJson(body));
    return GSON.fromJson(response, ResponseImmediateServiceResult.class);
  }

  @Override
  public void complete(CompleteRequest request) throws WxPayException {
    String complaintId = request == null ? null : request.getComplaintId();
    validatePathSegment(complaintId, "complaintId");
    String url = String.format("%s/v3/merchant-service/complaints-v2/%s/complete",
      this.payService.getPayBaseUrl(), encodePathSegment(complaintId));
    // 上面url已经含有complaintId，在请求体副本中移除，避免篡改调用方原始请求并避免服务端报错
    JsonObject body = GSON.toJsonTree(request).getAsJsonObject();
    body.remove("complaint_id");
    this.payService.postV3(url, GSON.toJson(body));
  }

  @Override
  public void updateRefundProgress(UpdateRefundProgressRequest request) throws WxPayException {
    String complaintId = request == null ? null : request.getComplaintId();
    validatePathSegment(complaintId, "complaintId");
    String url = String.format("%s/v3/merchant-service/complaints-v2/%s/update-refund-progress",
      this.payService.getPayBaseUrl(), encodePathSegment(complaintId));
    // 上面url已经含有complaintId，在请求体副本中移除，避免篡改调用方原始请求并避免服务端报错
    JsonObject body = GSON.toJsonTree(request).getAsJsonObject();
    body.remove("complaint_id");
    this.payService.postV3(url, GSON.toJson(body));
  }

  @Override
  public ImageUploadResult uploadResponseImage(File imageFile) throws WxPayException, IOException {
    if (imageFile == null || !imageFile.isFile()) {
      throw new WxPayException("上传反馈图片文件不能为空且须为有效文件");
    }
    String url = String.format("%s/v3/merchant-service/images/upload", this.payService.getPayBaseUrl());

    try (FileInputStream s1 = new FileInputStream(imageFile)) {
      String sha256 = DigestUtils.sha256Hex(s1);
      try (InputStream s2 = new FileInputStream(imageFile)) {
        WechatPayUploadHttpPost request = new WechatPayUploadHttpPost.Builder(URI.create(url))
          .withImage(imageFile.getName(), sha256, s2)
          .build();
        String result = this.payService.postV3(url, request);
        return ImageUploadResult.fromJson(result);
      }
    }
  }

  @Override
  public ImageUploadResult uploadResponseImage(InputStream inputStream, String fileName) throws WxPayException, IOException {
    if (inputStream == null || StringUtils.isBlank(fileName)) {
      throw new WxPayException("上传反馈图片流与文件名不能为空");
    }
    String url = String.format("%s/v3/merchant-service/images/upload", this.payService.getPayBaseUrl());
    try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
      //文件大小不能超过2M
      byte[] buffer = new byte[2048];
      int len;
      while ((len = inputStream.read(buffer)) > -1) {
        bos.write(buffer, 0, len);
      }
      bos.flush();
      byte[] data = bos.toByteArray();
      String sha256 = DigestUtils.sha256Hex(data);
      WechatPayUploadHttpPost request = new WechatPayUploadHttpPost.Builder(URI.create(url))
        .withImage(fileName, sha256, new ByteArrayInputStream(data))
        .build();
      String result = this.payService.postV3(url, request);
      return ImageUploadResult.fromJson(result);
    }
  }

  @Override
  public InputStream downloadResponseImage(String mediaId) throws WxPayException {
    validatePathSegment(mediaId, "mediaId");
    if (mediaId.length() > 256) {
      throw new WxPayException("mediaId不能为空且长度不能超过256");
    }
    String url = String.format("%s/v3/merchant-service/images/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(mediaId));
    return this.payService.downloadV3(url);
  }

  private PrivateKey requirePrivateKey() throws WxPayException {
    PrivateKey privateKey = this.payService.getConfig().getPrivateKey();
    if (privateKey == null) {
      throw new WxPayException("未配置商户私钥，无法解密投诉人联系方式");
    }
    return privateKey;
  }

  private static void validatePathSegment(String value, String fieldName) throws WxPayException {
    if (StringUtils.isBlank(value) || ".".equals(value) || "..".equals(value) || value.contains("/")) {
      throw new WxPayException(fieldName + "不能为空或包含非法路径字符");
    }
  }

  private static String encodePathSegment(String value) {
    return SensitiveRequestUtils.encodeQueryValue(value).replace("+", "%20");
  }

}
