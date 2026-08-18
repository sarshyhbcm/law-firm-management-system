package cn.edu.nuc.web.contract_fee.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.contract.entity.Contract;
import cn.edu.nuc.web.contract.service.ContractService;
import cn.edu.nuc.web.contract_fee.entity.ContractFee;
import cn.edu.nuc.web.contract_fee.service.ContractFeeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/contractFee")
public class ContractFeeController {

    @Autowired
    private ContractFeeService contractFeeService;

    @Autowired
    private ContractService contractService;

    /**
     * 按合同查询收费明细
     */
    @GetMapping("/getList")
    public ResultVo getList(@RequestParam("contractId") Long contractId) {
        LambdaQueryWrapper<ContractFee> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractFee::getContractId, contractId)
                .eq(ContractFee::getDelFlag, 0)
                .orderByDesc(ContractFee::getFeeTime);
        List<ContractFee> list = contractFeeService.list(wrapper);
        return ResultUtils.success("查询成功", list);
    }

    /**
     * 新增收费记录，并同步合同的开票/收据累计金额
     */
    @PostMapping
    public ResultVo add(@RequestBody ContractFee contractFee) {
        if (contractFee.getContractId() == null || contractFee.getAmount() == null || contractFee.getFeeType() == null) {
            return ResultUtils.error("合同、金额、收费类型不能为空");
        }
        Contract contract = contractService.getById(contractFee.getContractId());
        if (contract == null) {
            return ResultUtils.error("合同不存在");
        }
        String checkMsg = checkFeeType(contract, contractFee.getFeeType());
        if (checkMsg != null) {
            return ResultUtils.error(checkMsg);
        }
        contractFee.setCreateTime(new Date());
        contractFee.setDelFlag((byte) 0);
        boolean flag = contractFeeService.save(contractFee);
        if (flag) {
            syncContractAmount(contractFee.getContractId());
            return ResultUtils.success("收费登记成功");
        }
        return ResultUtils.error("收费登记失败");
    }

    /**
     * 修改收费记录，并重新同步累计金额
     */
    @PutMapping
    public ResultVo update(@RequestBody ContractFee contractFee) {
        Contract contract = contractService.getById(contractFee.getContractId());
        if (contract != null) {
            String checkMsg = checkFeeType(contract, contractFee.getFeeType());
            if (checkMsg != null) {
                return ResultUtils.error(checkMsg);
            }
        }
        contractFee.setUpdateTime(new Date());
        boolean flag = contractFeeService.updateById(contractFee);
        if (flag) {
            syncContractAmount(contractFee.getContractId());
            return ResultUtils.success("修改成功");
        }
        return ResultUtils.error("修改失败");
    }

    /**
     * 删除收费记录（逻辑删除），并重新同步累计金额
     */
    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable("id") Long id) {
        ContractFee fee = contractFeeService.getById(id);
        if (fee == null) {
            return ResultUtils.error("记录不存在");
        }
        // 物理删除收费记录
        boolean flag = contractFeeService.removeById(id);
        if (flag) {
            // 删除后重新汇总合同累计金额（剩余记录）
            syncContractAmount(fee.getContractId());
            return ResultUtils.success("删除成功");
        }
        return ResultUtils.error("删除失败");
    }

    /**
     * 核心业务：重新汇总某合同的开票/收据累计金额，回写到合同主表
     */
    private void syncContractAmount(Long contractId) {
        Contract contract = contractService.getById(contractId);
        if (contract == null) {
            return;
        }
        // 汇总开票金额（fee_type=1）
        contract.setInvoiceAmount(sumAmount(contractId, (byte) 1));
        // 汇总收据收费金额（fee_type=2）
        contract.setReceiptAmount(sumAmount(contractId, (byte) 2));
        contract.setUpdateTime(new Date());
        contractService.updateById(contract);
    }

    /**
     * 按合同和收费类型求和
     */
    private BigDecimal sumAmount(Long contractId, Byte feeType) {
        LambdaQueryWrapper<ContractFee> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractFee::getContractId, contractId)
                .eq(ContractFee::getDelFlag, 0)
                .eq(ContractFee::getFeeType, feeType);
        List<ContractFee> list = contractFeeService.list(wrapper);
        return list.stream()
                .map(ContractFee::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 校验收费类型和合同口径是否一致：开票案件只能记开票，不开票案件只能记收据
     */
    private String checkFeeType(Contract contract, Byte feeType) {
        if (contract.getIsInvoice() != null && contract.getIsInvoice() == 1 && feeType != null && feeType != 1) {
            return "该合同为开票案件，收费类型应为开票";
        }
        if (contract.getIsInvoice() != null && contract.getIsInvoice() == 0 && feeType != null && feeType != 2) {
            return "该合同为不开票案件，收费类型应为收据";
        }
        return null;
    }
}
