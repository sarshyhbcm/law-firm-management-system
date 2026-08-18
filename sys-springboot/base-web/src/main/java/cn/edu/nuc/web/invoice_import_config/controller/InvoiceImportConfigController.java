package cn.edu.nuc.web.invoice_import_config.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.invoice_import_config.entity.InvoiceImportConfig;
import cn.edu.nuc.web.invoice_import_config.service.InvoiceImportConfigService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/api/invoiceImportConfig")
public class InvoiceImportConfigController {

    @Autowired
    private InvoiceImportConfigService invoiceImportConfigService;

    /**
     * 配置列表（按年度倒序）
     */
    @GetMapping("/getList")
    public ResultVo getList() {
        LambdaQueryWrapper<InvoiceImportConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InvoiceImportConfig::getDelFlag, 0)
                .orderByDesc(InvoiceImportConfig::getYear);
        return ResultUtils.success("查询成功", invoiceImportConfigService.list(wrapper));
    }

    /**
     * 按年度查配置（导入时用）
     */
    @GetMapping("/getByYear")
    public ResultVo getByYear(@RequestParam("year") Integer year) {
        LambdaQueryWrapper<InvoiceImportConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InvoiceImportConfig::getYear, year)
                .eq(InvoiceImportConfig::getDelFlag, 0);
        return ResultUtils.success("查询成功", invoiceImportConfigService.getOne(wrapper));
    }

    /**
     * 新增（同一年度只能有一条）
     */
    @PostMapping
    public ResultVo add(@RequestBody InvoiceImportConfig config) {
        // year 是唯一键，删过的行也占着年份，所以查重不能只看未删除的
        LambdaQueryWrapper<InvoiceImportConfig> check = new LambdaQueryWrapper<>();
        check.eq(InvoiceImportConfig::getYear, config.getYear());
        if (invoiceImportConfigService.count(check) > 0) {
            return ResultUtils.error("该年度配置已存在，请直接修改");
        }
        config.setCreateTime(new Date());
        config.setDelFlag((byte) 0);
        return invoiceImportConfigService.save(config) ? ResultUtils.success("保存成功") : ResultUtils.error("保存失败");
    }

    @PutMapping
    public ResultVo update(@RequestBody InvoiceImportConfig config) {
        config.setUpdateTime(new Date());
        return invoiceImportConfigService.updateById(config) ? ResultUtils.success("修改成功") : ResultUtils.error("修改失败");
    }

    /**
     * 删除配置（物理删除）：year 是唯一键，逻辑删除的行还占着年份，会导致同一年度无法重新配置
     */
    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable("id") Long id) {
        boolean flag = invoiceImportConfigService.removeById(id);
        return flag ? ResultUtils.success("删除成功") : ResultUtils.error("删除失败");
    }
}