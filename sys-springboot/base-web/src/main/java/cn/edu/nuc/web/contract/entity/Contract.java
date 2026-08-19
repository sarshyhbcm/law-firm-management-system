package cn.edu.nuc.web.contract.entity;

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
@TableName("contract")
@Schema(name = "Contract", description = "委托代理合同主表")
public class Contract extends Model<Contract> {

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "合同号")
    @TableField("contract_no")
    private String contractNo;

    @Schema(description = "合同/案件类型")
    @TableField("contract_type")
    private String contractType;

    @Schema(description = "案由")
    @TableField("cause")
    private String cause;

    @Schema(description = "委托人")
    @TableField("client_name")
    private String clientName;

    @Schema(description = "承办律师ID(逻辑外键)")
    @TableField("lawyer_id")
    private Long lawyerId;

    @Schema(description = "合同领用日期")
    @TableField("receive_date")
    private Date receiveDate;

    @Schema(description = "签订日期")
    @TableField("sign_date")
    private Date signDate;

    @Schema(description = "合同金额(收案金额)")
    @TableField("contract_amount")
    private BigDecimal contractAmount;

    @Schema(description = "管理费")
    @TableField("manage_fee")
    private BigDecimal manageFee;

    @Schema(description = "开票金额累计")
    @TableField("invoice_amount")
    private BigDecimal invoiceAmount;

    @Schema(description = "收据收费金额累计")
    @TableField("receipt_amount")
    private BigDecimal receiptAmount;

    @Schema(description = "是否开票业务 0否 1是")
    @TableField("is_invoice")
    private Byte isInvoice;

    @Schema(description = "缴费时间")
    @TableField("pay_time")
    private Date payTime;

    @Schema(description = "状态 1在用 2已变更 3已解除 4已收回")
    @TableField("status")
    private Byte status;

    @Schema(description = "合同PDF电子版地址")
    @TableField("contract_pdf_url")
    private String contractPdfUrl;

    @Schema(description = "备注")
    @TableField("remark")
    private String remark;

    @TableField("create_time")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;

    @Schema(description = "删除标识 0正常 1删除")
    @TableField("del_flag")
    private Byte delFlag;

    @Schema(description = "已收金额（只统计已支付的收费记录，非表字段）")
    @TableField(exist = false)
    private java.math.BigDecimal paidAmount;

    @Override
    public Serializable pkVal() {
        return this.id;
    }
}
