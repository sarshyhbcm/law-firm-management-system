package cn.edu.nuc.web.lawyer_join_material.entity;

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
@TableName("lawyer_join_material")
@Schema(name = "LawyerJoinMaterial", description = "入所证件材料表")
public class LawyerJoinMaterial extends Model<LawyerJoinMaterial> {

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "入所申请ID(逻辑外键)")
    @TableField("apply_id")
    private Long applyId;

    @Schema(description = "材料类别")
    @TableField("material_type")
    private String materialType;

    @Schema(description = "文件地址,多个用英文逗号分隔")
    @TableField("file_url")
    private String fileUrl;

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