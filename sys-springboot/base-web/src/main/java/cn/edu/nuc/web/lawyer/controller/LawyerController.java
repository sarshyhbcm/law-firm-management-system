package cn.edu.nuc.web.lawyer.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.lawyer.entity.Lawyer;
import cn.edu.nuc.web.lawyer.entity.LawyerParam;
import cn.edu.nuc.web.lawyer.service.LawyerService;
import cn.edu.nuc.web.lawyer_academic.entity.LawyerAcademic;
import cn.edu.nuc.web.lawyer_academic.service.LawyerAcademicService;
import cn.edu.nuc.web.lawyer_certificate.entity.LawyerCertificate;
import cn.edu.nuc.web.lawyer_certificate.service.LawyerCertificateService;
import cn.edu.nuc.web.lawyer_counsel.entity.LawyerCounsel;
import cn.edu.nuc.web.lawyer_counsel.service.LawyerCounselService;
import cn.edu.nuc.web.lawyer_social_duty.entity.LawyerSocialDuty;
import cn.edu.nuc.web.lawyer_social_duty.service.LawyerSocialDutyService;
import cn.edu.nuc.web.lawyer_transfer.entity.LawyerTransfer;
import cn.edu.nuc.web.lawyer_transfer.service.LawyerTransferService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

/**
 * <p>
 * 律师基础信息主表 前端控制器
 * </p>
 *
 * @author liuzhiwei
 * @since 2026-08-12
 */
@RestController
@RequestMapping("/api/lawyer")
public class LawyerController {
    @Autowired
    private LawyerService lawyerService;

    @Autowired
    private LawyerCertificateService lawyerCertificateService;

    @Autowired
    private LawyerAcademicService lawyerAcademicService;

    @Autowired
    private LawyerCounselService lawyerCounselService;

    @Autowired
    private LawyerSocialDutyService lawyerSocialDutyService;

    @Autowired
    private LawyerTransferService lawyerTransferService;

    /**
     * 新增律师档案信息
     * @param lawyer
     * @return
     */
    @PostMapping
    @PreAuthorize("hasAuthority('sys:lawyer:add')")
    public ResultVo add(@RequestBody Lawyer lawyer){
        lawyer.setCreateTime(new Date());
        lawyer.setDelFlag((byte) 0);
        boolean flag = lawyerService.save(lawyer);
        if(flag){
            return  ResultUtils.success("新增成功");
        }
        return ResultUtils.error("新增失败");
    }

    /**
     * 修改档案信息
     * @param lawyer
     * @return
     */
    @PutMapping
    @PreAuthorize("hasAuthority('sys:lawyer:edit')")
    public ResultVo update(@RequestBody Lawyer lawyer){
        lawyer.setUpdateTime(new Date());
        boolean flag = lawyerService.updateById(lawyer);
        if(flag){
            return  ResultUtils.success("修改成功");
        }
        return ResultUtils.error("修改失败");
    }

    /**
     * 删除档案信息
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:lawyer:delete')")
    public ResultVo remove(@PathVariable("id") Long id){
        if(id == null){
            return ResultUtils.error("没有传入id");
        }
        // 物理删除律师档案，并级联删除其子表数据
        lawyerCertificateService.remove(new LambdaQueryWrapper<LawyerCertificate>()
                .eq(LawyerCertificate::getLawyerId, id));
        lawyerAcademicService.remove(new LambdaQueryWrapper<LawyerAcademic>()
                .eq(LawyerAcademic::getLawyerId, id));
        lawyerCounselService.remove(new LambdaQueryWrapper<LawyerCounsel>()
                .eq(LawyerCounsel::getLawyerId, id));
        lawyerSocialDutyService.remove(new LambdaQueryWrapper<LawyerSocialDuty>()
                .eq(LawyerSocialDuty::getLawyerId, id));
        lawyerTransferService.remove(new LambdaQueryWrapper<LawyerTransfer>()
                .eq(LawyerTransfer::getLawyerId, id));
        boolean flag = lawyerService.removeById(id);
        if(flag){
            return ResultUtils.success("删除成功");
        }else{
            return ResultUtils.error("删除失败");
        }
    }


    @GetMapping("/getList")
    @PreAuthorize("hasAuthority('sys:lawyer:index')")
    public ResultVo getList( LawyerParam lawyerParam){
        Page<Lawyer> page = new Page<>(lawyerParam.getCurrentPage(), lawyerParam.getPageSize());
        LambdaQueryWrapper<Lawyer> wrapper = new LambdaQueryWrapper<Lawyer>();
        wrapper.eq(Lawyer::getDelFlag,0);
        if(lawyerParam.getName() != null && !lawyerParam.getName().isEmpty()){
            wrapper.like(Lawyer::getName,lawyerParam.getName());
        }
        wrapper.orderByDesc(Lawyer::getCreateTime);
        Page<Lawyer> data = lawyerService.page(page, wrapper);
        return ResultUtils.success("查询成功",data);
    }

    /**
     * 根据ID查询律师档案
     */
    @GetMapping("/{id}")
    public ResultVo getById(@PathVariable("id") Long id) {
        return ResultUtils.success("查询成功", lawyerService.getById(id));
    }

}
