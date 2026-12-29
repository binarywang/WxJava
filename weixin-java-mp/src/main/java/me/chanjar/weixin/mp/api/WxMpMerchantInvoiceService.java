package me.chanjar.weixin.mp.api;


import me.chanjar.weixin.common.error.WxErrorException;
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

/**
 * 商户电子发票相关的接口
 * <p>
 * 重要!!!, 根据不同开票平台, 以下错误码可能开票成功(开票,冲红), 内部暂时未处理:
 * 73105: 开票平台开票中，请使用相同的发票请求流水号重试开票
 * 73107: 发票请求流水正在被处理，请通过查询接口获取结果
 * 73100: 开票平台错误
 * <p>
 * 流程文档: https://developers.weixin.qq.com/doc/offiaccount/WeChat_Invoice/E_Invoice/Vendor_and_Invoicing_Platform_Mode_Instruction.html
 * 接口文档: <a href="https://developers.weixin.qq.com/doc/offiaccount/WeChat_Invoice/E_Invoice/Vendor_API_List.html">https://developers.weixin.qq.com/doc/offiaccount/WeChat_Invoice/E_Invoice/Vendor_API_List.html</a>
 *
 * @author Mario Luo
 */
public interface WxMpMerchantInvoiceService {

    /**
     * 获取开票授权页链接
     *
     * @param params the params
     * @return the auth page url
     * @throws WxErrorException the wx error exception
     */
    InvoiceAuthPageResult getAuthPageUrl(InvoiceAuthPageRequest params) throws WxErrorException;

    /**
     * 获得用户授权数据
     *
     * @param params the params
     * @return the auth data
     * @throws WxErrorException the wx error exception
     */
    InvoiceAuthDataResult getAuthData(InvoiceAuthDataRequest params) throws WxErrorException;

    /**
     * 拒绝开票
     * <p>
     * 场景: 用户授权填写数据无效
     * 结果: 用户会收到一条开票失败提示
     *
     * @param params the params
     * @throws WxErrorException the wx error exception
     */
    void rejectInvoice(InvoiceRejectRequest params) throws WxErrorException;

    /**
     * 开具电子发票
     *
     * @param params the params
     * @throws WxErrorException the wx error exception
     */
    void makeOutInvoice(MakeOutInvoiceRequest params) throws WxErrorException;

    /**
     * 发票冲红
     *
     * @param params the params
     * @throws WxErrorException the wx error exception
     */
    void clearOutInvoice(ClearOutInvoiceRequest params) throws WxErrorException;

    /**
     * 查询发票信息
     *
     * @param fpqqlsh 发票请求流水号
     * @param nsrsbh  纳税人识别号
     * @return the invoice result
     * @throws WxErrorException the wx error exception
     */
    InvoiceResult queryInvoiceInfo(String fpqqlsh, String nsrsbh) throws WxErrorException;

    /**
     * 设置商户联系方式, 获取授权链接前需要设置商户联系信息
     *
     * @param contact the contact
     * @throws WxErrorException the wx error exception
     */
    void setMerchantContactInfo(MerchantContactInfo contact) throws WxErrorException;

    /**
     * 获取商户联系方式
     *
     * @return the merchant contact info
     * @throws WxErrorException the wx error exception
     */
    MerchantContactInfo getMerchantContactInfo() throws WxErrorException;

    /**
     * 配置授权页面字段
     *
     * @param authPageSetting the auth page setting
     * @throws WxErrorException the wx error exception
     */
    void setAuthPageSetting(InvoiceAuthPageSetting authPageSetting) throws WxErrorException;

    /**
     * 获取授权页面配置
     *
     * @return the auth page setting
     * @throws WxErrorException the wx error exception
     */
    InvoiceAuthPageSetting getAuthPageSetting() throws WxErrorException;

    /**
     * 设置商户开票平台信息
     *
     * @param merchantInvoicePlatformInfo the merchant invoice platform info
     * @throws WxErrorException the wx error exception
     */
    void setMerchantInvoicePlatform(MerchantInvoicePlatformInfo merchantInvoicePlatformInfo) throws WxErrorException;

