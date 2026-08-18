package cn.edu.nuc.web.lawyer_join_material.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.lawyer_join_material.entity.LawyerJoinMaterial;
import cn.edu.nuc.web.lawyer_join_material.service.LawyerJoinMaterialService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/joinMaterial")
public class LawyerJoinMaterialController {

    @Autowired
    private LawyerJoinMaterialService lawyerJoinMaterialService;

    /**
     * 按入所申请ID查询材料列表
     */
    @GetMapping("/getList")
    public ResultVo getList(@RequestParam("applyId") Long applyId) {
        LambdaQueryWrapper<LawyerJoinMaterial> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LawyerJoinMaterial::getApplyId, applyId)
                .eq(LawyerJoinMaterial::getDelFlag, 0)
                .orderByAsc(LawyerJoinMaterial::getCreateTime);
        List<LawyerJoinMaterial> list = lawyerJoinMaterialService.list(wrapper);
        return ResultUtils.success("查询成功", list);
    }

    /**
     * 新增材料（一类材料一行，可多个文件逗号分隔）
     */
    @PostMapping
    public ResultVo add(@RequestBody LawyerJoinMaterial material) {
        material.setCreateTime(new Date());
        material.setDelFlag((byte) 0);
        boolean flag = lawyerJoinMaterialService.save(material);
        return flag ? ResultUtils.success("材料上传成功") : ResultUtils.error("上传失败");
    }

    /**
     * 删除材料（逻辑删除）
     */
    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable("id") Long id) {
        boolean flag = lawyerJoinMaterialService.removeById(id);
        return flag ? ResultUtils.success("删除成功") : ResultUtils.error("删除失败");
    }
}
