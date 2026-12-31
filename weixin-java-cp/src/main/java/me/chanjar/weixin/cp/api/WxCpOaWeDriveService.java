package me.chanjar.weixin.cp.api;

import lombok.NonNull;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.oa.wedrive.*;

import java.util.List;

/**
 * 企业微信微盘相关接口.
 * <a href="https://developer.work.weixin.qq.com/document/path/93654">...</a>
 *
 * @author <a href="https://github.com/0katekate0">Wang_Wong</a> created on  2022-04-22
 */
public interface WxCpOaWeDriveService {

  /**
   * 新建空间
   * 该接口用于在微盘内新建空间，可以指定人创建空间。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/space_create?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 新建空间对应请求参数
   * @return spaceid （空间id）
   * @throws WxErrorException the wx error exception
   */
  WxCpSpaceCreateData spaceCreate(@NonNull WxCpSpaceCreateRequest request) throws WxErrorException;

  /**
   * 重命名空间
   * 该接口用于重命名已有空间，接收userid参数，以空间管理员身份来重命名。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/space_rename?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 重命名空间的请求参数
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp spaceRename(@NonNull WxCpSpaceRenameRequest request) throws WxErrorException;

  /**
   * 解散空间
   * 该接口用于解散已有空间，需要以空间管理员身份来解散。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/space_dismiss?access_token=ACCESS_TOKEN">...</a>
   *
   * @param spaceId the space id
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp spaceDismiss(@NonNull String spaceId) throws WxErrorException;

  /**
   * 获取空间信息
   * 该接口用于获取空间成员列表、信息、权限等信息。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/space_info?access_token=ACCESS_TOKEN">...</a>
   *
   * @param spaceId the space id
   * @return wx cp space info
   * @throws WxErrorException the wx error exception
   */
  WxCpSpaceInfo spaceInfo(@NonNull String spaceId) throws WxErrorException;

  /**
   * 添加成员/部门
   * 该接口用于对指定空间添加成员/部门，可一次性添加多个。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/space_acl_add?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 添加成员/部门请求参数
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp spaceAclAdd(@NonNull WxCpSpaceAclAddRequest request) throws WxErrorException;

  /**
   * 移除成员/部门
   * 该接口用于对指定空间移除成员/部门，操作者需要有移除权限。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/space_acl_del?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 移除成员/部门请求参数
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp spaceAclDel(@NonNull WxCpSpaceAclDelRequest request) throws WxErrorException;

  /**
   * 权限管理
   * 该接口用于修改空间权限，需要传入userid，修改权限范围继承传入用户的权限范围。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/space_setting?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 权限管理请求参数
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp spaceSetting(@NonNull WxCpSpaceSettingRequest request) throws WxErrorException;

  /**
   * 获取邀请链接
   * 该接口用于获取空间邀请分享链接。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/space_share?access_token=ACCESS_TOKEN">...</a>
   *
   * @param spaceId the space id
   * @return wx cp space share
   * @throws WxErrorException the wx error exception
   */
  WxCpSpaceShare spaceShare(@NonNull String spaceId) throws WxErrorException;

  /**
   * 获取文件列表
   * 该接口用于获取指定地址下的文件列表。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/file_list?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 获取文件列表请求参数
   * @return wx cp file list
   * @throws WxErrorException the wx error exception
   */
  WxCpFileList fileList(@NonNull WxCpFileListRequest request) throws WxErrorException;

  /**
   * 上传文件
   * 该接口用于向微盘中的指定位置上传文件（spaceid/fatherid 和 selected_ticket 必须填且仅填其中一组）。
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97880">上传文件</a></p>
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/file_upload?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 上传文件请求参数
   * @return wx cp file upload
   * @throws WxErrorException the wx error exception
   */
  WxCpFileUpload fileUpload(@NonNull WxCpFileUploadRequest request) throws WxErrorException;

  /**
   * 下载文件
   * 该接口用于下载文件（fileid 和 selected_ticket 必须填且仅填其中一组参数）。
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97881">下载文件</a></p>
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/file_download?access_token=ACCESS_TOKEN">...</a>
   *
   * @param fileId         文件fileid（只支持下载普通文件，不支持下载文件夹或微文档）
   * @param selectedTicket 微盘和文件选择器jsapi返回的selectedTicket。若填此参数，则不需要填fileid。
   * @return {
   * "errcode": 0,
   * "errmsg": "ok",
   * "download_url": "DOWNLOAD_URL",
   * "cookie_name": "COOKIE_NAME",
   * "cookie_value": "COOKIE_VALUE"
   * }
   * @throws WxErrorException the wx error exception
   */
  WxCpFileDownload fileDownload(String fileId, String selectedTicket) throws WxErrorException;