    /**
     * 获取商户开票平台信息
     *
     * @param merchantInvoicePlatformInfo the merchant invoice platform info
     * @return the merchant invoice platform
     * @throws WxErrorException the wx error exception
     */
    MerchantInvoicePlatformInfo getMerchantInvoicePlatform(MerchantInvoicePlatformInfo merchantInvoicePlatformInfo) throws WxErrorException;

    /**
     * 获取财政电子票据授权页链接
     * 此接口用于获取财政电子票据授权页链接，让用户跳转到授权页。
     * 若请求未显式提供 {@code ticket}，则自动调用卡券 ticket 接口填充。
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/nontax/getbillauthurl?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/invoice/FiscalReceipt/api_notaxinvoicegetauthurl.html
     * </pre>
     *
     * @param request 授权页链接请求参数
     * @return 授权页链接与过期时间
     * @throws IllegalArgumentException 参数缺失、金额/时间戳为负或开票来源非 web/app 时抛出
     * @throws WxErrorException 微信接口调用失败
     */
    default BillAuthUrlResult getBillAuthUrl(BillAuthUrlRequest request) throws WxErrorException {
        throw new UnsupportedOperationException("当前服务实现未提供获取财政电子票据授权页链接");
    }

    /**
     * 创建财政电子票据模板
     * 财政局可以通过这个接口帮助执收单位创建一张财政电子票据模板。
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/nontax/createbillcard?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/invoice/FiscalReceipt/api_notaxinvoicecreatecard.html
     * </pre>
     *
     * @param request 模板创建请求参数
     * @return 财政电子票据模板 card_id
     * @throws IllegalArgumentException 必填参数缺失时抛出
     * @throws WxErrorException 微信接口调用失败
     */
    default BillCardCreateResult createBillCard(BillCardCreateRequest request) throws WxErrorException {
        throw new UnsupportedOperationException("当前服务实现未提供创建财政电子票据模板");
    }

    /**
     * 创建财政电子票据模板
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/nontax/createbillcard?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/invoice/FiscalReceipt/api_notaxinvoicecreatecard.html
     * </pre>
     *
     * @param payee   收款方（开票方）全称，显示在财政电子票据详情内
     * @param logoUrl 财政局 LOGO URL
     * @return 财政电子票据模板 card_id
     * @throws IllegalArgumentException 必填参数缺失时抛出
     * @throws WxErrorException 微信接口调用失败
     */
    default BillCardCreateResult createBillCard(String payee, String logoUrl) throws WxErrorException {
        return createBillCard(BillCardCreateRequest.of(payee, logoUrl));
    }

    /**
     * 财政电子票据插入用户卡包
     * 执收单位完成用户插卡授权后，向财政局请求给某一个订单号进行领取财政电子票据，财政局须调用该接口对用户进行开票。
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/nontax/insertbill?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/invoice/FiscalReceipt/api_notaxinvoiceinsert.html
     * </pre>
     *
     * @param request 票据插卡请求参数
     * @return 财政电子票据 code 与用户 openid
     * @throws IllegalArgumentException 必填参数缺失时抛出
     * @throws WxErrorException 微信接口调用失败
     */
    default BillInsertResult insertBill(BillInsertRequest request) throws WxErrorException {
        throw new UnsupportedOperationException("当前服务实现未提供财政电子票据插入用户卡包");
    }

    /**
     * 获取开票平台识别码
     * 开票平台可以通过此接口获得本开票平台的预开票 url，进而获取 s_pappid。
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/card/invoice/seturl?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/invoice/platform/api_setinvoiceurl.html
     * </pre>
     *
     * @return 包含 s_pappid 的开票平台专用授权链接
     * @throws WxErrorException 微信接口调用失败
     */
    default InvoicePlatformUrlResult getInvoiceSetUrl() throws WxErrorException {
        throw new UnsupportedOperationException("当前服务实现未提供获取开票平台识别码");
    }

