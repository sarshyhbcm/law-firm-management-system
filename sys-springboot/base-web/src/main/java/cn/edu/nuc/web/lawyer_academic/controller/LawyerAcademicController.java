package cn.edu.nuc.web.lawyer_academic.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.lawyer_academic.entity.LawyerAcademic;
import cn.edu.nuc.web.lawyer_academic.service.LawyerAcademicService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 律师学术成果表 前端控制器
 * </p>
 */
@RestController
@RequestMapping("/api/lawyerAcademic")
public class LawyerAcademicController {

    @Autowired
    private LawyerAcademicService lawyerAcademicService;

    /**
     * 按律师ID查询论文列表（逻辑外键过滤）
     */
    @GetMapping("/getList")
    public ResultVo getList(@RequestParam("lawyerId") Long lawyerId) {
        LambdaQueryWrapper<LawyerAcademic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LawyerAcademic::getLawyerId, lawyerId)
                .eq(LawyerAcademic::getDelFlag, 0);
        List<LawyerAcademic> list = lawyerAcademicService.list(wrapper);
        return ResultUtils.success("查询成功", list);
    }

    /**
     * 新增论文
     */
    @PostMapping
    public ResultVo add(@RequestBody LawyerAcademic lawyerAcademic) {
        lawyerAcademic.setCreateTime(new Date());
        lawyerAcademic.setDelFlag((byte) 0);
        boolean flag = lawyerAcademicService.save(lawyerAcademic);
        return flag ? ResultUtils.success("新增成功") : ResultUtils.error("新增失败");
    }

    /**
     * 修改论文
     */
    @PutMapping
    public ResultVo update(@RequestBody LawyerAcademic lawyerAcademic) {
        lawyerAcademic.setUpdateTime(new Date());
        boolean flag = lawyerAcademicService.updateById(lawyerAcademic);
        return flag ? ResultUtils.success("修改成功") : ResultUtils.error("修改失败");
    }

    /**
     * 逻辑删除
     */
    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable("id") Long id) {
        LawyerAcademic academic = new LawyerAcademic();
        academic.setId(id);
        academic.setDelFlag((byte) 1);
        boolean flag = lawyerAcademicService.updateById(academic);
        return flag ? ResultUtils.success("删除成功") : ResultUtils.error("删除失败");
    }
}
