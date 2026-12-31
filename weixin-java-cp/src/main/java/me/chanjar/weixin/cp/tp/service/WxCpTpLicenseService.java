package me.chanjar.weixin.cp.tp.service;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseAccountBalanceResp;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseActiveAccount;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseAppLicenseInfoResp;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseAutoActiveStatusResp;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseSupportPolicyQueryResp;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseTransfer;
import me.chanjar.weixin.cp.bean.license.account.*;
import me.chanjar.weixin.cp.bean.license.order.*;

import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 服务商接口调用许可相关接口
 * 文档地址：https://developer.work.weixin.qq.com/document/path/95652
 * </pre>
 *
 * @author Totoro  created on  2022/6/27 10:57
 */
public interface WxCpTpLicenseService {


  /**
   * 下单购买账号
   * 服务商下单为企业购买新的账号，可以同时购买基础账号与互通账号。
   * 下单之后，需要到服务商管理端发起支付，支付完成之后，订单才能生效。
   * 文档地址：https://developer.work.weixin.qq.com/document/path/95644
   *
   * @param licenseNewOrderRequest 订单信息
   * @return 订单ID wx cp tp license create order resp
   * @throws WxErrorException ;
   */
  WxCpTpLicenseCreateOrderResp createNewOrder(WxCpTpLicenseNewOrderRequest licenseNewOrderRequest) throws WxErrorException;


  /**
   * 创建下单续期账号任务
   * <pre>
   *  可以下单为一批已激活账号的成员续期，续期下单分为两个步骤：
   * 传入userid列表创建一个任务，创建之后，可以往同一个任务继续追加待续期的userid列表；
   * 根据步骤1得到的jobid提交订单。
   * </pre>
   *
   * @param licenseRenewOrderJobRequest 续费订单信息
   * @return 返回JobId wx cp tp license renew order job resp
   * @throws WxErrorException ;
   */
  WxCpTpLicenseRenewOrderJobResp createRenewOrderJob(WxCpTpLicenseRenewOrderJobRequest licenseRenewOrderJobRequest) throws WxErrorException;


  /**
   * 提交续期订单
   * 创建续期任务之后，需要调用该接口，以提交订单任务。
   * 注意，提交之后，需要到服务商管理端发起支付，支付完成之后，订单才能生效。
   * 文档地址：https://developer.work.weixin.qq.com/document/path/95646
   *
   * @param licenseRenewOrderRequest 订单信息
   * @return 订单ID wx cp tp license create order resp
   * @throws WxErrorException ;
   */
  WxCpTpLicenseCreateOrderResp submitRenewOrder(WxCpTpLicenseRenewOrderRequest licenseRenewOrderRequest) throws WxErrorException;


  /**
   * 获取订单列表
   * 服务商查询自己某段时间内的平台能力服务订单列表
   * 文档地址：https://developer.work.weixin.qq.com/document/path/95647
   *
   * @param corpId    企业ID
   * @param startTime 开始时间,下单时间。可不填。但是不能单独指定该字段，start_time跟end_time必须同时指定。
   * @param endTime   结束时间,下单时间。起始时间跟结束时间不能超过31天。可不填。但是不能单独指定该字段，start_time跟end_time必须同时指定。
   * @param cursor    用于分页查询的游标，字符串类型，由上一次调用返回，首次调用可不填
   * @param limit     返回的最大记录数，整型，最大值1000，默认值500
   * @return 订单列表 order list
   * @throws WxErrorException ;
   */
  WxCpTpLicenseOrderListResp getOrderList(String corpId, Date startTime, Date endTime, String cursor, int limit) throws WxErrorException;


  /**
   * 获取订单详情
   * 查询某个订单的详情，包括订单的状态、基础账号个数、互通账号个数、账号购买时长等。
   * 注意，该接口不返回订单中的账号激活码列表或者续期的账号成员列表，请调用获取订单中的账号列表接口以获取账号列表。
   *
   * @param orderId 订单ID
   * @return 单条订单信息 order info
   * @throws WxErrorException ;
   */
  WxCpTpLicenseOrderInfoResp getOrderInfo(String orderId) throws WxErrorException;


  /**
   * 查询指定订单下的平台能力服务账号列表。
   * 若为购买账号的订单或者存量企业的版本付费迁移订单，则返回账号激活码列表；
   * 若为续期账号的订单，则返回续期账号的成员列表。注意，若是购买账号的订单，
   * 则仅订单支付完成时，系统才会生成账号，故支付完成之前，该接口不会返回账号激活码。
   * 文档地址：https://developer.work.weixin.qq.com/document/path/95649
   *
   * @param orderId 订单ID
   * @param limit   大小
   * @param cursor  分页游标
   * @return 订单账号列表 order account list
   * @throws WxErrorException ;
   */
  WxCpTpLicenseOrderAccountListResp getOrderAccountList(String orderId, int limit, String cursor) throws WxErrorException;


