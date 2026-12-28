package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.brandmembercard.*;
import com.github.binarywang.wxpay.bean.notify.OriginNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.BrandMemberCardService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.security.cert.X509Certificate;
import java.util.ListIterator;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import org.apache.commons.lang3.StringUtils;

/** 商家名片品牌会员卡。 */
@RequiredArgsConstructor
public class BrandMemberCardServiceImpl implements BrandMemberCardService {
  private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
  private final WxPayService payService;

  private void requireBrand(String brandId) throws WxPayException {
    if (StringUtils.isBlank(brandId) || brandId.length() > 32) {
      throw new WxPayException("须提供有效的品牌ID");
    }
  }

  private void checkValidity(MembershipValidity validity) throws WxPayException {
    if (validity == null) {
      return;
    }
    String type = validity.getType();
    Integer days = validity.getAvailableDayAfterReceive();
    boolean hasTimes = validity.getAvailableBeginTime() != null || validity.getAvailableEndTime() != null;
    if ("FIX_TIME_RANGE".equals(type)) {
      if (days != null || StringUtils.isAnyBlank(validity.getAvailableBeginTime(), validity.getAvailableEndTime())) {
        throw new WxPayException("固定有效期须提供起止时间，不填写领取后天数");
      }
    } else if ("FIX_TERM".equals(type)) {
      if (hasTimes || days == null || days < 1 || days > 10958) {
        throw new WxPayException("相对有效期须提供领取后有效天数，不填写起止时间");
      }
    } else if (!"PERMANENT".equals(type) || days != null || hasTimes) {
      throw new WxPayException("有效期类型或参数不正确");
    }
  }

  private void checkJump(MembershipTemplateConfig.Jump jump) throws WxPayException {
    if (jump == null || StringUtils.isAnyBlank(jump.getJumpAppid(), jump.getJumpPath())) {
      throw new WxPayException("须配置跳转小程序的AppID和路径");
    }
  }

  private void checkConfig(MembershipTemplateConfig config) throws WxPayException {
    requireBrand(config.getBrandId());
    checkValidity(config.getValidDateInformation());
    if (config.getMemberInformation() != null) {
      checkJump(config.getMemberInformation());
    }
    MembershipTemplateConfig.Form form = config.getUserInformation();
    if (form == null || form.getCustomFieldList() == null) {
      return;
    }
    if (form.getCustomFieldList().size() > 1) {
      throw new WxPayException("最多配置一个自定义开卡字段");
    }
    for (MembershipTemplateConfig.CustomField field : form.getCustomFieldList()) {
      if (field == null || (field.getValues() != null && field.getValues().size() > 10)) {
        throw new WxPayException("自定义字段不能为空且最多包含10个选项");
      }
      if (field.getValues() != null) {
        for (String value : field.getValues()) {
          if (value == null || value.codePointCount(0, value.length()) > 8) {
            throw new WxPayException("自定义开卡选项最多8个字符");
          }
        }
      }
    }
  }

  @Override
  public MembershipTemplate createTemplate(CreateMembershipTemplateRequest request) throws WxPayException {
    if (request == null || request.getOutRequestNo() == null
      || !request.getOutRequestNo().matches("[A-Za-z0-9_-]{1,128}")) {
      throw new WxPayException("商家请求单号须为1至128位数字、字母、短横线或下划线");
    }
    checkConfig(request);
    if (StringUtils.isAnyBlank(request.getAppid(), request.getCardTitle()) || request.getMemberInformation() == null
      || !"NORMAL".equals(request.getCardType())) {
      throw new WxPayException("须填写AppID、卡名称、会员中心信息，当前仅支持NORMAL普通会员卡");
    }
    if (!Boolean.FALSE.equals(request.getSupportUserActiveJoin())
      && StringUtils.isAnyBlank(request.getBenefits(), request.getNotifyUrl(), request.getLegalAgreement())) {
      throw new WxPayException("支持主动入会须提供权益、回调地址和协议");
    }
    if (Boolean.TRUE.equals(request.getNeedDisplayLevel()) && StringUtils.isBlank(request.getInitLevel())) {
      throw new WxPayException("开启等级展示须提供初始等级");
    }
    if ("JUMP_MINI_PROGRAM".equals(request.getCodeType())) {
      checkJump(request.getCodeJumpInformation());
    }
    String url = payService.getPayBaseUrl() + "/v3/brand/partner/card-member/cards";
    String body = GSON.toJson(request, CreateMembershipTemplateRequest.class);
    return GSON.fromJson(payService.postV3(url, body), MembershipTemplate.class);
  }

