package cn.edu.nuc.web.invoice.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.invoice.entity.Invoice;
import cn.edu.nuc.web.invoice.service.InvoiceService;
import cn.edu.nuc.web.invoice_import_config.entity.InvoiceImportConfig;
import cn.edu.nuc.web.invoice_import_config.service.InvoiceImportConfigService;
import cn.edu.nuc.web.invoice_import_log.entity.InvoiceImportLog;
import cn.edu.nuc.web.invoice_import_log.service.InvoiceImportLogService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequestMapping("/api/invoice")
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private InvoiceImportConfigService invoiceImportConfigService;

    @Autowired
    private InvoiceImportLogService invoiceImportLogService;

    @Value("${file.upload-dir}")
    private String uploadDir;

    /**
     * 分页查询（发票号、购买方、归档状态、年度筛选）
     */
    @GetMapping("/getList")
    public ResultVo getList(@RequestParam(value = "currentPage", defaultValue = "1") Long currentPage,
                            @RequestParam(value = "pageSize", defaultValue = "10") Long pageSize,
                            @RequestParam(value = "invoiceNo", required = false) String invoiceNo,
                            @RequestParam(value = "buyerName", required = false) String buyerName,
                            @RequestParam(value = "isArchived", required = false) Integer isArchived,
                            @RequestParam(value = "year", required = false) Integer year) {
        Page<Invoice> page = new Page<>(currentPage, pageSize);
        LambdaQueryWrapper<Invoice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Invoice::getDelFlag, 0);
        if (StringUtils.isNotEmpty(invoiceNo)) {
            wrapper.like(Invoice::getInvoiceNo, invoiceNo);
        }
        if (StringUtils.isNotEmpty(buyerName)) {
            wrapper.like(Invoice::getBuyerName, buyerName);
        }
        if (isArchived != null) {
            wrapper.eq(Invoice::getIsArchived, isArchived);
        }
        if (year != null) {
            wrapper.eq(Invoice::getImportYear, year);
        }
        wrapper.orderByDesc(Invoice::getInvoiceDate);
        Page<Invoice> data = invoiceService.page(page, wrapper);
        return ResultUtils.success("查询成功", data);
    }

    /**
     * 手动新增发票
     */
    @PostMapping
    public ResultVo add(@RequestBody Invoice invoice) {
        invoice.setCreateTime(new Date());
        invoice.setDelFlag((byte) 0);
        if (invoice.getIsArchived() == null) {
            invoice.setIsArchived((byte) 0);
        }
        boolean flag = invoiceService.save(invoice);
        return flag ? ResultUtils.success("新增成功") : ResultUtils.error("新增失败");
    }

    /**
     * 修改发票（关联律师/合同/归档附件都走这里）
     */
    @PutMapping
    public ResultVo update(@RequestBody Invoice invoice) {
        invoice.setUpdateTime(new Date());
        boolean flag = invoiceService.updateById(invoice);
        return flag ? ResultUtils.success("修改成功") : ResultUtils.error("修改失败");
    }

    /**
     * 逻辑删除
     */
    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable("id") Long id) {
        boolean flag = invoiceService.removeById(id);
        return flag ? ResultUtils.success("删除成功") : ResultUtils.error("删除失败");
    }

    /**
     * Excel导入：按年度配置解析表头，逐行入库，留存文件并写导入记录
     */
    @PostMapping("/import")
    public ResultVo importExcel(@RequestParam("file") MultipartFile file,
                                @RequestParam("year") Integer year,
                                @RequestParam(value = "userId", required = false) Long userId) {
        if (file == null || file.isEmpty()) {
            return ResultUtils.error("上传文件不能为空");
        }
        try {
            // 0. 一次性读取文件字节（之后解析和留存都用它，不再碰临时文件）
            byte[] fileBytes = file.getBytes();

            // 1. 留存用户修改后的Excel文件
            String fileUrl = saveImportFile(fileBytes, file.getOriginalFilename());

            // 2. 读取该年度的表头配置
            LambdaQueryWrapper<InvoiceImportConfig> configWrapper = new LambdaQueryWrapper<>();
            configWrapper.eq(InvoiceImportConfig::getYear, year).eq(InvoiceImportConfig::getDelFlag, 0);
            InvoiceImportConfig config = invoiceImportConfigService.getOne(configWrapper);
            if (config == null || StringUtils.isEmpty(config.getConfigJson())) {
                return ResultUtils.error("请先配置" + year + "年度的表头映射");
            }
            // 解析配置：Excel列名 -> 系统字段名
            Map<String, String> fieldMap = JSON.parseObject(config.getConfigJson(), new TypeReference<Map<String, String>>() {});

            // 3~4. 解析Excel（try-with-resources 自动关闭，避免文件句柄泄漏）
            String batch = UUID.randomUUID().toString().replace("-", "");
            List<Invoice> saveList = new ArrayList<>();
            int success = 0;
            int fail = 0;
            StringBuilder errMsg = new StringBuilder();
            try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(fileBytes))) {
                // 第一行表头，数据从第二行开始
                Sheet sheet = workbook.getSheetAt(0);
                Row headerRow = sheet.getRow(0);
                Map<String, Integer> headerIndex = new HashMap<>();
                if (headerRow != null) {
                    for (Cell cell : headerRow) {
                        String head = new DataFormatter().formatCellValue(cell).trim();
                        if (StringUtils.isNotEmpty(head)) {
                            headerIndex.put(head, cell.getColumnIndex());
                        }
                    }
                }
                // 逐行转成发票记录
                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);
                    if (row == null) {
                        continue;
                    }
                    try {
                        Invoice invoice = buildInvoice(row, headerIndex, fieldMap, year, batch);
                        if (StringUtils.isEmpty(invoice.getInvoiceNo())) {
                            fail++;
                            errMsg.append("第").append(i + 1).append("行: 发票号码为空; ");
                            continue;
                        }
                        saveList.add(invoice);
                        success++;
                    } catch (Exception e) {
                        fail++;
                        errMsg.append("第").append(i + 1).append("行: ").append(e.getMessage()).append("; ");
                    }
                }
            }

            // 5. 批量入库
            if (!saveList.isEmpty()) {
                invoiceService.saveBatch(saveList);
            }

            // 6. 写导入记录（含Excel文件地址，满足"留存"要求）
            InvoiceImportLog log = new InvoiceImportLog();
            log.setYear(year);
            log.setFileName(file.getOriginalFilename());
            log.setFileUrl(fileUrl);
            log.setSuccessCount(success);
            log.setFailCount(fail);
            log.setImportUserId(userId);
            log.setCreateTime(new Date());
            log.setDelFlag((byte) 0);
            invoiceImportLogService.save(log);

            Map<String, Object> result = new HashMap<>();
            result.put("successCount", success);
            result.put("failCount", fail);
            result.put("errors", errMsg.toString());
            return ResultUtils.success("导入完成", result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultUtils.error("导入失败: " + e.getMessage());
        }
    }

    /**
     * 按配置把Excel一行转成发票对象
     */
    private Invoice buildInvoice(Row row, Map<String, Integer> headerIndex,
                                 Map<String, String> fieldMap, Integer year, String batch) throws Exception {
        Invoice invoice = new Invoice();
        invoice.setImportYear(year);
        invoice.setImportBatch(batch);
        invoice.setDelFlag((byte) 0);
        if (invoice.getIsArchived() == null) {
            invoice.setIsArchived((byte) 0);
        }
        for (Map.Entry<String, String> entry : fieldMap.entrySet()) {
            String excelColumn = entry.getKey();
            String field = entry.getValue();
            Integer idx = headerIndex.get(excelColumn);
            if (idx == null) {
                continue; // Excel里没有配置的这一列，跳过
            }
            String value = getCellValue(row, idx);
            if (StringUtils.isEmpty(value)) {
                continue;
            }
            switch (field) {
                case "invoiceNo": invoice.setInvoiceNo(value); break;
                case "invoiceCode": invoice.setInvoiceCode(value); break;
                case "invoiceDate": invoice.setInvoiceDate(parseDate(value)); break;
                case "buyerName": invoice.setBuyerName(value); break;
                case "sellerName": invoice.setSellerName(value); break;
                case "amount": invoice.setAmount(new BigDecimal(value)); break;
                case "taxAmount": invoice.setTaxAmount(new BigDecimal(value)); break;
                case "totalAmount": invoice.setTotalAmount(new BigDecimal(value)); break;
                case "remark": invoice.setRemark(value); break;
                default: break;
            }
        }
        return invoice;
    }

    /**
     * 读取单元格：日期格式化成 yyyy-MM-dd，其他用 DataFormatter 转字符串
     * 注意：POI 5.2.5 的 isCellDateFormatted 对文本单元格会直接抛异常，必须先自己判断类型
     */
    private String getCellValue(Row row, int index) {
        Cell cell = row.getCell(index);
        if (cell == null) {
            return null;
        }
        // 只有数值类型的单元格才可能是日期；文本单元格直接走 DataFormatter
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return new SimpleDateFormat("yyyy-MM-dd").format(cell.getDateCellValue());
        }
        return new DataFormatter().formatCellValue(cell).trim();
    }

    /**
     * 日期字符串转Date，兼容 - 和 / 两种分隔
     */
    private Date parseDate(String value) throws ParseException {
        try {
            return new SimpleDateFormat("yyyy-MM-dd").parse(value);
        } catch (ParseException e) {
            return new SimpleDateFormat("yyyy/MM/dd").parse(value);
        }
    }

    /**
     * 保存Excel到上传目录，返回访问地址
     */
    private String saveImportFile(byte[] bytes, String originalName) throws Exception {
        String datePath = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
        String ext = (originalName != null && originalName.contains("."))
                ? originalName.substring(originalName.lastIndexOf(".")) : ".xlsx";
        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
        File dir = new File(uploadDir, datePath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File dest = new File(dir, fileName);
        FileCopyUtils.copy(bytes, dest);
        return "/images/" + datePath + "/" + fileName;
    }
}
