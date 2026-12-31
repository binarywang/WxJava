package me.chanjar.weixin.open.api;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaAuditMediaUploadResult;
import cn.binarywang.wx.miniapp.bean.WxMaUploadAuthMaterialResult;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.bean.ma.WxMaPrefetchDomain;
import me.chanjar.weixin.open.bean.ma.WxMaScheme;
import me.chanjar.weixin.open.bean.ma.WxOpenMaAppealMaterial;
import me.chanjar.weixin.open.bean.ma.WxOpenMaFetchSource;
import me.chanjar.weixin.open.bean.message.WxOpenMaSubmitAuditMessage;
import me.chanjar.weixin.open.bean.message.WxOpenMaVerifyBetaWeappMessage;
import me.chanjar.weixin.open.bean.result.*;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * <a href="https://open.weixin.qq.com/cgi-bin/showdocument?action=dir_list&t=resource/res_list&verify=1&id=open1489144594_DhNoV&token=&lang=zh_CN">微信开放平台代小程序实现服务能力</a>
 *
 * @author yqx
 * created on  2018 /9/12
 */
public interface WxOpenMaService extends WxMaService {
  /**
   * 设置小程序服务器域名.
   *
   * <pre>
   *     授权给第三方的小程序，其服务器域名只可以为第三方的服务器，当小程序通过第三方发布代码上线后，小程序原先自己配置的服务器域名将被删除，
   *     只保留第三方平台的域名，所以第三方平台在代替小程序发布代码之前，需要调用接口为小程序添加第三方自身的域名。
   *     提示：需要先将域名登记到第三方平台的小程序服务器域名中，才可以调用接口进行配置
   * </pre>
   */
  String API_MODIFY_DOMAIN = "https://api.weixin.qq.com/wxa/modify_domain";

  /**
   * 快速配置小程序服务器域名
   */
  String API_MODIFY_DOMAIN_DIRECTLY = "https://api.weixin.qq.com/wxa/modify_domain_directly";

  /**
   * 设置小程序业务域名（仅供第三方代小程序调用）
   * <pre>
   *     授权给第三方的小程序，其业务域名只可以为第三方的服务器，当小程序通过第三方发布代码上线后，小程序原先自己配置的业务域名将被删除，
   *     只保留第三方平台的域名，所以第三方平台在代替小程序发布代码之前，需要调用接口为小程序添加业务域名。
   * 提示：
   * 1、需要先将域名登记到第三方平台的小程序业务域名中，才可以调用接口进行配置。
   * 2、为授权的小程序配置域名时支持配置子域名，例如第三方登记的业务域名如为qq.com，则可以直接将qq.com及其子域名（如xxx.qq.com）也配置到授权的小程序中。
   * </pre>
   */
  String API_SET_WEBVIEW_DOMAIN = "https://api.weixin.qq.com/wxa/setwebviewdomain";

  /**
   * 快速配置小程序业务域名
   */
  String API_SET_WEBVIEW_DOMAIN_DIRECTLY = "https://api.weixin.qq.com/wxa/setwebviewdomain_directly";

  /**
   * 获取业务域名校验文件（仅供第三方代小程序调用）
   */
  String API_GET_WEBVIEW_DOMAIN_CONFIRM_FILE = "https://api.weixin.qq.com/wxa/get_webviewdomain_confirmfile";

  /**
   * 获取帐号基本信息
   * <pre>
   * GET请求
   * 注意：需要使用1.3环节获取到的新创建小程序appid及authorization_code换取authorizer_refresh_token进而得到authorizer_access_token。
   * </pre>
   */
  String API_GET_ACCOUNT_BASICINFO = "https://api.weixin.qq.com/cgi-bin/account/getaccountbasicinfo";

  /**
   * 绑定微信用户为小程序体验者
   */
  String API_BIND_TESTER = "https://api.weixin.qq.com/wxa/bind_tester";


  /**
   * 解除绑定微信用户为小程序体验者
   */
  String API_UNBIND_TESTER = "https://api.weixin.qq.com/wxa/unbind_tester";


  /**
   * 获取体验者列表
   */
  String API_GET_TESTERLIST = "https://api.weixin.qq.com/wxa/memberauth";

  /**
   * 以下接口基础信息设置
   * <p>
   * <a href="https://open.weixin.qq.com/cgi-bin/showdocument?action=dir_list&t=resource/res_list&verify=1&id=21517799059ZSEMr&token=6f965b5daf30a98a6bbd2a386faea5c934e929bf&lang=zh_CN">...</a>
   * </p>
   * 1. 设置小程序隐私设置（是否可被搜索）
   */
  String API_CHANGE_WXA_SEARCH_STATUS = "https://api.weixin.qq.com/wxa/changewxasearchstatus";

  /**
   * 2. 查询小程序当前隐私设置（是否可被搜索）
   */
  String API_GET_WXA_SEARCH_STATUS = "https://api.weixin.qq.com/wxa/getwxasearchstatus";

  /**
   * 3.1. 获取展示的公众号信息
   */
  String API_GET_SHOW_WXA_ITEM = "https://api.weixin.qq.com/wxa/getshowwxaitem";

  /**
   * 3.2 设置展示的公众号
   */
  String API_UPDATE_SHOW_WXA_ITEM = "https://api.weixin.qq.com/wxa/updateshowwxaitem";


  /**
   * 以下接口为三方平台代小程序实现的代码管理功能
   * <p>
   * <a href="https://open.weixin.qq.com/cgi-bin/showdocument?action=dir_list&t=resource/res_list&verify=1&id=open1489140610_Uavc4&token=fe774228c66725425675810097f9e48d0737a4bf&lang=zh_CN">...</a>
   * </p>
   * 1. 为授权的小程序帐号上传小程序代码
   */
  String API_CODE_COMMIT = "https://api.weixin.qq.com/wxa/commit";

  /**
   * 2. 获取体验小程序的体验二维码
   */
  String API_TEST_QRCODE = "https://api.weixin.qq.com/wxa/get_qrcode";

  /**
   * 3. 试用小程序快速认证
   */
  String API_VERIFY_BETA_WEAPP = "https://api.weixin.qq.com/wxa/verifybetaweapp";

  /**
   * 3.1 修改试用小程序名称
   */
  String API_SET_BETA_WEAPP_NICKNAME = "https://api.weixin.qq.com/wxa/setbetaweappnickname";

  /**
   * 4. 获取授权小程序帐号的可选类目
   */
  String API_GET_CATEGORY = "https://api.weixin.qq.com/wxa/get_category";