  private String page(Integer offset, Integer limit) throws WxPayException {
    if (offset == null || offset < 0 || limit == null || limit < 1 || limit > 20) {
      throw new WxPayException("分页位置从0开始，每页数量为1到20");
    }
    return "&offset=" + offset + "&limit=" + limit;
  }

  @Override
  public MembershipTemplatePage listTemplates(
    String brandId, String state, Integer offset, Integer limit) throws WxPayException {
    requireBrand(brandId);
    String url = payService.getPayBaseUrl() + "/v3/brand/partner/card-member/cards"
      + "?brand_id=" + SensitiveRequestUtils.encodeQueryValue(brandId);
    if (StringUtils.isNotBlank(state)) {
      url += "&state=" + SensitiveRequestUtils.encodeQueryValue(state);
    }
    return GSON.fromJson(payService.getV3(url + page(offset, limit)), MembershipTemplatePage.class);
  }

  private String pathId(String id) throws WxPayException {
    if (StringUtils.isBlank(id) || ".".equals(id) || "..".equals(id)) {
      throw new WxPayException("路径中的标识不能为空或相对路径");
    }
    return SensitiveRequestUtils.encodeQueryValue(id).replace("+", "%20");
  }

  @Override
  public MembershipTemplate getTemplate(String brandId, String cardId) throws WxPayException {
    requireBrand(brandId);
    String path = String.format("/v3/brand/partner/card-member/cards/%s", pathId(cardId));
    String url = payService.getPayBaseUrl() + path + "?brand_id=" + SensitiveRequestUtils.encodeQueryValue(brandId);
    return GSON.fromJson(payService.getV3(url), MembershipTemplate.class);
  }

  @Override
  public MembershipTemplate updateTemplate(String cardId, MembershipTemplateConfig changes) throws WxPayException {
    if (changes == null) {
      throw new WxPayException("请指定模板修改内容");
    }
    checkConfig(changes);
    JsonObject body = GSON.toJsonTree(changes, MembershipTemplateConfig.class).getAsJsonObject();
    if (body.size() == 1) {
      throw new WxPayException("除品牌ID外请至少指定一项修改内容");
    }
    String path = String.format("/v3/brand/partner/card-member/cards/%s", pathId(cardId));
    return GSON.fromJson(payService.patchV3(payService.getPayBaseUrl() + path, body.toString()), MembershipTemplate.class);
  }

  @Override
  public MembershipTemplate invalidateTemplate(String brandId, String cardId) throws WxPayException {
    requireBrand(brandId);
    String path = String.format("/v3/brand/partner/card-member/cards/%s/invalidate", pathId(cardId));
    JsonObject body = new JsonObject();
    body.addProperty("brand_id", brandId);
    return GSON.fromJson(payService.postV3(payService.getPayBaseUrl() + path, body.toString()), MembershipTemplate.class);
  }

  private void checkMember(String brandId, String cardId, String openId) throws WxPayException {
    requireBrand(brandId);
    if (StringUtils.isAnyBlank(cardId, openId)) {
      throw new WxPayException("会员卡模板ID和用户OpenID不能为空");
    }
  }

  private String decryptValue(String value) throws WxPayException {
    if (value == null) {
      return null;
    }
    try {
      return RsaCryptoUtil.decryptOAEP(value, payService.getConfig().getPrivateKey());
    } catch (BadPaddingException | IllegalArgumentException e) {
      throw new WxPayException("会员卡敏感字段解密失败", e);
    }
  }

