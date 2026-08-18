package cn.edu.nuc.web.seal_use_log.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.seal_use_log.entity.SealUseLog;
import cn.edu.nuc.web.seal_use_log.service.SealUseLogService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/api/sealUseLog")
public class SealUseLogController {

    @Autowired
    private SealUseLogService sealUseLogService;

    /**
     * 分页查询（用印原因、经办律师筛选）
     */
    @GetMapping("/getList")
    public ResultVo getList(@RequestParam(value = "currentPage", defaultValue = "1") Long currentPage,
                            @RequestParam(value = "pageSize", defaultValue = "10") Long pageSize,
                            @RequestParam(value = "reason", required = false) String reason,
                            @RequestParam(value = "lawyerId", required = false) Long lawyerId) {
        Page<SealUseLog> page = new Page<>(currentPage, pageSize);
        LambdaQueryWrapper<SealUseLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SealUseLog::getDelFlag, 0);
        if (StringUtils.isNotEmpty(reason)) {
            wrapper.like(SealUseLog::getReason, reason);
        }
        if (lawyerId != null) {
            wrapper.eq(SealUseLog::getLawyerId, lawyerId);
        }
        wrapper.orderByDesc(SealUseLog::getUseDate);
        Page<SealUseLog> data = sealUseLogService.page(page, wrapper);
        return ResultUtils.success("查询成功", data);
    }

    @PostMapping
    public ResultVo add(@RequestBody SealUseLog sealUseLog) {
        sealUseLog.setCreateTime(new Date());
        sealUseLog.setDelFlag((byte) 0);
        boolean flag = sealUseLogService.save(sealUseLog);
        return flag ? ResultUtils.success("登记成功") : ResultUtils.error("登记失败");
    }

    @PutMapping
    public ResultVo update(@RequestBody SealUseLog sealUseLog) {
        sealUseLog.setUpdateTime(new Date());
        boolean flag = sealUseLogService.updateById(sealUseLog);
        return flag ? ResultUtils.success("修改成功") : ResultUtils.error("修改失败");
    }

    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable("id") Long id) {
        boolean flag = sealUseLogService.removeById(id);
        return flag ? ResultUtils.success("删除成功") : ResultUtils.error("删除失败");
    }
}
