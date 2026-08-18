package cn.edu.nuc.web.contract_change.service.impl;

import cn.edu.nuc.web.contract_change.entity.ContractChange;
import cn.edu.nuc.web.contract_change.mapper.ContractChangeMapper;
import cn.edu.nuc.web.contract_change.service.ContractChangeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class ContractChangeServiceImpl extends ServiceImpl<ContractChangeMapper, ContractChange> implements ContractChangeService {

}