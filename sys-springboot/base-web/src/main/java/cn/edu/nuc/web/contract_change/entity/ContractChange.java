package cn.edu.nuc.web.contract_change.entity;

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
@TableName("contract_change")
@Schema(name = "ContractChange", description = "合同变更记录表")
public class ContractChange extends Model<ContractChange> {

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "合同ID(逻辑外键)")
    @TableField("contract_id")
    private Long contractId;

    @Schema(description = "变更类型 1追加律师费 2退还律师费")
    @TableField("change_type")
    private Byte changeType;

    @Schema(description = "变更金额")
    @TableField("amount")
    private BigDecimal amount;

    @Schema(description = "变更前合同金额")
    @TableField("old_contract_amount")
    private BigDecimal oldContractAmount;

    @Schema(description = "变更后合同金额")
    @TableField("new_contract_amount")
    private BigDecimal newContractAmount;

    @Schema(description = "变更前管理费")
    @TableField("old_manage_fee")
    private BigDecimal oldManageFee;

    @Schema(description = "变更后管理费")
    @TableField("new_manage_fee")
    private BigDecimal newManageFee;

    @Schema(description = "情况说明附件地址")
    @TableField("explain_url")
    private String explainUrl;

    @Schema(description = "变更日期")
    @TableField("change_date")
    private Date changeDate;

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