  /**
   * 5. 获取小程序的第三方提交代码的页面配置（仅供第三方开发者代小程序调用）
   */
  String API_GET_PAGE = "https://api.weixin.qq.com/wxa/get_page";

  /**
   * 6. 将第三方提交的代码包提交审核（仅供第三方开发者代小程序调用）
   */
  String API_SUBMIT_AUDIT = "https://api.weixin.qq.com/wxa/submit_audit";

  /**
   * 7. 查询某个指定版本的审核状态（仅供第三方代小程序调用）
   */
  String API_GET_AUDIT_STATUS = "https://api.weixin.qq.com/wxa/get_auditstatus";

  /**
   * 8. 查询最新一次提交的审核状态（仅供第三方代小程序调用）
   */
  String API_GET_LATEST_AUDIT_STATUS = "https://api.weixin.qq.com/wxa/get_latest_auditstatus";

  /**
   * 9. 发布已通过审核的小程序（仅供第三方代小程序调用）
   */
  String API_RELEASE = "https://api.weixin.qq.com/wxa/release";

  /**
   * 10.1 修改小程序线上代码的可见状态（仅供第三方代小程序调用)
   */
  String API_CHANGE_VISITSTATUS = "https://api.weixin.qq.com/wxa/change_visitstatus";

  /**
   * 10.2 查询小程序线上代码的可见状态（仅供第三方代小程序调用)
   */
  String API_GET_VISITSTATUS = "https://api.weixin.qq.com/wxa/getvisitstatus";

  /**
   * 11.小程序版本回退（仅供第三方代小程序调用）
   */
  String API_REVERT_CODE_RELEASE = "https://api.weixin.qq.com/wxa/revertcoderelease";

  /**
   * 12.查询当前设置的最低基础库版本及各版本用户占比 （仅供第三方代小程序调用）
   */
  String API_GET_WEAPP_SUPPORT_VERSION = "https://api.weixin.qq.com/cgi-bin/wxopen/getweappsupportversion";

  /**
   * 13.设置最低基础库版本（仅供第三方代小程序调用）
   */
  String API_SET_WEAPP_SUPPORT_VERSION = "https://api.weixin.qq.com/cgi-bin/wxopen/setweappsupportversion";

  /**
   * 14.设置小程序“扫普通链接二维码打开小程序”能力
   * <p>
   * <a href="https://mp.weixin.qq.com/debug/wxadoc/introduction/qrcode.html">...</a>
   * 14.1 增加或修改二维码规则
   */
  String API_QRCODE_JUMP_ADD = "https://api.weixin.qq.com/cgi-bin/wxopen/qrcodejumpadd";

  /**
   * 14.2 获取已设置的二维码规则
   */
  String API_QRCODE_JUMP_GET = "https://api.weixin.qq.com/cgi-bin/wxopen/qrcodejumpget";

  /**
   * 14.3 获取校验文件名称及内容
   */
  String API_QRCODE_JUMP_DOWNLOAD = "https://api.weixin.qq.com/cgi-bin/wxopen/qrcodejumpdownload";

  /**
   * 14.4 删除已设置的二维码规则
   */
  String API_QRCODE_JUMP_DELETE = "https://api.weixin.qq.com/cgi-bin/wxopen/qrcodejumpdelete";

  /**
   * 14.5 发布已设置的二维码规则
   */
  String API_QRCODE_JUMP_PUBLISH = "https://api.weixin.qq.com/cgi-bin/wxopen/qrcodejumppublish";

  /**
   * 15.小程序审核撤回
   * <p>
   * 单个帐号每天审核撤回次数最多不超过1次，一个月不超过10次。
   * </p>
   */
  String API_UNDO_CODE_AUDIT = "https://api.weixin.qq.com/wxa/undocodeaudit";

  /**
   * 16.1 小程序分阶段发布-分阶段发布接口
   */
  String API_GRAY_RELEASE = "https://api.weixin.qq.com/wxa/grayrelease";

  /**
   * 16.2 小程序分阶段发布-取消分阶段发布
   */
  String API_REVERT_GRAY_RELEASE = "https://api.weixin.qq.com/wxa/revertgrayrelease";

  /**
   * 16.3 小程序分阶段发布-查询当前分阶段发布详情
   */
  String API_GET_GRAY_RELEASE_PLAN = "https://api.weixin.qq.com/wxa/getgrayreleaseplan";

  /**
   * 17 获取隐私接口检测结果
   */
  String API_GET_CODE_PRIVACY_INFO = "https://api.weixin.qq.com/wxa/security/get_code_privacy_info";


  /**
   * 查询服务商的当月提审限额和加急次数（Quota）
   */
  String API_QUERY_QUOTA = "https://api.weixin.qq.com/wxa/queryquota";

  /**
   * 加急审核申请
   */
  String API_SPEED_AUDIT = "https://api.weixin.qq.com/wxa/speedupaudit";


  /**
   * 获取小程序scheme码
   */
  String API_GENERATE_SCHEME = "https://api.weixin.qq.com/wxa/generatescheme";


  /**
   * 通过此接口开通自定义版交易组件，将同步返回接入结果，不再有异步事件回调。
   */
  String API_REGISTER_SHOP_COMPONENT = "https://api.weixin.qq.com/shop/register/apply";

  /**
   * 小程序审核 提审素材上传接口
   */
  String API_AUDIT_UPLOAD_MEDIA = "https://api.weixin.qq.com/wxa/uploadmedia";


  /**
   * 小程序管理-查询小程序版本信息
   */
  String API_GET_VERSION_INFO = "https://api.weixin.qq.com/wxa/getversioninfo";

  /**
   * 设置DNS预解析域名
   */
  String API_WX_SET_PREFETCH_DOMAIN = "https://api.weixin.qq.com/wxa/set_prefetchdnsdomain";

  /**
   * 获取DNS预解析域名
   */
  String API_GET_PREFETCH_DOMAIN = "https://api.weixin.qq.com/wxa/get_prefetchdnsdomain";

  /**
   * 申请开通直播
   */
  String API_WX_APPLY_LIVE_INFO = "https://api.weixin.qq.com/wxa/business/applyliveinfo";

  /**
   * 小程序认证上传补充材料
   */
  String API_UPLOAD_AUTH_MATERIAL = "https://api.weixin.qq.com/wxa/sec/uploadauthmaterial";

  /**
   * 获得小程序的域名配置信息
   *
   * @return the domain
   * @throws WxErrorException the wx error exception
   */
  WxOpenMaDomainResult getDomain() throws WxErrorException;

