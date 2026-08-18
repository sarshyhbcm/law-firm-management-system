package cn.edu.nuc.web.contract_change.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.contract.entity.Contract;
import cn.edu.nuc.web.contract.service.ContractService;
import cn.edu.nuc.web.contract_change.entity.ContractChange;
import cn.edu.nuc.web.contract_change.service.ContractChangeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/contractChange")
public class ContractChangeController {

    @Autowired
    private ContractChangeService contractChangeService;

    @Autowired
    private ContractService contractService;

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    /**
     * 按合同查询变更记录（留痕数据，只查不改不删）
     */
    @GetMapping("/getList")
    public ResultVo getList(@RequestParam("contractId") Long contractId) {
        LambdaQueryWrapper<ContractChange> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractChange::getContractId, contractId)
                .eq(ContractChange::getDelFlag, 0)
                .orderByDesc(ContractChange::getCreateTime);
        List<ContractChange> list = contractChangeService.list(wrapper);
        return ResultUtils.success("查询成功", list);
    }

    /**
     * 变更合同：追加/退还律师费，同步更新合同金额和管理费
     */
    @PostMapping
    @Transactional
    public ResultVo add(@RequestBody ContractChange contractChange) {
        if (contractChange.getContractId() == null || contractChange.getAmount() == null) {
            return ResultUtils.error("合同ID和变更金额不能为空");
        }
        Contract contract = contractService.getById(contractChange.getContractId());
        if (contract == null) {
            return ResultUtils.error("合同不存在");
        }
        BigDecimal oldAmount = contract.getContractAmount() == null ? ZERO : contract.getContractAmount();
        BigDecimal oldFee = contract.getManageFee() == null ? ZERO : contract.getManageFee();
        BigDecimal amount = contractChange.getAmount();

        BigDecimal newAmount;
        BigDecimal newFee;
        if (contractChange.getChangeType() != null && contractChange.getChangeType() == 1) {
            // 追加律师费：合同金额和管理费都增加
            newAmount = oldAmount.add(amount);
            newFee = oldFee.add(amount);
        } else if (contractChange.getChangeType() != null && contractChange.getChangeType() == 2) {
            // 退还律师费：金额减少，且不能退得比合同金额还多
            if (amount.compareTo(oldAmount) > 0) {
                return ResultUtils.error("退还金额不能大于合同金额");
            }
            newAmount = oldAmount.subtract(amount);
            newFee = oldFee.subtract(amount);
            if (newFee.compareTo(ZERO) < 0) {
                newFee = ZERO;
            }
        } else {
            return ResultUtils.error("变更类型不正确");
        }

        // 1. 记变更记录（留痕：变更前后的金额、管理费都存下来）
        contractChange.setOldContractAmount(oldAmount);
        contractChange.setNewContractAmount(newAmount);
        contractChange.setOldManageFee(oldFee);
        contractChange.setNewManageFee(newFee);
        if (contractChange.getChangeDate() == null) {
            contractChange.setChangeDate(new Date());
        }
        contractChange.setCreateTime(new Date());
        contractChange.setDelFlag((byte) 0);
        boolean saveFlag = contractChangeService.save(contractChange);

        // 2. 同步主表
        contract.setContractAmount(newAmount);
        contract.setManageFee(newFee);
        contract.setStatus((byte) 2); // 已变更
        contract.setUpdateTime(new Date());
        boolean updateFlag = contractService.updateById(contract);

        return (saveFlag && updateFlag) ? ResultUtils.success("变更成功") : ResultUtils.error("变更失败");
    }
}