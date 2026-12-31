package me.chanjar.weixin.cp.api;

import lombok.NonNull;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.oa.doc.*;

import java.io.File;
import java.util.Collections;
import java.util.List;

/**
 * 企业微信文档相关接口.
 * <a href="https://developer.work.weixin.qq.com/document/path/97392">文档</a>
 *
 * @author Hugo
 */
public interface WxCpOaWeDocService {

  /**
   * 新建文档
   * 该接口用于新建文档和表格，新建收集表可前往 收集表管理 查看。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/create_doc?access_token=ACCESS_TOKEN
   *
   * @param request 新建文档对应请求参数
   * @return url：新建文档的访问链接，docid：新建文档的docid
   * @throws WxErrorException the wx error exception
   */
  WxCpDocCreateData docCreate(@NonNull WxCpDocCreateRequest request) throws WxErrorException;

  /**
   * 重命名文档/收集表
   * 该接口用于对指定文档/收集表进行重命名。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/rename_doc?access_token=ACCESS_TOKEN
   *
   * @param request 重命名文档/收集表
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp docRename(@NonNull WxCpDocRenameRequest request) throws WxErrorException;

  /**
   * 删除文档/收集表
   * 该接口用于删除指定文档、表格、智能表格及收集表（docid、formid只能填其中一个）。
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97735">删除文档</a></p>
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/del_doc?access_token=ACCESS_TOKEN
   *
   * @param docId  文档docid（docid、formid只能填其中一个）
   * @param formId 收集表id（docid、formid只能填其中一个）
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp docDelete(String docId, String formId) throws WxErrorException;

  /**
   * 获取文档基础信息
   * 该接口用于获取指定文档、表格、智能表格及收集表的基础信息。
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97734">获取文档基础信息</a></p>
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/get_doc_base_info?access_token=ACCESS_TOKEN
   *
   * @param docId 文档docid
   * @return wx cp doc info
   * @throws WxErrorException the wx error exception
   */
  WxCpDocInfo docInfo(@NonNull String docId) throws WxErrorException;

  /**
   * 分享文档
   * 该接口用于获取文档、表格、智能表格及收集表的分享链接。
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97733">分享文档</a></p>
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/doc_share?access_token=ACCESS_TOKEN
   *
   * @param docId 文档docid
   * @return url 文档分享链接
   * @throws WxErrorException the wx error exception
   */
  WxCpDocShare docShare(@NonNull String docId) throws WxErrorException;

  /**
   * 分享文档/收集表
   * 该接口用于获取文档或收集表的分享链接。
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97733">分享文档</a></p>
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/doc_share?access_token=ACCESS_TOKEN
   *
   * @param request 分享请求，docid/formid 二选一
   * @return url 文档分享链接
   * @throws WxErrorException the wx error exception
   */
  WxCpDocShare docShare(@NonNull WxCpDocShareRequest request) throws WxErrorException;

  /**
   * 获取文档权限信息
   * 该接口用于获取文档、智能文档、表格、智能表格的查看规则、文档通知范围及权限、安全设置信息。
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97461">获取文档权限信息</a></p>
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/doc_get_auth?access_token=ACCESS_TOKEN
   *
   * @param docId 文档docid
   * @return 文档权限信息
   * @throws WxErrorException the wx error exception
   */
  WxCpDocAuthInfo docGetAuth(@NonNull String docId) throws WxErrorException;

