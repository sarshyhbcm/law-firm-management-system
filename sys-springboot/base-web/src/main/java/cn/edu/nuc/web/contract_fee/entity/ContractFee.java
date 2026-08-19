package cn.edu.nuc.web.contract_fee.entity;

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
@TableName("contract_fee")
@Schema(name = "ContractFee", description = "合同收费明细表")
public class ContractFee extends Model<ContractFee> {

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "合同ID(逻辑外键)")
    @TableField("contract_id")
    private Long contractId;

    @Schema(description = "收费律师ID(逻辑外键)")
    @TableField("lawyer_id")
    private Long lawyerId;

    @Schema(description = "收费类型 1开票 2收据")
    @TableField("fee_type")
    private Byte feeType;

    @Schema(description = "本次收费金额")
    @TableField("amount")
    private BigDecimal amount;

    @Schema(description = "收费/开票日期")
    @TableField("fee_time")
    private Date feeTime;

    @Schema(description = "发票号")
    @TableField("invoice_no")
    private String invoiceNo;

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

    @Schema(description = "支付状态 0未支付 1已支付 2已退款")
    @TableField("pay_status")
    private String payStatus;

    @Schema(description = "支付宝交易号")
    @TableField("pay_trade_no")
    private String payTradeNo;

    @Schema(description = "支付时间")
    @TableField("pay_time")
    private String payTime;

    @Override
    public Serializable pkVal() {
        return this.id;
    }
}