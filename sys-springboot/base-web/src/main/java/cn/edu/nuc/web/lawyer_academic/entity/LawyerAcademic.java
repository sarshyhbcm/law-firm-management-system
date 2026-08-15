package cn.edu.nuc.web.lawyer_academic.entity;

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
 * 律师学术成果表
 * </p>
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("lawyer_academic")
@Schema(name = "LawyerAcademic", description = "律师学术成果表")
public class LawyerAcademic extends Model<LawyerAcademic> {

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "律师ID(逻辑外键)")
    @TableField("lawyer_id")
    private Long lawyerId;

    @Schema(description = "论文题目")
    @TableField("paper_title")
    private String paperTitle;

    @Schema(description = "发表日期")
    @TableField("publish_date")
    private Date publishDate;

    @Schema(description = "期刊期数")
    @TableField("journal_issue")
    private String journalIssue;

    @Schema(description = "出版社")
    @TableField("publisher")
    private String publisher;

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
