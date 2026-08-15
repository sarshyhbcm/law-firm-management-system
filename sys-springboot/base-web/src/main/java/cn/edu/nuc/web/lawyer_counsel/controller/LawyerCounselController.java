package cn.edu.nuc.web.lawyer_counsel.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.lawyer_counsel.entity.LawyerCounsel;
import cn.edu.nuc.web.lawyer_counsel.service.LawyerCounselService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 律师常年法律顾问服务单位表 前端控制器
 * </p>
 */
@RestController
@RequestMapping("/api/lawyerCounsel")
public class LawyerCounselController {

    @Autowired
    private LawyerCounselService lawyerCounselService;

    /**
     * 按律师ID查询顾问单位列表（逻辑外键过滤）
     */
    @GetMapping("/getList")
    public ResultVo getList(@RequestParam("lawyerId") Long lawyerId) {
        LambdaQueryWrapper<LawyerCounsel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LawyerCounsel::getLawyerId, lawyerId)
                .eq(LawyerCounsel::getDelFlag, 0);
        List<LawyerCounsel> list = lawyerCounselService.list(wrapper);
        return ResultUtils.success("查询成功", list);
    }

    /**
     * 新增顾问单位
     */
    @PostMapping
    public ResultVo add(@RequestBody LawyerCounsel lawyerCounsel) {
        lawyerCounsel.setCreateTime(new Date());
        lawyerCounsel.setDelFlag((byte) 0);
        boolean flag = lawyerCounselService.save(lawyerCounsel);
        return flag ? ResultUtils.success("新增成功") : ResultUtils.error("新增失败");
    }

    /**
     * 修改顾问单位
     */
    @PutMapping
    public ResultVo update(@RequestBody LawyerCounsel lawyerCounsel) {
        lawyerCounsel.setUpdateTime(new Date());
        boolean flag = lawyerCounselService.updateById(lawyerCounsel);
        return flag ? ResultUtils.success("修改成功") : ResultUtils.error("修改失败");
    }

    /**
     * 逻辑删除
     */
    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable("id") Long id) {
        LawyerCounsel counsel = new LawyerCounsel();
        counsel.setId(id);
        counsel.setDelFlag((byte) 1);
        boolean flag = lawyerCounselService.updateById(counsel);
        return flag ? ResultUtils.success("删除成功") : ResultUtils.error("删除失败");
    }
}