  /**
   * 重命名文件
   * 该接口用于对指定文件进行重命名。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/file_rename?access_token=ACCESS_TOKEN">...</a>
   *
   * @param fileId  the file id
   * @param newName the new name
   * @return wx cp file rename
   * @throws WxErrorException the wx error exception
   */
  WxCpFileRename fileRename(@NonNull String fileId, @NonNull String newName) throws WxErrorException;

  /**
   * 新建文件夹/文档
   * 该接口用于在微盘指定位置新建文件夹、文档（更多文档接口能力可见文档API接口说明）。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/file_create?access_token=ACCESS_TOKEN">...</a>
   *
   * @param spaceId  空间spaceid
   * @param fatherId 父目录fileid, 在根目录时为空间spaceid
   * @param fileType 文件类型, 1:文件夹 3:文档(文档) 4:文档(表格)
   * @param fileName 文件名字（注意：文件名最多填255个字符, 英文算1个, 汉字算2个）
   * @return wx cp file create
   * @throws WxErrorException the wx error exception
   */
  WxCpFileCreate fileCreate(@NonNull String spaceId, @NonNull String fatherId, @NonNull Integer fileType,
                            @NonNull String fileName) throws WxErrorException;

  /**
   * 移动文件
   * 该接口用于将文件移动到指定位置。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/file_move?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 移动文件的请求参数
   * @return wx cp file move
   * @throws WxErrorException the wx error exception
   */
  WxCpFileMove fileMove(@NonNull WxCpFileMoveRequest request) throws WxErrorException;

  /**
   * 删除文件
   * 该接口用于删除指定文件。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/file_delete?access_token=ACCESS_TOKEN">...</a>
   *
   * @param fileIds 文件fileid列表
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp fileDelete(@NonNull List<String> fileIds) throws WxErrorException;

  /**
   * 文件信息
   * 该接口用于获取指定文件的信息。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/file_info?access_token=ACCESS_TOKEN">...</a>
   *
   * @param fileId the file id
   * @return wx cp file info
   * @throws WxErrorException the wx error exception
   */
  WxCpFileInfo fileInfo(@NonNull String fileId) throws WxErrorException;

  /**
   * 新增指定人
   * 该接口用于对指定文件添加指定人/部门。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/file_acl_add?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 新增指定人请求参数
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp fileAclAdd(@NonNull WxCpFileAclAddRequest request) throws WxErrorException;

  /**
   * 删除指定人
   * 该接口用于删除指定文件的指定人/部门。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/file_acl_del?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 请求参数
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp fileAclDel(@NonNull WxCpFileAclDelRequest request) throws WxErrorException;

  /**
   * 分享设置
   * 该接口用于文件的分享设置。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/file_setting?access_token=ACCESS_TOKEN">...</a>
   *
   * @param fileId    the file id
   * @param authScope the auth scope
   * @param auth      the auth
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp fileSetting(@NonNull String fileId, @NonNull Integer authScope, Integer auth) throws WxErrorException;

  /**
   * 获取分享链接
   * 该接口用于获取文件的分享链接。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/file_share?access_token=ACCESS_TOKEN">...</a>
   *
   * @param fileId the file id
   * @return wx cp file share
   * @throws WxErrorException the wx error exception
   */
  WxCpFileShare fileShare(@NonNull String fileId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99512">微盘批量分配高级功能账号</a>。
   * 仅限已配置微盘调用权限的自建应用。
   *
   * @param userIds 应用可见范围内的成员ID，单次最多100名
   * @return 成功和失败的成员ID列表
   * @throws IllegalArgumentException 成员列表为空、含空白ID或超过100名
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpWeDriveVipResult batchAddVipUsers(List<String> userIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持微盘批量分配高级功能账号");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99513">微盘批量撤销高级功能账号</a>。
   * 仅限已配置微盘调用权限的自建应用。
   *
   * @param userIds 应用可见范围内的成员ID，单次最多100名
   * @return 成功和失败的成员ID列表
   * @throws IllegalArgumentException 成员列表为空、含空白ID或超过100名
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpWeDriveVipResult batchDeleteVipUsers(List<String> userIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持微盘批量撤销高级功能账号");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99514">微盘分页查询高级功能账号</a>。
   * 仅限已配置微盘调用权限的自建应用。
   *
   * @param cursor 上一页返回的游标，首页可传null
   * @param limit 每页数量，默认100，最大200
   * @return 账号列表及下一页游标，应按has_more判断是否继续查询
   * @throws IllegalArgumentException 每页数量超出范围
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpWeDriveVipPage listVipUsers(String cursor, Integer limit) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持微盘分页查询高级功能账号");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97892">修改文件安全设置</a>。
   *
   * @param fileId 微盘在线文档的文件ID，仅支持在线文档
   * @param text 水印文字，null保持原样
   * @param marginType 水印密度，1低密度、2高密度，null保持原样
   * @param showVisitorName 是否展示访问人名称，null保持原样
   * @param showText 是否展示水印文字，null保持原样
   * @return 修改结果
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpBaseResp fileSecureSetting(
    String fileId, String text, Integer marginType, Boolean showVisitorName, Boolean showText)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前服务未实现修改文件安全设置");
  }

  /**
   * 获取空间信息（新版接口，含空间成员权限及完整安全设置）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97878">获取空间信息</a></p>
   *
   * @param spaceId 空间 ID，不能为空
   * @return 新版空间信息响应
   * @throws IllegalArgumentException spaceId 为空
   * @throws WxErrorException         企业微信接口调用失败
   */
  default WxCpWeDriveNewSpaceInfoResult newSpaceInfo(String spaceId) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务未实现新版获取空间信息");
  }

  /**
   * 获取文件的权限信息（分享范围、安全设置、继承权限、成员列表及水印）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97891">获取文件权限信息</a></p>
   *
   * @param fileId 文件 ID，不能为空
   * @return 文件权限信息响应
   * @throws IllegalArgumentException fileId 为空
   * @throws WxErrorException         企业微信接口调用失败
   */
  default WxCpWeDriveFilePermissionResult getFilePermission(String fileId) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务未实现获取文件权限信息");
  }

