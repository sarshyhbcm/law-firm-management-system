package cn.edu.nuc.web.seal_use_log.entity;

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
@TableName("seal_use_log")
@Schema(name = "SealUseLog", description = "印章使用登记表")
public class SealUseLog extends Model<SealUseLog> {

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "用印日期")
    @TableField("use_date")
    private Date useDate;

    @Schema(description = "用印原因")
    @TableField("reason")
    private String reason;

    @Schema(description = "份数")
    @TableField("copies")
    private Integer copies;

    @Schema(description = "公章种类")
    @TableField("seal_type")
    private String sealType;

    @Schema(description = "经办律师ID(逻辑外键)")
    @TableField("lawyer_id")
    private Long lawyerId;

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