    /**
     * 上传发票 PDF
     * 商户或开票平台可以通过该接口上传 PDF，同时适用于财政电子票据 PDF 上传。
     * 上传成功后获得的 {@code s_media_id} 有效期为 3 天。
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/card/invoice/platform/setpdf?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/invoice/platform/api_invoiceplatformsetpdf.html
     * </pre>
     *
     * @param pdfFile PDF 文件（需存在、非空且为 .pdf 或 %PDF- 格式）
     * @return 上传结果（包含 s_media_id）
     * @throws IllegalArgumentException 文件不存在、为空或非有效 PDF 文件时抛出
     * @throws WxErrorException 微信接口调用失败
     */
    default InvoicePdfUploadResult uploadInvoicePdf(File pdfFile) throws WxErrorException {
        throw new UnsupportedOperationException("当前服务实现未提供上传发票PDF");
    }

    /**
     * 上传发票 PDF（字节数组）
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/card/invoice/platform/setpdf?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/invoice/platform/api_invoiceplatformsetpdf.html
     * </pre>
     *
     * @param fileName 文件名（例如 invoice.pdf）
     * @param pdfBytes PDF 文件字节内容（需非空且文件名后缀为 .pdf 或内容以 %PDF- 开头）
     * @return 上传结果（包含 s_media_id）
     * @throws IllegalArgumentException 文件名为空、字节数组为空或非有效 PDF 文件时抛出
     * @throws WxErrorException 微信接口调用失败
     */
    default InvoicePdfUploadResult uploadInvoicePdf(String fileName, byte[] pdfBytes) throws WxErrorException {
        throw new UnsupportedOperationException("当前服务实现未提供上传发票PDF");
    }

    /**
     * 查询已上传的 PDF 文件
     * 用于供发票或财政电子票据 PDF 的上传方查询已经上传的 PDF 临时访问链接。
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/card/invoice/platform/getpdf?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/invoice/platform/api_invoiceplatformgetpdf.html
     * </pre>
     *
     * @param sMediaId 发票或票据 PDF 上传返回的 s_media_id
     * @return PDF 下载地址及过期时间
     * @throws IllegalArgumentException sMediaId 为空时抛出
     * @throws WxErrorException 微信接口调用失败
     */
    default InvoicePdfQueryResult getInvoicePdf(String sMediaId) throws WxErrorException {
        throw new UnsupportedOperationException("当前服务实现未提供查询已上传的PDF文件");
    }

    /**
     * 更新发票卡券状态（开票平台）
     * 发票平台或财政电子票据平台在获知发票状态变化（如被冲红、被报销）时，更新用户卡包中卡券状态。
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/card/invoice/platform/updatestatus?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/invoice/platform/api_invoicekpupdatainvoicestatus.html
     * </pre>
     *
     * @param request 状态更新请求参数
     * @throws IllegalArgumentException 必填参数缺失时抛出
     * @throws WxErrorException 微信接口调用失败
     */
    default void updateInvoicePlatformStatus(InvoicePlatformUpdateStatusRequest request) throws WxErrorException {
        throw new UnsupportedOperationException("当前服务实现未提供更新发票卡券状态");
    }

    /**
     * 更新发票卡券状态（开票平台）
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/card/invoice/platform/updatestatus?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/invoice/platform/api_invoicekpupdatainvoicestatus.html
     * </pre>
     *
     * @param cardId          发票 id
     * @param code            发票 code
     * @param reimburseStatus 发票报销状态
     * @throws IllegalArgumentException 必填参数缺失时抛出
     * @throws WxErrorException 微信接口调用失败
     */
    default void updateInvoicePlatformStatus(String cardId, String code, String reimburseStatus) throws WxErrorException {
        updateInvoicePlatformStatus(InvoicePlatformUpdateStatusRequest.builder()
            .cardId(cardId)
            .code(code)
            .reimburseStatus(reimburseStatus)
            .build());
    }