  /**
   * 获取微盘专业版信息.
   * <p>请求方式：POST（HTTPS）
   * 请求地址：<a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/mng_pro_info?access_token=ACCESS_TOKEN">mng_pro_info</a>
   * 文档：<a href="https://developer.work.weixin.qq.com/document/path/95856">微盘版本和容量管理</a></p>
   *
   * @return 微盘专业版信息
   * @throws WxErrorException 异常
   */
  default WxCpWeDriveProInfoResult getProInfo() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务未实现获取微盘专业版信息");
  }

  /**
   * 获取微盘容量信息.
   * <p>请求方式：POST（HTTPS）
   * 请求地址：<a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/mng_capacity?access_token=ACCESS_TOKEN">mng_capacity</a>
   * 文档：<a href="https://developer.work.weixin.qq.com/document/path/95856">微盘版本和容量管理</a></p>
   *
   * @return 微盘容量信息
   * @throws WxErrorException 异常
   */
  default WxCpWeDriveCapacityResult getCapacity() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务未实现获取微盘容量信息");
  }

  /**
   * 微盘大文件分块上传初始化.
   * <p>请求方式：POST（HTTPS）
   * 请求地址：<a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/file_upload_init?access_token=ACCESS_TOKEN">file_upload_init</a>
   * 文档：<a href="https://developer.work.weixin.qq.com/document/path/98004">文件分块上传</a></p>
   *
   * @param request 分块上传初始化请求（需提供 spaceid/fatherid 或 selected_ticket、文件名、大小及 block_sha 列表）
   * @return 初始化响应（含 upload_key 或秒传命中时的 fileid）
   * @throws WxErrorException 异常
   */
  default WxCpWeDriveFileUploadInitResult fileUploadInit(@NonNull WxCpWeDriveFileUploadInitRequest request)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前服务未实现微盘大文件分块上传初始化");
  }

  /**
   * 微盘大文件分块上传分片内容.
   * <p>请求方式：POST（HTTPS）
   * 请求地址：<a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/file_upload_part?access_token=ACCESS_TOKEN">file_upload_part</a>
   * 文档：<a href="https://developer.work.weixin.qq.com/document/path/98004">文件分块上传</a></p>
   *
   * @param request 分片上传请求（index 从 1 开始，file_base64_content 为纯 Base64 字符串）
   * @return 响应基类
   * @throws WxErrorException 异常
   */
  default WxCpBaseResp fileUploadPart(@NonNull WxCpWeDriveFileUploadPartRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务未实现微盘大文件分块上传分片");
  }

  /**
   * 微盘大文件分块上传完成.
   * <p>请求方式：POST（HTTPS）
   * 请求地址：<a href="https://qyapi.weixin.qq.com/cgi-bin/wedrive/file_upload_finish?access_token=ACCESS_TOKEN">file_upload_finish</a>
   * 文档：<a href="https://developer.work.weixin.qq.com/document/path/98004">文件分块上传</a></p>
   *
   * @param uploadKey 上传凭证（来自 file_upload_init 返回的 upload_key）
   * @return 完成响应（含 fileid）
   * @throws WxErrorException 异常
   */
  default WxCpWeDriveFileUploadFinishResult fileUploadFinish(String uploadKey) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务未实现微盘大文件分块上传完成");
  }
}
