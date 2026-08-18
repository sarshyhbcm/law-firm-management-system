package cn.edu.nuc.web.invoice_import_log.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

@Getter
@Setter
@Accessors(chain = true)
@TableName("invoice_import_log")
@Schema(name = "InvoiceImportLog", description = "发票导入记录表")
public class InvoiceImportLog extends Model<InvoiceImportLog> {

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "导入年度")
    @TableField("year")
    private Integer year;

    @Schema(description = "原文件名")
    @TableField("file_name")
    private String fileName;

    @Schema(description = "Excel文件地址(留存)")
    @TableField("file_url")
    private String fileUrl;

    @Schema(description = "成功条数")
    @TableField("success_count")
    private Integer successCount;

    @Schema(description = "失败条数")
    @TableField("fail_count")
    private Integer failCount;

    @Schema(description = "导入人ID")
    @TableField("import_user_id")
    private Long importUserId;

    @TableField("create_time")
    private Date createTime;

    @Schema(description = "删除标识 0正常 1删除")
    @TableField("del_flag")
    private Byte delFlag;

    @Override
    public Serializable pkVal() {
        return this.id;
    }
}