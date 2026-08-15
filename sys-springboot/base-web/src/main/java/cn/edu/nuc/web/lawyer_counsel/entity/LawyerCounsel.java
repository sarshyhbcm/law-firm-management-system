package cn.edu.nuc.web.lawyer_counsel.entity;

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

/**
 * <p>
 * 律师常年法律顾问服务单位表
 * </p>
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("lawyer_counsel")
@Schema(name = "LawyerCounsel", description = "律师常年法律顾问服务单位表")
public class LawyerCounsel extends Model<LawyerCounsel> {

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "律师ID(逻辑外键)")
    @TableField("lawyer_id")
    private Long lawyerId;

    @Schema(description = "常年法律顾问服务单位名称")
    @TableField("unit_name")
    private String unitName;

    @Schema(description = "服务开始日期")
    @TableField("start_date")
    private Date startDate;

    @Schema(description = "服务结束日期")
    @TableField("end_date")
    private Date endDate;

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