  /**
   * 激活账号
   * 下单购买账号并支付完成之后，先调用获取订单中的账号列表接口获取到账号激活码，
   * 然后可以调用该接口将激活码绑定到某个企业员工，以对其激活相应的平台服务能力。
   * 文档地址：https://developer.work.weixin.qq.com/document/path/95553
   *
   * @param code   激活码
   * @param corpId 企业ID
   * @param userId 用户ID
   * @return 激活结果 wx cp base resp
   * @throws WxErrorException ;
   */
  WxCpBaseResp activeCode(String code, String corpId, String userId) throws WxErrorException;


  /**
   * 批量激活账号
   * 可在一次请求里为一个企业的多个成员激活许可账号，便于服务商批量化处理。
   * 一个userid允许激活一个基础账号以及一个互通账号。
   * 单次激活的员工数量不超过1000
   *
   * @param corpId            企业ID
   * @param activeAccountList 激活列表
   * @return 激活结果 wx cp tp license batch active result resp
   * @throws WxErrorException ;
   */
  WxCpTpLicenseBatchActiveResultResp batchActiveCode(String corpId,
                                                     List<WxCpTpLicenseActiveAccount> activeAccountList) throws WxErrorException;


  /**
   * 获取激活码详情
   * 查询某个账号激活码的状态以及激活绑定情况。
   * 文档地址：https://developer.work.weixin.qq.com/document/path/95552
   *
   * @param code   激活码
   * @param corpId 企业ID
   * @return 激活码信息 active info by code
   * @throws WxErrorException ;
   */
  WxCpTpLicenseCodeInfoResp getActiveInfoByCode(String code, String corpId) throws WxErrorException;


  /**
   * 获取激活码详情
   * 查询某个账号激活码的状态以及激活绑定情况。
   * 文档地址：https://developer.work.weixin.qq.com/document/path/95552
   *
   * @param codes  激活码
   * @param corpId 企业ID
   * @return 激活码信息 wx cp tp license batch code info resp
   * @throws WxErrorException ;
   */
  WxCpTpLicenseBatchCodeInfoResp batchGetActiveInfoByCode(Collection<String> codes, String corpId) throws WxErrorException;


  /**
   * 获取企业的账号列表
   * 查询指定企业下的平台能力服务账号列表。
   * 文档地址：https://developer.work.weixin.qq.com/document/path/95544
   *
   * @param corpId 企业ID
   * @param limit  大小
   * @param cursor 游标
   * @return 已激活列表 corp account list
   * @throws WxErrorException the wx error exception
   */
  WxCpTpLicenseCorpAccountListResp getCorpAccountList(String corpId, int limit, String cursor) throws WxErrorException;


  /**
   * 获取成员的激活详情
   * 查询某个企业成员的激活情况。
   * 文档地址：https://developer.work.weixin.qq.com/document/path/95555
   *
   * @param corpId 企业ID
   * @param userId 用户ID
   * @return 激活情况 active info by user
   * @throws WxErrorException ;
   */
  WxCpTpLicenseActiveInfoByUserResp getActiveInfoByUser(String corpId, String userId) throws WxErrorException;


  /**
   * 账号继承
   * 在企业员工离职或者工作范围的有变更时，允许将其许可账号继承给其他员工。
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/97192">账号继承</a>
   *
   * @param corpId       企业ID
   * @param transferList 转移列表（最多不超过1000个）
   * @return 转移结果 wx cp tp license batch transfer resp
   * @throws WxErrorException ;
   */
  WxCpTpLicenseBatchTransferResp batchTransferLicense(String corpId, List<WxCpTpLicenseTransfer> transferList) throws WxErrorException;

