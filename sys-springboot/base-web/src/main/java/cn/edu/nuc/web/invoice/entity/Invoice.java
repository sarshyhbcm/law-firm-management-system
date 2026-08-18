package cn.edu.nuc.web.invoice.entity;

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
import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@Accessors(chain = true)
@TableName("invoice")
@Schema(name = "Invoice", description = "发票登记表")
public class Invoice extends Model<Invoice> {

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "发票号码")
    @TableField("invoice_no")
    private String invoiceNo;

    @Schema(description = "发票代码")
    @TableField("invoice_code")
    private String invoiceCode;

    @Schema(description = "开票日期")
    @TableField("invoice_date")
    private Date invoiceDate;

    @Schema(description = "购买方名称")
    @TableField("buyer_name")
    private String buyerName;

    @Schema(description = "销售方名称")
    @TableField("seller_name")
    private String sellerName;

    @Schema(description = "金额(不含税)")
    @TableField("amount")
    private BigDecimal amount;

    @Schema(description = "税额")
    @TableField("tax_amount")
    private BigDecimal taxAmount;

    @Schema(description = "价税合计")
    @TableField("total_amount")
    private BigDecimal totalAmount;

    @Schema(description = "备注")
    @TableField("remark")
    private String remark;

    @Schema(description = "承办律师ID(逻辑外键,可空)")
    @TableField("lawyer_id")
    private Long lawyerId;

    @Schema(description = "关联合同ID(逻辑外键,可空)")
    @TableField("contract_id")
    private Long contractId;

    @Schema(description = "归档附件(合同原件)地址")
    @TableField("archive_url")
    private String archiveUrl;

    @Schema(description = "是否已归档 0否 1是")
    @TableField("is_archived")
    private Byte isArchived;

    @Schema(description = "导入批次号")
    @TableField("import_batch")
    private String importBatch;

    @Schema(description = "所属年度")
    @TableField("import_year")
    private Integer importYear;

    @TableField("create_time")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;

    @Schema(description = "删除标识 0正常 1删除")
    @TableField("del_flag")
    private Byte delFlag;

    @Override
    public Serializable pkVal() {
        return this.id;
    }
}