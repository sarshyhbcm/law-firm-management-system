package cn.edu.nuc.web.contract_stats.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.contract.entity.Contract;
import cn.edu.nuc.web.contract.service.ContractService;
import cn.edu.nuc.web.contract_fee.entity.ContractFee;
import cn.edu.nuc.web.contract_fee.service.ContractFeeService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contractStats")
public class ContractStatisticsController {

    @Autowired
    private ContractService contractService;

    @Autowired
    private ContractFeeService contractFeeService;

    /**
     * 案件汇总统计：按合同类型统计案件数量
     * isInvoice 不传=全量；0=仅不开票案件；1=仅开票案件
     */
    @GetMapping("/caseSummary")
    public ResultVo caseSummary(@RequestParam(value = "isInvoice", required = false) Integer isInvoice) {
        QueryWrapper<Contract> wrapper = new QueryWrapper<>();
        wrapper.select("contract_type", "COUNT(*) AS cnt")
                .eq("del_flag", 0);
        if (isInvoice != null) {
            wrapper.eq("is_invoice", isInvoice);
        }
        wrapper.groupBy("contract_type");
        List<Map<String, Object>> list = contractService.listMaps(wrapper);
        return ResultUtils.success("查询成功", list);
    }

    /**
     * 发票个人明细：按月、按律师统计开票金额
     * year 可传（如 2026），不传查全部
     */
    @GetMapping("/invoiceDetail")
    public ResultVo invoiceDetail(@RequestParam(value = "year", required = false) Integer year) {
        QueryWrapper<ContractFee> wrapper = new QueryWrapper<>();
        wrapper.select("lawyer_id", "DATE_FORMAT(fee_time, '%Y-%m') AS month", "SUM(amount) AS total")
                .eq("del_flag", 0)
                .eq("fee_type", 1);
        if (year != null) {
            wrapper.apply("DATE_FORMAT(fee_time, '%Y') = {0}", year);
        }
        wrapper.groupBy("lawyer_id", "month")
                .orderByAsc("month");
        List<Map<String, Object>> list = contractFeeService.listMaps(wrapper);
        return ResultUtils.success("查询成功", list);
    }

    /**
     * 管理费统计：按合同类型汇总管理费
     */
    @GetMapping("/manageFee")
    public ResultVo manageFee() {
        QueryWrapper<Contract> wrapper = new QueryWrapper<>();
        wrapper.select("contract_type", "SUM(manage_fee) AS total")
                .eq("del_flag", 0)
                .groupBy("contract_type");
        List<Map<String, Object>> list = contractService.listMaps(wrapper);
        return ResultUtils.success("查询成功", list);
    }
}