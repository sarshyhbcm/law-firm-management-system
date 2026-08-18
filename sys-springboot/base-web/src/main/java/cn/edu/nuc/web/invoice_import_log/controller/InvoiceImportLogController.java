package cn.edu.nuc.web.invoice_import_log.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.invoice_import_log.entity.InvoiceImportLog;
import cn.edu.nuc.web.invoice_import_log.service.InvoiceImportLogService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/invoiceImportLog")
public class InvoiceImportLogController {

    @Autowired
    private InvoiceImportLogService invoiceImportLogService;

    /**
     * 导入记录列表（留痕，只读）
     */
    @GetMapping("/getList")
    public ResultVo getList() {
        LambdaQueryWrapper<InvoiceImportLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InvoiceImportLog::getDelFlag, 0)
                .orderByDesc(InvoiceImportLog::getCreateTime);
        List<InvoiceImportLog> list = invoiceImportLogService.list(wrapper);
        return ResultUtils.success("查询成功", list);
    }
}