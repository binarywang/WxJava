package me.chanjar.weixin.cp.constant;

import lombok.experimental.UtilityClass;

/**
 * The type Wx cp tp consts.
 */
public class WxCpTpConsts {


  /**
   * The type Info type.
   */
  @UtilityClass
  public static class InfoType {
    /**
     * 推送更新suite_ticket
     */
    public static final String SUITE_TICKET = "suite_ticket";

    /**
     * 从企业微信应用市场发起授权时,授权成功通知
     */
    public static final String CREATE_AUTH = "create_auth";

    /**
     * 从企业微信应用市场发起授权时,变更授权通知
     */
    public static final String CHANGE_AUTH = "change_auth";

    /**
     * 从企业微信应用市场发起授权时,取消授权通知
     */
    public static final String CANCEL_AUTH = "cancel_auth";

    /**
     * 企业互联共享应用事件回调
     */
    public static final String SHARE_AGENT_CHANGE = "share_agent_change";

    /**
     * 重置永久授权码通知
     */
    public static final String RESET_PERMANENT_CODE = "reset_permanent_code";

    /**
     * 应用管理员变更通知
     */
    public static final String CHANGE_APP_ADMIN = "change_app_admin";

    /**
     * 通讯录变更通知
     */
    public static final String CHANGE_CONTACT = "change_contact";

    /**
     * 用户进行企业微信的注册，注册完成回调通知
     */
    public static final String REGISTER_CORP = "register_corp";

    /**
     * 扫描推广二维码事件.
     */
    public static final String ENTER_REGISTER_PACKAGE = "enter_register_package";

    /**
     * 异步任务回调通知
     */
    public static final String BATCH_JOB_RESULT = "batch_job_result";

    /**
     * 外部联系人变更通知
     */
    public static final String CHANGE_EXTERNAL_CONTACT = "change_external_contact";

    /**
     * 客户群变更通知
     */
    public static final String CHANGE_EXTERNAL_CHAT = "change_external_chat";

    /**
     * 企业客户标签变更通知
     */
    public static final String CHANGE_EXTERNAL_TAG = "change_external_tag";

    /**
     * 下单成功通知
     */
    public static final String OPEN_ORDER = "open_order";

    /**
     * 改单通知
     */
    public static final String CHANGE_ORDER = "change_order";

    /**
     * 取消订单通知.
     */
    public static final String CANCEL_ORDER = "cancel_order";

    /**
     * 支付成功通知
     */
    public static final String PAY_FOR_APP_SUCCESS = "pay_for_app_success";

    /**
     * 退款通知
     */
    public static final String REFUND = "refund";

    /**
     * 付费版本变更通知
     */
    public static final String CHANGE_EDITION = "change_editon";


    /**
     * 接口许可失效通知
     */
    public static final String UNLICENSED_NOTIFY = "unlicensed_notify";

    /**
     * 支付成功通知
     */
    public static final String LICENSE_PAY_SUCCESS = "license_pay_success";

    /**
     * 退款结果通知
     */
    public static final String LICENSE_REFUND = "license_refund";

    /**
     * 接口许可自动激活回调通知.
     */
    public static final String AUTO_ACTIVATE = "auto_activate";

    /**
     * 授权组织架构权限通知.
     */
    public static final String CORP_ARCH_AUTH = "corp_arch_auth";

    /**
     * 获客助手权限确认事件.
     */
    public static final String APPROVE_SPECIAL_AUTH = "approve_special_auth";

    /**
     * 获客助手权限取消事件.
     */
    public static final String CANCEL_SPECIAL_AUTH = "cancel_special_auth";

    /**
     * 数据权限授权成功事件.
     */
    public static final String AUTH_DATA_PERMISSION = "auth_data_permission";

    /**
     * 数据权限即将到期事件.
     */
    public static final String EXPIRE_REMIND_DATA_PERMISSION = "expire_remind_data_permission";

    /**
     * 数据权限到期事件.
     */
    public static final String EXPIRE_DATA_PERMISSION = "expire_data_permission";

    /**
     * 数据权限取消授权事件.
     */
    public static final String CANCEL_DATA_PERMISSION = "cancel_data_permission";

    /**
     * 企业同意 external_userid 迁移通知.
     */
    public static final String AGREE_EXTERNAL_USERID_MIGRATION = "agree_external_userid_migration";

    /**
     * 家校通讯录批量变更事件.
     */
    public static final String CHANGE_SCHOOL_CONTACT_BATCH = "change_school_contact_batch";

    /**
     * 设备数据授权变更回调.
     */
    public static final String DEVICE_DATA_AUTH_CHANGE = "device_data_auth_change";

    /**
     * 数据与智能专区高级接口支付成功通知.
     */
    public static final String ADVANCED_API_PAY_SUCCESS = "advanced_api_pay_success";

    /**
     * 数据与智能专区高级接口退款结果通知.
     */
    public static final String ADVANCED_API_REFUND = "advanced_api_refund";

    /**
     * 数据与智能专区高级接口不足通知.
     */
    public static final String ADVANCED_API_INSUFFICIENT = "advanced_api_insufficient";

    /**
     * 数据与智能专区高级接口购买到期通知.
     */
    public static final String ADVANCED_API_EXPIRED = "advanced_api_expired";

    /**
     * 数据与智能专区高级接口试用到期通知.
     */
    public static final String ADVANCED_API_TRIAL_EXPIRED = "advanced_api_trial_expired";

    /**
     * 获客助手事件通知.
     */
    public static final String CUSTOMER_ACQUISITION = "customer_acquisition";

    /**
     * 客户可建联成员范围变动事件.
     */
    public static final String CUSTOMER_ACQUISITION_PERMIT_CHANGE = "customer_acquisition_permit_change";

  }

  /**
   * 权限变更与数据权限事件中的 AuthType 取值常量.
   */
  @UtilityClass
  public static class AuthType {
    /**
     * 获客助手权限.
     */
    public static final String CUSTOMER_ACQUISITION = "customer_acquisition";

    /**
     * 获客助手接口数据.
     */
    public static final String CUSTOMER_ACQUISITION_DATA = "customer_acquisition_data";

    /**
     * 获客组件接口数据.
     */
    public static final String CUSTOMER_ACQUISITION_COMP = "customer_acquisition_comp";

    /**
     * 数据专区·会话接口数据.
     */
    public static final String DATA_ZONE_CHAT = "data_zone_chat";

    /**
     * 数据专区·知识集接口数据.
     */
    public static final String DATA_ZONE_KNOWLEDGE = "data_zone_knowledge";

    /**
     * 数据专区·文档接口数据.
     */
    public static final String DATA_ZONE_DOCUMENT = "data_zone_document";
  }

}
