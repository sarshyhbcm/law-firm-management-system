package cn.edu.nuc.web.contract_retrieve.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.contract.entity.Contract;
import cn.edu.nuc.web.contract.service.ContractService;
import cn.edu.nuc.web.contract_retrieve.entity.ContractRetrieve;
import cn.edu.nuc.web.contract_retrieve.service.ContractRetrieveService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/contractRetrieve")
public class ContractRetrieveController {

    @Autowired
    private ContractRetrieveService contractRetrieveService;

    @Autowired
    private ContractService contractService;

    @GetMapping("/getList")
    public ResultVo getList(@RequestParam("contractId") Long contractId) {
        LambdaQueryWrapper<ContractRetrieve> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractRetrieve::getContractId, contractId)
                .eq(ContractRetrieve::getDelFlag, 0)
                .orderByDesc(ContractRetrieve::getCreateTime);
        List<ContractRetrieve> list = contractRetrieveService.list(wrapper);
        return ResultUtils.success("查询成功", list);
    }

    /**
     * 合同收回：上传PDF电子版，状态改为已收回
     */
    @PostMapping
    @Transactional
    public ResultVo add(@RequestBody ContractRetrieve contractRetrieve) {
        if (contractRetrieve.getContractId() == null || contractRetrieve.getPdfUrl() == null) {
            return ResultUtils.error("合同ID和PDF地址不能为空");
        }
        Contract contract = contractService.getById(contractRetrieve.getContractId());
        if (contract == null) {
            return ResultUtils.error("合同不存在");
        }

        // 1. 记收回记录
        if (contractRetrieve.getRetrieveDate() == null) {
            contractRetrieve.setRetrieveDate(new Date());
        }
        contractRetrieve.setCreateTime(new Date());
        contractRetrieve.setDelFlag((byte) 0);
        boolean saveFlag = contractRetrieveService.save(contractRetrieve);

        // 2. 主表存PDF地址，状态改已收回
        contract.setContractPdfUrl(contractRetrieve.getPdfUrl());
        contract.setStatus((byte) 4);
        contract.setUpdateTime(new Date());
        boolean updateFlag = contractService.updateById(contract);

        return (saveFlag && updateFlag) ? ResultUtils.success("合同已收回") : ResultUtils.error("收回失败");
    }
}