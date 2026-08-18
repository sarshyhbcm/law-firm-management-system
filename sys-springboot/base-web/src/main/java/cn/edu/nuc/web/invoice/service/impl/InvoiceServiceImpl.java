package cn.edu.nuc.web.invoice.service.impl;

import cn.edu.nuc.web.invoice.entity.Invoice;
import cn.edu.nuc.web.invoice.mapper.InvoiceMapper;
import cn.edu.nuc.web.invoice.service.InvoiceService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class InvoiceServiceImpl extends ServiceImpl<InvoiceMapper, Invoice> implements InvoiceService {

}