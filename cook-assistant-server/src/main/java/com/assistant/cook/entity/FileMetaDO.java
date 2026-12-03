package com.assistant.cook.entity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.assistant.cook.common.entity.BaseDO;
import lombok.Getter;
import lombok.Setter;
/**
 * 文件元数据表(file_meta):上传文件的落库元数据,记录存储位置、访问策略与业务用途;
 * 业务表引用文件存本表 id,不存 URL。
 */
@TableName("file_meta")
@Getter
@Setter
public class FileMetaDO extends BaseDO {
    /** 存储类型:1=本地磁盘,2=MinIO(预留) */
    private Integer storageType;
    /** 存储对象键,如 public/2026/12/02/<32位十六进制>.jpg;前缀与 visibility 一致,不含域名 */
    private String storageKey;
    /** 访问策略:1=公开(直链免鉴权),2=私有(需登录且仅上传人) */
    private Integer visibility;
    /** 原始文件名,仅用于展示,不参与存储路径 */
    private String originalName;
    /** MIME 类型,由文件魔数判定,如 image/jpeg */
    private String contentType;
    /** 文件字节数 */
    private Long fileSize;
    /** 业务用途:recipe_cover=菜谱封面,recipe_step=菜谱步骤图,user_avatar=用户头像 */
    private String bizType;
    /** 创建人(上传人)user.id(逻辑关联,无外键) */
    private Long createBy;
    /** 最后修改人 user.id;元数据上传后不改,先建列备用 */
    private Long updateBy;
    /** 扩展属性 JSON 串,如 {"width":4032,"height":3024};键集合随文件类型开放,不作查询条件,无额外属性为 null */
    private String extraAttributes;
}
