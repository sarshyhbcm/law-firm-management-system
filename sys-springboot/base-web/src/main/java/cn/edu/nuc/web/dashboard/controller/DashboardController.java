package cn.edu.nuc.web.dashboard.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.contract.entity.Contract;
import cn.edu.nuc.web.contract.service.ContractService;
import cn.edu.nuc.web.contract_fee.entity.ContractFee;
import cn.edu.nuc.web.contract_fee.service.ContractFeeService;
import cn.edu.nuc.web.invoice.entity.Invoice;
import cn.edu.nuc.web.invoice.service.InvoiceService;
import cn.edu.nuc.web.lawyer.entity.Lawyer;
import cn.edu.nuc.web.lawyer.service.LawyerService;
import cn.edu.nuc.web.lawyer_join_apply.entity.LawyerJoinApply;
import cn.edu.nuc.web.lawyer_join_apply.service.LawyerJoinApplyService;
import cn.edu.nuc.web.lawyer_transfer.entity.LawyerTransfer;
import cn.edu.nuc.web.lawyer_transfer.service.LawyerTransferService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 首页驾驶舱：一次返回关键数字、业务分布、待办列表
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private LawyerService lawyerService;

    @Autowired
    private ContractService contractService;

    @Autowired
    private LawyerTransferService lawyerTransferService;

    @Autowired
    private LawyerJoinApplyService lawyerJoinApplyService;

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private ContractFeeService contractFeeService;

    @GetMapping("/stat")
    public ResultVo stat() {
        Map<String, Object> result = new HashMap<>();

        // 在职律师数
        LambdaQueryWrapper<Lawyer> lawyerWrapper = new LambdaQueryWrapper<>();
        lawyerWrapper.eq(Lawyer::getDelFlag, 0).eq(Lawyer::getWorkStatus, 1);
        long lawyerCount = lawyerService.count(lawyerWrapper);

        // 在办合同数（status=1）
        LambdaQueryWrapper<Contract> contractWrapper = new LambdaQueryWrapper<>();
        contractWrapper.eq(Contract::getDelFlag, 0).eq(Contract::getStatus, 1);
        long contractCount = contractService.count(contractWrapper);

        // 待审核转所
        LambdaQueryWrapper<LawyerTransfer> transferWrapper = new LambdaQueryWrapper<>();
        transferWrapper.eq(LawyerTransfer::getDelFlag, 0).eq(LawyerTransfer::getStatus, 1);
        long pendingTransfer = lawyerTransferService.count(transferWrapper);

        // 待确认入所
        LambdaQueryWrapper<LawyerJoinApply> joinWrapper = new LambdaQueryWrapper<>();
        joinWrapper.eq(LawyerJoinApply::getDelFlag, 0).eq(LawyerJoinApply::getStatus, 1);
        long pendingJoin = lawyerJoinApplyService.count(joinWrapper);

        // 未归档发票
        LambdaQueryWrapper<Invoice> invoiceWrapper = new LambdaQueryWrapper<>();
        invoiceWrapper.eq(Invoice::getDelFlag, 0).eq(Invoice::getIsArchived, 0);
        long unarchivedInvoice = invoiceService.count(invoiceWrapper);

        // 本月开票金额（invoice 表按开票日期统计）
        String month = new SimpleDateFormat("yyyy-MM").format(new Date());
        QueryWrapper<Invoice> monthWrapper = new QueryWrapper<>();
        monthWrapper.select("IFNULL(SUM(total_amount),0) AS total")
                .eq("del_flag", 0)
                .apply("DATE_FORMAT(invoice_date, '%Y-%m') = {0}", month);
        List<Map<String, Object>> monthList = invoiceService.listMaps(monthWrapper);
        Object monthInvoiceAmount = monthList.isEmpty() ? 0 : monthList.get(0).get("total");

        // 案件类型分布
        QueryWrapper<Contract> caseWrapper = new QueryWrapper<>();
        caseWrapper.select("contract_type", "COUNT(*) AS cnt")
                .eq("del_flag", 0)
                .groupBy("contract_type");
        List<Map<String, Object>> caseSummary = contractService.listMaps(caseWrapper);

        // 开票/收据金额占比
        QueryWrapper<ContractFee> feeWrapper = new QueryWrapper<>();
        feeWrapper.select("fee_type", "SUM(amount) AS total")
                .eq("del_flag", 0)
                .groupBy("fee_type");
        List<Map<String, Object>> feeTypeSummary = contractFeeService.listMaps(feeWrapper);

        // 律师收费 TOP5：按合同当前的承办律师归属（合同补了律师，历史收费自动归到该律师）
        QueryWrapper<ContractFee> feeGroupWrapper = new QueryWrapper<>();
        feeGroupWrapper.select("contract_id", "SUM(amount) AS total")
                .eq("del_flag", 0)
                .groupBy("contract_id");
        List<Map<String, Object>> feeByContract = contractFeeService.listMaps(feeGroupWrapper);

        // 合同ID -> 承办律师ID 映射
        LambdaQueryWrapper<Contract> contractQuery = new LambdaQueryWrapper<>();
        contractQuery.eq(Contract::getDelFlag, 0)
                .select(Contract::getId, Contract::getLawyerId);
        List<Contract> contractList = contractService.list(contractQuery);
        Map<Object, Object> contractLawyerMap = new HashMap<>();
        for (Contract c : contractList) {
            contractLawyerMap.put(c.getId(), c.getLawyerId());
        }

        // 按律师汇总收费
        Map<Object, BigDecimal> lawyerTotalMap = new HashMap<>();
        for (Map<String, Object> row : feeByContract) {
            Object lawyerId = contractLawyerMap.get(row.get("contract_id"));
            if (lawyerId == null) {
                continue; // 合同已删或未指定律师，不参与排行
            }
            BigDecimal total = (BigDecimal) row.get("total");
            lawyerTotalMap.merge(lawyerId, total, BigDecimal::add);
        }

        // 金额降序取前5
        List<Map<String, Object>> lawyerTop = lawyerTotalMap.entrySet().stream()
                .sorted(Map.Entry.<Object, BigDecimal>comparingByValue().reversed())
                .limit(5)
                .map(e -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("lawyer_id", e.getKey());
                    m.put("total", e.getValue());
                    return m;
                })
                .collect(Collectors.toList());

        result.put("lawyerCount", lawyerCount);
        result.put("contractCount", contractCount);
        result.put("pendingCount", pendingTransfer + pendingJoin);
        result.put("monthInvoiceAmount", monthInvoiceAmount);
        result.put("caseSummary", caseSummary);
        result.put("feeTypeSummary", feeTypeSummary);
        result.put("lawyerTop", lawyerTop);

        // 待办列表
        Map<String, Object> todos = new HashMap<>();
        todos.put("pendingTransfer", pendingTransfer);
        todos.put("pendingJoin", pendingJoin);
        todos.put("unarchivedInvoice", unarchivedInvoice);
        todos.put("activeContract", contractCount);
        result.put("todos", todos);

        return ResultUtils.success("查询成功", result);
    }
}
