package cn.edu.nuc.web.lawyer_join_apply.entity;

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
@TableName("lawyer_join_apply")
@Schema(name = "LawyerJoinApply", description = "入所申请表")
public class LawyerJoinApply extends Model<LawyerJoinApply> {

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "姓名")
    @TableField("name")
    private String name;

    @Schema(description = "性别 1男 0女")
    @TableField("gender")
    private Byte gender;

    @Schema(description = "年龄")
    @TableField("age")
    private Integer age;

    @Schema(description = "学历")
    @TableField("education")
    private String education;

    @Schema(description = "毕业院校")
    @TableField("graduate_school")
    private String graduateSchool;

    @Schema(description = "入所类别 专职/兼职/实习")
    @TableField("apply_type")
    private String applyType;

    @Schema(description = "指导老师")
    @TableField("tutor")
    private String tutor;

    @Schema(description = "实习考察期")
    @TableField("intern_period")
    private String internPeriod;

    @Schema(description = "是否通过法律资格考试 0否 1是")
    @TableField("is_passed_law_exam")
    private Byte isPassedLawExam;

    @Schema(description = "证书类别 A/C")
    @TableField("cert_category")
    private String certCategory;

    @Schema(description = "资格证号")
    @TableField("qualification_no")
    private String qualificationNo;

    @Schema(description = "个人简介")
    @TableField("resume_text")
    private String resumeText;

    @Schema(description = "状态 1待确认 2通过 3驳回")
    @TableField("status")
    private Byte status;

    @Schema(description = "驳回原因")
    @TableField("reject_reason")
    private String rejectReason;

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