package cn.edu.nuc.web.lawyer_transfer.entity;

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
@TableName("lawyer_transfer")
@Schema(name = "LawyerTransfer", description = "律师转所记录表")
public class LawyerTransfer extends Model<LawyerTransfer> {

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "律师ID(逻辑外键)")
    @TableField("lawyer_id")
    private Long lawyerId;

    @Schema(description = "转所类型 1转入 2转出")
    @TableField("transfer_type")
    private Byte transferType;

    @Schema(description = "原执业机构")
    @TableField("old_org")
    private String oldOrg;

    @Schema(description = "拟执业机构")
    @TableField("new_org")
    private String newOrg;

    @Schema(description = "转所日期")
    @TableField("transfer_date")
    private Date transferDate;

    @Schema(description = "审批表PDF地址")
    @TableField("approval_file_url")
    private String approvalFileUrl;

    @Schema(description = "状态 1待审核 2通过 3驳回")
    @TableField("status")
    private Byte status;

    @Schema(description = "驳回原因")
    @TableField("reject_reason")
    private String rejectReason;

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