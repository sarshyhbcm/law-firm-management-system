package cn.edu.nuc.web.contract_template.service.impl;

import cn.edu.nuc.web.contract_template.entity.ContractTemplate;
import cn.edu.nuc.web.contract_template.mapper.ContractTemplateMapper;
import cn.edu.nuc.web.contract_template.service.ContractTemplateService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class ContractTemplateServiceImpl extends ServiceImpl<ContractTemplateMapper, ContractTemplate> implements ContractTemplateService {

}