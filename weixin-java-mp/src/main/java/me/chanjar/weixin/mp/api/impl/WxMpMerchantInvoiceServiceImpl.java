package me.chanjar.weixin.mp.api.impl;

import com.google.common.collect.ImmutableMap;
import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.mp.api.WxMpCardService;
import me.chanjar.weixin.mp.api.WxMpMerchantInvoiceService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.invoice.fiscal.BillAuthUrlRequest;
import me.chanjar.weixin.mp.bean.invoice.fiscal.BillAuthUrlResult;
import me.chanjar.weixin.mp.bean.invoice.fiscal.BillCardCreateRequest;
import me.chanjar.weixin.mp.bean.invoice.fiscal.BillCardCreateResult;
import me.chanjar.weixin.mp.bean.invoice.fiscal.BillInsertRequest;
import me.chanjar.weixin.mp.bean.invoice.fiscal.BillInsertResult;
import me.chanjar.weixin.mp.bean.invoice.merchant.*;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoicePdfQueryResult;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoicePdfUploadResult;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoicePlatformCardCreateRequest;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoicePlatformCardCreateResult;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoicePlatformInsertRequest;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoicePlatformInsertResult;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoicePlatformUpdateStatusRequest;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoicePlatformUrlResult;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoiceScanTitleResult;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoiceSelectTitleUrlRequest;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoiceTitleUrlResult;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoiceUserTitleUrlRequest;

import java.io.File;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.Invoice.*;


/**
 * @author Mario Luo
 */
@AllArgsConstructor
public class WxMpMerchantInvoiceServiceImpl implements WxMpMerchantInvoiceService {
  private final WxMpService wxMpService;
  private final WxMpCardService wxMpCardService;

  @Override
  public InvoiceAuthPageResult getAuthPageUrl(InvoiceAuthPageRequest params) throws WxErrorException {
    String ticket = wxMpCardService.getCardApiTicket();
    params.setTicket(ticket);
    return this.doCommonInvoiceHttpPost(GET_AUTH_URL, params, InvoiceAuthPageResult.class);
  }

  @Override
  public InvoiceAuthDataResult getAuthData(InvoiceAuthDataRequest params) throws WxErrorException {
    return this.doCommonInvoiceHttpPost(GET_AUTH_DATA, params, InvoiceAuthDataResult.class);
  }

  @Override
  public void rejectInvoice(InvoiceRejectRequest params) throws WxErrorException {
    this.doCommonInvoiceHttpPost(REJECT_INSERT, params, null);
  }

  @Override
  public void makeOutInvoice(MakeOutInvoiceRequest params) throws WxErrorException {
    this.doCommonInvoiceHttpPost(MAKE_OUT_INVOICE, params, null);
  }

  @Override
  public void clearOutInvoice(ClearOutInvoiceRequest params) throws WxErrorException {
    this.doCommonInvoiceHttpPost(CLEAR_OUT_INVOICE, params, null);
  }

  @Override
  public InvoiceResult queryInvoiceInfo(String fpqqlsh, String nsrsbh) throws WxErrorException {
    Map<String, String> data = ImmutableMap.of("fpqqlsh", fpqqlsh, "nsrsbh", nsrsbh);
    return this.doCommonInvoiceHttpPost(QUERY_INVOICE_INFO, data, InvoiceResult.class);
  }

  @Override
  public void setMerchantContactInfo(MerchantContactInfo contact) throws WxErrorException {
    this.doCommonInvoiceHttpPost(SET_CONTACT_SET_BIZ_ATTR, new MerchantContactInfoWrapper(contact), null);
  }

  @Override
  public MerchantContactInfo getMerchantContactInfo() throws WxErrorException {
    MerchantContactInfoWrapper merchantContactInfoWrapper = this.doCommonInvoiceHttpPost(GET_CONTACT_SET_BIZ_ATTR, null, MerchantContactInfoWrapper.class);
    return merchantContactInfoWrapper == null ? null : merchantContactInfoWrapper.getContact();
  }

  @Override
  public void setAuthPageSetting(InvoiceAuthPageSetting authPageSetting) throws WxErrorException {
    this.doCommonInvoiceHttpPost(SET_AUTH_FIELD_SET_BIZ_ATTR, authPageSetting, null);
  }

  @Override
  public InvoiceAuthPageSetting getAuthPageSetting() throws WxErrorException {
    return this.doCommonInvoiceHttpPost(GET_AUTH_FIELD_SET_BIZ_ATTR, new JsonObject(), InvoiceAuthPageSetting.class);
  }

  @Override
  public void setMerchantInvoicePlatform(MerchantInvoicePlatformInfo paymchInfo) throws WxErrorException {
    MerchantInvoicePlatformInfoWrapper data = new MerchantInvoicePlatformInfoWrapper();
    data.setPaymchInfo(paymchInfo);
    this.doCommonInvoiceHttpPost(SET_PAY_MCH_SET_BIZ_ATTR, data, null);
  }