  /**
   * 修改文档查看规则
   * 该接口用于修改文档、智能文档、表格、智能表格查看规则。
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97778">修改文档加入规则</a></p>
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/mod_doc_join_rule?access_token=ACCESS_TOKEN
   *
   * @param request 修改文档查看规则请求
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp docModifyJoinRule(@NonNull WxCpDocModifyJoinRuleRequest request) throws WxErrorException;

  /**
   * 修改文档通知范围及权限
   * 该接口用于修改文档、智能文档、表格、智能表格成员及权限。
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97781">修改文档成员与权限</a></p>
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/mod_doc_member?access_token=ACCESS_TOKEN
   *
   * @param request 修改文档通知范围及权限请求
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp docModifyMember(@NonNull WxCpDocModifyMemberRequest request) throws WxErrorException;

  /**
   * 修改文档安全设置
   * 该接口用于修改文档、智能文档、表格、智能表格的安全设置。
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97782">修改文档安全设置</a></p>
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/mod_doc_safty_setting?access_token=ACCESS_TOKEN
   *
   * @param request 修改文档安全设置请求
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp docModifySafetySetting(
    @NonNull WxCpDocModifySafetySettingRequest request
  ) throws WxErrorException;

  /**
   * @deprecated Use {@link #docModifySafetySetting(WxCpDocModifySafetySettingRequest)} instead.
   */
  @Deprecated
  default WxCpBaseResp docModifySaftySetting(
    @NonNull WxCpDocModifySaftySettingRequest request
  ) throws WxErrorException {
    WxCpDocModifySafetySettingRequest newReq =
      WxCpDocModifySafetySettingRequest.builder()
        .docId(request.getDocId())
        .enableReadonlyCopy(request.getEnableReadonlyCopy())
        .watermark(request.getWatermark())
        .build();
    return docModifySafetySetting(newReq);
  }

  /**
   * 编辑表格内容
   * 该接口可以对一个在线表格批量执行多个更新操作
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101168">编辑表格内容</a></p>
   * <p>
   * 注意：
   * 1.批量更新请求中的各个操作会逐个按顺序执行，直到全部执行完成则请求返回，或者其中一个操作报错则不再继续执行后续的操作
   * 2.每一个更新操作在执行之前都会做请求校验（包括权限校验、参数校验等等），如果校验未通过则该更新操作会报错并返回，不再执行后续操作
   * 3.单次批量更新请求的操作数量 <= 5
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/spreadsheet/batch_update?access_token=ACCESS_TOKEN
   *
   * @param request 编辑表格内容请求参数
   * @return 编辑表格内容批量更新的响应结果
   * @throws WxErrorException the wx error exception
   */
  WxCpDocSheetBatchUpdateResponse docBatchUpdate(@NonNull WxCpDocSheetBatchUpdateRequest request) throws WxErrorException;

  /**
   * 获取表格行列信息
   * 该接口用于获取在线表格的工作表、行数、列数等。
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97711">获取表格行列信息</a></p>
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/spreadsheet/get_sheet_properties?access_token=ACCESS_TOKEN
   *
   * @param docId 	在线表格的docid
   * @return 返回表格行列信息
   * @throws WxErrorException the wx error exception
   */
  WxCpDocSheetProperties getSheetProperties(@NonNull String docId) throws WxErrorException;


  /**
   * 获取表格数据
   * 本接口用于获取指定范围内的在线表格信息，单次查询的范围大小需满足以下限制：
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97661">获取表格数据</a></p>
   * <p>
   * 查询范围行数 <=1000
   * 查询范围列数 <=200
   * 范围内的总单元格数量 <=10000
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/spreadsheet/get_sheet_range_data?access_token=ACCESS_TOKEN
   *
   * @param request 获取指定范围内的在线表格信息请求参数
   * @return 返回指定范围内的在线表格信息
   * @throws WxErrorException the wx error exception
   */
  WxCpDocSheetData getSheetRangeData(@NonNull WxCpDocSheetGetDataRequest request) throws WxErrorException;

  /**
   * 获取文档数据
   * 该接口用于获取在线文档内容数据。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/get_doc_data?access_token=ACCESS_TOKEN
   *
   * @param request 获取文档数据请求参数
   * @return 文档内容数据
   * @throws WxErrorException the wx error exception
   */
  WxCpDocData docGetData(@NonNull WxCpDocGetDataRequest request) throws WxErrorException;

  /**
   * 编辑文档内容
   * 该接口用于编辑在线文档内容。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/mod_doc?access_token=ACCESS_TOKEN
   *
   * @param request 编辑文档内容请求参数
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp docModify(@NonNull WxCpDocModifyRequest request) throws WxErrorException;

  /**
   * 上传文档图片
   * 该接口用于上传在线文档编辑时使用的图片资源。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/upload_doc_image?access_token=ACCESS_TOKEN
   *
   * @param file 图片文件
   * @return 上传结果
   * @throws WxErrorException the wx error exception
   */
  WxCpDocImageUploadResult docUploadImage(@NonNull File file) throws WxErrorException;

