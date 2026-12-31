package me.chanjar.weixin.mp.api.impl;

import com.google.common.collect.ImmutableMap;
import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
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
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import org.apache.commons.lang3.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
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
    if (params == null || StringUtils.isAnyBlank(params.getSPappid(), params.getOrderId())) {
      throw new IllegalArgumentException("s_pappid 和 order_id 不能为空");
    }
    try {
      String ticket = wxMpCardService.getCardApiTicket();
      params.setTicket(ticket);
      return this.doSensitiveInvoiceHttpPost(GET_AUTH_URL, params, InvoiceAuthPageResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public InvoiceAuthDataResult getAuthData(InvoiceAuthDataRequest params) throws WxErrorException {
    if (params == null || StringUtils.isAnyBlank(params.getSPappid(), params.getOrderId())) {
      throw new IllegalArgumentException("s_pappid 和 order_id 不能为空");
    }
    return this.doSensitiveInvoiceHttpPost(GET_AUTH_DATA, params, InvoiceAuthDataResult.class);
  }

  @Override
  public void rejectInvoice(InvoiceRejectRequest params) throws WxErrorException {
    if (params == null || StringUtils.isAnyBlank(params.getSPappid(), params.getOrderId(), params.getReason())) {
      throw new IllegalArgumentException("s_pappid、order_id 和拒绝原因不能为空");
    }
    this.doSensitiveInvoiceHttpPost(REJECT_INSERT, params, null);
  }

  @Override
  public void makeOutInvoice(MakeOutInvoiceRequest params) throws WxErrorException {
    if (params == null) {
      throw new IllegalArgumentException("开具电子发票请求参数不能为空");
    }
    this.doSensitiveInvoiceHttpPost(MAKE_OUT_INVOICE, params, null);
  }

  @Override
  public void clearOutInvoice(ClearOutInvoiceRequest params) throws WxErrorException {
    if (params == null) {
      throw new IllegalArgumentException("发票冲红请求参数不能为空");
    }
    this.doSensitiveInvoiceHttpPost(CLEAR_OUT_INVOICE, params, null);
  }

  @Override
  public InvoiceResult queryInvoiceInfo(String fpqqlsh, String nsrsbh) throws WxErrorException {
    if (StringUtils.isAnyBlank(fpqqlsh, nsrsbh)) {
      throw new IllegalArgumentException("发票请求流水号和纳税人识别号不能为空");
    }
    Map<String, String> data = ImmutableMap.of("fpqqlsh", fpqqlsh, "nsrsbh", nsrsbh);
    return this.doSensitiveInvoiceHttpPost(QUERY_INVOICE_INFO, data, InvoiceResult.class);
  }

  @Override
  public void setMerchantContactInfo(MerchantContactInfo contact) throws WxErrorException {
    if (contact == null || StringUtils.isBlank(contact.getPhone())) {
      throw new IllegalArgumentException("商户联系信息及联系电话不能为空");
    }
    this.doSensitiveInvoiceHttpPost(SET_CONTACT_SET_BIZ_ATTR, new MerchantContactInfoWrapper(contact), null);
  }

  @Override
  public MerchantContactInfo getMerchantContactInfo() throws WxErrorException {
    MerchantContactInfoWrapper merchantContactInfoWrapper = this.doSensitiveInvoiceHttpPost(GET_CONTACT_SET_BIZ_ATTR, null, MerchantContactInfoWrapper.class);
    return merchantContactInfoWrapper == null ? null : merchantContactInfoWrapper.getContact();
  }

  @Override
  public void setAuthPageSetting(InvoiceAuthPageSetting authPageSetting) throws WxErrorException {
    if (authPageSetting == null) {
      throw new IllegalArgumentException("授权页字段设置不能为空");
    }
    this.doCommonInvoiceHttpPost(SET_AUTH_FIELD_SET_BIZ_ATTR, authPageSetting, null);
  }

  @Override
  public InvoiceAuthPageSetting getAuthPageSetting() throws WxErrorException {
    return this.doCommonInvoiceHttpPost(GET_AUTH_FIELD_SET_BIZ_ATTR, new JsonObject(), InvoiceAuthPageSetting.class);
  }

  @Override
  public void setMerchantInvoicePlatform(MerchantInvoicePlatformInfo paymchInfo) throws WxErrorException {
    if (paymchInfo == null) {
      throw new IllegalArgumentException("商户与开票平台关联信息不能为空");
    }
    MerchantInvoicePlatformInfoWrapper data = new MerchantInvoicePlatformInfoWrapper();
    data.setPaymchInfo(paymchInfo);
    this.doSensitiveInvoiceHttpPost(SET_PAY_MCH_SET_BIZ_ATTR, data, null);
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
      || request.getMoney() == null || request.getMoney() < 0
      || request.getTimestamp() == null || request.getTimestamp() < 0
      || (!"web".equals(request.getSource()) && !"app".equals(request.getSource()))) {
      throw new IllegalArgumentException("财政局ID、订单ID、非负金额、非负时间戳和开票来源(web/app)参数无效");
    }
    try {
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
    if (data.getFee() == null || data.getFee() < 0
      || StringUtils.isBlank(data.getTitle())
      || data.getBillingTime() == null || data.getBillingTime() < 0
      || StringUtils.isBlank(data.getBillingNo())
      || StringUtils.isBlank(data.getBillingCode()) || StringUtils.isBlank(data.getSPdfMediaId())) {
      throw new IllegalArgumentException("票据非负金额、缴费单位、非负开票时间、票据代码、票据号码和PDF媒体ID不能为空");
    }
    return this.doSensitiveInvoiceHttpPost(INSERT_BILL, request, BillInsertResult.class);
  }

  @Override
  public InvoicePlatformUrlResult getInvoiceSetUrl() throws WxErrorException {
    return this.doSensitiveInvoiceHttpPost(SET_INVOICE_URL, new JsonObject(), InvoicePlatformUrlResult.class);
  }

  @Override
  public InvoicePdfUploadResult uploadInvoicePdf(File pdfFile) throws WxErrorException {
    if (pdfFile == null || !pdfFile.isFile() || pdfFile.length() == 0) {
      throw new IllegalArgumentException("PDF文件不能为空且必须存在");
    }
    byte[] bytes;
    try (InputStream in = Files.newInputStream(pdfFile.toPath());
         ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      byte[] buffer = new byte[4096];
      int read;
      while ((read = in.read(buffer)) != -1) {
        out.write(buffer, 0, read);
      }
      bytes = out.toByteArray();
    } catch (IOException e) {
      throw SensitiveRequestUtils.sanitize(new WxRuntimeException("读取待上传PDF失败"));
    }
    return this.uploadInvoicePdf(pdfFile.getName(), bytes);
  }

  @Override
  public InvoicePdfUploadResult uploadInvoicePdf(String fileName, byte[] pdfBytes) throws WxErrorException {
    if (StringUtils.isBlank(fileName) || pdfBytes == null || pdfBytes.length == 0) {
      throw new IllegalArgumentException("PDF文件名和内容不能为空");
    }
    if (!isPdfFile(fileName, pdfBytes)) {
      throw new IllegalArgumentException("仅支持上传有效的PDF文件");
    }
    try {
      String url = SET_INVOICE_PDF.getUrl(this.wxMpService.getWxMpConfigStorage());
      String responseText = this.wxMpService.upload(url, CommonUploadParam.fromBytes("pdf", fileName, pdfBytes));
      return InvoicePdfUploadResult.fromJson(responseText);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private static boolean isPdfFile(String fileName, byte[] bytes) {
    if (fileName.trim().toLowerCase().endsWith(".pdf")) {
      return true;
    }
    byte[] pdfMagic = "%PDF-".getBytes(StandardCharsets.US_ASCII);
    if (bytes.length < pdfMagic.length) {
      return false;
    }
    for (int i = 0; i < pdfMagic.length; i++) {
      if (bytes[i] != pdfMagic[i]) {
        return false;
      }
    }
    return true;
  }

  @Override
  public InvoicePdfQueryResult getInvoicePdf(String sMediaId) throws WxErrorException {
    if (StringUtils.isBlank(sMediaId)) {
      throw new IllegalArgumentException("s_media_id 不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("action", "get_url");
    body.addProperty("s_media_id", sMediaId);
    return this.doSensitiveInvoiceHttpPost(GET_INVOICE_PDF, body, InvoicePdfQueryResult.class);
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
    if (data.getFee() == null || data.getFee() < 0
      || StringUtils.isBlank(data.getTitle())
      || data.getBillingTime() == null || data.getBillingTime() < 0
      || StringUtils.isBlank(data.getBillingNo())
      || data.getBillingCode() == null
      || data.getFeeWithoutTax() == null || data.getFeeWithoutTax() < 0
      || data.getTax() == null || data.getTax() < 0
      || StringUtils.isBlank(data.getSPdfMediaId())
      || data.getCheckCode() == null) {
      throw new IllegalArgumentException("发票非负金额、抬头、非负开票时间、号码、代码、非负不含税金额、非负税额、PDF媒体ID和校验码不能为空");
    }
    return this.doSensitiveInvoiceHttpPost(INSERT_INVOICE, request, InvoicePlatformInsertResult.class);
  }

  @Override
  public InvoiceTitleUrlResult getUserTitleUrl(InvoiceUserTitleUrlRequest request) throws WxErrorException {
    if (request == null) {
      throw new IllegalArgumentException("请求参数不能为空");
    }
    if (Integer.valueOf(0).equals(request.getUserFill()) && StringUtils.isBlank(request.getTitle())) {
      throw new IllegalArgumentException("user_fill为0时发票抬头不能为空");
    }
    return this.doSensitiveInvoiceHttpPost(GET_USER_TITLE_URL, request, InvoiceTitleUrlResult.class);
  }

  @Override
  public InvoiceTitleUrlResult getSelectTitleUrl(InvoiceSelectTitleUrlRequest request) throws WxErrorException {
    Object payload = request != null ? request : new JsonObject();
    return this.doSensitiveInvoiceHttpPost(GET_SELECT_TITLE_URL, payload, InvoiceTitleUrlResult.class);
  }

  @Override
  public InvoiceScanTitleResult scanTitle(String scanText) throws WxErrorException {
    if (StringUtils.isBlank(scanText)) {
      throw new IllegalArgumentException("scan_text 不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("scan_text", scanText);
    return this.doSensitiveInvoiceHttpPost(SCAN_TITLE, body, InvoiceScanTitleResult.class);
  }

  /**
   * 对含凭据、用户信息或密钥 URL 的电子发票 POST 请求进行异常脱敏.
   */
  private <T> T doSensitiveInvoiceHttpPost(WxMpApiUrl url, Object data, Class<T> resultClass) throws WxErrorException {
    try {
      return this.doCommonInvoiceHttpPost(url, data, resultClass);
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
