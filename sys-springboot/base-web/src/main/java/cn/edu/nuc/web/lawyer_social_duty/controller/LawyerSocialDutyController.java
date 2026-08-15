package cn.edu.nuc.web.lawyer_social_duty.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.lawyer_social_duty.entity.LawyerSocialDuty;
import cn.edu.nuc.web.lawyer_social_duty.service.LawyerSocialDutyService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 律师社会职务表 前端控制器
 * </p>
 */
@RestController
@RequestMapping("/api/lawyerSocialDuty")
public class LawyerSocialDutyController {

    @Autowired
    private LawyerSocialDutyService lawyerSocialDutyService;

    /**
     * 按律师ID查询社会职务列表（逻辑外键过滤）
     */
    @GetMapping("/getList")
    public ResultVo getList(@RequestParam("lawyerId") Long lawyerId) {
        LambdaQueryWrapper<LawyerSocialDuty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LawyerSocialDuty::getLawyerId, lawyerId)
                .eq(LawyerSocialDuty::getDelFlag, 0);
        List<LawyerSocialDuty> list = lawyerSocialDutyService.list(wrapper);
        return ResultUtils.success("查询成功", list);
    }

    /**
     * 新增社会职务
     */
    @PostMapping
    public ResultVo add(@RequestBody LawyerSocialDuty lawyerSocialDuty) {
        lawyerSocialDuty.setCreateTime(new Date());
        lawyerSocialDuty.setDelFlag((byte) 0);
        boolean flag = lawyerSocialDutyService.save(lawyerSocialDuty);
        return flag ? ResultUtils.success("新增成功") : ResultUtils.error("新增失败");
    }

    /**
     * 修改社会职务
     */
    @PutMapping
    public ResultVo update(@RequestBody LawyerSocialDuty lawyerSocialDuty) {
        lawyerSocialDuty.setUpdateTime(new Date());
        boolean flag = lawyerSocialDutyService.updateById(lawyerSocialDuty);
        return flag ? ResultUtils.success("修改成功") : ResultUtils.error("修改失败");
    }

    /**
     * 逻辑删除
     */
    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable("id") Long id) {
        LawyerSocialDuty duty = new LawyerSocialDuty();
        duty.setId(id);
        duty.setDelFlag((byte) 1);
        boolean flag = lawyerSocialDutyService.updateById(duty);
        return flag ? ResultUtils.success("删除成功") : ResultUtils.error("删除失败");
    }
}