  /**
   * 修改域名
   * <a href="https://developers.weixin.qq.com/doc/oplatform/Third-party_Platforms/2.0/api/Mini_Program_Basic_Info/Server_Address_Configuration.html">文档地址</a>
   *
   * @param action           add添加, delete删除, set覆盖, get获取
   * @param requestDomains   request 合法域名；当 action 是 get 时不需要此字段
   * @param wsRequestDomains socket 合法域名；当 action 是 get 时不需要此字段
   * @param uploadDomains    uploadFile 合法域名；当 action 是 get 时不需要此字段
   * @param downloadDomains  downloadFile 合法域名；当 action 是 get 时不需要此字段
   * @param tcpDomains       tcp 合法域名；当 action 是 get 时不需要此字段
   * @param udpDomains       udp 合法域名；当 action 是 get 时不需要此字段
   * @return the wx open ma domain result
   * @throws WxErrorException the wx error exception
   */
  WxOpenMaDomainResult modifyDomain(String action, List<String> requestDomains, List<String> wsRequestDomains,
                                    List<String> uploadDomains, List<String> downloadDomains,
                                    List<String> udpDomains, List<String> tcpDomains) throws WxErrorException;

  /**
   * 快速配置小程序服务器域名
   * <a href="https://developers.weixin.qq.com/doc/oplatform/Third-party_Platforms/2.0/api/Mini_Program_Basic_Info/modify_domain_directly.html">文档地址</a>
   *
   * @param action           add添加, delete删除, set覆盖, get获取
   * @param requestDomains   request 合法域名；当 action 是 get 时不需要此字段
   * @param wsRequestDomains socket 合法域名；当 action 是 get 时不需要此字段
   * @param uploadDomains    uploadFile 合法域名；当 action 是 get 时不需要此字段
   * @param downloadDomains  downloadFile 合法域名；当 action 是 get 时不需要此字段
   * @param tcpDomains       tcp 合法域名；当 action 是 get 时不需要此字段
   * @param udpDomains       udp 合法域名；当 action 是 get 时不需要此字段
   * @return the wx open ma domain result
   * @throws WxErrorException the wx error exception
   */
  WxOpenMaDomainResult modifyDomainDirectly(String action, List<String> requestDomains, List<String> wsRequestDomains,
                                            List<String> uploadDomains, List<String> downloadDomains,
                                            List<String> udpDomains, List<String> tcpDomains) throws WxErrorException;

  /**
   * 获取小程序的业务域名
   *
   * @return 直接返回字符串 web view domain
   * @throws WxErrorException the wx error exception
   */
  String getWebViewDomain() throws WxErrorException;

  /**
   * 获取小程序的业务域名
   *
   * @return web view domain info
   * @throws WxErrorException the wx error exception
   */
  WxOpenMaWebDomainResult getWebViewDomainInfo() throws WxErrorException;

  /**
   * 设置小程序的业务域名
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/domain-management/api_modifyjumpdomain.html">文档地址</a>
   *
   * @param action     add添加, delete删除, set覆盖, get获取；传 null 则默认将第三方平台登记的业务域名全部添加
   * @param domainList the domain list
   * @return 直接返回字符串 web view domain
   * @throws WxErrorException the wx error exception
   */
  String setWebViewDomain(String action, List<String> domainList) throws WxErrorException;

  /**
   * 设置小程序的业务域名
   *
   * @param action     add添加, delete删除, set覆盖
   * @param domainList the domain list
   * @return web view domain info
   * @throws WxErrorException the wx error exception
   */
  WxOpenMaWebDomainResult setWebViewDomainInfo(String action, List<String> domainList) throws WxErrorException;

  /**
   * 快速配置小程序业务域名
   * <a href="https://developers.weixin.qq.com/doc/oplatform/Third-party_Platforms/2.0/api/Mini_Program_Basic_Info/setwebviewdomain_directly.html">文档地址</a>
   *
   * @param action     add添加, delete删除, set覆盖, get获取
   * @param domainList the domain list
   * @return 直接返回字符串
   * @throws WxErrorException the wx error exception
   */
  String setWebViewDomainDirectly(String action, List<String> domainList) throws WxErrorException;

  /**
   * 快速配置小程序业务域名
   * <a href="https://developers.weixin.qq.com/doc/oplatform/Third-party_Platforms/2.0/api/Mini_Program_Basic_Info/setwebviewdomain_directly.html">文档地址</a>
   *
   * @param action     add添加, delete删除, set覆盖, get获取
   * @param domainList the domain list
   * @return web view domain info
   * @throws WxErrorException the wx error exception
   */
  WxOpenMaWebDomainResult setWebViewDomainDirectlyInfo(String action, List<String> domainList) throws WxErrorException;

  /**
   * 获取业务域名校验文件
   *
   * @return 业务域名校验文件信息
   * @throws WxErrorException 操作失败时抛出，具体错误码请看文档
   */
  WxOpenMaDomainConfirmFileResult getWebviewDomainConfirmFile() throws WxErrorException;

  /**
   * 获取小程序的信息
   *
   * @return the account basic info
   * @throws WxErrorException the wx error exception
   */
  String getAccountBasicInfo() throws WxErrorException;

  /**
   * 绑定小程序体验者
   *
   * @param wechatId 体验者微信号（不是openid）
   * @return wx open ma bind tester result
   * @throws WxErrorException the wx error exception
   */
  WxOpenMaBindTesterResult bindTester(String wechatId) throws WxErrorException;

  /**
   * 解除绑定小程序体验者
   *
   * @param wechatId 体验者微信号（不是openid）
   * @return the wx open result
   * @throws WxErrorException the wx error exception
   */
  WxOpenResult unbindTester(String wechatId) throws WxErrorException;

  /**
   * 解除绑定小程序体验者，其他平台绑定的体验者无法获取到wechatid，可用此方法解绑，详见文档
   * https://developers.weixin.qq.com/doc/oplatform/Third-party_Platforms/Mini_Programs/unbind_tester.html
   *
   * @param userStr 人员对应的唯一字符串， 可通过获取已绑定的体验者列表获取人员对应的字符串
   * @return the wx open result
   * @throws WxErrorException the wx error exception
   */
  WxOpenResult unbindTesterByUserStr(String userStr) throws WxErrorException;

  /**
   * 获得体验者列表
   *
   * @return the tester list
   * @throws WxErrorException the wx error exception
   */
  WxOpenMaTesterListResult getTesterList() throws WxErrorException;

  /**
   * 设置小程序隐私设置（是否可被搜索）
   *
   * @param status 1表示不可搜索，0表示可搜索
   * @return the wx open result
   * @throws WxErrorException the wx error exception
   */
  WxOpenResult changeWxaSearchStatus(Integer status) throws WxErrorException;

