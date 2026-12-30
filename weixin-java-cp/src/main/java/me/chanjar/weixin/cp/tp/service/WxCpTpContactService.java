package me.chanjar.weixin.cp.tp.service;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpTpContactBatchSearchRequest;
import me.chanjar.weixin.cp.bean.WxCpTpContactBatchSearchResp;
import me.chanjar.weixin.cp.bean.WxCpTpContactIdTranslateRequest;
import me.chanjar.weixin.cp.bean.WxCpTpContactIdTranslateResult;
import me.chanjar.weixin.cp.bean.WxCpTpContactSearch;
import me.chanjar.weixin.cp.bean.WxCpTpContactSearchResp;
import me.chanjar.weixin.cp.bean.WxCpTpContactSortRequest;
import me.chanjar.weixin.cp.bean.WxCpTpContactSortResult;

/**
 * The interface Wx cp tp contact service.
 *
 * @author uianz
 * @since 2020 /12/23 下午 02:39
 */
public interface WxCpTpContactService {

  /**
   * https://work.weixin.qq.com/api/doc/90001/90143/91844
   * 通讯录单个搜索
   *
   * @param wxCpTpContactSearch the wx cp tp contact search
   * @return wx cp tp contact search resp
   * @throws WxErrorException the wx error exception
   */
  WxCpTpContactSearchResp contactSearch(WxCpTpContactSearch wxCpTpContactSearch) throws WxErrorException;

  /**
   * 通讯录批量搜索
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/91844">通讯录搜索</a>
   *
   * @param request 批量搜索请求参数
   * @return 批量搜索响应结果
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpContactBatchSearchResp contactBatchSearch(WxCpTpContactBatchSearchRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持通讯录批量搜索");
  }

  /**
   * 异步通讯录id转译
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/91846">异步通讯录id转译</a>
   *
   * @param request 转译请求参数
   * @return 异步任务id响应
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpContactIdTranslateResult idTranslate(WxCpTpContactIdTranslateRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持异步通讯录id转译");
  }

  /**
   * 通讯录userid排序
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/92093">通讯录userid排序</a>
   *
   * @param request 排序请求参数
   * @return 排序后的userid列表
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpContactSortResult contactSort(WxCpTpContactSortRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持通讯录userid排序");
  }
}
