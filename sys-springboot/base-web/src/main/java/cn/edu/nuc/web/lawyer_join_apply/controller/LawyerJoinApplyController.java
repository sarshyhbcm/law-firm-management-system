package cn.edu.nuc.web.lawyer_join_apply.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.lawyer_join_apply.entity.LawyerJoinApply;
import cn.edu.nuc.web.lawyer_join_apply.service.LawyerJoinApplyService;
import cn.edu.nuc.web.lawyer_join_material.entity.LawyerJoinMaterial;
import cn.edu.nuc.web.lawyer_join_material.service.LawyerJoinMaterialService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/api/joinApply")
public class LawyerJoinApplyController {

    @Autowired
    private LawyerJoinApplyService lawyerJoinApplyService;

    @Autowired
    private LawyerJoinMaterialService lawyerJoinMaterialService;

    /**
     * 分页查询（姓名模糊、状态筛选）
     */
    @GetMapping("/getList")
    public ResultVo getList(@RequestParam(value = "currentPage", defaultValue = "1") Long currentPage,
                            @RequestParam(value = "pageSize", defaultValue = "10") Long pageSize,
                            @RequestParam(value = "name", required = false) String name,
                            @RequestParam(value = "status", required = false) Integer status) {
        Page<LawyerJoinApply> page = new Page<>(currentPage, pageSize);
        LambdaQueryWrapper<LawyerJoinApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LawyerJoinApply::getDelFlag, 0);
        if (StringUtils.isNotEmpty(name)) {
            wrapper.like(LawyerJoinApply::getName, name);
        }
        if (status != null) {
            wrapper.eq(LawyerJoinApply::getStatus, status);
        }
        wrapper.orderByDesc(LawyerJoinApply::getCreateTime);
        Page<LawyerJoinApply> data = lawyerJoinApplyService.page(page, wrapper);
        return ResultUtils.success("查询成功", data);
    }

    /**
     * 提交入所申请（状态固定待确认）
     */
    @PostMapping
    public ResultVo add(@RequestBody LawyerJoinApply apply) {
        apply.setCreateTime(new Date());
        apply.setDelFlag((byte) 0);
        apply.setStatus((byte) 1);
        boolean flag = lawyerJoinApplyService.save(apply);
        return flag ? ResultUtils.success("提交成功，等待主任确认") : ResultUtils.error("提交失败");
    }

    /**
     * 修改申请：通过的不能改；驳回后修改自动回到待确认
     */
    @PutMapping
    public ResultVo update(@RequestBody LawyerJoinApply apply) {
        if (apply.getId() == null) {
            return ResultUtils.error("没有传入id");
        }
        LawyerJoinApply db = lawyerJoinApplyService.getById(apply.getId());
        if (db == null || db.getDelFlag() == 1) {
            return ResultUtils.error("记录不存在");
        }
        if (db.getStatus() != null && db.getStatus() == 2) {
            return ResultUtils.error("已通过的申请不能修改");
        }
        apply.setUpdateTime(new Date());
        apply.setStatus((byte) 1);
        boolean flag = lawyerJoinApplyService.updateById(apply);
        return flag ? ResultUtils.success("修改成功，等待主任确认") : ResultUtils.error("修改失败");
    }

    /**
     * 删除申请：通过的不能删
     */
    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable("id") Long id) {
        LawyerJoinApply db = lawyerJoinApplyService.getById(id);
        if (db != null && db.getStatus() != null && db.getStatus() == 2) {
            return ResultUtils.error("已通过的申请不能删除");
        }
        // 物理删除申请，并级联删除其证件材料
        lawyerJoinMaterialService.remove(new LambdaQueryWrapper<LawyerJoinMaterial>()
                .eq(LawyerJoinMaterial::getApplyId, id));
        boolean flag = lawyerJoinApplyService.removeById(id);
        return flag ? ResultUtils.success("删除成功") : ResultUtils.error("删除失败");
    }

    /**
     * 主任审核：通过(2)或驳回(3)，驳回必须填原因
     */
    @PutMapping("/audit")
    @PreAuthorize("hasAuthority('sys:join:audit')")
    public ResultVo audit(@RequestBody LawyerJoinApply apply) {
        if (apply.getId() == null) {
            return ResultUtils.error("没有传入id");
        }
        if (apply.getStatus() == null
                || (apply.getStatus() != 2 && apply.getStatus() != 3)) {
            return ResultUtils.error("审核状态不正确");
        }
        if (apply.getStatus() == 3
                && (apply.getRejectReason() == null || apply.getRejectReason().isEmpty())) {
            return ResultUtils.error("驳回时必须填写驳回原因");
        }
        LawyerJoinApply t = new LawyerJoinApply();
        t.setId(apply.getId());
        t.setStatus(apply.getStatus());
        t.setRejectReason(apply.getRejectReason());
        t.setUpdateTime(new Date());
        boolean flag = lawyerJoinApplyService.updateById(t);
        return flag ? ResultUtils.success("审核完成") : ResultUtils.error("审核失败");
    }
}
