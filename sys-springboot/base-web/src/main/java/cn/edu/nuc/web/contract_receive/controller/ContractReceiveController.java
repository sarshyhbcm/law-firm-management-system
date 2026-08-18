package cn.edu.nuc.web.contract_receive.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.contract.entity.Contract;
import cn.edu.nuc.web.contract.service.ContractService;
import cn.edu.nuc.web.contract_receive.entity.ContractReceive;
import cn.edu.nuc.web.contract_receive.service.ContractReceiveService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;

@RestController
@RequestMapping("/api/contractReceive")
public class ContractReceiveController {

    @Autowired
    private ContractReceiveService contractReceiveService;

    @Autowired
    private ContractService contractService;

    /**
     * 分页查询（可按合同号、委托人搜索）
     */
    @GetMapping("/getList")
    public ResultVo getList(@RequestParam(value = "currentPage", defaultValue = "1") Long currentPage,
                            @RequestParam(value = "pageSize", defaultValue = "10") Long pageSize,
                            @RequestParam(value = "contractNo", required = false) String contractNo,
                            @RequestParam(value = "clientName", required = false) String clientName) {
        Page<ContractReceive> page = new Page<>(currentPage, pageSize);
        LambdaQueryWrapper<ContractReceive> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractReceive::getDelFlag, 0);
        if (StringUtils.isNotEmpty(contractNo)) {
            wrapper.like(ContractReceive::getContractNo, contractNo);
        }
        if (StringUtils.isNotEmpty(clientName)) {
            wrapper.like(ContractReceive::getClientName, clientName);
        }
        wrapper.orderByDesc(ContractReceive::getCreateTime);
        Page<ContractReceive> data = contractReceiveService.page(page, wrapper);
        return ResultUtils.success("查询成功", data);
    }

    @PostMapping
    public ResultVo add(@RequestBody ContractReceive contractReceive) {
        contractReceive.setCreateTime(new Date());
        contractReceive.setDelFlag((byte) 0);
        boolean flag = contractReceiveService.save(contractReceive);
        return flag ? ResultUtils.success("领用登记成功") : ResultUtils.error("登记失败");
    }

    @PutMapping
    public ResultVo update(@RequestBody ContractReceive contractReceive) {
        contractReceive.setUpdateTime(new Date());
        boolean flag = contractReceiveService.updateById(contractReceive);
        return flag ? ResultUtils.success("修改成功") : ResultUtils.error("修改失败");
    }

    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable("id") Long id) {
        boolean flag = contractReceiveService.removeById(id);
        return flag ? ResultUtils.success("删除成功") : ResultUtils.error("删除失败");
    }



    /**
     * 领用记录转正式合同：把领用数据带到合同主表，合同号重复则拒绝
     */
    @PostMapping("/toContract/{id}")
    @Transactional
    public ResultVo toContract(@PathVariable("id") Long id) {
        ContractReceive receive = contractReceiveService.getById(id);
        if (receive == null || receive.getDelFlag() == 1) {
            return ResultUtils.error("领用记录不存在");
        }
        // 合同号唯一性检查，避免重复生成
        LambdaQueryWrapper<Contract> check = new LambdaQueryWrapper<>();
        check.eq(Contract::getContractNo, receive.getContractNo()).eq(Contract::getDelFlag, 0);
        if (contractService.count(check) > 0) {
            return ResultUtils.error("该合同号已存在正式合同，不能重复生成");
        }

        Contract contract = new Contract();
        contract.setContractNo(receive.getContractNo());
        contract.setContractType(receive.getContractType());
        contract.setCause(receive.getCause());
        contract.setClientName(receive.getClientName());
        contract.setReceiveDate(receive.getReceiveDate());
    // 合同金额：收案金额>0 用收案金额，否则回退用"合同/收据金额"（避免填了0反而把合同金额覆盖成0）
    BigDecimal caseAmt = receive.getCaseAmount();
    contract.setContractAmount(caseAmt != null && caseAmt.compareTo(BigDecimal.ZERO) > 0
            ? caseAmt : receive.getAmount());
    contract.setManageFee(receive.getManageFee());
    contract.setIsInvoice(receive.getIsInvoice() != null ? receive.getIsInvoice() : (byte) 0);
    contract.setPayTime(receive.getPayTime());
        contract.setRemark(receive.getRemark());
        contract.setStatus((byte) 1); // 默认在用
        contract.setCreateTime(new Date());
        contract.setDelFlag((byte) 0);
        boolean flag = contractService.save(contract);
        return flag ? ResultUtils.success("已生成正式合同") : ResultUtils.error("生成失败");
    }

    /**
     * 合同补领：从正式合同反向生成领用登记记录
     */
    @PostMapping("/fromContract/{contractId}")
    @Transactional
    public ResultVo fromContract(@PathVariable("contractId") Long contractId) {
        Contract contract = contractService.getById(contractId);
        if (contract == null || contract.getDelFlag() == 1) {
            return ResultUtils.error("合同不存在");
        }
        // 同一合同号已有领用记录则拒绝，避免重复补领
        LambdaQueryWrapper<ContractReceive> check = new LambdaQueryWrapper<>();
        check.eq(ContractReceive::getContractNo, contract.getContractNo()).eq(ContractReceive::getDelFlag, 0);
        if (contractReceiveService.count(check) > 0) {
            return ResultUtils.error("该合同已有领用记录，不能重复补领");
        }

        ContractReceive receive = new ContractReceive();
        receive.setContractNo(contract.getContractNo());
        receive.setReceiveDate(contract.getReceiveDate() != null ? contract.getReceiveDate() : new Date());
        receive.setReceiver(""); // 合同表没有领取人字段，生成后请补充
        receive.setIsReturned((byte) 0);
        receive.setClientName(contract.getClientName());
        receive.setContractType(contract.getContractType());
        receive.setCause(contract.getCause());
        receive.setAmount(contract.getContractAmount());
    receive.setManageFee(contract.getManageFee());
    receive.setCaseAmount(contract.getContractAmount());
    receive.setIsInvoice(contract.getIsInvoice() != null ? contract.getIsInvoice() : (byte) 0);
    receive.setPayTime(contract.getPayTime());
        receive.setRemark(contract.getRemark());
        receive.setCreateTime(new Date());
        receive.setDelFlag((byte) 0);
        boolean flag = contractReceiveService.save(receive);
        return flag ? ResultUtils.success("已生成补领登记，请补充领取人") : ResultUtils.error("生成失败");
    }

}