  /**
   * 添加文档高级功能账号
   * 该接口用于为在线文档添加高级功能账号。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/add_admin?access_token=ACCESS_TOKEN
   *
   * @param request 文档高级功能账号请求
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp docAddAdmin(@NonNull WxCpDocAdminRequest request) throws WxErrorException;

  /**
   * 删除文档高级功能账号
   * 该接口用于删除在线文档的高级功能账号。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/del_admin?access_token=ACCESS_TOKEN
   *
   * @param request 文档高级功能账号请求
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp docDeleteAdmin(@NonNull WxCpDocAdminRequest request) throws WxErrorException;

  /**
   * 获取文档高级功能账号列表
   * 该接口用于获取在线文档的高级功能账号列表。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/get_admin_list?access_token=ACCESS_TOKEN
   *
   * @param docId 文档 docid
   * @return 文档高级功能账号列表
   * @throws WxErrorException the wx error exception
   */
  WxCpDocAdminListResult docGetAdminList(@NonNull String docId) throws WxErrorException;

  /**
   * 获取智能表格内容权限
   * 该接口用于获取智能表格字段/记录等内容权限信息。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/smartsheet/get_sheet_auth?access_token=ACCESS_TOKEN
   *
   * @param request 智能表格内容权限请求
   * @return 智能表格内容权限
   * @throws WxErrorException the wx error exception
   */
  WxCpDocSmartSheetAuth smartSheetGetAuth(@NonNull WxCpDocSmartSheetAuthRequest request) throws WxErrorException;