  @Override
  public MerchantInvoicePlatformInfo getMerchantInvoicePlatform(MerchantInvoicePlatformInfo merchantInvoicePlatformInfo) throws WxErrorException {
    MerchantInvoicePlatformInfoWrapper result = this.doCommonInvoiceHttpPost(GET_PAY_MCH_SET_BIZ_ATTR, new JsonObject(), MerchantInvoicePlatformInfoWrapper.class);
    return result == null ? null : result.getPaymchInfo();
  }

  @Override
  public BillAuthUrlResult getBillAuthUrl(BillAuthUrlRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getSPappid())
      || StringUtils.isBlank(request.getOrderId())
      || request.getMoney() == null || request.getTimestamp() == null
      || StringUtils.isBlank(request.getSource())) {
      throw new IllegalArgumentException("财政局ID、订单ID、金额、时间戳和开票来源不能为空");
    }
    String ticket = StringUtils.isNotBlank(request.getTicket())
      ? request.getTicket()
      : this.wxMpCardService.getCardApiTicket();
    if (StringUtils.isBlank(ticket)) {
      throw new IllegalArgumentException("未能获取有效的 api_ticket");
    }
    BillAuthUrlRequest payload = BillAuthUrlRequest.builder()
      .sPappid(request.getSPappid())
      .orderId(request.getOrderId())
      .money(request.getMoney())
      .timestamp(request.getTimestamp())
      .source(request.getSource())
      .redirectUrl(request.getRedirectUrl())
      .ticket(ticket)
      .build();
    try {
      return this.doCommonInvoiceHttpPost(GET_BILL_AUTH_URL, payload, BillAuthUrlResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public BillCardCreateResult createBillCard(BillCardCreateRequest request) throws WxErrorException {
    if (request == null || request.getInvoiceInfo() == null
      || StringUtils.isBlank(request.getInvoiceInfo().getPayee())
      || request.getInvoiceInfo().getBaseInfo() == null
      || StringUtils.isBlank(request.getInvoiceInfo().getBaseInfo().getLogoUrl())) {
      throw new IllegalArgumentException("收款方全称与财政局LOGO不能为空");
    }
    return this.doCommonInvoiceHttpPost(CREATE_BILL_CARD, request, BillCardCreateResult.class);
  }

  @Override
  public BillInsertResult insertBill(BillInsertRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getOrderId())
      || StringUtils.isBlank(request.getCardId())
      || StringUtils.isBlank(request.getAppid())
      || request.getCardExt() == null
      || request.getCardExt().getUserCard() == null
      || request.getCardExt().getUserCard().getInvoiceUserData() == null) {
      throw new IllegalArgumentException("订单ID、模板ID、执收单位AppID和票据用户信息不能为空");
    }
    BillInsertRequest.InvoiceUserData data = request.getCardExt().getUserCard().getInvoiceUserData();
    if (data.getFee() == null || StringUtils.isBlank(data.getTitle())
      || data.getBillingTime() == null || StringUtils.isBlank(data.getBillingNo())
      || StringUtils.isBlank(data.getBillingCode()) || StringUtils.isBlank(data.getSPdfMediaId())) {
      throw new IllegalArgumentException("票据金额、缴费单位、开票时间、票据代码、票据号码和PDF媒体ID不能为空");
    }
    return this.doCommonInvoiceHttpPost(INSERT_BILL, request, BillInsertResult.class);
  }

  @Override
  public InvoicePlatformUrlResult getInvoiceSetUrl() throws WxErrorException {
    return this.doCommonInvoiceHttpPost(SET_INVOICE_URL, new JsonObject(), InvoicePlatformUrlResult.class);
  }

  @Override
  public InvoicePdfUploadResult uploadInvoicePdf(File pdfFile) throws WxErrorException {
    if (pdfFile == null || !pdfFile.isFile()) {
      throw new IllegalArgumentException("PDF文件不能为空且必须存在");
    }
    String url = SET_INVOICE_PDF.getUrl(this.wxMpService.getWxMpConfigStorage());
    String responseText = this.wxMpService.upload(url, CommonUploadParam.fromFile("pdf", pdfFile));
    return InvoicePdfUploadResult.fromJson(responseText);
  }

  @Override
  public InvoicePdfUploadResult uploadInvoicePdf(String fileName, byte[] pdfBytes) throws WxErrorException {
    if (StringUtils.isBlank(fileName) || pdfBytes == null || pdfBytes.length == 0) {
      throw new IllegalArgumentException("PDF文件名和内容不能为空");
    }
    String url = SET_INVOICE_PDF.getUrl(this.wxMpService.getWxMpConfigStorage());
    String responseText = this.wxMpService.upload(url, CommonUploadParam.fromBytes("pdf", fileName, pdfBytes));
    return InvoicePdfUploadResult.fromJson(responseText);
  }

  @Override
  public InvoicePdfQueryResult getInvoicePdf(String sMediaId) throws WxErrorException {
    if (StringUtils.isBlank(sMediaId)) {
      throw new IllegalArgumentException("s_media_id 不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("action", "get_url");
    body.addProperty("s_media_id", sMediaId);
    return this.doCommonInvoiceHttpPost(GET_INVOICE_PDF, body, InvoicePdfQueryResult.class);
  }

  @Override
  public void updateInvoicePlatformStatus(InvoicePlatformUpdateStatusRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getCardId())
      || StringUtils.isBlank(request.getCode())
      || StringUtils.isBlank(request.getReimburseStatus())) {
      throw new IllegalArgumentException("发票card_id、code和报销状态不能为空");
    }
    this.doCommonInvoiceHttpPost(UPDATE_INVOICE_PLATFORM_STATUS, request, null);
  }

  @Override
  public InvoicePlatformCardCreateResult createInvoicePlatformCard(InvoicePlatformCardCreateRequest request)
    throws WxErrorException {
    if (request == null || request.getInvoiceInfo() == null
      || StringUtils.isBlank(request.getInvoiceInfo().getPayee())
      || StringUtils.isBlank(request.getInvoiceInfo().getType())
      || request.getInvoiceInfo().getBaseInfo() == null
      || StringUtils.isBlank(request.getInvoiceInfo().getBaseInfo().getLogoUrl())
      || StringUtils.isBlank(request.getInvoiceInfo().getBaseInfo().getTitle())) {
      throw new IllegalArgumentException("发票模板收款方、发票类型、商家LOGO和标题不能为空");
    }
    return this.doCommonInvoiceHttpPost(CREATE_INVOICE_PLATFORM_CARD, request, InvoicePlatformCardCreateResult.class);
  }

  @Override
  public InvoicePlatformInsertResult insertInvoice(InvoicePlatformInsertRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getOrderId())
      || StringUtils.isBlank(request.getCardId())
      || StringUtils.isBlank(request.getAppid())
      || request.getCardExt() == null
      || StringUtils.isBlank(request.getCardExt().getNonceStr())
      || request.getCardExt().getUserCard() == null
      || request.getCardExt().getUserCard().getInvoiceUserData() == null) {
      throw new IllegalArgumentException("订单ID、模板ID、商户AppID、随机串和发票用户信息不能为空");
    }
    InvoicePlatformInsertRequest.InvoiceUserData data = request.getCardExt().getUserCard().getInvoiceUserData();
    if (data.getFee() == null || StringUtils.isBlank(data.getTitle())
      || data.getBillingTime() == null || StringUtils.isBlank(data.getBillingNo())
      || data.getBillingCode() == null || data.getFeeWithoutTax() == null
      || data.getTax() == null || StringUtils.isBlank(data.getSPdfMediaId())
      || data.getCheckCode() == null) {
      throw new IllegalArgumentException("发票金额、抬头、开票时间、号码、代码、不含税金额、税额、PDF媒体ID和校验码不能为空");
    }
    return this.doCommonInvoiceHttpPost(INSERT_INVOICE, request, InvoicePlatformInsertResult.class);
  }

  @Override
  public InvoiceTitleUrlResult getUserTitleUrl(InvoiceUserTitleUrlRequest request) throws WxErrorException {
    if (request == null) {
      throw new IllegalArgumentException("请求参数不能为空");
    }
    if (Integer.valueOf(0).equals(request.getUserFill()) && StringUtils.isBlank(request.getTitle())) {
      throw new IllegalArgumentException("user_fill为0时发票抬头不能为空");
    }
    try {
      return this.doCommonInvoiceHttpPost(GET_USER_TITLE_URL, request, InvoiceTitleUrlResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public InvoiceTitleUrlResult getSelectTitleUrl(InvoiceSelectTitleUrlRequest request) throws WxErrorException {
    Object payload = request != null ? request : new JsonObject();
    return this.doCommonInvoiceHttpPost(GET_SELECT_TITLE_URL, payload, InvoiceTitleUrlResult.class);
  }

  @Override
  public InvoiceScanTitleResult scanTitle(String scanText) throws WxErrorException {
    if (StringUtils.isBlank(scanText)) {
      throw new IllegalArgumentException("scan_text 不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("scan_text", scanText);
    try {
      return this.doCommonInvoiceHttpPost(SCAN_TITLE, body, InvoiceScanTitleResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  /**
   * 电子发票公用post请求方法
   */
  private <T> T doCommonInvoiceHttpPost(WxMpApiUrl url, Object data, Class<T> resultClass) throws WxErrorException {
    String json = "";
    final Gson gson = this.createGson();
    if (data != null) {
      json = gson.toJson(data);
    }
    String responseText = wxMpService.post(url, json);
    if (resultClass == null) {
      return null;
    }

    return gson.fromJson(responseText, resultClass);
  }

  private Gson createGson() {
    GsonBuilder gsonBuilder = new GsonBuilder();
    gsonBuilder.setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES);
    return gsonBuilder.create();
  }
}
