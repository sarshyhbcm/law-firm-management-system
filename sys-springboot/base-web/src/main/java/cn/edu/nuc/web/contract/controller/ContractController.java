package cn.edu.nuc.web.contract.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.contract.entity.Contract;
import cn.edu.nuc.web.contract.service.ContractService;
import cn.edu.nuc.web.contract_change.entity.ContractChange;
import cn.edu.nuc.web.contract_change.service.ContractChangeService;
import cn.edu.nuc.web.contract_fee.entity.ContractFee;
import cn.edu.nuc.web.contract_fee.service.ContractFeeService;
import cn.edu.nuc.web.contract_retrieve.entity.ContractRetrieve;
import cn.edu.nuc.web.contract_retrieve.service.ContractRetrieveService;
import cn.edu.nuc.web.contract_terminate.entity.ContractTerminate;
import cn.edu.nuc.web.contract_terminate.service.ContractTerminateService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/contract")
public class ContractController {

    @Autowired
    private ContractService contractService;

    @Autowired
    private ContractFeeService contractFeeService;

    @Autowired
    private ContractChangeService contractChangeService;

    @Autowired
    private ContractTerminateService contractTerminateService;

    @Autowired
    private ContractRetrieveService contractRetrieveService;

    /**
     * 分页查询（合同号模糊、类型精确、委托人模糊）
     */
    @GetMapping("/getList")
    public ResultVo getList(@RequestParam(value = "currentPage", defaultValue = "1") Long currentPage,
                            @RequestParam(value = "pageSize", defaultValue = "10") Long pageSize,
                            @RequestParam(value = "contractNo", required = false) String contractNo,
                            @RequestParam(value = "contractType", required = false) String contractType,
                            @RequestParam(value = "clientName", required = false) String clientName) {
        Page<Contract> page = new Page<>(currentPage, pageSize);
        LambdaQueryWrapper<Contract> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Contract::getDelFlag, 0);
        if (StringUtils.isNotEmpty(contractNo)) {
            wrapper.like(Contract::getContractNo, contractNo);
        }
        if (StringUtils.isNotEmpty(contractType)) {
            wrapper.eq(Contract::getContractType, contractType);
        }
        if (StringUtils.isNotEmpty(clientName)) {
            wrapper.like(Contract::getClientName, clientName);
        }
        wrapper.orderByDesc(Contract::getCreateTime);
        Page<Contract> data = contractService.page(page, wrapper);
        // 批量汇总每个合同的已收金额（只统计已支付的收费记录）
        List<Long> contractIds = data.getRecords().stream()
                .map(Contract::getId)
                .collect(Collectors.toList());
        if (!contractIds.isEmpty()) {
            QueryWrapper<ContractFee> feeWrapper = new QueryWrapper<>();
            feeWrapper.select("contract_id", "IFNULL(SUM(amount), 0) AS paidAmount")
                    .in("contract_id", contractIds)
                    .eq("pay_status", "1")
                    .eq("del_flag", 0)
                    .groupBy("contract_id");
            List<Map<String, Object>> feeMaps = contractFeeService.listMaps(feeWrapper);
            Map<Long, BigDecimal> paidMap = feeMaps.stream().collect(Collectors.toMap(
                    m -> ((Number) m.get("contract_id")).longValue(),
                    m -> new BigDecimal(m.get("paidAmount").toString())));
            data.getRecords().forEach(c -> c.setPaidAmount(paidMap.getOrDefault(c.getId(), BigDecimal.ZERO)));
        }
        return ResultUtils.success("查询成功", data);
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public ResultVo getById(@PathVariable("id") Long id) {
        return ResultUtils.success("查询成功", contractService.getById(id));
    }

    /**
     * 新增（默认状态：在用）
     */
    @PostMapping
    public ResultVo add(@RequestBody Contract contract) {
        contract.setCreateTime(new Date());
        contract.setDelFlag((byte) 0);
        if (contract.getStatus() == null) {
            contract.setStatus((byte) 1);
        }
        // 合同号唯一，重复给出友好提示（数据库唯一索引是最后防线）
        LambdaQueryWrapper<Contract> check = new LambdaQueryWrapper<>();
        check.eq(Contract::getContractNo, contract.getContractNo()).eq(Contract::getDelFlag, 0);
        if (contractService.count(check) > 0) {
            return ResultUtils.error("合同号已存在，不能重复新增");
        }
        boolean flag = contractService.save(contract);
        return flag ? ResultUtils.success("新增成功") : ResultUtils.error("新增失败");
    }

    /**
     * 修改
     */
    @PutMapping
    public ResultVo update(@RequestBody Contract contract) {
        // 合同号查重（排除自己），避免改成已存在的号触发数据库唯一索引报500
        if (contract.getId() != null && StringUtils.isNotEmpty(contract.getContractNo())) {
            LambdaQueryWrapper<Contract> check = new LambdaQueryWrapper<>();
            check.eq(Contract::getContractNo, contract.getContractNo())
                    .eq(Contract::getDelFlag, 0)
                    .ne(Contract::getId, contract.getId());
            if (contractService.count(check) > 0) {
                return ResultUtils.error("合同号已存在，不能重复修改");
            }
        }
        contract.setUpdateTime(new Date());
        boolean flag = contractService.updateById(contract);
        return flag ? ResultUtils.success("修改成功") : ResultUtils.error("修改失败");
    }

    /**
     * 逻辑删除
     */
    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable("id") Long id) {
        // 物理删除合同，并级联删除其收费/变更/解除/收回记录
        contractFeeService.remove(new LambdaQueryWrapper<ContractFee>()
                .eq(ContractFee::getContractId, id));
        contractChangeService.remove(new LambdaQueryWrapper<ContractChange>()
                .eq(ContractChange::getContractId, id));
        contractTerminateService.remove(new LambdaQueryWrapper<ContractTerminate>()
                .eq(ContractTerminate::getContractId, id));
        contractRetrieveService.remove(new LambdaQueryWrapper<ContractRetrieve>()
                .eq(ContractRetrieve::getContractId, id));
        boolean flag = contractService.removeById(id);
        return flag ? ResultUtils.success("删除成功") : ResultUtils.error("删除失败");
    }


}