    /**
     * 创建发票卡券模板（开票平台）
     * 通过本接口可以为商户创建一个发票卡券模板，并配置自定义栏位。
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/card/invoice/platform/createcard?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/invoice/platform/api_invoiceplatformcreatecard.html
     * </pre>
     *
     * @param request 发票卡券模板请求参数
     * @return 发票卡券模板编号（card_id）
     * @throws IllegalArgumentException 必填参数缺失时抛出
     * @throws WxErrorException 微信接口调用失败
     */
    default InvoicePlatformCardCreateResult createInvoicePlatformCard(InvoicePlatformCardCreateRequest request)
        throws WxErrorException {
        throw new UnsupportedOperationException("当前服务实现未提供创建发票卡券模板");
    }

    /**
     * 将电子发票卡券插入用户卡包（开票平台）
     * 对用户已经授权过的开票请求，开票平台或自建平台商户可以使用本接口将发票制成发票卡券放入用户微信卡包。
     * 注意：数电发票场景下 {@code billing_code} 与 {@code check_code} 可传入空字符串 {@code ""}。
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/card/invoice/insert?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/invoice/platform/api_insertinvoice.html
     * </pre>
     *
     * @param request 发票插卡请求参数
     * @return 发票 code、用户 openid（及 unionid）
     * @throws IllegalArgumentException 必填参数缺失时抛出
     * @throws WxErrorException 微信接口调用失败
     */
    default InvoicePlatformInsertResult insertInvoice(InvoicePlatformInsertRequest request) throws WxErrorException {
        throw new UnsupportedOperationException("当前服务实现未提供将电子发票卡券插入用户卡包");
    }

    /**
     * 录入抬头到用户微信
     * 本接口用于获取添加存储发票抬头信息的链接，需将返回链接发送给用户确认。
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/card/invoice/biz/getusertitleurl?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/invoice/name/api_invoicebizgetusertitleurl.html
     * </pre>
     *
     * @param request 录入抬头请求参数
     * @return 用户确认链接
     * @throws IllegalArgumentException 参数不合法时抛出
     * @throws WxErrorException 微信接口调用失败
     */
    default InvoiceTitleUrlResult getUserTitleUrl(InvoiceUserTitleUrlRequest request) throws WxErrorException {
        throw new UnsupportedOperationException("当前服务实现未提供录入抬头到用户微信");
    }

    /**
     * 获取商户专属抬头链接
     * 用于获取商户专属二维码链接用于用户选择抬头，需将链接转为二维码展示。
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/card/invoice/biz/getselecttitleurl?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/invoice/name/api_invoicebizgetselecttitleurl.html
     * </pre>
     *
     * @param request 专属抬头链接请求参数（允许传 null 表示空请求体）
     * @return 专属抬头链接
     * @throws WxErrorException 微信接口调用失败
     */
    default InvoiceTitleUrlResult getSelectTitleUrl(InvoiceSelectTitleUrlRequest request) throws WxErrorException {
        throw new UnsupportedOperationException("当前服务实现未提供获取商户专属抬头链接");
    }

    /**
     * 获取商户专属抬头链接
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/card/invoice/biz/getselecttitleurl?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/invoice/name/api_invoicebizgetselecttitleurl.html
     * </pre>
     *
     * @param attach  附加字段，用户提交发票时会发给商户（选填）
     * @param bizName 展示给用户看的商户名称（选填）
     * @return 专属抬头链接
     * @throws WxErrorException 微信接口调用失败
     */
    default InvoiceTitleUrlResult getSelectTitleUrl(String attach, String bizName) throws WxErrorException {
        return getSelectTitleUrl(InvoiceSelectTitleUrlRequest.builder()
            .attach(attach)
            .bizName(bizName)
            .build());
    }

    /**
     * 解析扫描的抬头二维码
     * 商户扫用户微信“我的发票抬头”二维码后，通过调用本接口获取用户抬头信息。
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/card/invoice/scantitle?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/invoice/name/api_invoicescantitle.html
     * </pre>
     *
     * @param scanText 扫码获取的原始数据
     * @return 解析得到的抬头信息
     * @throws IllegalArgumentException scanText 为空时抛出
     * @throws WxErrorException 微信接口调用失败
     */
    default InvoiceScanTitleResult scanTitle(String scanText) throws WxErrorException {
        throw new UnsupportedOperationException("当前服务实现未提供解析扫描的抬头二维码");
    }
}