  /**
   * 2. 查询小程序当前隐私设置（是否可被搜索）
   *
   * @return the wxa search status
   * @throws WxErrorException the wx error exception
   */
  WxOpenMaSearchStatusResult getWxaSearchStatus() throws WxErrorException;

  /**
   * 3.1 获取展示的公众号信息
   *
   * @return the show wxa item
   * @throws WxErrorException the wx error exception
   */
  WxOpenMaShowItemResult getShowWxaItem() throws WxErrorException;

  /**
   * 3.2 设置展示的公众号
   *
   * @param flag    0 关闭，1 开启
   * @param mpAppId 如果开启，需要传新的公众号appid
   * @return the wx open result
   * @throws WxErrorException the wx error exception
   */
  WxOpenResult updateShowWxaItem(Integer flag, String mpAppId) throws WxErrorException;

  /**
   * 1、为授权的小程序帐号上传小程序代码
   *
   * @param templateId    代码模板ID
   * @param userVersion   用户定义版本
   * @param userDesc      用户定义版本描述
   * @param extJsonObject 为了方便第三方平台的开发者引入 extAppid 的开发调试工作，引入ext.json配置文件概念，该参数则是用于控制ext.json配置文件的内容。
   *                      如果是普通模板可以使用 WxMaOpenCommitExtInfo 类构造参数，
   *                      如果是标准模板可支持的参数为：{"extAppid":'', "ext": {}, "window": {}} 所以可以使用 WxMaOpenCommitStandardExt 构造参数
   * @return the wx open result
   * @throws WxErrorException the wx error exception
   * @see me.chanjar.weixin.open.bean.ma.WxMaOpenCommitStandardExt
   * @see me.chanjar.weixin.open.bean.ma.WxMaOpenCommitExtInfo
   */
  WxOpenResult codeCommit(Long templateId, String userVersion, String userDesc, Object extJsonObject) throws WxErrorException;

  /**
   * 获取体验小程序的体验二维码
   *
   * @param pagePath the page path
   * @param params   the params
   * @return the test qrcode
   * @throws WxErrorException the wx error exception
   */
  File getTestQrcode(String pagePath, Map<String, String> params) throws WxErrorException;

