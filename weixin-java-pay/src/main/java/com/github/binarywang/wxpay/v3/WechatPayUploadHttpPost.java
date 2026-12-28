package com.github.binarywang.wxpay.v3;

import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.mime.HttpMultipartMode;
import org.apache.http.entity.mime.MultipartEntityBuilder;

import java.io.InputStream;
import java.net.URI;
import java.net.URLConnection;

public class WechatPayUploadHttpPost extends HttpPost {

  private String meta;

  private WechatPayUploadHttpPost(URI uri, String meta) {
    super(uri);

    this.meta = meta;
  }

  public String getMeta() {
    return meta;
  }

  public static class Builder {

    private String fileName;
    private String fileSha256;
    private InputStream fileInputStream;
    private ContentType fileContentType;
    private URI uri;
    private String customMeta;

    public Builder(URI uri) {
      this.uri = uri;
    }

    private Builder withMedia(String fileName, String fileSha256, InputStream inputStream) {
      this.fileName = fileName;
      this.fileSha256 = fileSha256;
      this.fileInputStream = inputStream;

      String mimeType = URLConnection.guessContentTypeFromName(fileName);
      if (mimeType == null) {
        // guess this is a video uploading
        this.fileContentType = ContentType.APPLICATION_OCTET_STREAM;
      } else {
        this.fileContentType = ContentType.create(mimeType);
      }
      return this;
    }

    public Builder withImage(String fileName, String fileSha256, InputStream inputStream) {
      return withMedia(fileName, fileSha256, inputStream);
    }

    public Builder withVideo(String fileName, String fileSha256, InputStream inputStream) {
      return withMedia(fileName, fileSha256, inputStream);
    }

    /**
     * 服务商电子发票文件上传。该接口签名和 multipart 的 meta 均使用业务元信息。
     */
    public Builder withFapiaoFile(String fileName, String meta, InputStream inputStream) {
      this.fileName = fileName;
      this.fileInputStream = inputStream;
      this.customMeta = meta;
      return this;
    }

    public WechatPayUploadHttpPost buildFapiaoFile() {
      if (fileName == null || fileInputStream == null || customMeta == null || uri == null) {
        throw new IllegalArgumentException("缺少电子发票文件上传信息");
      }
      return buildWithMeta(fileName, customMeta, fileInputStream);
    }

    /**
     * 构造使用业务自定义元信息的文件上传请求，签名与表单使用同一份 JSON。
     *
     * @param fileName 已校验的文件名
     * @param meta 参与签名的元信息 JSON
     * @param input 文件内容，调用方在请求结束后关闭
     * @return 包含 file 和 meta 两个表单项的请求
     * @throws IllegalArgumentException 缺少上传参数
     */
    public WechatPayUploadHttpPost buildWithMeta(String fileName, String meta, InputStream input) {
      if (fileName == null || meta == null || input == null || uri == null) {
        throw new IllegalArgumentException("缺少文件上传信息");
      }
      String mime = URLConnection.guessContentTypeFromName(fileName);
      ContentType type = mime == null ? ContentType.APPLICATION_OCTET_STREAM : ContentType.create(mime);
      WechatPayUploadHttpPost request = new WechatPayUploadHttpPost(uri, meta);
      MultipartEntityBuilder entityBuilder = MultipartEntityBuilder.create();
      entityBuilder.setMode(HttpMultipartMode.RFC6532)
        .addBinaryBody("file", input, type, fileName)
        .addTextBody("meta", meta, ContentType.APPLICATION_JSON);
      request.setEntity(entityBuilder.build());
      request.addHeader("Accept", ContentType.APPLICATION_JSON.toString());
      return request;
    }

    public WechatPayUploadHttpPost build() {
      if (fileName == null || fileSha256 == null || fileInputStream == null) {
        throw new IllegalArgumentException("缺少待上传文件信息");
      }

      if (uri == null) {
        throw new IllegalArgumentException("缺少上传文件接口URL");
      }

      String meta = String.format("{\"filename\":\"%s\",\"sha256\":\"%s\"}", fileName, fileSha256);
      WechatPayUploadHttpPost request = new WechatPayUploadHttpPost(uri, meta);

      MultipartEntityBuilder entityBuilder = MultipartEntityBuilder.create();
      entityBuilder.setMode(HttpMultipartMode.RFC6532)
        .addBinaryBody("file", fileInputStream, fileContentType, fileName)
        .addTextBody("meta", meta, ContentType.APPLICATION_JSON);

      request.setEntity(entityBuilder.build());
      request.addHeader("Accept", ContentType.APPLICATION_JSON.toString());

      return request;
    }

    /**
     * 平台收付通（注销申请）-图片上传-图片上传
     * https://pay.weixin.qq.com/docs/partner/apis/ecommerce-cancel/media/upload-media.html
     * @return WechatPayUploadHttpPost
     */
    public WechatPayUploadHttpPost buildEcommerceAccount() {
      if (fileName == null || fileSha256 == null || fileInputStream == null) {
        throw new IllegalArgumentException("缺少待上传图片文件信息");
      }

      if (uri == null) {
        throw new IllegalArgumentException("缺少上传图片接口URL");
      }

      String meta = String.format("{\"file_name\":\"%s\",\"file_digest\":\"%s\"}", fileName, fileSha256);
      WechatPayUploadHttpPost request = new WechatPayUploadHttpPost(uri, meta);

      MultipartEntityBuilder entityBuilder = MultipartEntityBuilder.create();
      entityBuilder.setMode(HttpMultipartMode.RFC6532)
        .addBinaryBody("file", fileInputStream, fileContentType, fileName)
        .addTextBody("meta", meta, ContentType.APPLICATION_JSON);

      request.setEntity(entityBuilder.build());
      request.addHeader("Accept", ContentType.APPLICATION_JSON.toString());

      return request;
    }
  }
}
