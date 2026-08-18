package cn.edu.nuc.web.contract_retrieve.entity;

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
@TableName("contract_retrieve")
@Schema(name = "ContractRetrieve", description = "合同收回记录表")
public class ContractRetrieve extends Model<ContractRetrieve> {

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "合同ID(逻辑外键)")
    @TableField("contract_id")
    private Long contractId;

    @Schema(description = "收回日期")
    @TableField("retrieve_date")
    private Date retrieveDate;

    @Schema(description = "合同PDF电子版地址")
    @TableField("pdf_url")
    private String pdfUrl;

    @Schema(description = "提交律师ID(逻辑外键)")
    @TableField("submit_lawyer_id")
    private Long submitLawyerId;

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