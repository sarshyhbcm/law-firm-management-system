package cn.edu.nuc.web.contract_terminate.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.contract.entity.Contract;
import cn.edu.nuc.web.contract.service.ContractService;
import cn.edu.nuc.web.contract_terminate.entity.ContractTerminate;
import cn.edu.nuc.web.contract_terminate.service.ContractTerminateService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/contractTerminate")
public class ContractTerminateController {

    @Autowired
    private ContractTerminateService contractTerminateService;

    @Autowired
    private ContractService contractService;

    @GetMapping("/getList")
    public ResultVo getList(@RequestParam("contractId") Long contractId) {
        LambdaQueryWrapper<ContractTerminate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractTerminate::getContractId, contractId)
                .eq(ContractTerminate::getDelFlag, 0)
                .orderByDesc(ContractTerminate::getCreateTime);
        List<ContractTerminate> list = contractTerminateService.list(wrapper);
        return ResultUtils.success("查询成功", list);
    }

    /**
     * 全额解除：所有收费金额归零，状态改为已解除
     */
    @PostMapping
    @Transactional
    public ResultVo add(@RequestBody ContractTerminate contractTerminate) {
        if (contractTerminate.getContractId() == null) {
            return ResultUtils.error("合同ID不能为空");
        }
        Contract contract = contractService.getById(contractTerminate.getContractId());
        if (contract == null) {
            return ResultUtils.error("合同不存在");
        }

        // 1. 记解除记录
        if (contractTerminate.getTerminateDate() == null) {
            contractTerminate.setTerminateDate(new Date());
        }
        contractTerminate.setCreateTime(new Date());
        contractTerminate.setDelFlag((byte) 0);
        boolean saveFlag = contractTerminateService.save(contractTerminate);

        // 2. 收费金额全部归零，状态改已解除
        contract.setContractAmount(BigDecimal.ZERO);
        contract.setInvoiceAmount(BigDecimal.ZERO);
        contract.setReceiptAmount(BigDecimal.ZERO);
        contract.setManageFee(BigDecimal.ZERO);
        contract.setStatus((byte) 3);
        contract.setUpdateTime(new Date());
        boolean updateFlag = contractService.updateById(contract);

        return (saveFlag && updateFlag) ? ResultUtils.success("合同已解除，收费金额归零") : ResultUtils.error("解除失败");
    }
}