  private UserMembershipCard decryptCard(UserMembershipCard card) throws WxPayException {
    if (card == null) {
      throw new WxPayException("用户会员卡应答为空");
    }
    processFields(card, this::decryptValue);
    return card;
  }

  @FunctionalInterface
  private interface FieldProcessor {
    String apply(String value) throws WxPayException;
  }

  private void processFields(MemberCardProfile card, FieldProcessor processor) throws WxPayException {
    card.setPhoneNumber(processor.apply(card.getPhoneNumber()));
    MemberCardProfile.UserInformation info = card.getUserInformation();
    if (info == null) {
      return;
    }
    if (info.getCommonFieldList() != null) {
      for (MemberCardProfile.CommonField field : info.getCommonFieldList()) {
        if (field != null) {
          field.setValue(processor.apply(field.getValue()));
        }
      }
    }
    if (info.getCustomFieldList() != null) {
      for (MemberCardProfile.CustomField field : info.getCustomFieldList()) {
        if (field != null && field.getUserChosenValues() != null) {
          ListIterator<String> values = field.getUserChosenValues().listIterator();
          while (values.hasNext()) {
            values.set(processor.apply(values.next()));
          }
        }
      }
    }
  }

  @Override
  public UserMembershipCard getUserCard(
    String brandId, String cardId, String openId, String userCardCode) throws WxPayException {
    checkMember(brandId, cardId, openId);
    String path = String.format("/v3/brand/partner/card-member/user-cards/%s", pathId(userCardCode));
    String url = payService.getPayBaseUrl() + path + "?brand_id=" + SensitiveRequestUtils.encodeQueryValue(brandId)
      + "&card_id=" + SensitiveRequestUtils.encodeQueryValue(cardId)
      + "&openid=" + SensitiveRequestUtils.encodeQueryValue(openId);
    return decryptCard(GSON.fromJson(payService.getV3WithWechatPaySerial(url), UserMembershipCard.class));
  }

  @Override
  public UserMembershipCardPage listUserCards(
    String brandId, String openId, String state, Integer offset, Integer limit) throws WxPayException {
    requireBrand(brandId);
    if (StringUtils.isBlank(openId)) {
      throw new WxPayException("用户OpenID不能为空");
    }
    String url = payService.getPayBaseUrl() + "/v3/brand/partner/card-member/user-cards"
      + "?brand_id=" + SensitiveRequestUtils.encodeQueryValue(brandId)
      + "&openid=" + SensitiveRequestUtils.encodeQueryValue(openId);
    if (StringUtils.isNotBlank(state)) {
      url += "&user_card_state=" + SensitiveRequestUtils.encodeQueryValue(state);
    }
    String json = payService.getV3WithWechatPaySerial(url + page(offset, limit));
    UserMembershipCardPage result = GSON.fromJson(json, UserMembershipCardPage.class);
    if (result == null) {
      throw new WxPayException("用户会员卡列表应答为空");
    }
    if (result.getData() != null) {
      for (UserMembershipCard card : result.getData()) {
        decryptCard(card);
      }
    }
    return result;
  }

  private <T extends MemberCardProfile> JsonObject encryptedBody(T request, Class<T> type) throws WxPayException {
    if (request == null) {
      throw new WxPayException("须提交会员卡资料");
    }
    checkMember(request.getBrandId(), request.getCardId(), request.getOpenId());
    checkValidity(request.getValidDateInformation());
    MemberCardProfile.UserInformation info = request.getUserInformation();
    if (info != null && info.getCustomFieldList() != null && info.getCustomFieldList().size() > 1) {
      throw new WxPayException("最多填写一个自定义开卡字段");
    }
    if (request.getPhoneNumber() == null && info == null) {
      return GSON.toJsonTree(request, type).getAsJsonObject();
    }
    // 在副本上逐项加密，保留调用方表单和只读列表，避免重试时二次加密。
    T copy = GSON.fromJson(GSON.toJsonTree(request, type), type);
    X509Certificate certificate = payService.getConfig().getVerifier().getValidCertificate();
    processFields(copy, value -> {
      if (value == null) {
        return null;
      }
      try {
        return RsaCryptoUtil.encryptOAEP(value, certificate);
      } catch (IllegalBlockSizeException | IllegalArgumentException e) {
        throw new WxPayException("会员卡敏感字段加密失败", e);
      }
    });
    return GSON.toJsonTree(copy).getAsJsonObject();
  }

