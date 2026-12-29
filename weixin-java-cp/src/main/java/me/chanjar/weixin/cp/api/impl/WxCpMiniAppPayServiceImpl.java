package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpMiniAppPayService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayApplyMchRequest;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayApplyMchResult;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayApplymentStatus;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayBill;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayNotification;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayOrder;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayOrderRequest;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayPrepay;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayRefund;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayRefundDetail;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayRefundRequest;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPaySign;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayUploadImageResult;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.MiniAppPay.*;

@RequiredArgsConstructor
public class WxCpMiniAppPayServiceImpl implements WxCpMiniAppPayService {
  private static final int MIN_IMAGE_BYTES = 5;
  private static final int MAX_IMAGE_BYTES = 2 * 1024 * 1024;
  private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = new HashSet<>(
    Arrays.asList("jpg", "jpeg", "png", "bmp"));

  private final WxCpService cpService;

  private <T extends WxCpBaseResp> T post(String path, JsonObject request, Class<T> type) throws WxErrorException {
    try {
      String url = cpService.getWxCpConfigStorage().getApiUrl(path);
      String response = cpService.post(url, request.toString());
      WxError error = WxError.fromJson(response, WxType.CP);
      if (error.getErrorCode() != 0) {
        throw new WxErrorException(error);
      }
      return WxCpGsonBuilder.create().fromJson(response, type);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private void require(String value, int max, String field) {
    if (StringUtils.isBlank(value) || value.codePointCount(0, value.length()) > max) {
      throw new IllegalArgumentException(field + "不能为空且长度不能超过" + max);
    }
  }

  private void checkOrder(String mchId, String outTradeNo) {
    require(mchId, 32, "mchid");
    if (outTradeNo == null || !outTradeNo.matches("[A-Za-z0-9_|*-]{6,32}")) {
      throw new IllegalArgumentException("商户订单号格式不正确");
    }
  }

  private void checkAmount(Integer total, String currency) {
    if (total == null || total <= 0 || !"CNY".equals(currency)) {
      throw new IllegalArgumentException("订单总金额必须为正整数分，币种为CNY");
    }
  }

  private void checkDetail(WxCpMiniAppPayOrderRequest.Detail detail) {
    if (detail == null || detail.getGoodsDetail() == null) {
      return;
    }
    for (WxCpMiniAppPayOrderRequest.Goods goods : detail.getGoodsDetail()) {
      if (goods == null || goods.getQuantity() == null || goods.getQuantity() <= 0
        || goods.getUnitPrice() == null || goods.getUnitPrice() < 0) {
        throw new IllegalArgumentException("商品数量或单价无效");
      }
      require(goods.getMerchantGoodsId(), 32, "merchant_goods_id");
    }
  }

  private void validateImageName(String fileName) {
    if (StringUtils.isBlank(fileName) || fileName.contains("/") || fileName.contains("\\")) {
      throw new IllegalArgumentException("图片文件名不能为空且不能包含路径分隔符");
    }
    int dotIndex = fileName.lastIndexOf('.');
    if (dotIndex <= 0 || dotIndex == fileName.length() - 1) {
      throw new IllegalArgumentException("图片文件名后缀必须为JPG/JPEG、PNG或BMP");
    }
    String extension = fileName.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    if (!ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
      throw new IllegalArgumentException("图片文件名后缀必须为JPG/JPEG、PNG或BMP");
    }
  }

  private void validateImageSize(long length) {
    if (length < MIN_IMAGE_BYTES || length > MAX_IMAGE_BYTES) {
      throw new IllegalArgumentException("图片文件大小须在5B至2MB之间");
    }
  }

  @Override
  public WxCpMiniAppPayUploadImageResult uploadImage(File file) throws WxErrorException {
    if (file == null || !file.isFile()) {
      throw new IllegalArgumentException("待上传的图片文件不存在或不是常规文件");
    }
    String fileName = file.getName();
    validateImageName(fileName);
    validateImageSize(file.length());
    byte[] bytes;
    try {
      bytes = Files.readAllBytes(file.toPath());
    } catch (IOException e) {
      throw SensitiveRequestUtils.sanitize(new WxRuntimeException("读取待上传图片失败"));
    }
    return uploadImage(fileName, bytes);
  }

  @Override
  public WxCpMiniAppPayUploadImageResult uploadImage(String fileName, byte[] content) throws WxErrorException {
    validateImageName(fileName);
    if (content == null) {
      throw new IllegalArgumentException("待上传的图片内容不能为空");
    }
    validateImageSize(content.length);
    return uploadImage(fileName, content, true);
  }

  private WxCpMiniAppPayUploadImageResult uploadImage(String fileName, byte[] content, boolean validate)
    throws WxErrorException {
    if (validate) {
      validateImageName(fileName);
      if (content == null) {
        throw new IllegalArgumentException("待上传的图片内容不能为空");
      }
      validateImageSize(content.length);
    }
    try {
      String url = cpService.getWxCpConfigStorage().getApiUrl(UPLOAD_IMAGE);
      String response = cpService.upload(url, CommonUploadParam.fromBytes("media", fileName, content));
      WxError error = WxError.fromJson(response, WxType.CP);
      if (error.getErrorCode() != 0) {
        throw new WxErrorException(error);
      }
      return WxCpGsonBuilder.create().fromJson(response, WxCpMiniAppPayUploadImageResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private void requireNonBlank(String value, String field) {
    if (StringUtils.isBlank(value)) {
      throw new IllegalArgumentException(field + "不能为空");
    }
  }

  private void requireMaxBytes(String value, int maxBytes, String field) {
    requireNonBlank(value, field);
    if (value.getBytes(StandardCharsets.UTF_8).length > maxBytes) {
      throw new IllegalArgumentException(field + "长度超出限制");
    }
  }

  private void checkMaxListSize(List<String> list, int max, String field) {
    if (list != null && list.size() > max) {
      throw new IllegalArgumentException(field + "数量不能超过" + max);
    }
  }

  private void checkIdCardInfo(WxCpMiniAppPayApplyMchRequest.IdCardInfo info, String prefix, boolean requireAddress,
                               boolean requireDetails) {
    if (info == null) {
      throw new IllegalArgumentException(prefix + "不能为空");
    }
    requireNonBlank(info.getIdCardName(), prefix + ".id_card_name");
    requireNonBlank(info.getIdCardNumber(), prefix + ".id_card_number");
    if (requireDetails) {
      requireNonBlank(info.getIdCardCopyOpenWxPayMediaId(), prefix + ".id_card_copy_open_wx_pay_media_id");
      requireNonBlank(info.getIdCardValidTimeBegin(), prefix + ".id_card_valid_time_begin");
      requireNonBlank(info.getIdCardValidTime(), prefix + ".id_card_valid_time");
    }
    if (requireAddress) {
      requireNonBlank(info.getIdCardAddress(), prefix + ".id_card_address");
    }
  }

  @Override
  public WxCpMiniAppPayApplyMchResult applyMch(WxCpMiniAppPayApplyMchRequest request) throws WxErrorException {
    if (request == null) {
      throw new IllegalArgumentException("申请单请求参数不能为空");
    }
    require(request.getOutRequestNo(), 32, "out_request_no");
    Integer orgType = request.getOrganizationType();
    if (orgType == null || orgType < 0 || orgType > 3) {
      throw new IllegalArgumentException("organization_type须为0至3之间的有效主体类型");
    }
    WxCpMiniAppPayApplyMchRequest.BusinessLicenseInfo license = request.getBusinessLicenseInfo();
    if (license == null) {
      throw new IllegalArgumentException("business_license_info不能为空");
    }
    requireNonBlank(license.getBusinessLicenseCopyOpenWxPayMediaId(),
      "business_license_info.business_license_copy_open_wx_pay_media_id");
    requireNonBlank(license.getBusinessLicenseNumber(), "business_license_info.business_license_number");
    requireNonBlank(license.getMerchantName(), "business_license_info.merchant_name");
    requireNonBlank(license.getLegalPerson(), "business_license_info.legal_person");
    if (orgType == 2 || orgType == 3) {
      requireNonBlank(license.getCompanyAddress(), "business_license_info.company_address");
      requireNonBlank(license.getBusinessTimeBeginTime(), "business_license_info.business_time_begin_time");
      requireNonBlank(license.getBusinessTimeEndTime(), "business_license_info.business_time_end_time");
    }
    if (request.getFinanceInstitutionInfo() != null) {
      requireNonBlank(request.getFinanceInstitutionInfo().getFinanceType(), "finance_institution_info.finance_type");
      checkMaxListSize(request.getFinanceInstitutionInfo().getFinanceLicensePicsOpenWxPayMediaId(),
        5, "finance_institution_info.finance_license_pics_open_wx_pay_media_id");
    }
    requireMaxBytes(request.getMerchantShortName(), 63, "merchant_short_name");
    checkIdCardInfo(request.getIdCardInfo(), "id_card_info", orgType == 0, true);
    if (orgType == 0 && Boolean.FALSE.equals(request.getOwner())) {
      checkIdCardInfo(request.getUboInfo(), "ubo_info", false, true);
    }
    WxCpMiniAppPayApplyMchRequest.ContactInfo contact = request.getContactInfo();
    if (contact == null) {
      throw new IllegalArgumentException("contact_info不能为空");
    }
    String contactType = contact.getContactType();
    if (!"65".equals(contactType) && !"66".equals(contactType)) {
      throw new IllegalArgumentException("contact_info.contact_type须为65或66");
    }
    boolean isOperator = "66".equals(contactType);
    checkIdCardInfo(contact.getContactInfo(), "contact_info.contact_info", false, isOperator);
    if (isOperator) {
      if (contact.getContactInfo().getIdDocType() == null) {
        throw new IllegalArgumentException("contact_info.contact_info.id_doc_type不能为空");
      }
      requireNonBlank(contact.getBusinessAuthorizationLetterOpenWxPayMediaId(),
        "contact_info.business_authorization_letter_open_wx_pay_media_id");
    }
    if (contact.getMobilePhone() == null || !contact.getMobilePhone().matches("(?:\\d{11}|[0-9+-]{5,20})")) {
      throw new IllegalArgumentException("contact_info.mobile_phone格式不正确");
    }
    if (StringUtils.isBlank(contact.getContactEmail()) || !contact.getContactEmail().contains("@")) {
      throw new IllegalArgumentException("contact_info.contact_email格式不正确");
    }
    WxCpMiniAppPayApplyMchRequest.AccountInfo account = request.getAccountInfo();
    if (account == null) {
      throw new IllegalArgumentException("account_info不能为空");
    }
    if (account.getBankAccountType() != null
      && account.getBankAccountType() != 74 && account.getBankAccountType() != 75) {
      throw new IllegalArgumentException("account_info.bank_account_type须为74或75");
    }
    if (orgType == 1 && account.getBankAccountType() == null) {
      throw new IllegalArgumentException("主体为个体时account_info.bank_account_type不能为空");
    }
    requireNonBlank(account.getAccountBank(), "account_info.account_bank");
    requireNonBlank(account.getAccountName(), "account_info.account_name");
    requireNonBlank(account.getBankAddressCode(), "account_info.bank_address_code");
    requireNonBlank(account.getAccountNumber(), "account_info.account_number");
    if (account.getBankCardSupplement() != null) {
      checkMaxListSize(account.getBankCardSupplement().getOtherCertificateOpenWxPayMediaId(),
        3, "account_info.bank_card_supplement.other_certificate_open_wx_pay_media_id");
    }
    WxCpMiniAppPayApplyMchRequest.SalesSceneInfo scene = request.getSalesSceneInfo();
    if (scene == null || scene.getType() == null || (scene.getType() != 1 && scene.getType() != 2)) {
      throw new IllegalArgumentException("sales_scene_info.type须为1或2");
    }
    if (scene.getType() == 1) {
      if (scene.getAddressCode() == null || !scene.getAddressCode().matches("\\d{6}")) {
        throw new IllegalArgumentException("sales_scene_info.address_code须为6位数字");
      }
      requireNonBlank(scene.getOfflineAddress(), "sales_scene_info.offline_address");
      requireNonBlank(scene.getEntrancePicOpenWxPayMediaId(), "sales_scene_info.entrance_pic_open_wx_pay_media_id");
      requireNonBlank(scene.getIndoorPicOpenWxPayMediaId(), "sales_scene_info.indoor_pic_open_wx_pay_media_id");
    } else {
      if (StringUtils.isBlank(scene.getStoreUrl()) && StringUtils.isBlank(scene.getStorePicOpenWxPayMediaId())) {
        throw new IllegalArgumentException("线上店铺须至少提供store_url或store_pic_open_wx_pay_media_id");
      }
      if (StringUtils.isNotBlank(scene.getStoreUrl())
        && scene.getStoreUrl().getBytes(StandardCharsets.UTF_8).length > 1024) {
        throw new IllegalArgumentException("sales_scene_info.store_url长度不能超过1024字节");
      }
    }
    if (request.getBusinessId() == null || request.getBusinessId() < 1 || request.getBusinessId() > 31) {
      throw new IllegalArgumentException("business_id须在1至31之间");
    }
    if (request.getQualifications() != null) {
      checkMaxListSize(request.getQualifications().getId(), 5, "qualifications.id");
    }
    if (request.getBusinessAdditionPics() != null) {
      checkMaxListSize(request.getBusinessAdditionPics().getId(), 5, "business_addition_pics.id");
    }
    requireNonBlank(request.getUserId(), "userid");
    return post(APPLY_MCH, WxCpGsonBuilder.create().toJsonTree(request).getAsJsonObject(),
      WxCpMiniAppPayApplyMchResult.class);
  }

  @Override
  public WxCpMiniAppPayApplymentStatus getApplymentStatus(String outRequestNo) throws WxErrorException {
    require(outRequestNo, 32, "out_request_no");
    JsonObject body = new JsonObject();
    body.addProperty("out_request_no", outRequestNo);
    return post(GET_APPLYMENT_STATUS, body, WxCpMiniAppPayApplymentStatus.class);
  }

  @Override
  public WxCpMiniAppPayPrepay createOrder(WxCpMiniAppPayOrderRequest order) throws WxErrorException {
    if (order == null || order.getAmount() == null || order.getPayer() == null
      || order.getSceneInfo() == null || order.getSceneInfo().getStoreInfo() == null) {
      throw new IllegalArgumentException("下单须指定金额、支付者、终端和门店信息");
    }
    checkOrder(order.getMchId(), order.getOutTradeNo());
    require(order.getAppId(), 32, "appid");
    require(order.getDescription(), 127, "description");
    require(order.getPayer().getOpenId(), 128, "openid");
    require(order.getSceneInfo().getPayerClientIp(), 45, "payer_client_ip");
    require(order.getSceneInfo().getStoreInfo().getId(), 32, "store_info.id");
    checkAmount(order.getAmount().getTotal(), order.getAmount().getCurrency());
    checkDetail(order.getDetail());
    return post(CREATE_ORDER, WxCpGsonBuilder.create().toJsonTree(order).getAsJsonObject(), WxCpMiniAppPayPrepay.class);
  }

  @Override
  public WxCpMiniAppPaySign getSign(String appId, String prepayId, String nonce, long timestamp)
    throws WxErrorException {
    require(appId, 32, "appid");
    require(prepayId, 128, "prepay_id");
    if (nonce == null || !nonce.matches("[A-Za-z0-9]{1,32}") || timestamp <= 0) {
      throw new IllegalArgumentException("请提供有效的随机字符串及秒级时间戳");
    }
    JsonObject body = new JsonObject();
    body.addProperty("appid", appId);
    body.addProperty("prepay_id", prepayId);
    body.addProperty("sign_type", "RSA");
    body.addProperty("nonce", nonce);
    body.addProperty("timestamp", timestamp);
    return post(GET_SIGN, body, WxCpMiniAppPaySign.class);
  }

  private JsonObject orderKey(String mchId, String outTradeNo) {
    checkOrder(mchId, outTradeNo);
    JsonObject body = new JsonObject();
    body.addProperty("mchid", mchId);
    body.addProperty("out_trade_no", outTradeNo);
    return body;
  }

  @Override
  public WxCpMiniAppPayOrder getOrder(String mchId, String outTradeNo) throws WxErrorException {
    return post(GET_ORDER, orderKey(mchId, outTradeNo), WxCpMiniAppPayOrder.class);
  }

  @Override
  public void closeOrder(String mchId, String outTradeNo) throws WxErrorException {
    post(CLOSE_ORDER, orderKey(mchId, outTradeNo), WxCpBaseResp.class);
  }

  private void checkRefundNo(String outRefundNo) {
    if (outRefundNo == null || !outRefundNo.matches("[A-Za-z0-9_|*@-]{1,64}")) {
      throw new IllegalArgumentException("商户退款单号格式不正确");
    }
  }

  @Override
  public WxCpMiniAppPayRefund refund(WxCpMiniAppPayRefundRequest request) throws WxErrorException {
    if (request == null || request.getAmount() == null) {
      throw new IllegalArgumentException("退款申请及金额不能为空");
    }
    require(request.getAppId(), 32, "appid");
    checkOrder(request.getMchId(), request.getOutTradeNo());
    checkRefundNo(request.getOutRefundNo());
    WxCpMiniAppPayRefundRequest.Amount amount = request.getAmount();
    checkAmount(amount.getTotal(), amount.getCurrency());
    if (amount.getRefund() == null || amount.getRefund() <= 0 || amount.getRefund() > amount.getTotal()) {
      throw new IllegalArgumentException("退款金额须为正整数分且不超过原订单金额");
    }
    if (request.getReason() != null) {
      require(request.getReason(), 80, "reason");
    }
    if (request.getFundsAccount() != null && !"AVAILABLE".equals(request.getFundsAccount())) {
      throw new IllegalArgumentException("仅支持指定可用余额账户");
    }
    return post(REFUND, WxCpGsonBuilder.create().toJsonTree(request).getAsJsonObject(), WxCpMiniAppPayRefund.class);
  }

  @Override
  public WxCpMiniAppPayRefundDetail getRefundDetail(String mchId, String outRefundNo) throws WxErrorException {
    require(mchId, 32, "mchid");
    checkRefundNo(outRefundNo);
    JsonObject body = new JsonObject();
    body.addProperty("mchid", mchId);
    body.addProperty("out_refund_no", outRefundNo);
    return post(GET_REFUND_DETAIL, body, WxCpMiniAppPayRefundDetail.class);
  }

  @Override
  public WxCpMiniAppPayBill getBill(
    String mchId, LocalDate billDate, String billType, String tarType) throws WxErrorException {
    require(mchId, 32, "mchid");
    if (mchId.length() < 8 || billDate == null) {
      throw new IllegalArgumentException("请提供有效商户号及账单日期");
    }
    JsonObject body = new JsonObject();
    body.addProperty("bill_date", billDate.toString());
    body.addProperty("mchid", mchId);
    if (billType != null) {
      if (!"ALL".equals(billType) && !"SUCCESS".equals(billType) && !"REFUND".equals(billType)) {
        throw new IllegalArgumentException("账单类型须为ALL、SUCCESS或REFUND");
      }
      body.addProperty("bill_type", billType);
    }
    if (tarType != null) {
      if (!"GZIP".equals(tarType)) {
        throw new IllegalArgumentException("仅支持GZIP压缩");
      }
      body.addProperty("tar_type", tarType);
    }
    return post(GET_BILL, body, WxCpMiniAppPayBill.class);
  }

  @Override
  public WxCpMiniAppPayNotification parseNotification(String body, String signature, String timestamp, String nonce) {
    return WxCpMiniAppPayNotifyParser.parse(cpService.getWxCpConfigStorage(), body, signature, timestamp, nonce);
  }
}
