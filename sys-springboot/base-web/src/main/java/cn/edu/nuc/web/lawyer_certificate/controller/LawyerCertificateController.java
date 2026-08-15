package cn.edu.nuc.web.lawyer_certificate.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.lawyer.service.LawyerService;
import cn.edu.nuc.web.lawyer_certificate.entity.LawyerCertificate;
import cn.edu.nuc.web.lawyer_certificate.service.LawyerCertificateService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 律师证书/资质表 前端控制器
 * </p>
 */
@RestController
@RequestMapping("/api/lawyerCertificate")
public class LawyerCertificateController {

    @Autowired
    private LawyerCertificateService lawyerCertificateService;

    @Autowired
    private LawyerService lawyerService;

    /**
     * 按律师ID查询证书列表（逻辑外键的核心用法）
     */
    @GetMapping("/getList")
    public ResultVo getList(@RequestParam("lawyerId") Long lawyerId) {
        LambdaQueryWrapper<LawyerCertificate> wrapper = new LambdaQueryWrapper<>();
        // 只查这个律师的证书
        wrapper.eq(LawyerCertificate::getLawyerId, lawyerId)
                // 只查未删除的
                .eq(LawyerCertificate::getDelFlag, 0);
        List<LawyerCertificate> list = lawyerCertificateService.list(wrapper);
        return ResultUtils.success("查询成功", list);
    }

    /**
     * 根据ID查询律师档案
     */
    @GetMapping("/{id}")
    public ResultVo getById(@PathVariable("id") Long id) {
        return ResultUtils.success("查询成功", lawyerService.getById(id));
    }

    /**
     * 新增证书
     */
    @PostMapping
    public ResultVo add(@RequestBody LawyerCertificate lawyerCertificate) {
        lawyerCertificate.setCreateTime(new Date());
        lawyerCertificate.setDelFlag((byte) 0);
        boolean flag = lawyerCertificateService.save(lawyerCertificate);
        return flag ? ResultUtils.success("新增成功") : ResultUtils.error("新增失败");
    }

    /**
     * 修改证书
     */
    @PutMapping
    public ResultVo update(@RequestBody LawyerCertificate lawyerCertificate) {
        lawyerCertificate.setUpdateTime(new Date());
        boolean flag = lawyerCertificateService.updateById(lawyerCertificate);
        return flag ? ResultUtils.success("修改成功") : ResultUtils.error("修改失败");
    }

    /**
     * 逻辑删除：把 del_flag 置 1，不真正删行
     */
    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable("id") Long id) {
        LawyerCertificate cert = new LawyerCertificate();
        cert.setId(id);
        cert.setDelFlag((byte) 1);
        boolean flag = lawyerCertificateService.updateById(cert);
        return flag ? ResultUtils.success("删除成功") : ResultUtils.error("删除失败");
    }
}
