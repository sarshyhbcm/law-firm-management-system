package cn.edu.nuc.web.contract_receive.entity;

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
@TableName("contract_receive")
@Schema(name = "ContractReceive", description = "合同领用登记表")
public class ContractReceive extends Model<ContractReceive> {

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "合同号")
    @TableField("contract_no")
    private String contractNo;

    @Schema(description = "领用日期")
    @TableField("receive_date")
    private Date receiveDate;

    @Schema(description = "领取人")
    @TableField("receiver")
    private String receiver;

    @Schema(description = "合同是否交回 0否 1是")
    @TableField("is_returned")
    private Byte isReturned;

    @Schema(description = "委托人")
    @TableField("client_name")
    private String clientName;

    @Schema(description = "合同类型")
    @TableField("contract_type")
    private String contractType;

    @Schema(description = "案由")
    @TableField("cause")
    private String cause;

    @Schema(description = "合同/收据金额")
    @TableField("amount")
    private BigDecimal amount;

    @Schema(description = "管理费(开票业务填0)")
    @TableField("manage_fee")
    private BigDecimal manageFee;

    @Schema(description = "收案金额(开票业务填0)")
    @TableField("case_amount")
    private BigDecimal caseAmount;

    @Schema(description = "是否开票业务 0否 1是")
    @TableField("is_invoice")
    private Byte isInvoice;

    @Schema(description = "缴费时间")
    @TableField("pay_time")
    private Date payTime;

    @Schema(description = "主任填写栏(蓝色标注)")
    @TableField("director_fill")
    private String directorFill;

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

    @Override
    public Serializable pkVal() {
        return this.id;
    }
}