  /**
   * 获取应用的接口许可状态
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/95844">获取应用的接口许可状态</a>
   *
   * @param corpId  企业id
   * @param suiteId 套件id
   * @param appId   旧的多应用套件中的应用id，新开发者可传null
   * @return 应用的接口许可状态
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpLicenseAppLicenseInfoResp getAppLicenseInfo(String corpId, String suiteId, Integer appId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取应用的接口许可状态");
  }

  /**
   * 设置企业的许可自动激活状态
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/95873">设置企业的许可自动激活状态</a>
   *
   * @param corpId           企业corpid
   * @param autoActiveStatus 许可自动激活状态（0：关闭，1：打开）
   * @return 设置结果
   * @throws WxErrorException 微信错误异常
   */
  default WxCpBaseResp setAutoActiveStatus(String corpId, Integer autoActiveStatus) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持设置企业的许可自动激活状态");
  }

  /**
   * 查询企业的许可自动激活状态
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/95874">查询企业的许可自动激活状态</a>
   *
   * @param corpId 企业corpid
   * @return 企业的许可自动激活状态
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpLicenseAutoActiveStatusResp getAutoActiveStatus(String corpId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持查询企业的许可自动激活状态");
  }

  /**
   * 分配激活码给下游/下级企业
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96059">分配激活码给下游/下级企业</a>
   *
   * @param request 分配激活码请求
   * @return 分配结果（含失败项列表）
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpLicenseBatchShareActiveCodeResp batchShareActiveCode(WxCpTpLicenseBatchShareActiveCodeRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持分配激活码给下游/下级企业");
  }

  /**
   * 取消接口许可订单（只可取消未支付且未失效的订单）
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96106">取消订单</a>
   *
   * @param orderId 订单id
   * @param corpId  企业id（多企业新购订单可不填，否则必填）
   * @return 取消结果
   * @throws WxErrorException 微信错误异常
   */
  default WxCpBaseResp cancelOrder(String orderId, String corpId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持取消接口许可订单");
  }

  /**
   * 民生优惠条件查询（注：官方提示该优惠政策已于2023年3月31日到期）
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96515">民生优惠条件查询</a>
   *
   * @param corpId 企业id
   * @return 查询结果
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpLicenseSupportPolicyQueryResp supportPolicyQuery(String corpId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持民生优惠条件查询");
  }

  /**
   * 创建多企业新购任务
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98892">下单购买多企业账号</a>
   *
   * @param request 创建多企业新购任务请求
   * @return 任务id及不合法企业列表
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpLicenseUnionOrderCreateJobResp createNewOrderJob(WxCpTpLicenseUnionOrderCreateJobRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持创建多企业新购任务");
  }

  /**
   * 提交多企业新购订单
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98892">下单购买多企业账号</a>
   *
   * @param jobId       多企业新购任务id
   * @param buyerUserId 下单人明文userid
   * @return 提交结果
   * @throws WxErrorException 微信错误异常
   */
  default WxCpBaseResp submitNewOrderJob(String jobId, String buyerUserId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持提交多企业新购订单");
  }

  /**
   * 获取多企业新购订单提交结果
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98892">下单购买多企业账号</a>
   *
   * @param jobId 多企业新购任务id
   * @return 订单创建结果
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpLicenseUnionOrderJobResultResp getNewOrderJobResult(String jobId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取多企业新购订单提交结果");
  }

  /**
   * 获取多企业订单详情
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98893">获取多企业订单详情</a>
   *
   * @param orderId 订单id
   * @param limit   返回的最大记录数（可为空，最大1000）
   * @param cursor  分页游标（首次调用可为空）
   * @return 多企业订单详情
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpLicenseUnionOrderDetailResp getUnionOrder(String orderId, Integer limit, String cursor) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取多企业订单详情");
  }

  /**
   * 提交余额支付订单任务
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99415">使用余额支付订单</a>
   *
   * @param payerUserId 支付人明文userid
   * @param orderId     要使用充值账户余额支付的接口许可订单id
   * @return 支付任务响应
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpLicensePayJobResp submitPayJob(String payerUserId, String orderId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持提交余额支付订单任务");
  }

  /**
   * 获取订单支付结果
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99415">使用余额支付订单</a>
   *
   * @param jobId 支付任务jobid
   * @return 订单支付结果
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpLicensePayJobResultResp getPayJobResult(String jobId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取订单支付结果");
  }

  /**
   * 充值账户余额查询
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/100137">充值账户余额查询</a>
   *
   * @return 充值账户余额信息
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpLicenseAccountBalanceResp getAccountBalance() throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持充值账户余额查询");
  }

  /**
   * 指定账号类型激活.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/97188">激活账号</a>
   *
   * @param type   账号类型：1-基础账号，2-互通账号
   * @param corpId 激活码所属企业 corpid
   * @param userId 待绑定激活的企业成员 userid
   * @return 激活结果
   * @throws WxErrorException 微信错误异常
   */
  default WxCpBaseResp activeAccountByType(Integer type, String corpId, String userId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持指定账号类型激活");
  }


}