  /**
   * 试用小程序快速认证
   *
   * @param verifyBetaWeappMessage the verify mini program message
   * @return the wx open result
   * @throws WxErrorException the wx error exception
   */
  WxOpenResult verifyBetaWeapp(WxOpenMaVerifyBetaWeappMessage verifyBetaWeappMessage) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/register-management/fast-regist-beta/api_verfifybetaminiprogram.html">试用小程序快速转正（返回认证链接）</a>.
   *
   * @param verifyBetaWeappMessage 企业法人认证信息（支持设置 {@code newVersion=true}）
   * @return 包含 {@code authorized_url} 的转正结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenMaVerifyBetaWeappResult verifyBetaWeappInfo(WxOpenMaVerifyBetaWeappMessage verifyBetaWeappMessage)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持新版试用小程序快速转正");
  }

  /**
   * 设置小程序昵称
   *
   * @param name 小程序名称，昵称半自动设定，强制后缀“的体验小程序”。且该参数会进行关键字检查，如果命中品牌关键字则会报错。
   *             如遇到品牌大客户要用试用小程序，建议用户先换个名字，认证后再修改成品牌名
   * @return the wx open result
   * @throws WxErrorException the wx error exception
   */
  WxOpenResult setBetaWeappNickName(String name) throws WxErrorException;

  /**
   * 获取授权小程序帐号的可选类目
   * <p>
   * 注意：该接口可获取已设置的二级类目及用于代码审核的可选三级类目。
   * </p>
   *
   * @return the category list
   * @throws WxErrorException the wx error exception
   */
  WxOpenMaCategoryListResult getCategoryList() throws WxErrorException;

  /**
   * 获取小程序的第三方提交代码的页面配置（仅供第三方开发者代小程序调用）
   *
   * @return page list
   * @throws WxErrorException the wx error exception
   */
  WxOpenMaPageListResult getPageList() throws WxErrorException;

  /**
   * 将第三方提交的代码包提交审核（仅供第三方开发者代小程序调用）
   * <p>
   * <b>重要提示：审核额度限制</b>
   * </p>
   * <ul>
   *   <li>每个第三方平台账号每月有审核额度限制（默认20次，可通过 {@link #queryQuota()} 查询）</li>
   *   <li>每次调用 submitAudit 提交一个小程序审核时，会消耗1个审核额度</li>
   *   <li>建议在提交审核前，先调用 {@link #queryQuota()} 检查剩余额度</li>
   *   <li>如需增加额度，请联系微信开放平台客服</li>
   * </ul>
   * <p>
   * <b>最佳实践：</b>
   * </p>
   * <pre>{@code
   * // 1. 先查询剩余额度
   * WxOpenMaQueryQuotaResult quota = wxOpenMaService.queryQuota();
   * if (quota.getRest() <= 0) {
   *   throw new RuntimeException("审核额度不足，剩余：" + quota.getRest());
   * }
   *
   * // 2. 提交审核
   * WxOpenMaSubmitAuditMessage message = new WxOpenMaSubmitAuditMessage();
   * message.setItemList(itemList);
   * WxOpenMaSubmitAuditResult result = wxOpenMaService.submitAudit(message);
   * }</pre>
   *
   * @param submitAuditMessage the submit audit message
   * @return the wx open ma submit audit result
   * @throws WxErrorException the wx error exception
   * @see #queryQuota() 查询审核额度
   * @see #speedAudit(Long) 加急审核
   */
  WxOpenMaSubmitAuditResult submitAudit(WxOpenMaSubmitAuditMessage submitAuditMessage) throws WxErrorException;

  /**
   * 查询某个指定版本的审核状态（仅供第三方代小程序调用）
   *
   * @param auditId the auditid
   * @return the audit status
   * @throws WxErrorException the wx error exception
   */
  WxOpenMaQueryAuditResult getAuditStatus(Long auditId) throws WxErrorException;

  /**
   * 8. 查询最新一次提交的审核状态（仅供第三方代小程序调用）
   *
   * @return 。
   * @throws WxErrorException 。
   */
  WxOpenMaQueryAuditResult getLatestAuditStatus() throws WxErrorException;

  /**
   * 9. 发布已通过审核的小程序（仅供第三方代小程序调用）
   * <p>
   * 请填写空的数据包，POST的json数据包为空即可。
   * </p>
   *
   * @return 。
   * @throws WxErrorException 。
   */
  WxOpenResult releaseAudited() throws WxErrorException;

  /**
   * 10.1 修改小程序线上代码的可见状态（仅供第三方代小程序调用）
   *
   * @param action the action
   * @return the wx open result
   * @throws WxErrorException the wx error exception
   */
  WxOpenResult changeVisitStatus(String action) throws WxErrorException;

  /**
   * 10.2 查询小程序服务状态（仅供第三方代小程序调用）
   *
   * @return 小程序服务状态
   * @throws WxErrorException 查询失败时返回，具体错误码请看此接口的注释文档
   */
  WxOpenMaVisitStatusResult getVisitStatus() throws WxErrorException;

  /**
   * 11. 小程序版本回退（仅供第三方代小程序调用）
   *
   * @return 。
   * @throws WxErrorException 。
   */
  WxOpenResult revertCodeRelease() throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/code-management/api_revertcoderelease.html">小程序版本回退到指定版本（仅供第三方代小程序调用）</a>.
   *
   * @param appVersion 指定回滚的小程序版本号（可通过 {@link #getHistoryVersion()} 获取）；传 null 时默认回滚到上一个版本
   * @return 操作结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenResult revertCodeRelease(Integer appVersion) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持指定版本回退");
  }

  /**
   * 获取可回退的小程序版本
   * 调用本接口可以获取可回退的小程序版本（最多保存最近发布或回退的5个版本
   * 文档地址: https://developers.weixin.qq.com/doc/oplatform/Third-party_Platforms/2.0/api/code/get_history_version.html
   *
   * @return 历史版本信息
   * @throws WxErrorException 如果调用微信接口失败抛出此异常
   */
  WxOpenMaHistoryVersionResult getHistoryVersion() throws WxErrorException;

  /**
   * 15. 小程序审核撤回
   * <p>
   * 单个帐号每天审核撤回次数最多不超过 5 次（每天 0 点重置），一个月不超过 10 次。
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/code-management/api_undoaudit.html">官方文档</a>
   * </p>
   *
   * @return 。
   * @throws WxErrorException 。
   */
  WxOpenResult undoCodeAudit() throws WxErrorException;

  /**
   * 12. 查询当前设置的最低基础库版本及各版本用户占比 （仅供第三方代小程序调用）
   *
   * @return 。
   * @throws WxErrorException 。
   */
  String getSupportVersion() throws WxErrorException;

  /**
   * 12. 查询当前设置的最低基础库版本及各版本用户占比 （仅供第三方代小程序调用）
   *
   * @return . support version info
   * @throws WxErrorException .
   */
  WxOpenMaWeappSupportVersionResult getSupportVersionInfo() throws WxErrorException;

  /**
   * 设置最低基础库版本（仅供第三方代小程序调用）
   *
   * @param version the version
   * @return the support version
   * @throws WxErrorException the wx error exception
   */
  String setSupportVersion(String version) throws WxErrorException;

  /**
   * 13. 设置最低基础库版本（仅供第三方代小程序调用）
   *
   * @param version the version
   * @return support version info
   * @throws WxErrorException the wx error exception
   */
  WxOpenResult setSupportVersionInfo(String version) throws WxErrorException;

  /**
   * 按百分比发起分阶段发布。仅按成员发布请使用带成员选项的重载。
   *
   * @param grayPercentage 灰度百分比，1 到 100 的整数
   * @return 发布结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxOpenResult grayRelease(Integer grayPercentage) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/code-management/api_grayrelease.html">分阶段发布</a>。
   * 灰度百分比为 0 时需至少启用一个成员选项。传 null 的选项不发送。
   *
   * @param grayPercentage 灰度百分比，0 到 100 的整数
   * @param supportDebuggerFirst 是否优先向项目成员发布
   * @param supportExperiencerFirst 是否优先向体验成员发布
   * @return 发布结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenResult grayRelease(Integer grayPercentage, Boolean supportDebuggerFirst,
                                  Boolean supportExperiencerFirst) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持按成员分阶段发布");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/code-management/api_revertgrayrelease.html">取消分阶段发布</a>。
   *
   * @return 取消结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxOpenResult revertGrayRelease() throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/code-management/api_getgrayreleaseplan.html">查询分阶段发布详情</a>。
   *
   * @return 发布进度、灰度百分比及成员选项
   * @throws WxErrorException 微信接口调用失败
   */
  WxOpenMaGrayReleasePlanResult getGrayReleasePlan() throws WxErrorException;

  /**
   * 17. 获取隐私接口检测结果
   * https://developers.weixin.qq.com/doc/oplatform/openApi/OpenApiDoc/miniprogram-management/code-management/getCodePrivacyInfo.html
   *
   * @return {@link WxOpenMaGetCodePrivacyInfoResult }
   * @throws WxErrorException wx错误异常
   * @author Yuan
   */
  WxOpenMaGetCodePrivacyInfoResult getCodePrivacyInfo() throws WxErrorException;

  /**
   * 查询服务商的当月提交审核限额和加急次数（Quota）
   * <p>
   * 文档地址：
   * <a href="https://developers.weixin.qq.com/doc/oplatform/Third-party_Platforms/Mini_Programs/code/query_quota.html">查询额度</a>
   * </p>
   * <p>
   * <b>返回字段说明：</b>
   * </p>
   * <ul>
   *   <li>rest: 当月剩余提交审核次数</li>
   *   <li>limit: 当月提交审核额度上限（默认20次）</li>
   *   <li>speedup_rest: 剩余加急次数</li>
   *   <li>speedup_limit: 加急额度上限</li>
   * </ul>
   * <p>
   * <b>重要说明：</b>
   * </p>
   * <ul>
   *   <li>每个第三方平台账号每月初会重置审核额度</li>
   *   <li>每次调用 {@link #submitAudit} 提交审核会消耗1个额度</li>
   *   <li>审核撤回不会返还额度</li>
   *   <li>建议在批量提交审核前，先调用此接口检查额度是否充足</li>
   * </ul>
   * <p>
   * <b>使用示例：</b>
   * </p>
   * <pre>{@code
   * WxOpenMaQueryQuotaResult quota = wxOpenMaService.queryQuota();
   * System.out.println("剩余审核次数：" + quota.getRest());
   * System.out.println("审核额度上限：" + quota.getLimit());
   * System.out.println("剩余加急次数：" + quota.getSpeedupRest());
   * }</pre>
   *
   * @return 审核额度信息
   * @throws WxErrorException 调用微信接口失败时抛出
   * @see #submitAudit(WxOpenMaSubmitAuditMessage) 提交审核
   * @see #speedAudit(Long) 加急审核
   */
  WxOpenMaQueryQuotaResult queryQuota() throws WxErrorException;

  /**
   * 加急审核申请
   * 有加急次数的第三方可以通过该接口，对已经提审的小程序进行加急操作，加急后的小程序预计2-12小时内审完。
   *
   * @param auditId the auditid
   * @return the boolean
   * @throws WxErrorException the wx error exception
   */
  Boolean speedAudit(Long auditId) throws WxErrorException;

  /**
   * (1)增加或修改二维码规则
   *
   * @param wxQrcodeJumpRule the wx qrcode jump rule
   * @return the wx open result
   * @throws WxErrorException the wx error exception
   */
  WxOpenResult addQrcodeJump(WxQrcodeJumpRule wxQrcodeJumpRule) throws WxErrorException;

  /**
   * (2)获取已设置的二维码规则
   *
   * @return the qrcode jump
   * @throws WxErrorException the wx error exception
   */
  WxGetQrcodeJumpResult getQrcodeJump() throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/jumpqrcode-config/api_qrcodejumpget.html">获取已设置的二维码规则（支持扫服务号二维码打开小程序参数）</a>.
   *
   * @param appId      小程序的 appid（获取“扫服务号二维码打开小程序”规则时必填）
   * @param getType    查询类型：0 最近新增 10000 条，1 按 prefix 查询，2 分页查询
   * @param prefixList 前缀列表（getType=1 时必传，最多 200 个）
   * @param pageNum    页码（getType=2 时必传，从 1 开始）
   * @param pageSize   每页数量（getType=2 时必传，最大 200）
   * @return 已设置的二维码规则信息
   * @throws WxErrorException 微信接口调用失败
   */
  default WxGetQrcodeJumpResult getQrcodeJump(String appId, Integer getType, List<String> prefixList,
                                              Integer pageNum, Integer pageSize) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持带查询条件的二维码规则获取");
  }

  /**
   * (3)获取校验文件名称及内容
   *
   * @return the wx downlooad qrcode jump result
   * @throws WxErrorException the wx error exception
   */
  WxDownlooadQrcodeJumpResult downloadQrcodeJump() throws WxErrorException;

  /**
   * (4)删除已设置的二维码规则
   *
   * @param prefix the prefix
   * @return the wx open result
   * @throws WxErrorException the wx error exception
   */
  WxOpenResult deleteQrcodeJump(String prefix) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/jumpqrcode-config/api_qrcodejumpdelete.html">删除已设置的二维码规则（支持服务号规则传 appid）</a>.
   *
   * @param prefix 二维码规则
   * @param appId  小程序 appid（删除“扫服务号二维码打开小程序”规则时必传）
   * @return 操作结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenResult deleteQrcodeJump(String prefix, String appId) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持指定 appId 删除二维码规则");
  }

  /**
   * (5)发布已设置的二维码规则
   *
   * @param prefix the prefix
   * @return the wx open result
   * @throws WxErrorException the wx error exception
   */
  WxOpenResult publishQrcodeJump(String prefix) throws WxErrorException;

  WxMaScheme generateMaScheme(String jumpWxaPath, String jumpWxaQuery, Boolean isExpire, Long expireTime) throws WxErrorException;

  /**
   * 为小程序开通小商店组件
   *
   * @return
   */
  WxOpenResult registerShopComponent() throws WxErrorException;

  /**
   * 小程序基础信息服务  (小程序名称、头像、描述、类目等信息设置)
   *
   * @return 小程序基础信息服务
   */
  WxOpenMaBasicService getBasicService();

  /**
   * 小程序认证（年审）服务
   *
   * @return 小程序认证（年审）服务
   */
  WxOpenMaAuthService getAuthService();

  /**
   * 小程序备案服务
   *
   * @return 小程序备案服务
   */
  WxOpenMaIcpService getIcpService();

  /**
   * 小程序认证及备案服务
   *
   * @return 小程序认证及备案服务
   */
  WxOpenMaAuthAndIcpService getAuthAndIcpService();

  /**
   * 小程序用户隐私保护指引服务
   *
   * @return 小程序用户隐私保护指引服务
   */
  WxOpenMaPrivacyService getPrivacyService();

  /**
   * 半屏小程序服务
   *
   * @return {@link WxOpenMaEmbeddedService }
   * @author Yuan
   * @date 2024-12-04 18:42:21
   */
  WxOpenMaEmbeddedService getEmbeddedService();

  /**
   * 购物订单
   *
   * @return 购物订单服务
   */
  WxOpenMaShoppingOrdersService getShoppingOrdersService();

  /**
   * 代授权小程序云开发服务.
   *
   * @return 云开发服务
   */
  default WxOpenMaTcbService getTcbService() {
    throw new UnsupportedOperationException("当前服务实现不支持代授权小程序云开发服务");
  }

  /**
   * 小程序审核 提审素材上传接口
   *
   * @return 结果
   */
  WxMaAuditMediaUploadResult uploadMedia(File file) throws WxErrorException;

  /**
   * 查询小程序版本信息
   *
   * @return the wx open result
   * @throws WxErrorException the wx error exception
   */
  WxOpenVersioninfoResult getVersionInfo() throws WxErrorException;

  /**
   * 设置DNS预解析域名
   *
   * @param domain 预解析域名列表
   * @return {@link WxOpenResult}
   * @throws WxErrorException the wx error exception
   */
  WxOpenResult setPrefetchDomain(WxMaPrefetchDomain domain) throws WxErrorException;

  /**
   * 获取DNS预解析域名
   *
   * @return {@link WxOpenMaPrefetchDomainResult}
   * @throws WxErrorException he wx error exception
   */
  WxOpenMaPrefetchDomainResult getPrefetchDomain() throws WxErrorException;

  /**
   * 申请开通直播
   * 文档地址：
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/OpenApiDoc/miniprogram-management/live-player/applyLivelnfo.html">https://developers.weixin.qq.com/doc/oplatform/openApi/OpenApiDoc/miniprogram-management/live-player/applyLivelnfo.html</a>
   *
   * @return {@link WxOpenMaApplyLiveInfoResult}
   * @throws WxErrorException the wx error exception
   */
  WxOpenMaApplyLiveInfoResult applyLiveInfo() throws WxErrorException;

  /**
   * 小程序认证上传补充材料
   *
   * @return 结果
   * @see #getAuthService() 应使用此处方法处理小程序认证相关业务
   */
  @Deprecated
  WxMaUploadAuthMaterialResult uploadAuthMaterial(File file) throws WxErrorException;

  String API_SET_AI_AGENT_CONFIG = "https://api.weixin.qq.com/wxa/setaiagentconfig";
  String API_GET_AI_AGENT_CONFIG = "https://api.weixin.qq.com/wxa/getaiagentconfig";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/ai_config/api_setaiagentconfig.html">设置小程序微信 AI</a>。
   * 需要权限集 196。传 null 保留原值，关闭总开关会同时关闭两种模式。
   *
   * @param aiGuiSwitch 微信 AI 总开关
   * @param selfAccessSwitch 开发模式开关
   * @param autoMcpSwitch 自动模式开关
   * @return 微信操作结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default WxOpenResult setAiAgentConfig(Boolean aiGuiSwitch, Boolean selfAccessSwitch, Boolean autoMcpSwitch)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供微信 AI 设置");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/ai_config/api_getaiagentconfig.html">获取小程序微信 AI 设置</a>。
   *
   * @return 总开关、开发模式和自动模式的状态枚举值
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default WxOpenMaAiAgentConfigResult getAiAgentConfig() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供微信 AI 设置");
  }

  /** 获取异步上传代码结果。 */
  String API_GET_ASYNC_COMMIT_RESULT = "https://api.weixin.qq.com/wxa/getasynccommitweappresult";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/code-management/api_commit.html">异步上传小程序代码</a>。
   *
   * @param templateId 代码库中的模板 ID
   * @param userVersion 版本号，最多 64 个字符
   * @param userDesc 代码描述
   * @param extJsonObject 扩展配置对象，SDK 将它序列化为 ext_json 字符串
   * @return 异步上传任务 ID，可用 {@link #getAsyncCommitResult(String)} 查询进度
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenMaAsyncCommitResult codeCommitAsync(Long templateId, String userVersion, String userDesc,
                                            Object extJsonObject) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持异步上传小程序代码");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/code-management/api_getasynccommitweappresult.html">获取异步上传代码结果</a>。
   *
   * @param taskId 异步上传时返回的原始任务 ID
   * @return 任务状态，0 成功，1 运行中，2 失败
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenMaAsyncCommitResult getAsyncCommitResult(String taskId) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持获取异步上传代码结果");
  }

  /** 获取发布后生效服务器域名列表。 */
  String API_GET_EFFECTIVE_DOMAIN = "https://api.weixin.qq.com/wxa/get_effective_domain";

  /** 获取发布后生效业务域名列表。 */
  String API_GET_EFFECTIVE_WEBVIEW_DOMAIN = "https://api.weixin.qq.com/wxa/get_effective_webviewdomain";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/domain-management/api_geteffectiveserverdomain.html">获取发布后生效服务器域名列表</a>。
   *
   * @return 公众平台、第三方平台、直接配置和最后一次提交或发布后生效的域名
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenMaEffectiveDomainResult getEffectiveDomain() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持获取发布后生效服务器域名列表");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/domain-management/api_geteffectivejumpdomain.html">获取发布后生效业务域名列表</a>。
   *
   * @return 公众平台、第三方平台、直接配置和最后一次提交或发布后生效的域名
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenMaEffectiveWebViewDomainResult getEffectiveWebViewDomain() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持获取发布后生效业务域名列表");
  }

  /** 转正为个人升级版小程序。 */
  String API_FAST_NORMALIZE_BETA_WEAPP = "https://api.weixin.qq.com/wxa/component/fastnormalizebetaweapp";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/register-management/fast-regist-beta/api_fastnormalizebetaweapp.html">创建试用小程序转正为个人升级版的任务</a>。仅可代试用小程序调用，同一信息的任务须串行。
   *
   * @param componentPhone 服务商联系电话，用于认证结果通知
   * @return 任务 ID、认证链接和转正状态
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenMaBetaUpgradeResult createBetaUpgradeTask(String componentPhone) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持创建试用小程序转正为个人升级版的任务");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/register-management/fast-regist-beta/api_fastnormalizebetaweapp.html">查询个人升级版转正进度</a>。仅可代试用小程序调用，同一信息的任务须串行。
   *
   * @param taskId 创建任务时返回的任务 ID
   * @return 任务 ID、认证链接和转正状态
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenMaBetaUpgradeResult queryBetaUpgradeTask(String taskId) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持查询个人升级版转正进度");
  }

  /** 查询开放平台账号是否与小程序同主体。 */
  String API_GET_SAME_ENTITY = "https://api.weixin.qq.com/cgi-bin/open/sameentity";

  /** 获取可设置公众号列表。 */
  String API_GET_MP_LINK_FOR_SHOW = "https://api.weixin.qq.com/wxa/getwxamplinkforshow";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/basic-info-management/api_getbindopenaccountentity.html">查询开放平台账号是否与小程序同主体</a>。
   *
   * @return 小程序与已绑定的开放平台账号是否同主体
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenMaSameEntityResult getBindOpenAccountEntity() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持查询开放平台账号是否与小程序同主体");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/subscribe-component/api_getlinkforshow.html">获取可设置公众号列表</a>。
   *
   * @param page 页码，从 0 开始
   * @param num 每页记录数，最多 20
   * @return 公众号总数与当前页的昵称、AppID 和头像
   * @throws IllegalArgumentException 页码或每页数量超出范围
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenMaMpLinkResult getMpLinksForShow(int page, int num) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持获取可设置公众号列表");
  }

  /** 申请开通物流消息。 */
  String API_OPEN_LOGISTICS_MESSAGE = "https://api.weixin.qq.com/cgi-bin/express/delivery/open_msg/open_openmsg";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/logistics-service/api_applymsgplugin.html">申请开通物流消息</a>。需要物流服务权限集 45。
   *
   * @return 微信受理结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenResult openLogisticsMessage() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持申请开通物流消息");
  }

  /** 申请开通物流退货组件。 */
  String API_OPEN_LOGISTICS_RETURN = "https://api.weixin.qq.com/cgi-bin/express/delivery/return/open_return";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/logistics-service/api_applyreturnplugin.html">申请开通物流退货组件</a>。需要物流服务权限集 45。
   *
   * @return 微信受理结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenResult openLogisticsReturn() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持申请开通物流退货组件");
  }

  /** 申请开通物流查询组件。 */
  String API_OPEN_LOGISTICS_QUERY_PLUGIN = "https://api.weixin.qq.com/cgi-bin/express/delivery/open_msg/open_query_plugin";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/logistics-service/api_applyqueryplugin.html">申请开通物流查询组件</a>。需要物流服务权限集 45。
   *
   * @return 微信受理结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenResult openLogisticsQueryPlugin() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持申请开通物流查询组件");
  }

  /** 数据预拉取和数据周期性更新。 */
  String API_FETCH_DATA_SETTING = "https://api.weixin.qq.com/wxa/fetchdatasetting";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/basic-info-management/api_getfetchdatasetting.html">获取数据预拉取和周期性更新配置</a>。
   *
   * @return 两种拉取方式的开关及各自数据来源
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenMaFetchDataSettingResult getFetchDataSetting() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持获取数据预拉取和周期性更新配置");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/basic-info-management/api_getfetchdatasetting.html">设置数据预拉取</a>。
   *
   * @param enabled 是否开启
   * @param source 开发者服务器或云函数，关闭时也需传入
   * @return 微信设置结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenResult setPreFetch(boolean enabled, WxOpenMaFetchSource source) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持设置数据预拉取");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/basic-info-management/api_getfetchdatasetting.html">设置周期性数据更新</a>。
   *
   * @param enabled 是否开启
   * @param source 开发者服务器或云函数，关闭时也需传入
   * @return 微信设置结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenResult setPeriodFetch(boolean enabled, WxOpenMaFetchSource source) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持设置周期性数据更新");
  }

  /** 获取小程序违规处罚记录。 */
  String API_GET_ILLEGAL_RECORDS = "https://api.weixin.qq.com/wxa/getillegalrecords";

  /** 创建申诉。 */
  String API_CREATE_APPEAL = "https://api.weixin.qq.com/wxa/component/createappeal";

  /** 获取小程序申诉记录。 */
  String API_GET_APPEAL_RECORDS = "https://api.weixin.qq.com/wxa/getappealrecords";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/record-management/api_getillegalrecords.html">获取小程序违规处罚记录</a>。两端都省略时返回最近 90 天的记录。
   *
   * @param startTime 开始时间，Unix 秒，可省略
   * @param endTime 结束时间，Unix 秒，可省略
   * @return 违规记录及申诉所需的记录 ID
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenMaIllegalRecordsResult getIllegalRecords(Long startTime, Long endTime) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持获取小程序违规处罚记录");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/record-management/api_createappeal.html">创建申诉</a>。成功提交会消耗申诉次数，处理中不可重复提交。
   *
   * @param illegalRecordId 违规记录 ID
   * @param materials 申诉材料，须与违规材料一一对应
   * @return 申诉受理结果，审核进度通过 {@link #getAppealRecords(String)} 查询
   * @throws IllegalArgumentException 缺少违规记录 ID、申诉理由或证明材料
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenResult createAppeal(String illegalRecordId, List<WxOpenMaAppealMaterial> materials) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持创建申诉");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/record-management/api_getappealrecords.html">获取小程序申诉记录</a>。
   *
   * @param illegalRecordId 违规记录 ID
   * @return 该违规记录的申诉、审核状态与材料明细
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenMaAppealRecordsResult getAppealRecords(String illegalRecordId) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持获取小程序申诉记录");
  }

  /** 获取商家We分析权限集列表。 */
  String API_WE_DATA_GET_PERM_LIST = "https://api.weixin.qq.com/wedata/wedata_get_perm_list";

  /** 设置用户We分析权限集。 */
  String API_WE_DATA_SET_USER_PERM = "https://api.weixin.qq.com/wedata/wedata_set_user_perm";

  /** 查询用户绑定列表。 */
  String API_WE_DATA_QUERY_BIND_LIST = "https://api.weixin.qq.com/wedata/wedata_query_bind_list";

  /** 用户解绑。 */
  String API_WE_DATA_UNBIND_USER = "https://api.weixin.qq.com/wedata/wedata_unbind_user";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/we-analysis/api_wedatagetpermlist.html">查询商家的 We 分析权限集</a>。
   *
   * @return 当前商家的权限集 ID、名称和描述
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenWeDataPermissionsResult getWeDataPermissions() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持查询商家的 We 分析权限集");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/we-analysis/api_wedatasetuserperm.html">全量设置用户的 We 分析权限</a>。首次登录前需先分配权限，已绑定管理员或数据管理员不可通过本接口修改。
   *
   * @param uid 用户在服务商系统中的唯一标识
   * @param permissions 完整权限集列表，每项必须提供权限集 ID
   * @return 微信设置结果
   * @throws IllegalArgumentException 缺少用户标识、权限列表或权限集 ID
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenResult setWeDataUserPermissions(String uid, List<WxOpenWeDataPermission> permissions) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持全量设置用户的 We 分析权限");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/we-analysis/api_wedataquerybindlist.html">查询 We 分析用户绑定列表</a>。
   *
   * @return 绑定状态、微信用户信息及权限列表
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenWeDataBindingsResult getWeDataBindings() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持查询 We 分析用户绑定列表");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/we-analysis/api_wedataunbinduser.html">解绑 We 分析用户</a>。普通成员的成员身份也会删除，管理员和数据管理员仅解除绑定。
   *
   * @param uid 服务商系统中的用户唯一标识
   * @return 微信解绑结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenResult unbindWeDataUser(String uid) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持解绑 We 分析用户");
  }

  /** 获取 We 分析 PC 端登录链接。 */
  String API_WE_DATA_LOGIN = "https://api.weixin.qq.com/wedata/wedata_login";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/we-analysis/api_wedata_login.html">获取 We 分析 PC 端登录链接</a>。须先配置登录态反查地址并为用户分配权限。
   *
   * @param userSession 用户在服务商系统中的登录会话
   * @param uid 服务商系统中的用户唯一标识
   * @param clientIp 用户外网 IP，须与访问登录链接时一致
   * @param userAgent 用户浏览器标识，须与访问登录链接时一致
   * @return 业务返回码、登录链接和过期时间，使用链接前请检查 isSuccess()
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenWeDataLoginResult getWeDataLoginUrl(String userSession, String uid, String clientIp, String userAgent) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持获取 We 分析 PC 端登录链接");
  }

  /**
   * 代授权小程序流量主运营基础接口地址（需配合 action 查询参数使用，例如 {@code agency_check_can_open_publisher}）.
   */
  String API_OPERATION_AMS = "https://api.weixin.qq.com/wxa/operationams";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/ams/open/api_agencycheckcanopenpublisher.html">检测是否能开通流量主</a>。
   * <p>用于服务商检测当前授权小程序是否达到开通流量主门槛，使用 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @return 能否开通流量主的检测结果（{@code status}: 0 否，1 能）
   * @throws WxErrorException 微信接口调用失败
   */
  default WxOpenMaAmsCheckOpenResult checkCanOpenPublisher() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持检测是否能开通流量主");
  }
}
