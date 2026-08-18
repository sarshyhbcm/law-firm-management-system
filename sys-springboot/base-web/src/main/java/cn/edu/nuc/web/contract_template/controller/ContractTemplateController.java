package cn.edu.nuc.web.contract_template.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.contract_template.entity.ContractTemplate;
import cn.edu.nuc.web.contract_template.service.ContractTemplateService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/contractTemplate")
public class ContractTemplateController {

    @Autowired
    private ContractTemplateService contractTemplateService;

    /**
     * 模板列表（可按合同类型筛选）
     */
    @GetMapping("/getList")
    public ResultVo getList(@RequestParam(value = "contractType", required = false) String contractType) {
        LambdaQueryWrapper<ContractTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractTemplate::getDelFlag, 0);
        if (StringUtils.isNotEmpty(contractType)) {
            wrapper.eq(ContractTemplate::getContractType, contractType);
        }
        wrapper.orderByDesc(ContractTemplate::getCreateTime);
        List<ContractTemplate> list = contractTemplateService.list(wrapper);
        return ResultUtils.success("查询成功", list);
    }

    @PostMapping
    public ResultVo add(@RequestBody ContractTemplate contractTemplate) {
        contractTemplate.setCreateTime(new Date());
        contractTemplate.setDelFlag((byte) 0);
        boolean flag = contractTemplateService.save(contractTemplate);
        return flag ? ResultUtils.success("新增成功") : ResultUtils.error("新增失败");
    }

    @PutMapping
    public ResultVo update(@RequestBody ContractTemplate contractTemplate) {
        contractTemplate.setUpdateTime(new Date());
        boolean flag = contractTemplateService.updateById(contractTemplate);
        return flag ? ResultUtils.success("修改成功") : ResultUtils.error("修改失败");
    }

    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable("id") Long id) {
        boolean flag = contractTemplateService.removeById(id);
        return flag ? ResultUtils.success("删除成功") : ResultUtils.error("删除失败");
    }
}