  /**
   * 修改智能表格内容权限
   * 该接口用于修改智能表格字段/记录等内容权限信息。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/smartsheet/mod_sheet_auth?access_token=ACCESS_TOKEN
   *
   * @param request 修改智能表格内容权限请求
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp smartSheetModifyAuth(@NonNull WxCpDocSmartSheetModifyAuthRequest request) throws WxErrorException;

  /**
   * 查询智能表格子表信息.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101154">查询子表</a></p>
   *
   * @param request 智能表格请求
   * @return 智能表格工作表信息
   * @throws WxErrorException the wx error exception
   */
  WxCpDocSmartSheetResult smartSheetGetSheet(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException;

  /**
   * 添加智能表格子表.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99896">添加子表</a></p>
   *
   * @param request 智能表格请求
   * @return 智能表格工作表信息
   * @throws WxErrorException the wx error exception
   */
  WxCpDocSmartSheetResult smartSheetAddSheet(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException;

  /**
   * 删除智能表格子表.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99899">删除子表</a></p>
   *
   * @param request 智能表格请求
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp smartSheetDeleteSheet(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException;

  /**
   * 更新智能表格子表.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99898">更新子表</a></p>
   *
   * @param request 智能表格请求
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp smartSheetUpdateSheet(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException;

  /**
   * 查询智能表格视图.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101155">查询视图</a></p>
   *
   * @param request 智能表格请求
   * @return 智能表格视图
   * @throws WxErrorException the wx error exception
   */
  WxCpDocSmartSheetResult smartSheetGetViews(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException;

  /**
   * 添加智能表格视图.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99900">添加视图</a></p>
   *
   * @param request 智能表格请求
   * @return 智能表格视图
   * @throws WxErrorException the wx error exception
   */
  WxCpDocSmartSheetResult smartSheetAddView(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException;

  /**
   * 删除智能表格视图.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99901">删除视图</a></p>
   *
   * @param request 智能表格请求
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp smartSheetDeleteViews(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException;

  /**
   * 更新智能表格视图.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99902">更新视图</a></p>
   *
   * @param request 智能表格请求
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp smartSheetUpdateView(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException;

  /**
   * 查询智能表格字段.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101157">查询字段</a></p>
   *
   * @param request 智能表格请求
   * @return 智能表格字段
   * @throws WxErrorException the wx error exception
   */
  WxCpDocSmartSheetResult smartSheetGetFields(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException;

  /**
   * 添加智能表格字段.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99904">添加字段</a></p>
   *
   * @param request 智能表格请求
   * @return 智能表格字段
   * @throws WxErrorException the wx error exception
   */
  WxCpDocSmartSheetResult smartSheetAddFields(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException;

  /**
   * 删除智能表格字段.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99905">删除字段</a></p>
   *
   * @param request 智能表格请求
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp smartSheetDeleteFields(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException;

  /**
   * 更新智能表格字段.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99906">更新字段</a></p>
   *
   * @param request 智能表格请求
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp smartSheetUpdateFields(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException;

  /**
   * 查询智能表格记录.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101158">查询记录</a></p>
   *
   * @param request 智能表格请求
   * @return 智能表格记录
   * @throws WxErrorException the wx error exception
   */
  WxCpDocSmartSheetResult smartSheetGetRecords(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException;

  /**
   * 添加智能表格记录.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99907">添加记录</a></p>
   *
   * @param request 智能表格请求
   * @return 智能表格记录
   * @throws WxErrorException the wx error exception
   */
  WxCpDocSmartSheetResult smartSheetAddRecords(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException;

  /**
   * 删除智能表格记录.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99908">删除记录</a></p>
   *
   * @param request 智能表格请求
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp smartSheetDeleteRecords(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException;

  /**
   * 更新智能表格记录.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99909">更新记录</a></p>
   *
   * @param request 智能表格请求
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp smartSheetUpdateRecords(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101100">添加智能表格字段编组，每个子表最多 150 个编组</a>。
   *
   * @param request 文档 ID、子表 ID、编组名称及可选字段列表
   * @return 新增的编组
   * @throws WxErrorException 企业微信接口调用失败
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default WxCpDocSmartSheetFieldGroupResult smartSheetAddFieldGroup(
    @NonNull WxCpDocSmartSheetFieldGroupRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供智能表格字段编组");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101102">批量删除智能表格字段编组</a>。
   *
   * @param request 文档 ID、子表 ID 和待删除的编组 ID 列表
   * @return 删除结果
   * @throws WxErrorException 企业微信接口调用失败
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default WxCpBaseResp smartSheetDeleteFieldGroups(@NonNull WxCpDocSmartSheetFieldGroupRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供智能表格字段编组");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101101">更新智能表格字段编组</a>。
   *
   * @param request 文档 ID、子表 ID、编组 ID 及待修改的名称或字段列表
   * @return 更新后的编组
   * @throws WxErrorException 企业微信接口调用失败
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default WxCpDocSmartSheetFieldGroupResult smartSheetUpdateFieldGroup(
    @NonNull WxCpDocSmartSheetFieldGroupRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供智能表格字段编组");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101103">分页查询智能表格字段编组</a>。
   *
   * @param request 文档 ID、子表 ID 及可选分页参数
   * @return 编组列表、总数及下一页偏移量
   * @throws WxErrorException 企业微信接口调用失败
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default WxCpDocSmartSheetFieldGroupResult smartSheetGetFieldGroups(
    @NonNull WxCpDocSmartSheetFieldGroupRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供智能表格字段编组");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/100989">分页查询智能表格自动化创建的群聊</a>。
   *
   * @param request 自建应用创建的智能表格 ID、可选游标和分页大小
   * @return 群聊 ID 和分页信息，依据 hasMore 判断是否继续翻页
   * @throws WxErrorException 企业微信接口调用失败
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default WxCpDocSmartSheetGroupChatResult smartSheetListGroupChats(
    @NonNull WxCpDocSmartSheetGroupChatRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供智能表格群聊管理");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101028">查询智能表格自动化创建的群聊会话</a>。
   *
   * @param request 自建应用创建的智能表格 ID 和群聊 ID
   * @return 群名称、群主及本企业成员
   * @throws WxErrorException 企业微信接口调用失败
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default WxCpDocSmartSheetGroupChatResult smartSheetGetGroupChat(
    @NonNull WxCpDocSmartSheetGroupChatRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供智能表格群聊管理");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101029">修改智能表格自动化创建的群聊，同一群聊须串行修改</a>。
   *
   * @param request 智能表格 ID、群聊 ID 和待变更的群主或成员
   * @return 修改结果
   * @throws WxErrorException 企业微信接口调用失败
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default WxCpBaseResp smartSheetUpdateGroupChat(@NonNull WxCpDocSmartSheetGroupChatRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供智能表格群聊管理");
  }

  /**
   * 创建收集表
   * 该接口用于创建收集表。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/create_collect?access_token=ACCESS_TOKEN
   *
   * @param request 创建收集表请求
   * @return 创建收集表结果
   * @throws WxErrorException the wx error exception
   */
  WxCpFormCreateResult formCreate(@NonNull WxCpFormCreateRequest request) throws WxErrorException;

  /**
   * 编辑收集表
   * 该接口用于编辑收集表。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/modify_collect?access_token=ACCESS_TOKEN
   *
   * @param request 编辑收集表请求
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp formModify(@NonNull WxCpFormModifyRequest request) throws WxErrorException;

  /**
   * 创建收集表（新版标准路径 /cgi-bin/wedoc/create_form）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97462">创建收集表</a></p>
   *
   * @param request 创建收集表请求
   * @return 创建收集表结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpFormCreateResult createForm(@NonNull WxCpFormCreateRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持通过 /cgi-bin/wedoc/create_form 创建收集表");
  }

  /**
   * 编辑收集表（新版标准路径 /cgi-bin/wedoc/modify_form）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97816">编辑收集表</a></p>
   *
   * @param request 编辑收集表请求
   * @return 响应基类
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpBaseResp modifyForm(@NonNull WxCpFormModifyRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持通过 /cgi-bin/wedoc/modify_form 编辑收集表");
  }

  /**
   * 获取收集表信息
   * 该接口用于读取收集表的信息。
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97817">获取收集表信息</a></p>
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/get_form_info?access_token=ACCESS_TOKEN
   *
   * @param formId 收集表id
   * @return 收集表信息
   * @throws WxErrorException the wx error exception
   */
  WxCpFormInfoResult formInfo(@NonNull String formId) throws WxErrorException;

  /**
   * 获取收集表统计信息
   * 该接口用于获取收集表的统计信息、已回答成员列表和未回答成员列表。
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97818">收集表的统计信息查询</a></p>
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/get_form_statistic?access_token=ACCESS_TOKEN
   *
   * @param requests 收集表统计请求数组
   * @return 收集表统计结果（包含 statistic_list）
   * @throws WxErrorException the wx error exception
   */
  WxCpFormStatisticResult formStatistic(@NonNull List<WxCpFormStatisticRequest> requests) throws WxErrorException;

  /**
   * 单个收集表统计查询的兼容封装，底层仍按官方数组请求发送。
   *
   * @param request 收集表统计请求
   * @return 收集表统计信息
   * @throws WxErrorException the wx error exception
   */
  default WxCpFormStatistic formStatistic(@NonNull WxCpFormStatisticRequest request) throws WxErrorException {
    WxCpFormStatisticResult result = formStatistic(Collections.singletonList(request));
    List<WxCpFormStatistic> list = result == null ? null : result.getStatisticList();
    return list == null || list.isEmpty() ? null : list.get(0);
  }

  /**
   * 获取收集表答案
   * 该接口用于读取收集表的答案。
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97819">读取收集表答案</a></p>
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: https://qyapi.weixin.qq.com/cgi-bin/wedoc/get_form_answer?access_token=ACCESS_TOKEN
   *
   * @param request 收集表答案请求
   * @return 收集表答案
   * @throws WxErrorException the wx error exception
   */
  WxCpFormAnswer formAnswer(@NonNull WxCpFormAnswerRequest request) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99516">批量分配文档高级功能账号</a>。
   *
   * @param userIds 应用可见范围内的成员 userid，单次最多 100 个
   * @return 分配成功与失败的成员列表
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpWeDocVipResult batchAddVipUsers(List<String> userIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持批量分配文档高级功能账号");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99935">查询智能表格子表权限</a>。
   *
   * @param docId 智能表格 ID
   * @param type 1 为全员权限，2 为成员额外权限
   * @param ruleIds 查询额外权限时可指定规则 ID 列表，全员权限传 null
   * @return 子表的字段、记录和视图权限规则
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpDocSmartSheetRuleList smartSheetGetSheetPrivilege(String docId, int type, List<Long> ruleIds)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持查询智能表格子表权限");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99935">更新智能表格子表权限</a>。
   *
   * @param request 全员或成员额外权限，成员额外权限需指定规则 ID
   * @return 更新结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpBaseResp smartSheetUpdateSheetPrivilege(@NonNull WxCpDocSmartSheetPrivilegeRequest request)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持更新智能表格子表权限");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99935">新增智能表格成员额外权限规则</a>。
   *
   * @param docId 智能表格 ID
   * @param name 不可重复的规则名称，每个智能表格至多 20 条成员额外权限规则
   * @return 新建的规则 ID
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpDocSmartSheetRuleResult smartSheetCreatePrivilegeRule(String docId, String name)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持新增智能表格成员额外权限规则");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99935">更新智能表格额外权限规则的成员</a>。
   *
   * @param docId 智能表格 ID
   * @param ruleId 成员额外权限规则 ID，最多可设置 50 个成员
   * @param addUserIds 待新增的成员 userid，无新增传 null
   * @param deleteUserIds 待移除的成员 userid，无移除传 null
   * @return 成员调整结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpBaseResp smartSheetModifyPrivilegeRuleMembers(
    String docId, long ruleId, List<String> addUserIds,
    List<String> deleteUserIds)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持更新智能表格额外权限规则的成员");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99935">删除智能表格成员额外权限规则</a>。
   *
   * @param docId 智能表格 ID
   * @param ruleIds 需要删除的成员额外权限规则 ID 列表，不能为空
   * @return 删除结果
   * @throws IllegalArgumentException 规则 ID 列表为空
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpBaseResp smartSheetDeletePrivilegeRules(String docId, List<Long> ruleIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持删除智能表格成员额外权限规则");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99517">文档批量撤销高级功能账号</a>。
   * 仅限已配置文档调用权限的自建应用。
   *
   * @param userIds 应用可见范围内的成员ID，单次最多100名
   * @return 成功和失败的成员ID列表
   * @throws IllegalArgumentException 成员列表为空、含空白ID或超过100名
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpWeDocVipResult batchDeleteVipUsers(List<String> userIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持文档批量撤销高级功能账号");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99518">文档分页查询高级功能账号</a>。
   * 仅限已配置文档调用权限的自建应用。
   *
   * @param cursor 上一页返回的游标，首页可传null
   * @param limit 每页数量，默认100，最大200
   * @return 账号列表及下一页游标，应按has_more判断是否继续查询
   * @throws IllegalArgumentException 每页数量超出范围
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpWeDocVipPage listVipUsers(String cursor, Integer limit) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持文档分页查询高级功能账号");
  }

  /**
   * 获取文档数据（新版结构化文档树）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101161">获取文档数据</a></p>
   *
   * @param docId 文档的 docid，不能为空
   * @return 文档版本与树形内容根节点
   * @throws IllegalArgumentException docId 为空
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpDocDocumentGetResult documentGet(String docId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取文档数据");
  }

  /**
   * 批量编辑文档内容（新版接口）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97626">编辑文档内容</a></p>
   *
   * @param request 批量编辑请求（最多支持 30 个操作）
   * @return 响应基类
   * @throws IllegalArgumentException 请求参数不合法
   * @throws WxErrorException         企业微信接口调用失败
   */
  default WxCpBaseResp documentBatchUpdate(@NonNull WxCpDocDocumentBatchUpdateRequest request)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持新版批量编辑文档内容");
  }

  /**
   * 上传文档图片（新版 Base64 JSON 上传接口）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99933">上传图片</a></p>
   *
   * @param docId         文档的 docid，不能为空
   * @param base64Content 图片内容 Base64 编码字符串（不含 data URI 前缀），不能为空
   * @return 上传图片响应（含 url、height、width、size）
   * @throws IllegalArgumentException 参数为空
   * @throws WxErrorException         企业微信接口调用失败
   */
  default WxCpDocBase64ImageUploadResult docImageUpload(String docId, String base64Content) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持新版上传文档图片");
  }

  /**
   * 上传文档文件（Base64 JSON 上传接口，原始文件不超过 10MB）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101870">上传文件</a></p>
   *
   * @param request 上传文件请求（docid、file_name、file_base64_content）
   * @return 上传结果（含 file_url）
   * @throws IllegalArgumentException 参数不合法
   * @throws WxErrorException         企业微信接口调用失败
   */
  default WxCpDocFileUploadResult docFileUpload(@NonNull WxCpDocFileUploadRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持上传文档文件");
  }

  /**
   * 文档大文件分块上传初始化.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101871">文件分块上传</a></p>
   *
   * @param request 初始化请求（docid、file_name、size、block_sha）
   * @return 初始化响应（含 upload_key 或秒传命中时的 file_url）
   * @throws IllegalArgumentException 参数不合法
   * @throws WxErrorException         企业微信接口调用失败
   */
  default WxCpDocFileUploadInitResult docFileUploadInit(@NonNull WxCpDocFileUploadInitRequest request)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持文档分块上传初始化");
  }

  /**
   * 文档大文件分块上传分片.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101871">文件分块上传</a></p>
   *
   * @param request 分片上传请求（upload_key、index 从 1 开始、file_base64_content）
   * @return 响应基类
   * @throws IllegalArgumentException 参数不合法
   * @throws WxErrorException         企业微信接口调用失败
   */
  default WxCpBaseResp docFileUploadPart(@NonNull WxCpDocFileUploadPartRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持文档分块上传分片");
  }

  /**
   * 文档大文件分块上传完成.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101871">文件分块上传</a></p>
   *
   * @param uploadKey 上传凭证（由 docFileUploadInit 返回）
   * @return 上传结果（含 file_url）
   * @throws IllegalArgumentException uploadKey 为空
   * @throws WxErrorException         企业微信接口调用失败
   */
  default WxCpDocFileUploadResult docFileUploadFinish(String uploadKey) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持文档分块上传完成");
  }

  /**
   * 通过工作表 Webhook 地址向智能表格添加记录（无需 access_token）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101240">智能表格工作表Webhook-添加记录</a></p>
   *
   * @param webhookUrl 工作表开启「接收外部数据」获取到的完整 Webhook 地址
   * @param request    待添加记录请求参数
   * @return 添加成功的记录结果
   * @throws IllegalArgumentException webhookUrl 或 request 参数不合法
   * @throws WxErrorException         企业微信接口调用失败或网络异常
   */
  default WxCpDocSmartSheetWebhookResult smartSheetWebhookAddRecords(
      String webhookUrl, WxCpDocSmartSheetWebhookRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持通过 Webhook 向智能表格添加记录");
  }

  /**
   * 通过工作表 Webhook Key 向智能表格添加记录（无需 access_token）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101240">智能表格工作表Webhook-添加记录</a></p>
   *
   * @param key     工作表 Webhook 地址中的 key 参数
   * @param request 待添加记录请求参数
   * @return 添加成功的记录结果
   * @throws IllegalArgumentException key 或 request 参数不合法
   * @throws WxErrorException         企业微信接口调用失败或网络异常
   */
  default WxCpDocSmartSheetWebhookResult smartSheetWebhookAddRecordsByKey(
      String key, WxCpDocSmartSheetWebhookRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持通过 Webhook Key 向智能表格添加记录");
  }

  /**
   * 通过工作表 Webhook 地址更新智能表格记录（无需 access_token）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101241">智能表格工作表Webhook-更新记录</a></p>
   *
   * @param webhookUrl 工作表开启「接收外部数据」获取到的完整 Webhook 地址
   * @param request    待更新记录请求参数（须含 update_records 与非空 record_id）
   * @return 更新成功的记录结果
   * @throws IllegalArgumentException webhookUrl 或 request 参数不合法
   * @throws WxErrorException         企业微信接口调用失败或网络异常
   */
  default WxCpDocSmartSheetWebhookResult smartSheetWebhookUpdateRecords(
      String webhookUrl, WxCpDocSmartSheetWebhookRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持通过 Webhook 更新智能表格记录");
  }

  /**
   * 通过工作表 Webhook Key 更新智能表格记录（无需 access_token）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101241">智能表格工作表Webhook-更新记录</a></p>
   *
   * @param key     工作表 Webhook 地址中的 key 参数
   * @param request 待更新记录请求参数（须含 update_records 与非空 record_id）
   * @return 更新成功的记录结果
   * @throws IllegalArgumentException key 或 request 参数不合法
   * @throws WxErrorException         企业微信接口调用失败或网络异常
   */
  default WxCpDocSmartSheetWebhookResult smartSheetWebhookUpdateRecordsByKey(
      String key, WxCpDocSmartSheetWebhookRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持通过 Webhook Key 更新智能表格记录");
  }
}