  @Override
  public UserMembershipCard updateUserCard(String userCardCode, UserCardChanges changes) throws WxPayException {
    String path = String.format("/v3/brand/partner/card-member/user-cards/%s", pathId(userCardCode));
    JsonObject body = encryptedBody(changes, UserCardChanges.class);
    if (body.size() == 3) {
      throw new WxPayException("请至少指定一项需要修改的会员资料");
    }
    String json = payService.patchV3(payService.getPayBaseUrl() + path, body.toString());
    return decryptCard(GSON.fromJson(json, UserMembershipCard.class));
  }

  private JsonObject memberIdentity(String brandId, String cardId, String openId) throws WxPayException {
    checkMember(brandId, cardId, openId);
    JsonObject body = new JsonObject();
    body.addProperty("brand_id", brandId);
    body.addProperty("card_id", cardId);
    body.addProperty("openid", openId);
    return body;
  }

  @Override
  public UserMembershipCard invalidateUserCard(
    String brandId, String cardId, String openId, String userCardCode, String invalidReason)
    throws WxPayException {
    String path = String.format("/v3/brand/partner/card-member/user-cards/%s/invalidate", pathId(userCardCode));
    JsonObject body = memberIdentity(brandId, cardId, openId);
    if (invalidReason != null) {
      body.addProperty("invalid_reason", invalidReason);
    }
    String json = payService.postV3(payService.getPayBaseUrl() + path, body.toString());
    return decryptCard(GSON.fromJson(json, UserMembershipCard.class));
  }

  @Override
  public MembershipPreAuth preAuthorize(String brandId, String cardId, String openId) throws WxPayException {
    JsonObject body = memberIdentity(brandId, cardId, openId);
    String url = payService.getPayBaseUrl() + "/v3/brand/partner/card-member/pre-auth-tokens";
    return GSON.fromJson(payService.postV3(url, body.toString()), MembershipPreAuth.class);
  }

  private void checkCardCode(String code) throws WxPayException {
    if (code == null || !code.matches("[!-~]{1,32}") || ".".equals(code) || "..".equals(code)) {
      throw new WxPayException("会员卡号限1至32位数字、英文字母或半角标点，不能为相对路径");
    }
  }

  @Override
  public UserMembershipCard importUserCard(ImportUserCardRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("请提供存量会员资料");
    }
    checkCardCode(request.getUserCardCode());
    if (request.getValidDateInformation() != null && "FIX_TERM".equals(request.getValidDateInformation().getType())
      && StringUtils.isBlank(request.getPickupTime())) {
      throw new WxPayException("相对有效期须提供领取时间");
    }
    JsonObject body = encryptedBody(request, ImportUserCardRequest.class);
    String url = payService.getPayBaseUrl() + "/v3/brand/partner/card-member/user-cards/import-by-openid";
    return decryptCard(GSON.fromJson(payService.postV3WithWechatpaySerial(url, body.toString()), UserMembershipCard.class));
  }

  @Override
  public UserMembershipCard confirmUserCard(
    String userCardCode, String confirmState, UserCardChanges details) throws WxPayException {
    checkCardCode(userCardCode);
    if (!"CREATE_CARD_SUCCESS".equals(confirmState) && !"CREATE_CARD_FAIL".equals(confirmState)
      && !"CREATE_CARD_ALREADY_EXISTS".equals(confirmState)) {
      throw new WxPayException("无效的会员开卡状态");
    }
    String path = String.format("/v3/brand/partner/card-member/user-cards/%s/confirm", pathId(userCardCode));
    JsonObject body = encryptedBody(details, UserCardChanges.class);
    body.addProperty("user_card_confirm_state", confirmState);
    String json = payService.postV3WithWechatpaySerial(payService.getPayBaseUrl() + path, body.toString());
    return decryptCard(GSON.fromJson(json, UserMembershipCard.class));
  }

  @Override
  public MemberCardNotifyResult parseCardNotification(String notifyData, SignatureHeader header)
    throws WxPayException {
    checkNotificationHeader(notifyData, header);
    MemberCardNotifyResult notify = payService.baseParseOrderNotifyV3Result(
      notifyData, header, MemberCardNotifyResult.class, UserMembershipCard.class);
    checkResource(notify.getRawData(), "user_card", "BRAND_MEMBER_CARD_SP.USER_CARD.CREATE",
      "BRAND_MEMBER_CARD_SP.USER_CARD.DELETE");
    UserMembershipCard card = notify.getResult();
    if (card == null || StringUtils.isAnyBlank(card.getBrandId(), card.getCardId(), card.getOpenId(),
      card.getUserCardState())) {
      throw new WxPayException("会员卡事件通知类型或内容不符合预期");
    }
    return notify;
  }

  private void checkNotificationHeader(String notifyData, SignatureHeader header) throws WxPayException {
    if (header == null || StringUtils.isAnyBlank(header.getSerial(), header.getSignature(),
      header.getNonce(), header.getTimeStamp(), notifyData)) {
      throw new WxPayException("会员卡事件通知正文和签名头不能为空");
    }
  }

  private void checkResource(OriginNotifyResponse raw, String type, String... events) throws WxPayException {
    if (StringUtils.isBlank(raw.getId()) || !StringUtils.equalsAny(raw.getEventType(), events)
      || !"encrypt-resource".equals(raw.getResourceType()) || !type.equals(raw.getResource().getOriginalType())
      || !"AEAD_AES_256_GCM".equals(raw.getResource().getAlgorithm())) {
      throw new WxPayException("会员卡通知类型或资源不符合预期");
    }
  }

  private void checkIdentity(MemberCardIdentity card) throws WxPayException {
    if (card == null || StringUtils.isAnyBlank(card.getCardId(), card.getBrandId(), card.getOpenId(),
      card.getUserCardCode())) {
      throw new WxPayException("缺少会员卡身份信息");
    }
  }

  @Override
  public PointsExchangeNotifyResult parsePointsExchangeNotification(
    String notifyData, SignatureHeader header) throws WxPayException {
    checkNotificationHeader(notifyData, header);
    PointsExchangeNotifyResult notify = payService.baseParseOrderNotifyV3Result(
      notifyData, header, PointsExchangeNotifyResult.class, PointsExchangeEvent.class);
    checkResource(notify.getRawData(), "point_coupon", "BRAND_MEMBER_CARD_SP.POINT_EXCHANGE_COUPON");
    PointsExchangeEvent event = notify.getResult();
    checkIdentity(event);
    if (StringUtils.isAnyBlank(event.getRecordId(), event.getAppid(), event.getExchangeCouponTemplateId(),
      event.getProductCouponId(), event.getProductCouponStockType(), event.getStockId())
      || event.getDeductPoints() == null || event.getDeductPoints().signum() < 0 || event.getDeductPoints().bitLength() > 64) {
      throw new WxPayException("积分兑券通知缺少兑券信息或积分值越界");
    }
    return notify;
  }

  @Override
  public PointsSyncNotifyResult parsePointsSyncNotification(
    String notifyData, SignatureHeader header) throws WxPayException {
    checkNotificationHeader(notifyData, header);
    PointsSyncNotifyResult notify = payService.baseParseOrderNotifyV3Result(
      notifyData, header, PointsSyncNotifyResult.class, MemberCardIdentity.class);
    checkResource(notify.getRawData(), "sync_user_point", "BRAND_MEMBER_CARD_SP.SYNC_USER_POINT");
    checkIdentity(notify.getResult());
    return notify;
  }

  private JsonObject identityBody(MemberCardIdentity card, int brandIdLimit) throws WxPayException {
    checkIdentity(card);
    if (card.getBrandId().length() > brandIdLimit || card.getCardId().length() > 32 || card.getOpenId().length() > 128
      || !card.getUserCardCode().matches("[!-~]{1,32}")) {
      throw new WxPayException("品牌ID、会员卡模板ID、用户OpenID或会员卡号格式错误");
    }
    // 使用声明类型，避免把事件中的商品券批次、消耗积分等只读字段提交给微信支付。
    return GSON.toJsonTree(card, MemberCardIdentity.class).getAsJsonObject();
  }

  @Override
  public PointsExchangeResult confirmPointsExchange(
    PointsExchangeEvent event, String result, String rejectReason) throws WxPayException {
    JsonObject body = identityBody(event, 16);
    if (StringUtils.isAnyBlank(event.getRecordId(), event.getExchangeCouponTemplateId())
      || event.getRecordId().length() > 64 || event.getExchangeCouponTemplateId().length() > 32) {
      throw new WxPayException("请提供有效的兑券记录ID和模板ID");
    }
    if ("POINT_EXCHANGE_COUPON_REJECT".equals(result)) {
      if (StringUtils.isBlank(rejectReason) || rejectReason.codePointCount(0, rejectReason.length()) > 32) {
        throw new WxPayException("拒绝兑券须提供理由，最多32个字符");
      }
      body.addProperty("reject_reason", rejectReason);
    } else if (!"POINT_EXCHANGE_COUPON_ALLOW".equals(result) || rejectReason != null) {
      throw new WxPayException("无效的积分兑券决定，允许时不应提供拒绝理由");
    }
    body.addProperty("record_id", event.getRecordId());
    body.addProperty("exchange_coupon_template_id", event.getExchangeCouponTemplateId());
    body.addProperty("result", result);
    String url = payService.getPayBaseUrl() + "/v3/brand/partner/card-member/user-points/exchange-coupon/confirm";
    return GSON.fromJson(payService.postV3(url, body.toString()), PointsExchangeResult.class);
  }

  private void checkRequestNo(String number, int maxLength) throws WxPayException {
    if (number == null || number.length() > maxLength || !number.matches("[0-9a-zA-Z_-]+")) {
      throw new WxPayException("商家请求单号过长或包含无效字符");
    }
  }

  @Override
  public PointsBalanceResult syncPointsBalance(
    MemberCardIdentity card, String outRequestNo, long pointBalance) throws WxPayException {
    JsonObject body = identityBody(card, 16);
    checkRequestNo(outRequestNo, 128);
    body.addProperty("out_request_no", outRequestNo);
    body.addProperty("point_balance", pointBalance);
    String url = payService.getPayBaseUrl() + "/v3/brand/partner/card-member/user-points/sync";
    return GSON.fromJson(payService.postV3(url, body.toString()), PointsBalanceResult.class);
  }

  @Override
  public MemberCardFeedResult createUserFeed(
    MemberCardIdentity card, String outRequestNo, int templateId, String... parameters)
    throws WxPayException {
    JsonObject body = identityBody(card, 32);
    checkRequestNo(outRequestNo, 64);
    body.addProperty("out_request_no", outRequestNo);
    try {
      body.addProperty("cell", MemberCardActivity.buildCell(templateId, parameters));
    } catch (IllegalArgumentException e) {
      throw new WxPayException("会员动态参数不正确", e);
    }
    String url = payService.getPayBaseUrl() + "/v3/brand/partner/card-member/user-feeds";
    return GSON.fromJson(payService.postV3(url, body.toString()), MemberCardFeedResult.class);
  }
}
